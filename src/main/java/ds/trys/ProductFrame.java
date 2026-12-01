/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package ds.trys;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import ds.trys.InventoryManager.InventoryException;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

/**
 *
 * @author Rudy Anonuevo
 */
public class ProductFrame extends JFrame implements ActionListener {
    private final InventoryManager manager;
    private final ArrayList<String> supplierIds = new ArrayList<>();

    private DefaultTableModel tableModel;
    private JTable table;
    private JScrollPane scrollPane;
    private JTextField txtPID, txtName, txtQuantity, txtPrice;
    private JComboBox<String> cmbSupplier;
    private JLabel lbHeader, lbPID, lbName, lbQuantity, lbSupplier, lbPrice, lbStatus;
    private JButton btnAdd, btnUpdate, btnDelete, btnSearch, btnClear, btnRefresh, btnLoad;

    public ProductFrame(InventoryManager manager) {
        this.manager = manager;
        setTitle(manager.isAdmin() ? "Products [Admin - Full Control]" : "Products [Staff - View & Search]");
        setSize(920, 430);
        setLayout(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        initForm();
        initButtons();
        initTable();
        applyRolePermissions();
        refreshAll();
    }

    private void initForm() {
        lbHeader = new JLabel("Product Management");
        lbHeader.setFont(lbHeader.getFont().deriveFont(java.awt.Font.BOLD, 16f));
        lbHeader.setBounds(10, 5, 300, 30);
        add(lbHeader);

        lbPID = new JLabel("Product ID:");
        lbPID.setBounds(10, 50, 95, 30);
        add(lbPID);
        txtPID = new JTextField();
        txtPID.setBounds(110, 50, 240, 30);
        add(txtPID);

        lbName = new JLabel("Name:");
        lbName.setBounds(10, 90, 95, 30);
        add(lbName);
        txtName = new JTextField();
        txtName.setBounds(110, 90, 240, 30);
        add(txtName);

        lbQuantity = new JLabel("Quantity:");
        lbQuantity.setBounds(10, 130, 95, 30);
        add(lbQuantity);
        txtQuantity = new JTextField();
        txtQuantity.setBounds(110, 130, 240, 30);
        add(txtQuantity);

        lbSupplier = new JLabel("Supplier:");
        lbSupplier.setBounds(10, 170, 95, 30);
        add(lbSupplier);
        cmbSupplier = new JComboBox<>();
        cmbSupplier.setBounds(110, 170, 240, 30);
        add(cmbSupplier);

        lbPrice = new JLabel("Price:");
        lbPrice.setBounds(10, 210, 95, 30);
        add(lbPrice);
        txtPrice = new JTextField();
        txtPrice.setBounds(110, 210, 240, 30);
        add(txtPrice);

    }

    private void initButtons() {
        btnAdd = new JButton("ADD");
        btnAdd.setBounds(10, 255, 105, 30);
        add(btnAdd);

        btnUpdate = new JButton("UPDATE");
        btnUpdate.setBounds(125, 255, 105, 30);
        add(btnUpdate);

        btnDelete = new JButton("DELETE");
        btnDelete.setBounds(240, 255, 105, 30);
        add(btnDelete);

        btnSearch = new JButton("SEARCH");
        btnSearch.setBounds(10, 295, 105, 30);
        add(btnSearch);

        btnClear = new JButton("CLEAR");
        btnClear.setBounds(125, 295, 105, 30);
        add(btnClear);

        btnRefresh = new JButton("REFRESH");
        btnRefresh.setBounds(240, 295, 105, 30);
        add(btnRefresh);

        btnLoad = new JButton("LOAD SELECTED ROW");
        btnLoad.setBounds(10, 335, 335, 30);
        add(btnLoad);

        btnAdd.addActionListener(this);
        btnUpdate.addActionListener(this);
        btnDelete.addActionListener(this);
        btnSearch.addActionListener(this);
        btnClear.addActionListener(this);
        btnRefresh.addActionListener(this);
        btnLoad.addActionListener(this);
    }

    private void initTable() {
        String[] columns = {"Product ID", "Name", "Quantity", "Supplier ID", "Price"};
        tableModel = new DefaultTableModel(columns, 0);
        table = new JTable(tableModel);
        table.setDefaultEditor(Object.class, null);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        scrollPane = new JScrollPane(table);
        scrollPane.setBounds(370, 50, 515, 275);
        add(scrollPane);

        lbStatus = new JLabel(" ");
        lbStatus.setBounds(370, 325, 515, 25);
        add(lbStatus);

    }

    private void applyRolePermissions() {
        if (!manager.isAdmin()) {
            btnAdd.setEnabled(false);
            btnUpdate.setEnabled(false);
            btnDelete.setEnabled(false);
        }
    }

    private void refreshAll() {
        try {
            manager.loadData();
            loadSupplierChoices();
            showProducts(manager.getProducts());
        } catch (InventoryException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadSupplierChoices() {
        cmbSupplier.removeAllItems();
        supplierIds.clear();
        cmbSupplier.addItem("-- Select supplier --");
        for (Supplier s : manager.getSuppliers()) {
            supplierIds.add(s.getId());
            cmbSupplier.addItem(s.getId() + " - " + s.getName());
        }
    }

    private void showProducts(Iterable<Product> products) {
        tableModel.setRowCount(0);
        int count = 0;
        for (Product p : products) {
            tableModel.addRow(new Object[]{p.getId(), p.getName(), p.getQuantity(), p.getSupplier(), p.getPrice()});
            count++;
        }
        lbStatus.setText("Showing " + count + " product(s)"
                + (manager.getLowStockProducts(InventoryManager.LOW_STOCK_THRESHOLD).isEmpty() ? "" : "  |  Low-stock items exist!"));
    }

    private void fillFormFromRow(int row) {
        txtPID.setText(tableModel.getValueAt(row, 0).toString());
        txtName.setText(tableModel.getValueAt(row, 1).toString());
        txtQuantity.setText(tableModel.getValueAt(row, 2).toString());
        txtPrice.setText(tableModel.getValueAt(row, 4).toString());
        selectSupplier(String.valueOf(tableModel.getValueAt(row, 3)));
    }

    private void selectSupplier(String supplierId) {
        cmbSupplier.setSelectedIndex(0);
        for (int i = 0; i < supplierIds.size(); i++) {
            if (supplierIds.get(i).equalsIgnoreCase(supplierId)) {
                cmbSupplier.setSelectedIndex(i + 1);
                return;
            }
        }
    }

    private String selectedSupplierId() {
        int index = cmbSupplier.getSelectedIndex();
        return (index <= 0) ? null : supplierIds.get(index - 1);
    }

    private void loadSelectedRow() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select a product from the table first.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        fillFormFromRow(row);
    }

    private void clearForm() {
        txtPID.setText("");
        txtName.setText("");
        txtQuantity.setText("");
        txtPrice.setText("");
        cmbSupplier.setSelectedIndex(0);
        table.clearSelection();
    }

    private Product readProductFromForm() throws InventoryException {
        String pid = txtPID.getText().trim();
        String name = txtName.getText().trim();
        String qty = txtQuantity.getText().trim();
        String price = txtPrice.getText().trim();
        String supplierId = selectedSupplierId();
        if (pid.isEmpty() || name.isEmpty() || qty.isEmpty() || price.isEmpty() || supplierId == null) {
            throw new InventoryException("Please fill in all product details first.");
        }
        try {
            return new Product(Integer.parseInt(pid), name, Integer.parseInt(qty), supplierId, Double.parseDouble(price));
        } catch (NumberFormatException ex) {
            throw new InventoryException("Product ID and Quantity must be whole numbers, Price must be a number.");
        }
    }

    private void addProduct() {
        try {
            manager.addProduct(readProductFromForm());
            clearForm();
            showProducts(manager.getProducts());
            JOptionPane.showMessageDialog(this, "Product successfully added and saved to the database!");
        } catch (InventoryException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateProduct() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select a product from the table first.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        try {
            Product p = readProductFromForm();
            int selectedId = Integer.parseInt(tableModel.getValueAt(row, 0).toString());
            if (p.getId() != selectedId) {
                JOptionPane.showMessageDialog(this, "Product ID cannot be changed. Use the ID of the selected row.", "Error", JOptionPane.ERROR_MESSAGE);
            } else if (manager.updateProduct(p)) {
                clearForm();
                showProducts(manager.getProducts());
                JOptionPane.showMessageDialog(this, "Product has been updated in the database.");
            } else {
                showProducts(manager.getProducts());
                JOptionPane.showMessageDialog(this, "Product no longer exists (it may have been deleted by another user).", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (InventoryException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteProduct() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select a product from the table first.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (JOptionPane.showConfirmDialog(this, "Delete the selected product?", "Please Confirm", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        try {
            int id = Integer.parseInt(tableModel.getValueAt(row, 0).toString());
            boolean deleted = manager.deleteProduct(id);
            clearForm();
            showProducts(manager.getProducts());
            if (deleted) {
                JOptionPane.showMessageDialog(this, "Product has been deleted from the database.");
            } else {
                JOptionPane.showMessageDialog(this, "Product no longer exists (it may have been deleted by another user).", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (InventoryException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void searchProducts() {
        String pid = txtPID.getText().trim();
        String name = txtName.getText().trim();
        String price = txtPrice.getText().trim();
        String supplierId = selectedSupplierId();
        if (pid.isEmpty() && name.isEmpty() && price.isEmpty() && supplierId == null) {
            JOptionPane.showMessageDialog(this, "Enter a Product ID, Name, Supplier or Price to search.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        try {
            ArrayList<Product> results = new ArrayList<>();
            if (!pid.isEmpty()) {
                Product found = manager.searchById(Integer.parseInt(pid));
                if (found != null) results.add(found);
            } else if (!name.isEmpty()) {
                results = manager.searchByName(name);
            } else if (supplierId != null) {
                results = manager.searchBySupplier(supplierId);
            } else {
                results = searchByPriceText(price);
            }
            showProducts(results);
            if (results.isEmpty()) {
                JOptionPane.showMessageDialog(this, "No matching product found!", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Product ID must be a whole number. Price must be a number or a range like 10-50.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private ArrayList<Product> searchByPriceText(String text) {
        if (text.contains("-")) {
            String[] parts = text.split("-");
            if (parts.length != 2) throw new NumberFormatException("bad range");
            double min = Double.parseDouble(parts[0].trim());
            double max = Double.parseDouble(parts[1].trim());
            return manager.searchByPriceRange(Math.min(min, max), Math.max(min, max));
        }
        return manager.searchByPrice(Double.parseDouble(text));
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == btnAdd) {
            addProduct();
        } else if (e.getSource() == btnUpdate) {
            updateProduct();
        } else if (e.getSource() == btnDelete) {
            deleteProduct();
        } else if (e.getSource() == btnSearch) {
            searchProducts();
        } else if (e.getSource() == btnClear) {
            clearForm();
            showProducts(manager.getProducts());
        } else if (e.getSource() == btnRefresh) {
            refreshAll();
        } else if (e.getSource() == btnLoad) {
            loadSelectedRow();
        }
    }
}
