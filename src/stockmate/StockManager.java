package stockmate;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;

/**
 * Member 3 – Stock Management
 * Handles the Stock Management view and quick Stock In / Stock Out operations.
 */
public class StockManager {

    // -------------------------------------------------------------
    // STOCK MANAGEMENT VIEW
    // -------------------------------------------------------------
    public static JPanel createStockManagementView(JFrame frame) {
        JPanel panel = new JPanel(new BorderLayout(15, 20));
        panel.setBackground(new Color(245, 247, 250));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Header with Actions (Add, Edit, Stock In, Stock Out, Delete)
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JLabel heading = new JLabel("Stock Management");
        heading.setFont(new Font("Arial", Font.BOLD, 24));

        JPanel actionButtons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actionButtons.setOpaque(false);

        JButton addButton = new JButton("+ Add Product");
        addButton.setBackground(new Color(37, 99, 235));
        addButton.setForeground(Color.WHITE);
        addButton.setFont(new Font("Arial", Font.BOLD, 12));
        addButton.setFocusPainted(false);

        JButton editButton = new JButton("Edit Product");
        editButton.setBackground(new Color(234, 179, 8));
        editButton.setForeground(Color.BLACK);
        editButton.setFont(new Font("Arial", Font.BOLD, 12));
        editButton.setFocusPainted(false);

        JButton stockInButton = new JButton("+ Stock In");
        stockInButton.setBackground(new Color(16, 185, 129));
        stockInButton.setForeground(Color.WHITE);
        stockInButton.setFont(new Font("Arial", Font.BOLD, 12));
        stockInButton.setFocusPainted(false);

        JButton stockOutButton = new JButton("- Stock Out (Sell)");
        stockOutButton.setBackground(new Color(249, 115, 22));
        stockOutButton.setForeground(Color.WHITE);
        stockOutButton.setFont(new Font("Arial", Font.BOLD, 12));
        stockOutButton.setFocusPainted(false);

        JButton deleteButton = new JButton("Delete Product");
        deleteButton.setBackground(new Color(239, 68, 68));
        deleteButton.setForeground(Color.WHITE);
        deleteButton.setFont(new Font("Arial", Font.BOLD, 12));
        deleteButton.setFocusPainted(false);

        actionButtons.add(addButton);
        actionButtons.add(editButton);
        actionButtons.add(stockInButton);
        actionButtons.add(stockOutButton);
        actionButtons.add(deleteButton);

        header.add(heading, BorderLayout.WEST);
        header.add(actionButtons, BorderLayout.EAST);

        // Management Table
        JTable mgmtTable = new JTable(StockMate.model);
        mgmtTable.setDefaultRenderer(Double.class, new StockMate.CurrencyRenderer());
        TableRowSorter<DefaultTableModel> mgmtSorter = new TableRowSorter<>(StockMate.model);
        mgmtTable.setRowSorter(mgmtSorter);
        mgmtTable.setRowHeight(30);
        mgmtTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 13));

        JScrollPane scrollPane = new JScrollPane(mgmtTable);

        JLabel subHeading = new JLabel("Select a row to adjust stock level, edit details, or remove products");
        subHeading.setFont(new Font("Arial", Font.PLAIN, 13));
        subHeading.setForeground(new Color(100, 116, 139));

        JPanel tablePanel = new JPanel(new BorderLayout(8, 8));
        tablePanel.setOpaque(false);
        tablePanel.add(subHeading, BorderLayout.NORTH);
        tablePanel.add(scrollPane, BorderLayout.CENTER);

        // Button Actions (Calling Member 2 & Member 3 methods)
        addButton.addActionListener(e -> ProductManager.addProductDialog(frame));
        editButton.addActionListener(e -> ProductManager.editProductDialog(frame, mgmtTable));
        stockInButton.addActionListener(e -> stockInAction(frame, mgmtTable));
        stockOutButton.addActionListener(e -> stockOutAction(frame, mgmtTable));
        deleteButton.addActionListener(e -> ProductManager.deleteProductAction(frame, mgmtTable));

        panel.add(header, BorderLayout.NORTH);
        panel.add(tablePanel, BorderLayout.CENTER);

        return panel;
    }

    // -------------------------------------------------------------
    // STOCK IN ACTION (+)
    // -------------------------------------------------------------
    public static void stockInAction(JFrame frame, JTable table) {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(frame, "Please select a product from the table to add stock.");
            return;
        }

        int modelRow = table.convertRowIndexToModel(selectedRow);
        String productName = StockMate.model.getValueAt(modelRow, 1).toString();
        int currentQty = Integer.parseInt(StockMate.model.getValueAt(modelRow, 3).toString());

        String input = JOptionPane.showInputDialog(
            frame,
            "Enter quantity to ADD to stock for '" + productName + "' (Current Stock: " + currentQty + "):",
            "Stock In (+)",
            JOptionPane.PLAIN_MESSAGE
        );

        if (input != null && !input.trim().isEmpty()) {
            try {
                int addQty = Integer.parseInt(input.trim());
                if (addQty <= 0) {
                    JOptionPane.showMessageDialog(frame, "Quantity added must be greater than 0.");
                    return;
                }

                int newQty = currentQty + addQty;
                double purchasePrice = Double.parseDouble(StockMate.model.getValueAt(modelRow, 4).toString());
                double sellingPrice = Double.parseDouble(StockMate.model.getValueAt(modelRow, 5).toString());

                double totalValue = newQty * purchasePrice;
                double totalRevenue = newQty * sellingPrice;
                double totalProfit = newQty * (sellingPrice - purchasePrice);

                StockMate.model.setValueAt(newQty, modelRow, 3);
                StockMate.model.setValueAt(totalValue, modelRow, 7);
                StockMate.model.setValueAt(totalRevenue, modelRow, 8);
                StockMate.model.setValueAt(totalProfit, modelRow, 9);

                ReportAndStorage.saveCSVData();
                ReportAndStorage.updateDashboard();
                JOptionPane.showMessageDialog(frame, "Stock updated successfully!\n" + productName + " new stock: " + newQty);
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(frame, "Please enter a valid whole number for quantity.");
            }
        }
    }

    // -------------------------------------------------------------
    // STOCK OUT ACTION (-)
    // -------------------------------------------------------------
    public static void stockOutAction(JFrame frame, JTable table) {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(frame, "Please select a product from the table to sell/remove stock.");
            return;
        }

        int modelRow = table.convertRowIndexToModel(selectedRow);
        String productName = StockMate.model.getValueAt(modelRow, 1).toString();
        int currentQty = Integer.parseInt(StockMate.model.getValueAt(modelRow, 3).toString());

        String input = JOptionPane.showInputDialog(
            frame,
            "Enter quantity SOLD / REMOVED for '" + productName + "' (Current Stock: " + currentQty + "):",
            "Stock Out (-)",
            JOptionPane.PLAIN_MESSAGE
        );

        if (input != null && !input.trim().isEmpty()) {
            try {
                int sellQty = Integer.parseInt(input.trim());
                if (sellQty <= 0) {
                    JOptionPane.showMessageDialog(frame, "Quantity removed must be greater than 0.");
                    return;
                }
                if (sellQty > currentQty) {
                    JOptionPane.showMessageDialog(frame, "Insufficient stock! Current available stock is " + currentQty);
                    return;
                }

                int newQty = currentQty - sellQty;
                double purchasePrice = Double.parseDouble(StockMate.model.getValueAt(modelRow, 4).toString());
                double sellingPrice = Double.parseDouble(StockMate.model.getValueAt(modelRow, 5).toString());

                double totalValue = newQty * purchasePrice;
                double totalRevenue = newQty * sellingPrice;
                double totalProfit = newQty * (sellingPrice - purchasePrice);

                StockMate.model.setValueAt(newQty, modelRow, 3);
                StockMate.model.setValueAt(totalValue, modelRow, 7);
                StockMate.model.setValueAt(totalRevenue, modelRow, 8);
                StockMate.model.setValueAt(totalProfit, modelRow, 9);

                ReportAndStorage.saveCSVData();
                ReportAndStorage.updateDashboard();
                JOptionPane.showMessageDialog(frame, "Stock updated successfully!\n" + productName + " remaining stock: " + newQty);
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(frame, "Please enter a valid whole number for quantity.");
            }
        }
    }
}
