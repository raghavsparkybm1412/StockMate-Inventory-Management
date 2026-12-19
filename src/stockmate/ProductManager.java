package stockmate;

import javax.swing.*;
import java.awt.*;

/**
 * Member 2 – Product Management
 * Handles adding, editing, and deleting products in the inventory.
 */
public class ProductManager {

    // -------------------------------------------------------------
    // ADD PRODUCT DIALOG
    // -------------------------------------------------------------
    public static void addProductDialog(JFrame frame) {
        JTextField nameField = new JTextField();
        JTextField categoryField = new JTextField();
        JTextField quantityField = new JTextField();
        JTextField purchasePriceField = new JTextField();
        JTextField sellingPriceField = new JTextField();
        JTextField supplierField = new JTextField();

        JPanel form = new JPanel(new GridLayout(6, 2, 10, 10));
        form.add(new JLabel("Product Name:"));
        form.add(nameField);
        form.add(new JLabel("Category:"));
        form.add(categoryField);
        form.add(new JLabel("Quantity:"));
        form.add(quantityField);
        form.add(new JLabel("Purchase Price (₹):"));
        form.add(purchasePriceField);
        form.add(new JLabel("Selling Price (₹):"));
        form.add(sellingPriceField);
        form.add(new JLabel("Supplier Name:"));
        form.add(supplierField);

        int result = JOptionPane.showConfirmDialog(
            frame, form, "Add New Product", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE
        );

        if (result == JOptionPane.OK_OPTION) {
            try {
                String name = nameField.getText().trim();
                String category = categoryField.getText().trim();
                int quantity = Integer.parseInt(quantityField.getText().trim());
                double purchasePrice = Double.parseDouble(purchasePriceField.getText().trim());
                double sellingPrice = Double.parseDouble(sellingPriceField.getText().trim());
                String supplier = supplierField.getText().trim();

                if (name.isEmpty() || category.isEmpty() || supplier.isEmpty() ||
                    quantity < 0 || purchasePrice < 0 || sellingPrice < 0) {
                    JOptionPane.showMessageDialog(frame, "Please enter valid product details.");
                    return;
                }

                int id = StockMate.nextProductId++;
                double totalValue = quantity * purchasePrice;
                double totalRevenue = quantity * sellingPrice;
                double totalProfit = quantity * (sellingPrice - purchasePrice);

                StockMate.model.addRow(new Object[]{
                    id, name, category, quantity, purchasePrice, sellingPrice, supplier, totalValue, totalRevenue, totalProfit
                });

                ReportAndStorage.saveCSVData();
                ReportAndStorage.updateDashboard();
                JOptionPane.showMessageDialog(frame, "Product added successfully!");
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(frame, "Quantity must be a whole number and prices must be numeric.");
            }
        }
    }

    // -------------------------------------------------------------
    // EDIT PRODUCT DIALOG
    // -------------------------------------------------------------
    public static void editProductDialog(JFrame frame, JTable table) {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(frame, "Please select a product from the table to edit.");
            return;
        }

        int modelRow = table.convertRowIndexToModel(selectedRow);

        JTextField nameField = new JTextField(StockMate.model.getValueAt(modelRow, 1).toString());
        JTextField categoryField = new JTextField(StockMate.model.getValueAt(modelRow, 2).toString());
        JTextField quantityField = new JTextField(StockMate.model.getValueAt(modelRow, 3).toString());
        JTextField purchasePriceField = new JTextField(StockMate.model.getValueAt(modelRow, 4).toString());
        JTextField sellingPriceField = new JTextField(StockMate.model.getValueAt(modelRow, 5).toString());
        JTextField supplierField = new JTextField(StockMate.model.getValueAt(modelRow, 6).toString());

        JPanel form = new JPanel(new GridLayout(6, 2, 10, 10));
        form.add(new JLabel("Product Name:"));
        form.add(nameField);
        form.add(new JLabel("Category:"));
        form.add(categoryField);
        form.add(new JLabel("Quantity:"));
        form.add(quantityField);
        form.add(new JLabel("Purchase Price (₹):"));
        form.add(purchasePriceField);
        form.add(new JLabel("Selling Price (₹):"));
        form.add(sellingPriceField);
        form.add(new JLabel("Supplier Name:"));
        form.add(supplierField);

        int result = JOptionPane.showConfirmDialog(
            frame, form, "Edit Product (ID: " + StockMate.model.getValueAt(modelRow, 0) + ")",
            JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE
        );

        if (result == JOptionPane.OK_OPTION) {
            try {
                String name = nameField.getText().trim();
                String category = categoryField.getText().trim();
                int quantity = Integer.parseInt(quantityField.getText().trim());
                double purchasePrice = Double.parseDouble(purchasePriceField.getText().trim());
                double sellingPrice = Double.parseDouble(sellingPriceField.getText().trim());
                String supplier = supplierField.getText().trim();

                if (name.isEmpty() || category.isEmpty() || supplier.isEmpty() ||
                    quantity < 0 || purchasePrice < 0 || sellingPrice < 0) {
                    JOptionPane.showMessageDialog(frame, "Please enter valid product details.");
                    return;
                }

                double totalValue = quantity * purchasePrice;
                double totalRevenue = quantity * sellingPrice;
                double totalProfit = quantity * (sellingPrice - purchasePrice);

                StockMate.model.setValueAt(name, modelRow, 1);
                StockMate.model.setValueAt(category, modelRow, 2);
                StockMate.model.setValueAt(quantity, modelRow, 3);
                StockMate.model.setValueAt(purchasePrice, modelRow, 4);
                StockMate.model.setValueAt(sellingPrice, modelRow, 5);
                StockMate.model.setValueAt(supplier, modelRow, 6);
                StockMate.model.setValueAt(totalValue, modelRow, 7);
                StockMate.model.setValueAt(totalRevenue, modelRow, 8);
                StockMate.model.setValueAt(totalProfit, modelRow, 9);

                ReportAndStorage.saveCSVData();
                ReportAndStorage.updateDashboard();
                JOptionPane.showMessageDialog(frame, "Product updated successfully!");
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(frame, "Quantity must be a whole number and prices must be numeric.");
            }
        }
    }

    // -------------------------------------------------------------
    // DELETE PRODUCT ACTION
    // -------------------------------------------------------------
    public static void deleteProductAction(JFrame frame, JTable table) {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(frame, "Please select a product from the table to delete.");
            return;
        }

        int modelRow = table.convertRowIndexToModel(selectedRow);

        int confirm = JOptionPane.showConfirmDialog(
            frame,
            "Are you sure you want to delete product ID " + StockMate.model.getValueAt(modelRow, 0)
                + " (" + StockMate.model.getValueAt(modelRow, 1) + ")?",
            "Confirm Delete",
            JOptionPane.YES_NO_OPTION
        );

        if (confirm == JOptionPane.YES_OPTION) {
            StockMate.model.removeRow(modelRow);
            ReportAndStorage.saveCSVData();
            ReportAndStorage.updateDashboard();
            JOptionPane.showMessageDialog(frame, "Product deleted successfully!");
        }
    }
}
