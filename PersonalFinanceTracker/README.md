# Personal Finance Tracker (Java / JavaFX)

**What this is:**  
A small, 100% Java desktop application (JavaFX) to track income and expenses, view totals and a live pie chart breakdown. No HTML/CSS/JS used — pure Java/JavaFX UI built in code.

**Contents:**  
- Source code (Maven project)
- `pom.xml` uses JavaFX dependencies

**How to run (developer machine):**
1. Install Java 17+ and Maven.
2. Unzip and open the project directory.
3. Run with Maven:
   ```bash
   mvn clean javafx:run
   ```
   or build jar:
   ```bash
   mvn clean package
   # Then run (you may need to add JavaFX modules on the command line depending on platform):
   java -jar target/PersonalFinanceTracker-1.0-SNAPSHOT.jar
   ```

**Features implemented:**
- Add income/expense entries (description, amount, category, date)
- Editable table of transactions
- Summary: total income, total expense, balance
- Live pie chart showing category distribution
- Sample demo data included

**Note on deployment:**  
I packaged the full source and build files for you to run locally. If you want a web-hosted or remote deployment (e.g., hosted as an installer or on an app distribution site), tell me where you'd like it deployed and I’ll guide you through publishing steps (I cannot independently host the app from here).
