/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package models;
import interfaces.Manageable;
/**
 *
 * @author admin
 */
public abstract class Product extends BaseEntity implements Manageable {
    // ENCAPSULATION — private fields
    private String name;
    private String category;
    private double price;
    private int quantity;
    private int reorderLevel;
    private int supplierId;
    private String productType; // "PERISHABLE" or "NON_PERISHABLE"
 
    // ── Constructors ──────────────────────────────────────────────────────────
 
    public Product() {
        super();
    }
 
    public Product(int id, String name, String category, double price,
                   int quantity, int reorderLevel, int supplierId, String productType) {
        super(id);
        this.name        = name;
        this.category    = category;
        this.price       = price;
        this.quantity    = quantity;
        this.reorderLevel = reorderLevel;
        this.supplierId  = supplierId;
        this.productType = productType;
    }
 
    // ── Business Logic ────────────────────────────────────────────────────────
 
    /** Returns true if the product is running low on stock */
    public boolean isLowStock() {
        return quantity <= reorderLevel;
    }
 
    /** Adds stock to the product */
    public void restock(int amount) {
        if (amount > 0) {
            this.quantity += amount;
        }
    }
 
    /** Reduces stock; returns false if insufficient quantity */
    public boolean sell(int amount) {
        if (amount > 0 && this.quantity >= amount) {
            this.quantity -= amount;
            return true;
        }
        return false;
    }
 
    // ── Abstract method each subtype must implement ────────────────────────────
 
    /**
     * OOP PILLAR: POLYMORPHISM
     * Each product subclass provides its own alertMessage implementation.
     */
    public abstract String getAlertMessage();
 
    // ── Manageable interface ──────────────────────────────────────────────────
 
    @Override
    public boolean validate() {
        return name != null && !name.trim().isEmpty()
            && price >= 0
            && quantity >= 0
            && reorderLevel >= 0;
    }
 
    @Override
    public String getSummary() {
        return String.format("[%d] %s | ₱%.2f | Qty: %d | %s",
                getId(), name, price, quantity,
                isLowStock() ? "⚠ LOW STOCK" : "OK");
    }
 
    @Override
    public void displayInfo() {
        System.out.println("___________________________________");
        System.out.printf ("│ ID       : %-26d│%n", getId());
        System.out.printf ("│ Name     : %-26s│%n", name);
        System.out.printf ("│ Category : %-26s│%n", category);
        System.out.printf ("│ Price    : ₱%-25.2f│%n", price);
        System.out.printf ("│ Quantity : %-26d│%n", quantity);
        System.out.printf ("│ Reorder  : %-26d│%n", reorderLevel);
        System.out.printf ("│ Type     : %-26s│%n", productType);
        System.out.printf ("│ Status   : %-26s│%n", isLowStock() ? "⚠ LOW STOCK" : "✔ In Stock");
        System.out.println("___________________________________");
    }
 
    // ── Getters & Setters (ENCAPSULATION) ────────────────────────────────────
 
    public String getName()             { return name; }
    public void   setName(String n)     { this.name = n; }
 
    public String getCategory()         { return category; }
    public void   setCategory(String c) { this.category = c; }
 
    public double getPrice()            { return price; }
    public void   setPrice(double p)    { this.price = p; }
 
    public int  getQuantity()           { return quantity; }
    public void setQuantity(int q)      { this.quantity = q; }
 
    public int  getReorderLevel()               { return reorderLevel; }
    public void setReorderLevel(int reorderLevel) { this.reorderLevel = reorderLevel; }
 
    public int  getSupplierId()          { return supplierId; }
    public void setSupplierId(int sid)   { this.supplierId = sid; }
 
    public String getProductType()            { return productType; }
    public void   setProductType(String type) { this.productType = type; }
}
