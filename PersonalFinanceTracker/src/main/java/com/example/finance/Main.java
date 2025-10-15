package com.example.finance;

import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.chart.PieChart;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import java.time.LocalDate;

public class Main extends Application {

    private final ObservableList<Transaction> transactions = FXCollections.observableArrayList();
    private final TableView<Transaction> table = new TableView<>();
    private final Label incomeLabel = new Label();
    private final Label expenseLabel = new Label();
    private final Label balanceLabel = new Label();
    private final PieChart pieChart = new PieChart();

    public static void main(String[] args) {
        launch();
    }

    @Override
    public void start(Stage stage) {
        stage.setTitle("Personal Finance Tracker");

        // Top - Header
        Label title = new Label("Personal Finance Tracker");
        title.setStyle("-fx-font-size: 22px; -fx-font-weight: bold;");

        HBox header = new HBox(title);
        header.setPadding(new Insets(12,12,12,12));

        // Center - Table
        TableColumn<Transaction, LocalDate> dateCol = new TableColumn<>("Date");
        dateCol.setCellValueFactory(new PropertyValueFactory<>("date"));
        dateCol.setPrefWidth(100);

        TableColumn<Transaction, String> descCol = new TableColumn<>("Description");
        descCol.setCellValueFactory(new PropertyValueFactory<>("description"));
        descCol.setPrefWidth(220);

        TableColumn<Transaction, String> categoryCol = new TableColumn<>("Category");
        categoryCol.setCellValueFactory(new PropertyValueFactory<>("category"));
        categoryCol.setPrefWidth(120);

        TableColumn<Transaction, Double> amountCol = new TableColumn<>("Amount");
        amountCol.setCellValueFactory(new PropertyValueFactory<>("amount"));
        amountCol.setPrefWidth(100);

        table.getColumns().addAll(dateCol, descCol, categoryCol, amountCol);
        table.setItems(transactions);
        table.setPrefHeight(280);

        // Right - Chart and summary
        VBox right = new VBox(10);
        right.setPadding(new Insets(10));
        right.getChildren().addAll(new Label("Category Breakdown"), pieChart);
        pieChart.setLabelsVisible(true);
        pieChart.setPrefSize(350,250);

        // Bottom - Form to add
        TextField descField = new TextField();
        descField.setPromptText("Description");
        TextField amountField = new TextField();
        amountField.setPromptText("Amount (use negative for expense)");
        ComboBox<String> categoryBox = new ComboBox<>();
        categoryBox.getItems().addAll("Salary","Food","Transport","Shopping","Bills","Other");
        categoryBox.setValue("Other");
        DatePicker datePicker = new DatePicker(LocalDate.now());
        Button addBtn = new Button("Add Transaction");

        HBox form = new HBox(8, descField, amountField, categoryBox, datePicker, addBtn);
        form.setPadding(new Insets(10));

        addBtn.setOnAction(e -> {
            try {
                String desc = descField.getText().trim();
                double amt = Double.parseDouble(amountField.getText().trim());
                String cat = categoryBox.getValue();
                LocalDate date = datePicker.getValue();
                Transaction t = new Transaction(date, desc, cat, amt);
                transactions.add(t);
                descField.clear(); amountField.clear();
                updateSummary();
            } catch (Exception ex) {
                Alert a = new Alert(Alert.AlertType.ERROR, "Invalid input. Please check amount and fields.", ButtonType.OK);
                a.showAndWait();
            }
        });

        // Add delete functionality
        Button deleteBtn = new Button("Delete Selected");
        deleteBtn.setOnAction(e -> {
            Transaction sel = table.getSelectionModel().getSelectedItem();
            if (sel != null) {
                transactions.remove(sel);
                updateSummary();
            }
        });

        HBox bottomControls = new HBox(10, deleteBtn);
        bottomControls.setPadding(new Insets(10));

        // Summary panel
        VBox summary = new VBox(6);
        summary.setPadding(new Insets(8));
        summary.getChildren().addAll(new Label("Summary:"), incomeLabel, expenseLabel, balanceLabel);
        summary.setStyle("-fx-border-color: #ddd; -fx-padding: 8; -fx-border-radius: 8;");

        right.getChildren().add(summary);

        // Layout
        BorderPane root = new BorderPane();
        root.setTop(header);
        root.setCenter(table);
        root.setRight(right);
        root.setBottom(new VBox(form, bottomControls));
        root.setPadding(new Insets(12));

        // Sample data
        loadSampleData();
        updateSummary();

        Scene scene = new Scene(root, 900, 560);
        stage.setScene(scene);
        stage.show();
    }

    private void loadSampleData() {
        transactions.addAll(
                new Transaction(LocalDate.now().minusDays(2), "Salary", "Salary", 2500.00),
                new Transaction(LocalDate.now().minusDays(1), "Groceries", "Food", -75.50),
                new Transaction(LocalDate.now().minusDays(1), "Taxi", "Transport", -12.25),
                new Transaction(LocalDate.now(), "Electric Bill", "Bills", -60.00),
                new Transaction(LocalDate.now(), "Freelance", "Salary", 320.00)
        );
    }

    private void updateSummary() {
        double income = transactions.stream().filter(t -> t.getAmount() > 0).mapToDouble(Transaction::getAmount).sum();
        double expense = transactions.stream().filter(t -> t.getAmount() < 0).mapToDouble(Transaction::getAmount).sum();
        double balance = income + expense;
        incomeLabel.setText(String.format("Total Income: ₹ %.2f", income));
        expenseLabel.setText(String.format("Total Expense: ₹ %.2f", Math.abs(expense)));
        balanceLabel.setText(String.format("Balance: ₹ %.2f", balance));

        // Update pie chart by category (only absolute of expenses)
        pieChart.getData().clear();
        var map = new java.util.HashMap<String, Double>();
        for (Transaction t : transactions) {
            if (t.getAmount() < 0) {
                map.put(t.getCategory(), map.getOrDefault(t.getCategory(), 0.0) + Math.abs(t.getAmount()));
            }
        }
        for (var entry : map.entrySet()) {
            pieChart.getData().add(new PieChart.Data(entry.getKey(), entry.getValue()));
        }
    }
}
