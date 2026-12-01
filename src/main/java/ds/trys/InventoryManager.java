/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package ds.trys;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedList;

/**
 *
 * @author Rudy Anonuevo
 */
public class InventoryManager {
    public static final int LOW_STOCK_THRESHOLD = 5;
    public static final int RESTOCK_TARGET = 20;
    public static final String TYPE_IN = "IN";
    public static final String TYPE_OUT = "OUT";
    public static class InventoryException extends Exception {
        public InventoryException(String message) {
            super(message);
        }

        public InventoryException(String message, Throwable cause) {
            super(message, cause);
        }
    }

    private static class ProductBST {
        private Product root;

        void clear() {
            root = null;
        }

        void insert(Product p) {
            p.setLeft(null);
            p.setRight(null);
            root = insert(root, p);
        }

        private Product insert(Product current, Product p) {
            if (current == null) return p;
            if (p.getPrice() < current.getPrice()) {
                current.setLeft(insert(current.getLeft(), p));
            } else {
                current.setRight(insert(current.getRight(), p));
            }
            return current;
        }

        ArrayList<Product> searchByPrice(double price) {
            ArrayList<Product> found = new ArrayList<>();
            Product current = root;
            while (current != null) {
                int cmp = Double.compare(price, current.getPrice());
                if (cmp == 0) {
                    found.add(current);
                    current = current.getRight();
                } else if (cmp < 0) {
                    current = current.getLeft();
                } else {
                    current = current.getRight();
                }
            }
            return found;
        }

        ArrayList<Product> searchByPriceRange(double min, double max) {
            ArrayList<Product> found = new ArrayList<>();
            collectRange(root, min, max, found);
            return found;
        }

        private void collectRange(Product node, double min, double max, ArrayList<Product> out) {
            if (node == null) return;
            if (min < node.getPrice()) collectRange(node.getLeft(), min, max, out);
            if (node.getPrice() >= min && node.getPrice() <= max) out.add(node);
            if (max >= node.getPrice()) collectRange(node.getRight(), min, max, out);
        }

        ArrayList<Product> inOrder() {
            ArrayList<Product> list = new ArrayList<>();
            inOrder(root, list);
            return list;
        }

        private void inOrder(Product node, ArrayList<Product> out) {
            if (node == null) return;
            inOrder(node.getLeft(), out);
            out.add(node);
            inOrder(node.getRight(), out);
        }
    }

    private static class RestockHeap {
        private final Product[] heap;
        private int size;

        RestockHeap(int capacity) {
            heap = new Product[Math.max(1, capacity)];
        }

        void insert(Product p) {
            heap[size] = p;
            fixUp(size);
            size++;
        }

        Product delete() {
            Product top = heap[0];
            heap[0] = heap[size - 1];
            heap[size - 1] = null;
            size--;
            fixDown(0);
            return top;
        }

        boolean isEmpty() {
            return size == 0;
        }

        private boolean comesFirst(Product a, Product b) {
            if (a.getQuantity() != b.getQuantity()) return a.getQuantity() < b.getQuantity();
            return a.getId() < b.getId();
        }

        private void fixUp(int index) {
            int parent = (index - 1) / 2;
            while (index > 0 && comesFirst(heap[index], heap[parent])) {
                swap(index, parent);
                index = parent;
                parent = (index - 1) / 2;
            }
        }

        private void fixDown(int index) {
            int left = 2 * index + 1;
            int right = 2 * index + 2;
            int smallest = index;
            if (left < size && comesFirst(heap[left], heap[smallest])) smallest = left;
            if (right < size && comesFirst(heap[right], heap[smallest])) smallest = right;
            if (smallest != index) {
                swap(index, smallest);
                fixDown(smallest);
            }
        }

        private void swap(int i, int j) {
            Product temp = heap[i];
            heap[i] = heap[j];
            heap[j] = temp;
        }
    }

    private final LinkedList<Product> productList = new LinkedList<>();
    private final ArrayList<Product> productsById = new ArrayList<>();
    private final ProductBST priceTree = new ProductBST();
    private final HashMap<String, Supplier> supplierMap = new HashMap<>();
    private final ArrayList<Supplier> supplierList = new ArrayList<>();
    private final String currentUserRole;
    private final String currentUsername;

    public InventoryManager(String role, String username) {
        this.currentUserRole = role;
        this.currentUsername = username;
    }

    public boolean isAdmin() {
        return DBConnection.ROLE_ADMIN.equalsIgnoreCase(currentUserRole);
    }

    public String getCurrentUsername() {
        return currentUsername;
    }

    public static String roleLabel(String role) {
        return DBConnection.ROLE_ADMIN.equalsIgnoreCase(role) ? "Admin" : "Inventory Staff";
    }

    private void requireAdmin() throws InventoryException {
        if (!isAdmin()) {
            throw new InventoryException("Access denied: this action is for the Admin only.");
        }
    }

    public void loadData() throws InventoryException {
        try {
            ArrayList<Supplier> suppliers = DBConnection.loadSuppliers();
            ArrayList<Product> products = DBConnection.loadProducts();

            supplierMap.clear();
            supplierList.clear();
            productList.clear();
            productsById.clear();
            priceTree.clear();
            for (Supplier s : suppliers) {
                supplierMap.put(key(s.getId()), s);
                supplierList.add(s);
            }
            for (Product p : products) {
                productList.add(p);
                productsById.add(p);
                priceTree.insert(p);
            }
        } catch (SQLException e) {
            throw dbError("load the data", e);
        }
    }

    public LinkedList<Product> getProducts() {
        return productList;
    }

    public ArrayList<Supplier> getSuppliers() {
        return supplierList;
    }

    public String getSupplierName(String supplierId) {
        if (supplierId == null) return "N/A";
        Supplier s = supplierMap.get(key(supplierId));
        return (s == null) ? "N/A" : s.getName();
    }

    public void addProduct(Product p) throws InventoryException {
        requireAdmin();
        validateProduct(p);
        try {
            if (!DBConnection.supplierExists(p.getSupplier())) {
                throw new InventoryException("Supplier ID '" + p.getSupplier() + "' does not exist. Add the supplier first.");
            }
            if (DBConnection.productExists(p.getId())) {
                throw new InventoryException("Product ID " + p.getId() + " already exists.");
            }
            DBConnection.insertProduct(p);
        } catch (SQLException e) {
            throw dbError("add the product", e);
        }
        loadData();
    }

    public boolean updateProduct(Product p) throws InventoryException {
        requireAdmin();
        validateProduct(p);
        int affected;
        try {
            if (!DBConnection.supplierExists(p.getSupplier())) {
                throw new InventoryException("Supplier ID '" + p.getSupplier() + "' does not exist. Add the supplier first.");
            }
            affected = DBConnection.updateProduct(p);
        } catch (SQLException e) {
            throw dbError("update the product", e);
        }
        loadData();
        return affected > 0;
    }

    public boolean deleteProduct(int id) throws InventoryException {
        requireAdmin();
        int affected;
        try {
            affected = DBConnection.deleteProduct(id);
        } catch (SQLException e) {
            throw dbError("delete the product", e);
        }
        loadData();
        return affected > 0;
    }

    private void validateProduct(Product p) throws InventoryException {
        if (p.getId() <= 0) throw new InventoryException("Product ID must be greater than zero.");
        if (p.getName() == null || p.getName().trim().isEmpty()) throw new InventoryException("Product name cannot be empty.");
        if (p.getName().length() > 100) throw new InventoryException("Product name is too long (max 100 characters).");
        if (p.getSupplier() == null || p.getSupplier().trim().isEmpty()) throw new InventoryException("Supplier ID cannot be empty.");
        if (p.getQuantity() < 0) throw new InventoryException("Quantity cannot be negative.");
        if (p.getPrice() < 0) throw new InventoryException("Price cannot be negative.");
    }

    public Product searchById(int id) {
        return binarySearchById(productsById, id);
    }

    public static Product binarySearchById(ArrayList<Product> sorted, int id) {
        int low = 0;
        int high = sorted.size() - 1;
        while (low <= high) {
            int mid = (low + high) / 2;
            int midId = sorted.get(mid).getId();
            if (midId == id) {
                return sorted.get(mid);
            } else if (midId < id) {
                low = mid + 1;
            } else {
                high = mid - 1;
            }
        }
        return null;
    }

    public ArrayList<Product> searchByName(String name) {
        ArrayList<Product> found = new ArrayList<>();
        String needle = name.toLowerCase();
        for (Product p : productList) {
            if (p.getName().toLowerCase().contains(needle)) found.add(p);
        }
        return found;
    }

    public ArrayList<Product> searchBySupplier(String supplierId) {
        ArrayList<Product> found = new ArrayList<>();
        for (Product p : productList) {
            if (supplierId.equalsIgnoreCase(p.getSupplier())) found.add(p);
        }
        return found;
    }

    public ArrayList<Product> searchByPrice(double price) {
        return priceTree.searchByPrice(price);
    }

    public ArrayList<Product> searchByPriceRange(double min, double max) {
        return priceTree.searchByPriceRange(min, max);
    }


    public void addSupplier(Supplier s) throws InventoryException {
        requireAdmin();
        validateSupplier(s.getId(), s.getName(), s.getContactInfo());
        try {
            if (DBConnection.supplierExists(s.getId())) {
                throw new InventoryException("Supplier ID '" + s.getId() + "' already exists.");
            }
            DBConnection.insertSupplier(s);
        } catch (SQLException e) {
            throw dbError("add the supplier", e);
        }
        loadData();
    }

    public boolean updateSupplier(String id, String name, String contact) throws InventoryException {
        requireAdmin();
        validateSupplier(id, name, contact);
        int affected;
        try {
            affected = DBConnection.updateSupplier(id, name, contact);
        } catch (SQLException e) {
            throw dbError("update the supplier", e);
        }
        loadData();
        return affected > 0;
    }

    public boolean deleteSupplier(String id) throws InventoryException {
        requireAdmin();
        int affected;
        try {
            if (DBConnection.countProductsOfSupplier(id) > 0) {
                throw new InventoryException("Cannot delete this supplier because products still use it.");
            }
            affected = DBConnection.deleteSupplier(id);
        } catch (SQLException e) {
            throw dbError("delete the supplier", e);
        }
        loadData();
        return affected > 0;
    }

    private void validateSupplier(String id, String name, String contact) throws InventoryException {
        if (id == null || id.trim().isEmpty() || name == null || name.trim().isEmpty()
                || contact == null || contact.trim().isEmpty()) {
            throw new InventoryException("Supplier ID, name and contact info cannot be empty.");
        }
    }

    public void recordTransaction(int productId, String type, int qty) throws InventoryException {
        if (!TYPE_IN.equals(type) && !TYPE_OUT.equals(type)) {
            throw new InventoryException("Transaction type must be Stock-In or Stock-Out.");
        }
        if (qty <= 0) {
            throw new InventoryException("Transaction quantity must be greater than zero.");
        }
        try {
            DBConnection.recordTransaction(productId, type, qty, currentUsername);
        } catch (IllegalArgumentException e) {
            throw new InventoryException(e.getMessage());
        } catch (SQLException e) {
            throw dbError("record the transaction", e);
        }
        loadData();
    }

    public ArrayList<Object[]> getTransactionRows() throws InventoryException {
        try {
            return DBConnection.loadTransactionRows();
        } catch (SQLException e) {
            throw dbError("load the transaction history", e);
        }
    }

    public ArrayList<Product> getLowStockProducts(int threshold) {
        ArrayList<Product> low = new ArrayList<>();
        for (Product p : productList) {
            if (p.getQuantity() <= threshold) low.add(p);
        }
        return low;
    }

    public ArrayList<Product> getRestockProducts(int threshold) throws InventoryException {
        requireAdmin();
        RestockHeap queue = new RestockHeap(productList.size());
        for (Product p : productList) {
            if (p.getQuantity() <= threshold) queue.insert(p);
        }
        ArrayList<Product> needRestock = new ArrayList<>();
        while (!queue.isEmpty()) {
            needRestock.add(queue.delete());
        }
        return needRestock;
    }

    public int restockQuantity(Product p, int targetLevel) {
        return Math.max(0, targetLevel - p.getQuantity());
    }

    public double restockCost(Product p, int targetLevel) {
        return restockQuantity(p, targetLevel) * p.getPrice();
    }

    public static String[] login(String username, String password) throws InventoryException {
        if (username.isEmpty() || password.isEmpty()) {
            throw new InventoryException("Please enter both username and password.");
        }
        try {
            String[] user = DBConnection.authenticate(username, password);
            if (user == null) {
                throw new InventoryException("Invalid username or password.");
            }
            return user;
        } catch (SQLException e) {
            throw new InventoryException("Database error: " + e.getMessage(), e);
        }
    }

    public ArrayList<String[]> getUsers() throws InventoryException {
        requireAdmin();
        try {
            return DBConnection.loadUsers();
        } catch (SQLException e) {
            throw dbError("load the users", e);
        }
    }

    public void addStaff(String username, String password) throws InventoryException {
        requireAdmin();
        if (username.isEmpty() || password.isEmpty()) {
            throw new InventoryException("Please enter both username and password.");
        }
        try {
            if (DBConnection.userExists(username)) {
                throw new InventoryException("Username '" + username + "' already exists.");
            }
            DBConnection.insertStaff(username, password);
        } catch (SQLException e) {
            throw dbError("create the account", e);
        }
    }

    public boolean changeStaffPassword(String username, String newPassword) throws InventoryException {
        requireAdmin();
        if (newPassword.isEmpty()) {
            throw new InventoryException("Please enter the new password first.");
        }
        try {
            return DBConnection.updateStaffPassword(username, newPassword) > 0;
        } catch (SQLException e) {
            throw dbError("change the password", e);
        }
    }

    public boolean deleteStaff(String username) throws InventoryException {
        requireAdmin();
        try {
            return DBConnection.deleteStaff(username) > 0;
        } catch (SQLException e) {
            throw dbError("delete the account", e);
        }
    }

    private String key(String supplierId) {
        return supplierId.trim().toUpperCase();
    }

    private InventoryException dbError(String action, SQLException e) {
        return new InventoryException("Database error: could not " + action + ". " + e.getMessage(), e);
    }
}
