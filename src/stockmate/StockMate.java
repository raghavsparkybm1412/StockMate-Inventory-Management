package stockmate;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/**
 * Member 1 – Application Design & Dashboard UI
 * Main entry point, window setup, sidebar navigation, CardLayout, and Dashboard UI.
 */
public class StockMate {
    // GLOBAL VARIABLES & SHARED STATE
    public static DefaultTableModel model;
    public static JLabel dashboardTotalProducts;
    public static JLabel dashboardStockValue;
    public static JLabel dashboardRevenueValue;
    public static JLabel dashboardProfitValue;
    public static JLabel reportLowStockValue;
    public static JComboBox<String> dashCategoryCombo;

    // Automatic Product ID Tracker
    public static int nextProductId = 1;

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("StockMate - Inventory Management System");
            frame.setSize(1200, 750);
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setLocationRelativeTo(null);
            frame.setLayout(new BorderLayout());

            // -------------------------------------------------------------
            // TABLE MODEL INITIALIZATION
            // -------------------------------------------------------------
            String[] columns = {
                "Product ID", "Product Name", "Category",
                "Quantity", "Purchase Price", "Selling Price",
                "Supplier Name", "Stock Value", "Potential Revenue", "Potential Profit"
            };

            model = new DefaultTableModel(columns, 0) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }

                @Override
                public Class<?> getColumnClass(int columnIndex) {
                    switch (columnIndex) {
                        case 0:
                        case 3:
                            return Integer.class;
                        case 4:
                        case 5:
                        case 7:
                        case 8:
                        case 9:
                            return Double.class;
                        default:
                            return String.class;
                    }
                }
            };

            // -------------------------------------------------------------
            // SIDEBAR NAVIGATION PANEL
            // -------------------------------------------------------------
            JPanel sidebar = new JPanel();
            sidebar.setBackground(new Color(30, 41, 59));
            sidebar.setPreferredSize(new Dimension(230, 750));
            sidebar.setLayout(new FlowLayout(FlowLayout.CENTER, 10, 15));

            JLabel logo = new JLabel("STOCKMATE");
            logo.setForeground(Color.WHITE);
            logo.setFont(new Font("Arial", Font.BOLD, 22));
            logo.setPreferredSize(new Dimension(200, 40));
            logo.setHorizontalAlignment(SwingConstants.CENTER);
            sidebar.add(logo);

            JSeparator sep = new JSeparator();
            sep.setPreferredSize(new Dimension(190, 2));
            sep.setForeground(new Color(71, 85, 105));
            sidebar.add(sep);

            JButton btnDashboard = createNavButton("Dashboard", true);
            JButton btnStockMgmt = createNavButton("Stock Management", false);
            JButton btnReports = createNavButton("Reports", false);

            sidebar.add(btnDashboard);
            sidebar.add(btnStockMgmt);
            sidebar.add(btnReports);

            // -------------------------------------------------------------
            // MAIN CARD CONTAINER (Calls Member 1, Member 3, Member 4 views)
            // -------------------------------------------------------------
            CardLayout cardLayout = new CardLayout();
            JPanel mainCardsPanel = new JPanel(cardLayout);
            mainCardsPanel.setBackground(new Color(245, 247, 250));

            JPanel dashboardView = createDashboardView();
            JPanel stockMgmtView = StockManager.createStockManagementView(frame);
            JPanel reportsView = ReportAndStorage.createReportsView();

            mainCardsPanel.add(dashboardView, "Dashboard");
            mainCardsPanel.add(stockMgmtView, "Stock Management");
            mainCardsPanel.add(reportsView, "Reports");

            // Navigation Handlers
            btnDashboard.addActionListener(e -> {
                cardLayout.show(mainCardsPanel, "Dashboard");
                setNavActive(btnDashboard, btnStockMgmt, btnReports);
                ReportAndStorage.updateDashboard();
            });

            btnStockMgmt.addActionListener(e -> {
                cardLayout.show(mainCardsPanel, "Stock Management");
                setNavActive(btnStockMgmt, btnDashboard, btnReports);
                ReportAndStorage.updateDashboard();
            });

            btnReports.addActionListener(e -> {
                cardLayout.show(mainCardsPanel, "Reports");
                setNavActive(btnReports, btnDashboard, btnStockMgmt);
                ReportAndStorage.updateDashboard();
            });

            frame.add(sidebar, BorderLayout.WEST);
            frame.add(mainCardsPanel, BorderLayout.CENTER);

            // Load data from CSV (creates 25 sample items if file missing)
            ReportAndStorage.loadCSVData();

            frame.setVisible(true);
        });
    }

    // -------------------------------------------------------------
    // CURRENCY CELL RENDERER FOR COMMAS & SYMBOLS
    // -------------------------------------------------------------
    public static class CurrencyRenderer extends DefaultTableCellRenderer {
        public CurrencyRenderer() {
            setHorizontalAlignment(SwingConstants.RIGHT);
        }

        @Override
        protected void setValue(Object value) {
            if (value instanceof Number) {
                setText(String.format("₹%,.2f", ((Number) value).doubleValue()));
            } else {
                super.setValue(value);
            }
        }
    }

    // -------------------------------------------------------------
    // DASHBOARD VIEW
    // -------------------------------------------------------------
    private static JPanel createDashboardView() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBackground(new Color(245, 247, 250));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JLabel heading = new JLabel("Dashboard Overview");
        heading.setFont(new Font("Arial", Font.BOLD, 24));
        header.add(heading, BorderLayout.WEST);

        // Dashboard Cards (4 Metric Cards)
        JPanel cardsPanel = new JPanel(new GridLayout(1, 4, 15, 0));
        cardsPanel.setOpaque(false);
        cardsPanel.setPreferredSize(new Dimension(900, 105));

        dashboardTotalProducts = new JLabel("0");
        dashboardStockValue = new JLabel("₹0.00");
        dashboardRevenueValue = new JLabel("₹0.00");
        dashboardProfitValue = new JLabel("₹0.00");

        cardsPanel.add(createCard("Total Products", dashboardTotalProducts, new Color(37, 99, 235)));
        cardsPanel.add(createCard("Total Stock Cost", dashboardStockValue, new Color(71, 85, 105)));
        cardsPanel.add(createCard("Potential Revenue", dashboardRevenueValue, new Color(16, 185, 129)));
        cardsPanel.add(createCard("Expected Profit", dashboardProfitValue, new Color(124, 58, 237)));

        // Dashboard Table with Search & Category Filter controls
        JTable dashTable = new JTable(model);
        dashTable.setDefaultRenderer(Double.class, new CurrencyRenderer());
        TableRowSorter<DefaultTableModel> dashSorter = new TableRowSorter<>(model);
        dashTable.setRowSorter(dashSorter);
        dashTable.setRowHeight(30);
        dashTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 13));

        JScrollPane scrollPane = new JScrollPane(dashTable);

        JLabel tableHeading = new JLabel("Product Inventory");
        tableHeading.setFont(new Font("Arial", Font.BOLD, 18));

        JTextField searchField = new JTextField(12);
        dashCategoryCombo = new JComboBox<>(new String[]{"All Categories"});
        dashCategoryCombo.setPreferredSize(new Dimension(140, 28));

        JButton searchButton = new JButton("Search");
        JButton showAllButton = new JButton("Show All");

        searchButton.setBackground(new Color(37, 99, 235));
        searchButton.setForeground(Color.WHITE);
        searchButton.setFocusPainted(false);

        showAllButton.setBackground(new Color(100, 116, 139));
        showAllButton.setForeground(Color.WHITE);
        showAllButton.setFocusPainted(false);

        JPanel searchControls = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 2));
        searchControls.setOpaque(false);
        searchControls.add(new JLabel("Category:"));
        searchControls.add(dashCategoryCombo);
        searchControls.add(new JLabel("Search:"));
        searchControls.add(searchField);
        searchControls.add(searchButton);
        searchControls.add(showAllButton);

        JPanel tableTop = new JPanel(new BorderLayout());
        tableTop.setOpaque(false);
        tableTop.add(tableHeading, BorderLayout.WEST);
        tableTop.add(searchControls, BorderLayout.EAST);

        JPanel tablePanel = new JPanel(new BorderLayout(10, 10));
        tablePanel.setOpaque(false);
        tablePanel.add(tableTop, BorderLayout.NORTH);
        tablePanel.add(scrollPane, BorderLayout.CENTER);

        // Filter Handlers
        Runnable applyFilter = () -> {
            String text = searchField.getText().trim();
            String selectedCategory = (String) dashCategoryCombo.getSelectedItem();
            List<RowFilter<Object, Object>> filters = new ArrayList<>();

            if (!text.isEmpty()) {
                filters.add(RowFilter.regexFilter("(?i)" + Pattern.quote(text)));
            }
            if (selectedCategory != null && !selectedCategory.equals("All Categories")) {
                filters.add(RowFilter.regexFilter("^" + Pattern.quote(selectedCategory) + "$", 2));
            }

            if (filters.isEmpty()) {
                dashSorter.setRowFilter(null);
            } else if (filters.size() == 1) {
                dashSorter.setRowFilter(filters.get(0));
            } else {
                dashSorter.setRowFilter(RowFilter.andFilter(filters));
            }
        };

        searchButton.addActionListener(e -> applyFilter.run());
        dashCategoryCombo.addActionListener(e -> applyFilter.run());
        showAllButton.addActionListener(e -> {
            searchField.setText("");
            dashCategoryCombo.setSelectedIndex(0);
            dashSorter.setRowFilter(null);
        });
        searchField.addActionListener(e -> applyFilter.run());

        JPanel centerPanel = new JPanel(new BorderLayout(15, 15));
        centerPanel.setOpaque(false);
        centerPanel.add(cardsPanel, BorderLayout.NORTH);
        centerPanel.add(tablePanel, BorderLayout.CENTER);

        panel.add(header, BorderLayout.NORTH);
        panel.add(centerPanel, BorderLayout.CENTER);

        return panel;
    }

    // -------------------------------------------------------------
    // UI HELPER METHODS
    // -------------------------------------------------------------
    public static JButton createNavButton(String text, boolean active) {
        JButton btn = new JButton(text);
        btn.setPreferredSize(new Dimension(200, 42));
        btn.setFont(new Font("Arial", Font.BOLD, 14));
        btn.setFocusPainted(false);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setMargin(new Insets(0, 15, 0, 0));
        if (active) {
            btn.setBackground(new Color(37, 99, 235));
            btn.setForeground(Color.WHITE);
        } else {
            btn.setBackground(new Color(30, 41, 59));
            btn.setForeground(new Color(203, 213, 225));
        }
        return btn;
    }

    public static void setNavActive(JButton activeBtn, JButton... inactiveBtns) {
        activeBtn.setBackground(new Color(37, 99, 235));
        activeBtn.setForeground(Color.WHITE);
        for (JButton btn : inactiveBtns) {
            btn.setBackground(new Color(30, 41, 59));
            btn.setForeground(new Color(203, 213, 225));
        }
    }

    public static JPanel createCard(String title, JLabel value, Color valueColor) {
        JPanel card = new JPanel(new GridLayout(2, 1, 3, 3));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(226, 232, 240), 1),
            BorderFactory.createEmptyBorder(12, 15, 12, 15)
        ));
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Arial", Font.PLAIN, 13));
        titleLabel.setForeground(new Color(100, 116, 139));

        value.setFont(new Font("Arial", Font.BOLD, 22));
        value.setForeground(valueColor);

        card.add(titleLabel);
        card.add(value);
        return card;
    }
}
