package stockmate;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.util.HashSet;
import java.util.Set;

/**
 * Member 4 – Reports, Calculations & Data Storage (MySQL JDBC Version)
 * Handles low-stock reporting, dashboard metric calculations, and MySQL database persistence.
 */
public class ReportAndStorage {

    // -------------------------------------------------------------
    // MYSQL DATABASE CONFIGURATION (Update password if needed)
    // -------------------------------------------------------------
    private static final String DB_URL = "jdbc:mysql://localhost:3306/stockmate_db?useSSL=false&serverTimezone=UTC";
    private static final String DB_USER = "root";
    private static final String DB_PASS = "Sultaan@1412"; 

    private static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
    }

    // -------------------------------------------------------------
    // REPORTS VIEW
    // -------------------------------------------------------------
    public static JPanel createReportsView() {
        JPanel panel = new JPanel(new BorderLayout(15, 20));
        panel.setBackground(new Color(245, 247, 250));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JLabel heading = new JLabel("Reports & Low Stock Alerts");
        heading.setFont(new Font("Arial", Font.BOLD, 24));
        header.add(heading, BorderLayout.WEST);

        // Low Stock Card
        JPanel cardsPanel = new JPanel(new GridLayout(1, 1, 20, 0));
        cardsPanel.setOpaque(false);
        cardsPanel.setPreferredSize(new Dimension(800, 105));

        StockMate.reportLowStockValue = new JLabel("0");
        cardsPanel.add(StockMate.createCard(
            "Low Stock Items (Quantity ≤ 5)", StockMate.reportLowStockValue, new Color(239, 68, 68)
        ));

        // Filtered Low Stock Table
        DefaultTableModel lowStockModel = new DefaultTableModel(
            new String[]{"Product ID", "Product Name", "Category", "Quantity", "Purchase Price", "Supplier Name"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }

            @Override
            public Class<?> getColumnClass(int columnIndex) {
                if (columnIndex == 0 || columnIndex == 3) return Integer.class;
                if (columnIndex == 4) return Double.class;
                return String.class;
            }
        };

        JTable lowStockTable = new JTable(lowStockModel);
        lowStockTable.setDefaultRenderer(Double.class, new StockMate.CurrencyRenderer());
        lowStockTable.setRowHeight(30);
        lowStockTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 13));

        JScrollPane scrollPane = new JScrollPane(lowStockTable);

        JLabel tableHeading = new JLabel("Reorder Recommended List");
        tableHeading.setFont(new Font("Arial", Font.BOLD, 18));
        tableHeading.setForeground(new Color(185, 28, 28));

        JPanel tablePanel = new JPanel(new BorderLayout(10, 10));
        tablePanel.setOpaque(false);
        tablePanel.add(tableHeading, BorderLayout.NORTH);
        tablePanel.add(scrollPane, BorderLayout.CENTER);

        // Refresh low stock table listener
        panel.addPropertyChangeListener("ancestor", e -> {
            lowStockModel.setRowCount(0);
            for (int i = 0; i < StockMate.model.getRowCount(); i++) {
                int qty = Integer.parseInt(StockMate.model.getValueAt(i, 3).toString());
                if (qty <= 5) {
                    lowStockModel.addRow(new Object[]{
                        StockMate.model.getValueAt(i, 0),
                        StockMate.model.getValueAt(i, 1),
                        StockMate.model.getValueAt(i, 2),
                        StockMate.model.getValueAt(i, 3),
                        StockMate.model.getValueAt(i, 4),
                        StockMate.model.getValueAt(i, 6)
                    });
                }
            }
        });

        JPanel centerPanel = new JPanel(new BorderLayout(15, 15));
        centerPanel.setOpaque(false);
        centerPanel.add(cardsPanel, BorderLayout.NORTH);
        centerPanel.add(tablePanel, BorderLayout.CENTER);

        panel.add(header, BorderLayout.NORTH);
        panel.add(centerPanel, BorderLayout.CENTER);

        return panel;
    }

    // -------------------------------------------------------------
    // DASHBOARD REFRESH METRICS & CATEGORY COMBO UPDATE
    // -------------------------------------------------------------
    public static void updateDashboard() {
        int totalProducts = StockMate.model.getRowCount();
        int lowStock = 0;
        double totalCost = 0;
        double totalRevenue = 0;
        double totalProfit = 0;

        Set<String> categories = new HashSet<>();

        for (int i = 0; i < StockMate.model.getRowCount(); i++) {
            String category = StockMate.model.getValueAt(i, 2).toString();
            int quantity = Integer.parseInt(StockMate.model.getValueAt(i, 3).toString());
            double purchasePrice = Double.parseDouble(StockMate.model.getValueAt(i, 4).toString());
            double sellingPrice = Double.parseDouble(StockMate.model.getValueAt(i, 5).toString());

            categories.add(category);
            totalCost += (quantity * purchasePrice);
            totalRevenue += (quantity * sellingPrice);
            totalProfit += (quantity * (sellingPrice - purchasePrice));

            if (quantity <= 5) {
                lowStock++;
            }
        }

        if (StockMate.dashboardTotalProducts != null) StockMate.dashboardTotalProducts.setText(String.valueOf(totalProducts));
        if (StockMate.dashboardStockValue != null) StockMate.dashboardStockValue.setText(String.format("₹%,.2f", totalCost));
        if (StockMate.dashboardRevenueValue != null) StockMate.dashboardRevenueValue.setText(String.format("₹%,.2f", totalRevenue));
        if (StockMate.dashboardProfitValue != null) StockMate.dashboardProfitValue.setText(String.format("₹%,.2f", totalProfit));
        if (StockMate.reportLowStockValue != null) StockMate.reportLowStockValue.setText(String.valueOf(lowStock));

        // Update Category Dropdown
        if (StockMate.dashCategoryCombo != null) {
            String selected = (String) StockMate.dashCategoryCombo.getSelectedItem();
            StockMate.dashCategoryCombo.removeAllItems();
            StockMate.dashCategoryCombo.addItem("All Categories");
            for (String cat : categories) {
                StockMate.dashCategoryCombo.addItem(cat);
            }
            if (selected != null && categories.contains(selected)) {
                StockMate.dashCategoryCombo.setSelectedItem(selected);
            } else {
                StockMate.dashCategoryCombo.setSelectedIndex(0);
            }
        }
    }

    // -------------------------------------------------------------
    // MYSQL JDBC PERSISTENCE METHODS
    // (Method names kept identical so other files need zero changes)
    // -------------------------------------------------------------
    public static void loadCSVData() {
        StockMate.model.setRowCount(0);
        int maxId = 0;

        String createTableSQL = "CREATE TABLE IF NOT EXISTS products ("
                + "product_id INT PRIMARY KEY, "
                + "product_name VARCHAR(150) NOT NULL, "
                + "category VARCHAR(100) NOT NULL, "
                + "quantity INT NOT NULL, "
                + "purchase_price DOUBLE NOT NULL, "
                + "selling_price DOUBLE NOT NULL, "
                + "supplier_name VARCHAR(150) NOT NULL"
                + ")";

        String countSQL = "SELECT COUNT(*) FROM products";
        String selectSQL = "SELECT product_id, product_name, category, quantity, purchase_price, selling_price, supplier_name "
                + "FROM products ORDER BY product_id ASC";

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {

            stmt.execute(createTableSQL);

            try (ResultSet countRs = stmt.executeQuery(countSQL)) {
                if (countRs.next() && countRs.getInt(1) == 0) {
                    insertSampleProducts(conn);
                }
            }

            try (ResultSet rs = stmt.executeQuery(selectSQL)) {
                while (rs.next()) {
                    int id = rs.getInt("product_id");
                    String name = rs.getString("product_name");
                    String category = rs.getString("category");
                    int qty = rs.getInt("quantity");
                    double pPrice = rs.getDouble("purchase_price");
                    double sPrice = rs.getDouble("selling_price");
                    String supplier = rs.getString("supplier_name");

                    double totalVal = qty * pPrice;
                    double totalRev = qty * sPrice;
                    double totalProf = qty * (sPrice - pPrice);

                    if (id > maxId) maxId = id;

                    StockMate.model.addRow(new Object[]{
                        id, name, category, qty, pPrice, sPrice, supplier, totalVal, totalRev, totalProf
                    });
                }
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(
                null,
                "Could not connect to MySQL database:\n" + e.getMessage()
                + "\n\nMake sure MySQL is running, 'stockmate_db' exists, and mysql-connector-j JAR is added.",
                "Database Connection Error",
                JOptionPane.ERROR_MESSAGE
            );
        }

        StockMate.nextProductId = maxId + 1;
        updateDashboard();
    }

    public static void saveCSVData() {
        String deleteSQL = "DELETE FROM products";
        String insertSQL = "INSERT INTO products "
                + "(product_id, product_name, category, quantity, purchase_price, selling_price, supplier_name) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = getConnection()) {
            conn.setAutoCommit(false);

            try (Statement delStmt = conn.createStatement();
                 PreparedStatement ps = conn.prepareStatement(insertSQL)) {

                delStmt.executeUpdate(deleteSQL);

                for (int i = 0; i < StockMate.model.getRowCount(); i++) {
                    ps.setInt(1, Integer.parseInt(StockMate.model.getValueAt(i, 0).toString()));
                    ps.setString(2, StockMate.model.getValueAt(i, 1).toString());
                    ps.setString(3, StockMate.model.getValueAt(i, 2).toString());
                    ps.setInt(4, Integer.parseInt(StockMate.model.getValueAt(i, 3).toString()));
                    ps.setDouble(5, Double.parseDouble(StockMate.model.getValueAt(i, 4).toString()));
                    ps.setDouble(6, Double.parseDouble(StockMate.model.getValueAt(i, 5).toString()));
                    ps.setString(7, StockMate.model.getValueAt(i, 6).toString());
                    ps.addBatch();
                }

                ps.executeBatch();
                conn.commit();
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(
                null,
                "Error saving data to MySQL:\n" + e.getMessage(),
                "Database Save Error",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private static void insertSampleProducts(Connection conn) throws SQLException {
        Object[][] samples = {
            {1, "Wireless Ergonomic Mouse", "Electronics", 25, 450.0, 799.0, "Logitech India"},
            {2, "RGB Mechanical Keyboard", "Electronics", 3, 2200.0, 3499.0, "Redragon Tech"},
            {3, "27-inch IPS Gaming Monitor", "Electronics", 8, 11500.0, 14999.0, "Dell Distro Co."},
            {4, "USB-C Braided Cable 1m", "Accessories", 2, 120.0, 299.0, "Anker Supply"},
            {5, "Ergonomic Mesh Office Chair", "Furniture", 12, 4500.0, 6999.0, "Featherlite"},
            {6, "Smart LED Desk Lamp", "Furniture", 4, 1800.0, 2999.0, "Wipro Lighting"},
            {7, "1TB Portable NVMe SSD", "Storage", 15, 6200.0, 8499.0, "Samsung India"},
            {8, "Heavy Duty Paper Shredder", "Office Supplies", 1, 8500.0, 11999.0, "Fellowes Corp"},
            {9, "Bluetooth Conference Speaker", "Audio", 18, 3400.0, 4999.0, "Jabra Sales"},
            {10, "Dual Monitor Arm Stand", "Accessories", 5, 2100.0, 3299.0, "AmazonBasics"},
            {11, "Wireless Presenter Remote", "Accessories", 30, 850.0, 1499.0, "Logitech India"},
            {12, "65W GaN Fast Charger", "Electronics", 4, 1450.0, 2299.0, "Mi India"},
            {13, "Noise Cancelling Headphones", "Audio", 10, 7500.0, 11499.0, "Sony Electronics"},
            {14, "Wi-Fi 6 Mesh Router System", "Networking", 6, 8900.0, 12999.0, "TP-Link India"},
            {15, "4K Ultra HD Webcam", "Peripherals", 14, 4200.0, 5999.0, "Logitech India"},
            {16, "Magnetic Whiteboard 4x3 ft", "Office Supplies", 7, 1600.0, 2499.0, "Pragati Systems"},
            {17, "Surge Protector Power Strip", "Accessories", 45, 380.0, 699.0, "Belkin Retail"},
            {18, "Aluminium Laptop Stand", "Accessories", 22, 950.0, 1599.0, "Portronics"},
            {19, "High-Speed Document Scanner", "Office Supplies", 2, 14200.0, 18999.0, "Epson India"},
            {20, "Cat6 Ethernet Cable 10m", "Networking", 50, 180.0, 349.0, "D-Link Corp"},
            {21, "Multi-Device Bluetooth Keyboard", "Peripherals", 16, 1750.0, 2699.0, "HP Accessories"},
            {22, "Uninterruptible Power Supply 600VA", "Electronics", 3, 2800.0, 3999.0, "APC Schneider"},
            {23, "Anti-Glare Screen Protector 15.6 inch", "Accessories", 35, 150.0, 399.0, "Stuffcool"},
            {24, "Standing Desk Converter", "Furniture", 4, 9800.0, 13999.0, "ErgoMotion"},
            {25, "External DVD-RW Drive", "Storage", 9, 1100.0, 1799.0, "Transcend Tech"}
        };

        String insertSQL = "INSERT INTO products "
                + "(product_id, product_name, category, quantity, purchase_price, selling_price, supplier_name) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (PreparedStatement ps = conn.prepareStatement(insertSQL)) {
            for (Object[] row : samples) {
                ps.setInt(1, (Integer) row[0]);
                ps.setString(2, (String) row[1]);
                ps.setString(3, (String) row[2]);
                ps.setInt(4, (Integer) row[3]);
                ps.setDouble(5, (Double) row[4]);
                ps.setDouble(6, (Double) row[5]);
                ps.setString(7, (String) row[6]);
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }
}
