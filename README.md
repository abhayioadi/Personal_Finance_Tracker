# Personal Finance Tracker

Personal Finance Tracker is a desktop application built with Java, Java Swing, JDBC, and SQLite. It helps a user record income and expense transactions, review saved transaction details, and monitor balance information in a simple dashboard-style interface.

The current version includes:

- A main dashboard window built with Java Swing
- A left-side transaction entry panel
- A right-side transaction details table
- Summary cards for income, expense, balance, and total record count
- SQLite database integration through JDBC
- A dedicated database connection class
- One main class to start the project
- A `MenuGUI` class with buttons, menu items, and action listeners

## 1. Project Objective

The goal of this project is to create a basic personal finance tracker using core Java technologies without using a web framework. It demonstrates:

- Swing-based desktop GUI design
- Event-driven programming using action listeners
- Database connectivity from Java to SQLite
- Separation of GUI, business logic, model, and database responsibilities

This project is suitable for:

- Java mini projects
- College submissions
- Swing and JDBC practice
- Beginners learning desktop application architecture

## 2. Technology Stack

- Java
- Java Swing
- JDBC
- SQLite
- PowerShell batch scripts for easy compile and run on Windows

## 3. Main Features

- Add a transaction from the main screen
- Choose transaction type from a dropdown:
  - `Income`
  - `Expense`
- Enter amount
- Enter category
- Save the transaction using the `Add` button
- View all transactions in a table on the right side of the window
- Refresh transaction records
- Show financial summary
- Delete a transaction by transaction ID
- Use menu bar options for transaction and report actions
- Persist data in a local SQLite database file

## 4. Current User Interface

The UI has been upgraded into a cleaner dashboard layout.

### Left Side

- `Add Transaction` panel
- `Amount` field
- `Category` field
- `Income / Expense` dropdown
- `Add` button
- `Services` panel with:
  - Add Income
  - Add Expense
  - Refresh Transactions
  - View Summary
  - Delete Transaction
  - Exit
- `How To Use` information panel

### Right Side

- `Transaction Details` panel
- `Saved Transactions` table
- Summary cards showing:
  - Total Income
  - Total Expense
  - Balance
  - Record Count

## 5. Project Structure

```text
Personal Finance Tracker/
├── lib/
│   └── sqlite-jdbc-3.46.1.3.jar
├── bin/
│   └── compiled .class files
├── src/
│   ├── DatabaseConnection.java
│   ├── FinanceService.java
│   ├── FinancialSummary.java
│   ├── MenuGUI.java
│   ├── PersonalFinanceTrackerApp.java
│   └── TransactionRecord.java
├── compile.bat
├── run.bat
└── README.md
```

## 6. File Description

### `src/DatabaseConnection.java`

This class is responsible for:

- Creating the SQLite database connection
- Loading the SQLite JDBC driver
- Initializing the database table if it does not exist

It uses:

```java
DriverManager.getConnection("jdbc:sqlite:finance_tracker.db");
```

### `src/FinanceService.java`

This class contains the business logic of the application.

It provides methods to:

- Add a transaction
- Retrieve all transactions
- Delete a transaction by ID
- Calculate total income
- Calculate total expense
- Generate overall financial summary

### `src/TransactionRecord.java`

This is a model class that represents one transaction row from the database.

Fields:

- `id`
- `type`
- `category`
- `amount`
- `note`
- `date`

### `src/FinancialSummary.java`

This model class stores:

- Total income
- Total expense
- Balance

### `src/MenuGUI.java`

This is the main graphical user interface class.

Responsibilities:

- Create the main `JFrame`
- Create labels, text fields, combo box, table, buttons, and panels
- Add action listeners to controls
- Display transaction data in a `JTable`
- Update summary cards
- Refresh the UI after add or delete operations

### `src/PersonalFinanceTrackerApp.java`

This is the main class of the project.

Responsibilities:

- Initialize the database
- Start the Swing application
- Open the `MenuGUI`

## 7. Database Details

The project uses SQLite as a lightweight local database.

Database file created at runtime:

```text
finance_tracker.db
```

The table used in the project is:

```sql
CREATE TABLE IF NOT EXISTS transactions (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    type TEXT NOT NULL,
    category TEXT NOT NULL,
    amount REAL NOT NULL CHECK(amount >= 0),
    note TEXT,
    txn_date TEXT NOT NULL
);
```

### Table Explanation

- `id`: unique transaction ID
- `type`: Income or Expense
- `category`: category such as Salary, Food, Rent, Shopping
- `amount`: amount of money
- `note`: optional note
- `txn_date`: transaction date stored as text

## 8. Database Connection Flow

The database connectivity process is:

1. `PersonalFinanceTrackerApp` starts the program.
2. `DatabaseConnection.initializeDatabase()` is called.
3. SQLite JDBC driver is loaded.
4. JDBC opens connection to `finance_tracker.db`.
5. If the `transactions` table does not exist, it is created.
6. `MenuGUI` opens and users can add, view, and delete records.

## 9. How the Add Transaction Flow Works

1. User enters amount in the amount field.
2. User enters category in the category field.
3. User selects `Income` or `Expense` from the dropdown.
4. User clicks the `Add` button.
5. `MenuGUI` validates the input.
6. `FinanceService.addTransaction(...)` inserts the record into SQLite.
7. The transaction table refreshes automatically.
8. The summary cards refresh automatically.

## 10. MenuGUI Requirements Covered

The requested `MenuGUI` requirements are implemented:

- `JFrame` created
- `JButtons` added
- Action listeners assigned
- Menu bar added
- SQLite database used
- Main class provided
- Database connection class provided
- User services exposed through the GUI

## 11. Compile Instructions

### Option 1: Using the batch file

```powershell
.\compile.bat
```

### Option 2: Using `javac` directly

```powershell
javac -cp "lib\sqlite-jdbc-3.46.1.3.jar" -d bin src\*.java
```

## 12. Run Instructions

### Recommended

```powershell
.\run.bat
```

### Manual run command

```powershell
java -cp "bin;lib\sqlite-jdbc-3.46.1.3.jar" PersonalFinanceTrackerApp
```

## 13. External Dependency

This project needs the SQLite JDBC driver:

```text
lib/sqlite-jdbc-3.46.1.3.jar
```

Without this JAR file, the application cannot connect to SQLite and will show a startup error.

## 14. Important Java Concepts Used

- Swing components
- JFrame
- JPanel
- JLabel
- JTextField
- JComboBox
- JTable
- JScrollPane
- JButton
- JMenuBar
- JMenu
- JMenuItem
- ActionListener
- JDBC connection
- PreparedStatement
- ResultSet
- Model classes
- Layered program structure

## 15. Programming Design Notes

The project uses a simple layered design:

- Presentation layer:
  - `MenuGUI`
- Service layer:
  - `FinanceService`
- Database layer:
  - `DatabaseConnection`
- Model layer:
  - `TransactionRecord`
  - `FinancialSummary`

Benefits of this structure:

- Easier to understand
- Easier to maintain
- Cleaner separation of logic
- Better for Java academic project demonstration

## 16. Validation Included

The program currently validates:

- Category should not be empty
- Amount should not be empty
- Amount should be numeric
- Amount should not be negative
- Delete transaction ID should be numeric
- Date format in popup transaction forms should follow `yyyy-mm-dd`

## 17. Available Services in the Application

The user can currently:

- Add an income record
- Add an expense record
- Add a transaction directly from the main form
- View transactions in the dashboard table
- Refresh transaction details
- View summary totals
- Delete a transaction
- Exit the application

## 18. Sample Use Case

Example:

- Amount: `5000`
- Category: `Salary`
- Type: `Income`

After clicking `Add`:

- Record is inserted into SQLite
- Table on the right updates
- Income card increases
- Balance card updates

Another example:

- Amount: `800`
- Category: `Food`
- Type: `Expense`

After clicking `Add`:

- Expense record is saved
- Expense total increases
- Balance changes automatically

## 19. Future Improvements

Possible enhancements:

- Add note field directly to the main form
- Add date picker field directly to the main form
- Search transactions by category
- Filter by income or expense
- Monthly report generation
- Export to CSV
- Charts for expense analysis
- Edit existing transactions
- Login and user accounts

## 20. Conclusion

This project demonstrates how to build a complete Java Swing desktop application connected to SQLite. It combines GUI programming, JDBC database access, event handling, and a structured class design in a single personal finance tracker project.

It is a solid base for both academic use and further feature development.
