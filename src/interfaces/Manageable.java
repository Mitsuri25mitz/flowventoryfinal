/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package interfaces;

/**
 *
 * @author admin
 */
public interface Manageable {
    void displayInfo();         // Display entity details
    boolean validate();         // Validate the entity's data
    String getSummary();        // Short one-line summary
}
