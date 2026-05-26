/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package models;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
/**
 *
 * @author admin
 */
public class PerishableProduct extends Product{
    private LocalDate expiryDate; // Extra field specific to perishable items
 
    // ── Constructors ──────────────────────────────────────────────────────────
 
    public PerishableProduct() {
        super();
        setProductType("PERISHABLE");
    }
 
    public PerishableProduct(int id, String name, String category, double price,
                              int quantity, int reorderLevel, int supplierId,
                              LocalDate expiryDate) {
        super(id, name, category, price, quantity, reorderLevel, supplierId, "PERISHABLE");
        this.expiryDate = expiryDate;
    }
 
    // ── Business Logic ────────────────────────────────────────────────────────
 
    public boolean isExpired() {
        return expiryDate != null && LocalDate.now().isAfter(expiryDate);
    }
 
    public long daysUntilExpiry() {
        if (expiryDate == null) return Long.MAX_VALUE;
        return ChronoUnit.DAYS.between(LocalDate.now(), expiryDate);
    }
 
    public boolean isNearExpiry() {
        return daysUntilExpiry() <= 3 && daysUntilExpiry() >= 0;
    }
 
    // ── POLYMORPHISM: overrides Product's abstract method ─────────────────────
 
    @Override
    public String getAlertMessage() {
        if (isExpired())     return "🔴 EXPIRED: "      + getName() + " has already expired!";
        if (isNearExpiry())  return "🟡 NEAR EXPIRY: "  + getName() + " expires in " + daysUntilExpiry() + " day(s)!";
        if (isLowStock())    return "🟠 LOW STOCK: "    + getName() + " is running low (" + getQuantity() + " left).";
        return null; // No alert
    }
 
    // ── POLYMORPHISM: overrides displayInfo() from Product ────────────────────
 
    @Override
    public void displayInfo() {
        super.displayInfo(); // Reuse parent's display
        System.out.printf("│ Expiry   : %-26s│%n",
                expiryDate != null ? expiryDate.toString() : "N/A");
        System.out.printf("│ Status   : %-26s│%n",
                isExpired() ? "🔴 EXPIRED" : isNearExpiry() ? "🟡 NEAR EXPIRY" : "✔ Fresh");
        System.out.println("└─────────────────────────────────────┘");
    }
 
    @Override
    public boolean validate() {
        return super.validate() && expiryDate != null;
    }
 
    // ── Getters & Setters ─────────────────────────────────────────────────────
 
    public LocalDate getExpiryDate()              { return expiryDate; }
    public void      setExpiryDate(LocalDate date) { this.expiryDate = date; }

}
