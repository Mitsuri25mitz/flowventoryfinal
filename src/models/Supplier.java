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
public class Supplier extends BaseEntity implements Manageable{
    private String name;
    private String contact;
    private String email;
 
    // ── Constructors ──────────────────────────────────────────────────────────
 
    public Supplier() { super(); }
 
    public Supplier(int id, String name, String contact, String email) {
        super(id);
        this.name    = name;
        this.contact = contact;
        this.email   = email;
    }
 
    // ── Manageable ────────────────────────────────────────────────────────────
 
    @Override
    public void displayInfo() {
        System.out.println("┌─────────────────────────────────────┐");
        System.out.printf ("│ Supplier ID : %-22d│%n", getId());
        System.out.printf ("│ Name        : %-22s│%n", name);
        System.out.printf ("│ Contact     : %-22s│%n", contact);
        System.out.printf ("│ Email       : %-22s│%n", email);
        System.out.println("└─────────────────────────────────────┘");
    }
 
    @Override
    public boolean validate() {
        return name != null && !name.trim().isEmpty();
    }
 
    @Override
    public String getSummary() {
        return String.format("[%d] %s | %s | %s", getId(), name, contact, email);
    }
 
    // ── Getters & Setters ─────────────────────────────────────────────────────
 
    public String getName()            { return name; }
    public void   setName(String n)    { this.name = n; }
 
    public String getContact()         { return contact; }
    public void   setContact(String c) { this.contact = c; }
 
    public String getEmail()           { return email; }
    public void   setEmail(String e)   { this.email = e; }
}
