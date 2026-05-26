/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package models;
import java.time.LocalDateTime;
/**
 *
 * @author admin
 */
public abstract class BaseEntity {
    // OOP PILLAR: ENCAPSULATION — private fields, controlled via getters/setters
    private int id;
    private LocalDateTime createdAt;
 
    public BaseEntity() {
        this.createdAt = LocalDateTime.now();
    }
 
    public BaseEntity(int id) {
        this.id = id;
        this.createdAt = LocalDateTime.now();
    }
 
    // Getters & Setters
    public int getId() { 
        return id; 
    }
    public void setId(int id) {
        this.id = id; 
    }
 
    public LocalDateTime getCreatedAt() {
        return createdAt; 
    }
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt; 
    }
 
    /**
     * OOP PILLAR: ABSTRACTION
     * Subclasses MUST implement this to describe themselves.
     */
    public abstract void displayInfo();
 
    /**
     * OOP PILLAR: ABSTRACTION
     * Subclasses MUST implement their own validation logic.
     */
    public abstract boolean validate();
}
