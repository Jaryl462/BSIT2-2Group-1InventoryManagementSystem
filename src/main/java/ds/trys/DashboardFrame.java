/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package ds.trys;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.*;

/**
 *
 * @author Rudy Anonuevo
 */
public class DashboardFrame extends JFrame implements ActionListener {
    private final InventoryManager manager;

    private JLabel lbTitle, lbWelcome, lbRole;
    private JButton btnProducts, btnSuppliers, btnStock, btnReports, btnUsers, btnLogout;

    private ProductFrame productWindow;
    private SupplierFrame supplierWindow;
    private StockFrame stockWindow;
    private ReportFrame reportWindow;
    private UserFrame userWindow;

    public DashboardFrame(String role, String username) {
        this.manager = new InventoryManager(role, username);
        boolean admin = manager.isAdmin();

        setTitle(admin ? "Admin Dashboard" : "Inventory Staff Dashboard");
        setSize(400, admin ? 440 : 395);
        setLayout(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        lbTitle = new JLabel("Inventory Management System");
        lbTitle.setFont(lbTitle.getFont().deriveFont(java.awt.Font.BOLD, 16f));
        lbTitle.setBounds(0, 15, 384, 30);
        lbTitle.setHorizontalAlignment(SwingConstants.CENTER);
        add(lbTitle);

        lbWelcome = new JLabel("Welcome, " + username + "!", SwingConstants.CENTER);
        lbWelcome.setBounds(0, 50, 384, 25);
        add(lbWelcome);

        lbRole = new JLabel("Role: " + InventoryManager.roleLabel(role), SwingConstants.CENTER);
        lbRole.setBounds(0, 72, 384, 25);
        add(lbRole);

        btnProducts = new JButton(admin ? "Manage Products" : "View & Search Products");
        btnProducts.setBounds(70, 115, 240, 35);
        add(btnProducts);

        btnSuppliers = new JButton(admin ? "Manage Suppliers" : "View Suppliers");
        btnSuppliers.setBounds(70, 160, 240, 35);
        add(btnSuppliers);

        btnStock = new JButton("Stock-In / Stock-Out");
        btnStock.setBounds(70, 205, 240, 35);
        add(btnStock);

        btnReports = new JButton(admin ? "Stock Reports" : "Low-Stock Report");
        btnReports.setBounds(70, 250, 240, 35);
        add(btnReports);

        btnUsers = new JButton("Manage User Accounts");
        btnUsers.setBounds(70, 295, 240, 35);
        add(btnUsers);

        btnLogout = new JButton("Logout");
        btnLogout.setBounds(135, admin ? 350 : 300, 120, 30);
        add(btnLogout);

        btnUsers.setVisible(admin);

        btnProducts.addActionListener(this);
        btnSuppliers.addActionListener(this);
        btnStock.addActionListener(this);
        btnReports.addActionListener(this);
        btnUsers.addActionListener(this);
        btnLogout.addActionListener(this);
    }

    private boolean needsNew(JFrame window) {
        return window == null || !window.isDisplayable();
    }

    private void bringToFront(JFrame window) {
        window.setVisible(true);
        window.toFront();
    }

    private void logout() {
        JFrame[] windows = {productWindow, supplierWindow, stockWindow, reportWindow, userWindow};
        for (JFrame w : windows) {
            if (w != null) w.dispose();
        }
        dispose();
        new LoginFrame().setVisible(true);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == btnProducts) {
            if (needsNew(productWindow)) productWindow = new ProductFrame(manager);
            bringToFront(productWindow);
        } else if (e.getSource() == btnSuppliers) {
            if (needsNew(supplierWindow)) supplierWindow = new SupplierFrame(manager);
            bringToFront(supplierWindow);
        } else if (e.getSource() == btnStock) {
            if (needsNew(stockWindow)) stockWindow = new StockFrame(manager);
            bringToFront(stockWindow);
        } else if (e.getSource() == btnReports) {
            if (needsNew(reportWindow)) reportWindow = new ReportFrame(manager);
            bringToFront(reportWindow);
        } else if (e.getSource() == btnUsers) {
            if (!manager.isAdmin()) return;
            if (needsNew(userWindow)) userWindow = new UserFrame(manager);
            bringToFront(userWindow);
        } else if (e.getSource() == btnLogout) {
            logout();
        }
    }
}
