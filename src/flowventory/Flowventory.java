/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package flowventory;
import dao.*;
import database.DatabaseConnection;
import models.*;
 
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Scanner;
/**
 *
 * @author admin
 */
public class Flowventory {
    
    private static final Scanner scanner = new Scanner(System.in);
    private static final ProductDAO productDAO = new ProductDAO();
    private static final SupplierDAO supplierDAO = new SupplierDAO();
    private static final StockAlertDAO alertDAO = new StockAlertDAO();
 
    public static void main(String[] args) {
        
        System.out.println("FLOWVENTORY - INVENTORY MANAGEMENT SYSTEM");
        
 
        boolean running = true;
        while (running) {
            printMainMenu();
            try{
            System.out.println("Enter a choice:");
            int choice = scanner.nextInt();
           
            switch (choice) {
                case 1 -> addProduct();
                case 2 -> viewProducts();
                case 3 -> updateQuantity();
                case 4 -> deleteProduct();
                case 5 -> checkAlerts();
                case 6 -> manageSuppliers();
                case 7 -> searchProducts();
                case 8 -> inventoryReport();
                case 9 -> {
                    System.out.println("\nGoodbye! Closing system...");
                    DatabaseConnection.getInstance().close();
                    running = false;
                }
                default -> System.out.println("Invalid choice. Please enter 1-9.");
            }
            
            }catch(Exception e){
                System.out.println("Enter your choice correcly! ");
                scanner.nextLine();
            }
        }
    }
 
    // ── MAIN MENU ─────────────────────────────────────────────────────────────
 
    private static void printMainMenu() {
        System.out.println("\n=== INVENTORY MENU ===");
        System.out.println("1. Add Product");
        System.out.println("2. View Products");
        System.out.println("3. Update Quantity");
        System.out.println("4. Delete Product");
        System.out.println("5. Check Alerts");
        System.out.println("6. Manage Suppliers");
        System.out.println("7. Search Products");
        System.out.println("8. Inventory Report");
        System.out.println("9. Exit");
        System.out.println("======================");
    }
 
    // ── CASE 1: ADD PRODUCT ───────────────────────────────────────────────────
 
    private static void addProduct() {
        System.out.println("\n--- ADD PRODUCT ---");
        System.out.println("1. Perishable (has expiry date)");
        System.out.println("2. Non-Perishable");
        int typeChoice = readInt("Select type: ");
        
        if(typeChoice == 1 || typeChoice == 2){
            
        
         
        System.out.print("Name        : ");
        String name = scanner.nextLine().trim();
        if (name.isEmpty()) { 
            System.out.println("Name cannot be empty."); 
            return; 
        }
 
        System.out.print("Category    : ");
        String category = scanner.nextLine().trim();
        if (category.isEmpty()) {
            System.out.println("Category cannot be empty."); 
            return; 
        }
 
        double price     = readPositiveDouble("Price       : ₱");
        int    quantity  = readNonNegativeInt("Quantity    : ");
        int    reorder   = readNonNegativeInt("Reorder Lvl : ");
        int    supplierId = pickSupplier();
        
        
        
 
        Product product;
        
        if(typeChoice == 1){
            LocalDate expiry = readDate("Expiry Date (YYYY-MM-DD): ");
            product = new PerishableProduct(0, name, category, price, quantity, reorder, supplierId, expiry);
        }else{
            int shelfLife = readNonNegativeInt("Shelf Life (days): ");
            product = new NonPerishableProduct(0, name, category, price, quantity, reorder, supplierId, shelfLife);
        }
        
        /*switch (typeChoice) {
            case 1 -> {
                LocalDate expiry = readDate("Expiry Date (YYYY-MM-DD): ");
                product = new PerishableProduct(0, name, category, price, quantity, reorder, supplierId, expiry);
            }
            case 2 -> {
                int shelfLife = readNonNegativeInt("Shelf Life (days): ");
                product = new NonPerishableProduct(0, name, category, price, quantity, reorder, supplierId, shelfLife);
            }
            default -> {
                System.out.println("Invalid type. Defaulting to Non-Perishable.");
                product = new NonPerishableProduct(0, name, category, price, quantity, reorder, supplierId, 365);
            }
        } */
        
        
 
        if (!product.validate()) 
        { System.out.println("Invalid product data."); 
        return; 
        }
 
        if (productDAO.addProduct(product)) {
            System.out.println("Product added! ID: " + product.getId());
            autoSaveAlert(product);
        } else {
            System.out.println("Failed to add product.");
        }
        
        }else{
            System.out.println("ERROR: You have entered a non-existing choice!");
        }
    }
 
    // ── CASE 2: VIEW PRODUCTS ─────────────────────────────────────────────────
 
    private static void viewProducts() {
        System.out.println("\n--- VIEW PRODUCTS ---");
        System.out.println("1. View All Products");
        System.out.println("2. View Product by ID");
        System.out.println("3. View Perishable Only");
        System.out.println("4. View Non-Perishable Only");
        System.out.println("5. View Low Stock Products");
        int sub = readInt("Choice: ");
 
        switch (sub) {
        case 1 -> printProductList(productDAO.getAllProducts(), "ALL PRODUCTS");
            case 2 -> {
                int id = readInt("Enter Product ID: ");
                Product p = productDAO.getProductById(id);
                if (p != null) p.displayInfo();
                else System.out.println("Product not found.");
            }
            case 3 -> printProductList(productDAO.getByType("PERISHABLE"),     "PERISHABLE PRODUCTS");
            case 4 -> printProductList(productDAO.getByType("NON_PERISHABLE"), "NON-PERISHABLE PRODUCTS");
            case 5 -> {
                List<Product> low = productDAO.getAllProducts().stream()
                                              .filter(Product::isLowStock).toList();
                printProductList(low, "LOW STOCK PRODUCTS");
            }
            default -> System.out.println("Invalid option.");
        }
    }
 
    private static void printProductList(List<Product> products, String title) {
        if (products.isEmpty()) { System.out.println("ℹ No products found."); return; }
        System.out.println("\n" + "─".repeat(60));
        System.out.println("  " + title);
        System.out.println("─".repeat(60));
        for (Product p : products) System.out.println(p.getSummary());
        System.out.println("─".repeat(60));
        System.out.println("  Total: " + products.size() + " product(s)");
    }
 
    // ── CASE 3: UPDATE QUANTITY ───────────────────────────────────────────────
 
    private static void updateQuantity() {
        System.out.println("\n--- UPDATE QUANTITY ---");
        int id = readInt("Enter Product ID: ");
 
        Product p = productDAO.getProductById(id);
        if (p == null) { System.out.println("Product not found."); return; }
 
        System.out.printf("Product: %s | Current Qty: %d%n", p.getName(), p.getQuantity());
        System.out.println("1. Set new quantity");
        System.out.println("2. Add stock (restock)");
        System.out.println("3. Reduce stock (sold)");
        int sub = readInt("Choice: ");
 
        switch (sub) {
            case 1 -> {
                int newQty = readNonNegativeInt("New quantity: ");
                if (productDAO.updateQuantity(id, newQty)) {
                    System.out.println("Quantity updated to " + newQty);
                    p.setQuantity(newQty);
                    alertDAO.resolveAllForProduct(id);
                    autoSaveAlert(p);
                } else System.out.println("Update failed.");
            }
            case 2 -> {
                int add = readPositiveInt("Amount to add: ");
                p.restock(add);
                if (productDAO.updateQuantity(id, p.getQuantity())) {
                    System.out.println("Restocked. New qty: " + p.getQuantity());
                    alertDAO.resolveAllForProduct(id);
                    autoSaveAlert(p);
                }
            }
            case 3 -> {
                int reduce = readPositiveInt("Amount to reduce: ");
                if (p.sell(reduce)) {
                    productDAO.updateQuantity(id, p.getQuantity());
                    System.out.println("Stock reduced. New qty: " + p.getQuantity());
                    autoSaveAlert(p);
                } else System.out.println("Insufficient stock.");
            }
            default -> System.out.println("Invalid option.");
        }
    }
 
    // ── CASE 4: DELETE PRODUCT ────────────────────────────────────────────────
 
    private static void deleteProduct() {
        System.out.println("\n--- DELETE PRODUCT ---");
        int id = readInt("Enter Product ID to delete: ");
 
        Product p = productDAO.getProductById(id);
        if (p == null) { System.out.println("Product not found."); return; }
 
        p.displayInfo();
        System.out.print("Confirm delete? (yes/no): ");
        if (scanner.nextLine().trim().equalsIgnoreCase("yes")) {
            if (productDAO.deleteProduct(id))
                System.out.println("Product '" + p.getName() + "' deleted.");
            else System.out.println("Deletion failed.");
        } else {
            System.out.println("ℹ Deletion cancelled.");
        }
    }
 
    // ── CASE 5: CHECK ALERTS ──────────────────────────────────────────────────
 
    private static void checkAlerts() {
        System.out.println("\n--- STOCK ALERTS ---");
        System.out.println("1. Scan & show current alerts");
        System.out.println("2. View saved unresolved alerts");
        System.out.println("3. Resolve an alert");
        int sub = readInt("Choice: ");
 
        switch (sub) {
            case 1 -> {
                List<Product> products = productDAO.getAllProducts();
                int count = 0;
                for (Product p : products) {
                    String msg = p.getAlertMessage(); // POLYMORPHISM
                    if (msg != null) {
                        System.out.println(msg);
                        autoSaveAlert(p);
                        count++;
                    }
                }
                if (count == 0) System.out.println("No alerts. All products are in good standing!");
                else System.out.println("\nTotal active alerts: " + count);
            }
            case 2 -> {
                List<StockAlert> alerts = alertDAO.getUnresolvedAlerts();
                if (alerts.isEmpty()) { System.out.println("No unresolved alerts."); return; }
                System.out.println("\n" + "─".repeat(50));
                for (StockAlert a : alerts) {
                    System.out.printf("[Alert ID: %d] ", a.getId());
                    a.displayInfo();
                }
                System.out.println("─".repeat(50));
            }
            case 3 -> {
                int alertId = readInt("Enter Alert ID to resolve: ");
                if (alertDAO.resolveAlert(alertId)) System.out.println("✔ Alert resolved.");
                else System.out.println("Alert not found or already resolved.");
            }
            default -> System.out.println("Invalid option.");
        }
    }
 
    // ── CASE 6: MANAGE SUPPLIERS ──────────────────────────────────────────────
 
    private static void manageSuppliers() {
        System.out.println("\n--- MANAGE SUPPLIERS ---");
        System.out.println("1. View All Suppliers");
        System.out.println("2. Add Supplier");
        System.out.println("3. Delete Supplier");
        int sub = readInt("Choice: ");
 
        switch (sub) {
            case 1 -> {
                List<Supplier> list = supplierDAO.getAllSuppliers();
                if (list.isEmpty()) { System.out.println("ℹ No suppliers found."); return; }
                System.out.println("\n" + "─".repeat(60));
                for (Supplier s : list) System.out.println(s.getSummary());
                System.out.println("─".repeat(60));
                System.out.println("Total: " + list.size() + " supplier(s)");
            }
            case 2 -> {
                System.out.print("Name    : ");
                String name = scanner.nextLine().trim();
                if (name.isEmpty()) { System.out.println("Name cannot be empty."); return; }
                System.out.print("Contact : ");
                String contact = scanner.nextLine().trim();
                System.out.print("Email   : ");
                String email = scanner.nextLine().trim();
 
                Supplier s = new Supplier(0, name, contact, email);
                if (supplierDAO.addSupplier(s))
                    System.out.println("Supplier added! ID: " + s.getId());
                else System.out.println("Failed to add supplier.");
            }
            case 3 -> {
                List<Supplier> list = supplierDAO.getAllSuppliers();
                if (list.isEmpty()) { System.out.println("ℹ No suppliers to delete."); return; }
                for (Supplier s : list) System.out.println(s.getSummary());
                int id = readInt("Enter Supplier ID to delete: ");
                if (!supplierDAO.supplierExists(id)) { System.out.println("Supplier not found."); return; }
                System.out.print("Confirm? (yes/no): ");
                if (scanner.nextLine().trim().equalsIgnoreCase("yes")) {
                    if (supplierDAO.deleteSupplier(id)) System.out.println("Supplier deleted.");
                    else System.out.println("Deletion failed.");
                } else System.out.println("ℹ Cancelled.");
            }
            default -> System.out.println("Invalid option.");
        }
    }
 
    // ── CASE 7: SEARCH PRODUCTS ───────────────────────────────────────────────
 
    private static void searchProducts() {
        System.out.println("\n--- SEARCH PRODUCTS ---");
        System.out.println("1. Search by Name");
        System.out.println("2. Search by Category");
        int sub = readInt("Choice: ");
 
        switch (sub) {
            case 1 -> {
                System.out.print("Keyword: ");
                String kw = scanner.nextLine().trim();
                printProductList(productDAO.searchByName(kw), "RESULTS FOR: \"" + kw + "\"");
            }
            case 2 -> {
                System.out.print("Category: ");
                String kw = scanner.nextLine().trim();
                printProductList(productDAO.searchByCategory(kw), "CATEGORY: \"" + kw + "\"");
            }
            default -> System.out.println("Invalid option.");
        }
    }
 
    // ── CASE 8: INVENTORY REPORT ──────────────────────────────────────────────
 
    private static void inventoryReport() {
        System.out.println("\n--- INVENTORY REPORT ---");
        List<Product> all = productDAO.getAllProducts();
        if (all.isEmpty()) { System.out.println("No products to report."); return; }
 
        int totalQty = 0; double totalValue = 0;
        int lowStock = 0, expired = 0, nearExpiry = 0, perishable = 0, nonPerish = 0;
 
        for (Product p : all) {
            totalQty   += p.getQuantity();
            totalValue += p.getQuantity() * p.getPrice();
            if (p.isLowStock()) lowStock++;
            if (p instanceof PerishableProduct pp) {
                perishable++;
                if (pp.isExpired())    expired++;
                if (pp.isNearExpiry()) nearExpiry++;
            } else {
                nonPerish++;
            }
        }
 
        System.out.println("╔══════════════════════════════════════════╗");
        System.out.println("║           INVENTORY SUMMARY              ║");
        System.out.println("╠══════════════════════════════════════════╣");
        System.out.printf ("║  Total Products     : %-19d║%n", all.size());
        System.out.printf ("║  Total Quantity     : %-19d║%n", totalQty);
        System.out.printf ("║  Total Stock Value  : P%-18.2f║%n", totalValue);
        System.out.println("╠══════════════════════════════════════════╣");
        System.out.printf ("║  Perishable Items   : %-19d║%n", perishable);
        System.out.printf ("║  Non-Perishable     : %-19d║%n", nonPerish);
        System.out.println("╠══════════════════════════════════════════╣");
        System.out.printf ("║  🟠 Low Stock       : %-19d║%n", lowStock);
        System.out.printf ("║  🔴 Expired         : %-19d║%n", expired);
        System.out.printf ("║  🟡 Near Expiry     : %-19d║%n", nearExpiry);
        System.out.println("╚══════════════════════════════════════════╝");
 
        System.out.println("\n  Top 3 Highest Stock Value:");
        all.stream()
           .sorted((a, b) -> Double.compare(b.getQuantity() * b.getPrice(),
                                            a.getQuantity() * a.getPrice()))
           .limit(3)
           .forEach(p -> System.out.printf("  → %-22s ₱%.2f%n",
                   p.getName(), p.getQuantity() * p.getPrice()));
    }
 
    // ── HELPERS ───────────────────────────────────────────────────────────────
 
    private static void autoSaveAlert(Product p) {
        if (p instanceof PerishableProduct pp) {
            if (pp.isExpired())
                alertDAO.saveAlert(new StockAlert(p.getId(), StockAlert.AlertType.EXPIRED,
                        p.getName() + " has expired!"));
            else if (pp.isNearExpiry())
                alertDAO.saveAlert(new StockAlert(p.getId(), StockAlert.AlertType.NEAR_EXPIRY,
                        p.getName() + " expires in " + pp.daysUntilExpiry() + " day(s)."));
        }
        if (p.isLowStock())
            alertDAO.saveAlert(new StockAlert(p.getId(), StockAlert.AlertType.LOW_STOCK,
                    p.getName() + " is low on stock (" + p.getQuantity() + " remaining)."));
    }
 
    private static int pickSupplier() {
        List<Supplier> suppliers = supplierDAO.getAllSuppliers();
        if (suppliers.isEmpty()) System.out.println("ℹ No suppliers. Enter 0 to skip.");
        else {
            System.out.println("\nAvailable Suppliers:");
            System.out.println("  0. No supplier");
            for (Supplier s : suppliers)
                System.out.printf("  %d. %s (%s)%n", s.getId(), s.getName(), s.getContact());
        }
        while (true) {
            int id = readInt("Supplier ID (0 = none): ");
            if (id == 0) return 0;
            if (supplierDAO.supplierExists(id)) return id;
            System.out.println("Supplier ID " + id + " not found. Pick from the list.");
        }
    }
 
    private static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            try { return Integer.parseInt(scanner.nextLine().trim()); }
            catch (NumberFormatException e) { System.out.println("⚠ Enter a valid whole number."); }
        }
    }
 
    private static int readPositiveInt(String prompt) {
        while (true) { int v = readInt(prompt); if (v > 0) return v; System.out.println("⚠ Must be > 0."); }
    }
 
    private static int readNonNegativeInt(String prompt) {
        while (true) { int v = readInt(prompt); if (v >= 0) return v; System.out.println("⚠ Cannot be negative."); }
    }
 
    private static double readPositiveDouble(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                double v = Double.parseDouble(scanner.nextLine().trim());
                if (v >= 0) return v;
                System.out.println("Cannot be negative.");
            } catch (NumberFormatException e) { System.out.println("Enter a valid decimal number."); }
        }
    }
 
    private static LocalDate readDate(String prompt) {
        while (true) {
            System.out.print(prompt);
            try { return LocalDate.parse(scanner.nextLine().trim()); }
            catch (DateTimeParseException e) { System.out.println("Use format YYYY-MM-DD."); }
        }
    }
}
