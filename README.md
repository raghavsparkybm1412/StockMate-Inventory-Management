# StockMate – Inventory Management System

**StockMate** is a desktop Inventory Management System built with **Java Swing** and **MySQL (JDBC)**. It enables businesses to track products, manage incoming and outgoing stock, monitor real-time financial metrics, and generate low-stock reorder alerts.

---

## Key Features

- **Real-Time Dashboard Overview:** Displays live cards for **Total Products**, **Stock Value**, **Potential Revenue**, and **Expected Profit**.
- **Search & Category Filtering:** Instant case-insensitive search and dynamic category filtering using `TableRowSorter` and `RowFilter`.
- **Product Management (CRUD):** Add, edit, and delete products with automatic ID tracking, input validation, and formatted Indian Rupee (`₹`) currency rendering.
- **Stock In / Stock Out:** Increment or decrement stock quantities with validation that prevents negative inventory.
- **Reports & Low-Stock Alerts:** Automatically flags items with `Quantity <= 5` in a dedicated **Reorder Recommended List** with supplier details.
- **MySQL JDBC Persistence:** Stores and loads inventory data from a MySQL database (`stockmate_db`) using `Connection`, `Statement`, `PreparedStatement` batching, and transaction rollback (`commit()` / `rollback()`).

---

## Project Structure & Team Responsibilities

The codebase is organized modularly inside the `stockmate` package:

```text
StockMate/
├── src/
│   └── stockmate/
│       ├── StockMate.java          # Member 1 – Main UI, Sidebar, CardLayout & Dashboard
│       ├── ProductManager.java     # Member 2 – Add, Edit & Delete Product Dialogs
│       ├── StockManager.java       # Member 3 – Stock Management View, Stock In & Stock Out
│       └── ReportAndStorage.java   # Member 4 – Reports View, Metrics & MySQL JDBC Storage
├── stockmate_db.sql                # SQL script to create database and products table
└── README.md                       # Project documentation and setup guide
```

| Member | Module / File | Responsibilities |
| :--- | :--- | :--- |
| **Member 1** (Charvi) | `StockMate.java` | `main()`, `JFrame` setup, sidebar navigation, `CardLayout`, `createDashboardView()`, `CurrencyRenderer` |
| **Member 2** (Gaurav Thakur) | `ProductManager.java` | `addProductDialog()`, `editProductDialog()`, `deleteProductAction()`, form validation |
| **Member 3** (Prachi) | `StockManager.java` | `createStockManagementView()`, `stockInAction()`, `stockOutAction()`, negative-stock prevention |
| **Member 4** (Raghav Kaushal) | `ReportAndStorage.java` | `createReportsView()`, `updateDashboard()`, MySQL JDBC connection, `loadCSVData()`, `saveCSVData()` |

---

## Architecture & Data Flow

1. **Startup (`StockMate.main`):** Initializes the Swing `DefaultTableModel`, builds the sidebar and `CardLayout` views (`Dashboard`, `Stock Management`, `Reports`), and calls `ReportAndStorage.loadCSVData()`.
2. **Database Load (`ReportAndStorage`):** Connects to MySQL (`stockmate_db`), creates the `products` table if it does not exist, seeds 25 sample products if empty, reads all rows via `ResultSet`, computes Stock Value, Potential Revenue, and Potential Profit, and populates `StockMate.model`.
3. **User Actions (`ProductManager` & `StockManager`):** Adding, editing, deleting, or adjusting stock updates `StockMate.model` after input validation, then calls `ReportAndStorage.saveCSVData()` (which persists changes to MySQL inside a transaction) and `ReportAndStorage.updateDashboard()` (which recalculates all dashboard cards and category filters).
4. **Reporting (`ReportAndStorage.createReportsView`):** Uses an `ancestor` property change listener to refresh the low-stock table whenever the user switches to the **Reports** tab.

---

## Database Design (`stockmate_db`)

Database name: **`stockmate_db`**  
Table name: **`products`**

| Column | Type | Constraints | Description |
| :--- | :--- | :--- | :--- |
| `product_id` | `INT` | `PRIMARY KEY` | Unique product identifier |
| `product_name` | `VARCHAR(150)` | `NOT NULL` | Name of the product |
| `category` | `VARCHAR(100)` | `NOT NULL` | Product category (e.g., Electronics) |
| `quantity` | `INT` | `NOT NULL` | Current units in stock |
| `purchase_price` | `DOUBLE` | `NOT NULL` | Cost price per unit (`₹`) |
| `selling_price` | `DOUBLE` | `NOT NULL` | Selling price per unit (`₹`) |
| `supplier_name` | `VARCHAR(150)` | `NOT NULL` | Supplier / vendor name |

---

## Setup & Installation Instructions

### Prerequisites
- **Java Development Kit (JDK)** 8 or higher
- **Apache NetBeans IDE**
- **MySQL Server** (with **MySQL Workbench** or **XAMPP**)
- **MySQL Connector/J** (`mysql-connector-j-x.x.x.jar`)

### Step 1: Set Up the MySQL Database
1. Start your local **MySQL** server.
2. Open **MySQL Workbench** (or **phpMyAdmin** if using XAMPP) and run:
   ```sql
   CREATE DATABASE IF NOT EXISTS stockmate_db;
   ```
   *(Optionally run `stockmate_db.sql`—the application also creates the `products` table and inserts 25 sample products automatically on first run.)*

### Step 2: Configure NetBeans Project
1. Create a new **Java with Ant > Java Application** project in NetBeans with main class `stockmate.StockMate`.
2. Place `StockMate.java`, `ProductManager.java`, `StockManager.java`, and `ReportAndStorage.java` inside `Source Packages/stockmate/`.
3. Download **MySQL Connector/J** (Platform Independent ZIP) from `https://dev.mysql.com/downloads/connector/j/`, extract it, and in NetBeans right-click **Libraries > Add JAR/Folder...** to select `mysql-connector-j-x.x.x.jar`.

### Step 3: Set Your MySQL Password & Run
1. Open `ReportAndStorage.java` and update `DB_PASS` with your MySQL `root` password (leave `""` if using default XAMPP):
   ```java
   private static final String DB_PASS = "your_password";
   ```
2. Press **F6** in NetBeans to run the application.

---

## Testing & Validation Cases

- **Empty / Negative Input Validation:** Rejects empty product names, categories, or suppliers, and blocks negative quantities or prices.
- **Numeric Type Validation:** Catches `NumberFormatException` if non-numeric values are entered in quantity or price fields.
- **Stock-Out Protection:** Prevents selling more units than currently available in stock.
- **Low-Stock Alert Threshold:** Verifies that any product with `quantity <= 5` increments the low-stock counter and appears in the **Reports** reorder table.
- **Database Error Handling:** Catches `SQLException` and displays an error dialog if MySQL is offline or credentials are incorrect, rolling back incomplete transactions.
