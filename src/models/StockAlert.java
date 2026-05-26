/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package models;

/**
 *
 * @author admin
 */
public class StockAlert extends BaseEntity {
    public enum AlertType {
        LOW_STOCK, EXPIRED, NEAR_EXPIRY
    }
 
    private int       productId;
    private AlertType alertType;
    private String    message;
    private boolean   resolved;
 
    // ── Constructors ──────────────────────────────────────────────────────────
 
    public StockAlert() { super(); }
 
    public StockAlert(int id, int productId, AlertType alertType, String message) {
        super(id);
        this.productId = productId;
        this.alertType = alertType;
        this.message   = message;
        this.resolved  = false;
    }
 
    // ── Convenience constructor (no DB id yet) ────────────────────────────────
    public StockAlert(int productId, AlertType alertType, String message) {
        super();
        this.productId = productId;
        this.alertType = alertType;
        this.message   = message;
        this.resolved  = false;
    }
 
    // ── Display ───────────────────────────────────────────────────────────────
 
    @Override
    public void displayInfo() {
        String icon = switch (alertType) {
            case LOW_STOCK   -> "🟠";
            case EXPIRED     -> "🔴";
            case NEAR_EXPIRY -> "🟡";
        };
        System.out.printf("%s [%s] %s %s%n",
                icon, alertType, message, resolved ? "(Resolved)" : "");
    }
 
    @Override
    public boolean validate() {
        return productId > 0 && alertType != null && message != null;
    }
 
    // ── Getters & Setters ─────────────────────────────────────────────────────
 
    public int       getProductId()            { return productId; }
    public void      setProductId(int pid)     { this.productId = pid; }
 
    public AlertType getAlertType()             { return alertType; }
    public void      setAlertType(AlertType at) { this.alertType = at; }
 
    public String getMessage()             { return message; }
    public void   setMessage(String msg)   { this.message = msg; }
 
    public boolean isResolved()            { return resolved; }
    public void    setResolved(boolean r)  { this.resolved = r; }

}
