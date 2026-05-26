/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package models;

/**
 *
 * @author admin
 */
public class NonPerishableProduct extends Product{
    private int shelfLifeDays; // Expected shelf life in days (e.g., 365 for canned goods)
 
    // ── Constructors ──────────────────────────────────────────────────────────
 
    public NonPerishableProduct() {
        super();
        setProductType("NON_PERISHABLE");
    }
 
    public NonPerishableProduct(int id, String name, String category, double price,
                                 int quantity, int reorderLevel, int supplierId,
                                 int shelfLifeDays) {
        super(id, name, category, price, quantity, reorderLevel, supplierId, "NON_PERISHABLE");
        this.shelfLifeDays = shelfLifeDays;
    }
 
    // ── POLYMORPHISM: overrides Product's abstract method ─────────────────────
 
    @Override
    public String getAlertMessage() {
        if (isLowStock()) {
            return "🟠 LOW STOCK: " + getName() + " is running low (" + getQuantity() + " left). Reorder now!";
        }
        return null; // Non-perishables only alert on low stock
    }
 
    // ── POLYMORPHISM: overrides displayInfo() from Product ────────────────────
 
    @Override
    public void displayInfo() {
        super.displayInfo();
        System.out.printf("│ Shelf Life: %-24d days │%n", shelfLifeDays);
        System.out.println("└─────────────────────────────────────┘");
    }
 
    @Override
    public boolean validate() {
        return super.validate() && shelfLifeDays >= 0;
    }
 
    // ── Getters & Setters ─────────────────────────────────────────────────────
 
    public int  getShelfLifeDays()          { return shelfLifeDays; }
    public void setShelfLifeDays(int days)  { this.shelfLifeDays = days; }
}
