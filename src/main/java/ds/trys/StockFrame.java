/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package ds.trys;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import ds.trys.InventoryManager.InventoryException;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

/**
 *
 * @author Rudy Anonuevo
 */
public class StockFrame extends JFrame implements ActionListener {
    private final InventoryManager manager;

    private DefaultTableModel stockProdModel, transModel;
    private JTable stockProdTable, transTable;
    private JScrollPane stockProdScroll, transScroll;
    private JTextField txtTPID, txtTQty;
    private JComboBox<String> cmbType;
    private JLabel lbTHeader, lbTPID, lbTType, lbTQty, lbTHistory, lbTHint;
    private JButton btnRecord, btnRefreshStock;

    public StockFrame(InventoryManager manager) {
        this.manager = manager;
        setTitle("Stock-In / Stock-Out Transactions");
        setSize(950, 560);
        setLayout(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        initForm();
        initTables();
        refreshAll();
    }

    private void initForm() {
        lbTHeader = new JLabel("Record Stock Transaction");
        lbTHeader.setFont(lbTHeader.getFont().deriveFont(java.awt.Font.BOLD, 16f));
        lbTHeader.setBounds(10, 5, 300, 30);
        add(lbTHeader);

        lbTPID = new JLabel("Product ID:");
        lbTPID.setBounds(10, 45, 100, 30);
        add(lbTPID);
        txtTPID = new JTextField();
        txtTPID.setBounds(110, 45, 200, 30);
        add(txtTPID);

        lbTType = new JLabel("Type:");
        lbTType.setBounds(10, 85, 100, 30);
        add(lbTType);
        cmbType = new JComboBox<>(new String[]{"Stock-In", "Stock-Out"});
        cmbType.setBounds(110, 85, 200, 30);
        add(cmbType);

        lbTQty = new JLabel("Quantity:");
        lbTQty.setBounds(10, 125, 100, 30);
        add(lbTQty);
        txtTQty = new JTextField();
        txtTQty.setBounds(110, 125, 200, 30);
        add(txtTQty);

        lbTHint = new JLabel("Tip: leave the ID empty to use the selected row.");
        lbTHint.setBounds(10, 160, 300, 20);
        add(lbTHint);

        btnRecord = new JButton("Record");
        btnRecord.setBounds(10, 190, 140, 30);
        add(btnRecord);

        btnRefreshStock = new JButton("Refresh");
        btnRefreshStock.setBounds(170, 190, 140, 30);
        add(btnRefreshStock);

        btnRecord.addActionListener(this);
        btnRefreshStock.addActionListener(this);
    }

    private void initTables() {
        String[] prodColumns = {"Product ID", "Name", "Quantity", "Supplier ID", "Price"};
        stockProdModel = new DefaultTableModel(prodColumns, 0);
        stockProdTable = new JTable(stockProdModel);
        stockProdTable.setDefaultEditor(Object.class, null);
        stockProdTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        stockProdScroll = new JScrollPane(stockProdTable);
        stockProdScroll.setBounds(330, 10, 600, 215);
        add(stockProdScroll);

        lbTHistory = new JLabel("Transaction History");
        lbTHistory.setBounds(10, 235, 200, 25);
        add(lbTHistory);

        String[] transColumns = {"Trans. ID", "Product ID", "Product Name", "Type", "Quantity", "Recorded By", "Date"};
        transModel = new DefaultTableModel(transColumns, 0);
        transTable = new JTable(transModel);
        transTable.setDefaultEditor(Object.class, null);
        transScroll = new JScrollPane(transTable);
        transScroll.setBounds(10, 265, 920, 245);
        add(transScroll);
    }

    // ---------- display ----------

    private void refreshAll() {
        try {
            manager.loadData();
            showProducts();
            showHistory();
        } catch (InventoryException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void showProducts() {
        stockProdModel.setRowCount(0);
        for (Product p : manager.getProducts()) {
            stockProdModel.addRow(new Object[]{p.getId(), p.getName(), p.getQuantity(), p.getSupplier(), p.getPrice()});
        }
    }

    private void showHistory() throws InventoryException {
        transModel.setRowCount(0);
        for (Object[] row : manager.getTransactionRows()) {
            transModel.addRow(row);
        }
    }

    // ---------- actions ----------

    private void recordTransaction() {
        String pid = txtTPID.getText().trim();
        String qty = txtTQty.getText().trim();
        if (pid.isEmpty() && stockProdTable.getSelectedRow() != -1) {
            pid = stockProdModel.getValueAt(stockProdTable.getSelectedRow(), 0).toString();
        }
        if (pid.isEmpty() || qty.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter the Product ID (or select a row) and the Quantity.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        try {
            String type = (cmbType.getSelectedIndex() == 0) ? InventoryManager.TYPE_IN : InventoryManager.TYPE_OUT;
            manager.recordTransaction(Integer.parseInt(pid), type, Integer.parseInt(qty));
            showProducts();
            showHistory();
            txtTPID.setText("");
            txtTQty.setText("");
            JOptionPane.showMessageDialog(this, "Transaction recorded and saved to the database!");
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Product ID and Quantity must be whole numbers.", "Error", JOptionPane.ERROR_MESSAGE);
        } catch (InventoryException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == btnRecord) {
            recordTransaction();
        } else if (e.getSource() == btnRefreshStock) {
            refreshAll();
        }
    }
}
