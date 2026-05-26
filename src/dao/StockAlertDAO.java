/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dao;
import database.DatabaseConnection;
import models.StockAlert;
 
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
/**
 *
 * @author admin
 */
public class StockAlertDAO {
    private Connection conn;
 
    public StockAlertDAO() {
        this.conn = DatabaseConnection.getInstance().getConnection();
    }
 
    // ── CREATE ────────────────────────────────────────────────────────────────
 
    public boolean saveAlert(StockAlert alert) {
        // Avoid duplicate unresolved alerts for same product + type
        if (unresolvedAlertExists(alert.getProductId(), alert.getAlertType().name())) {
            return false;
        }
        String sql = "INSERT INTO stock_alerts (product_id, alert_type, message) VALUES (?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt   (1, alert.getProductId());
            ps.setString(2, alert.getAlertType().name());
            ps.setString(3, alert.getMessage());
            int rows = ps.executeUpdate();
            if (rows > 0) {
                ResultSet keys = ps.getGeneratedKeys();
                if (keys.next()) alert.setId(keys.getInt(1));
                return true;
            }
        } catch (SQLException e) {
            System.err.println("❌ Error saving alert: " + e.getMessage());
        }
        return false;
    }
 
    // ── READ ──────────────────────────────────────────────────────────────────
 
    public List<StockAlert> getUnresolvedAlerts() {
        List<StockAlert> list = new ArrayList<>();
        String sql = "SELECT * FROM stock_alerts WHERE is_resolved = FALSE ORDER BY created_at DESC";
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            System.err.println("❌ Error fetching alerts: " + e.getMessage());
        }
        return list;
    }
 
    public List<StockAlert> getAllAlerts() {
        List<StockAlert> list = new ArrayList<>();
        String sql = "SELECT * FROM stock_alerts ORDER BY created_at DESC";
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) {
            System.err.println("❌ Error fetching alerts: " + e.getMessage());
        }
        return list;
    }
 
    // ── UPDATE — Resolve ──────────────────────────────────────────────────────
 
    public boolean resolveAlert(int alertId) {
        String sql = "UPDATE stock_alerts SET is_resolved = TRUE WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, alertId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("❌ Error resolving alert: " + e.getMessage());
        }
        return false;
    }
 
    public void resolveAllForProduct(int productId) {
        String sql = "UPDATE stock_alerts SET is_resolved = TRUE WHERE product_id = ? AND is_resolved = FALSE";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, productId);
            ps.executeUpdate();
        } catch (SQLException e) {
            System.err.println("❌ Error resolving alerts: " + e.getMessage());
        }
    }
 
    // ── HELPER ────────────────────────────────────────────────────────────────
 
    private boolean unresolvedAlertExists(int productId, String alertType) {
        String sql = "SELECT id FROM stock_alerts WHERE product_id=? AND alert_type=? AND is_resolved=FALSE";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt   (1, productId);
            ps.setString(2, alertType);
            return ps.executeQuery().next();
        } catch (SQLException e) {
            return false;
        }
    }
 
    private StockAlert mapRow(ResultSet rs) throws SQLException {
        StockAlert alert = new StockAlert(
            rs.getInt("id"),
            rs.getInt("product_id"),
            StockAlert.AlertType.valueOf(rs.getString("alert_type")),
            rs.getString("message")
        );
        alert.setResolved(rs.getBoolean("is_resolved"));
        return alert;
    }
}
