/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dao;
import database.DatabaseConnection;
import models.*;
 
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
/**
 *
 * @author admin
 */
public class ProductDAO {
    private Connection conn;
 
    public ProductDAO() {
        this.conn = DatabaseConnection.getInstance().getConnection();
    }
 
    // ══════════════════════════════════════════════════════════════════════════
    //  CREATE
    // ══════════════════════════════════════════════════════════════════════════
 
    public boolean addProduct(Product product) {
        String sql = "INSERT INTO products "
                   + "(name, category, price, quantity, reorder_level, product_type, "
                   + " expiry_date, shelf_life_days, supplier_id) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, product.getName());
            ps.setString(2, product.getCategory());
            ps.setDouble(3, product.getPrice());
            ps.setInt   (4, product.getQuantity());
            ps.setInt   (5, product.getReorderLevel());
            ps.setString(6, product.getProductType());
 
            // POLYMORPHISM: handle subclass-specific fields
            if (product instanceof PerishableProduct p) {
                ps.setDate(7, p.getExpiryDate() != null ? Date.valueOf(p.getExpiryDate()) : null);
                ps.setNull(8, Types.INTEGER);
            } else if (product instanceof NonPerishableProduct np) {
                ps.setNull(7, Types.DATE);
                ps.setInt (8, np.getShelfLifeDays());
            } else {
                ps.setNull(7, Types.DATE);
                ps.setNull(8, Types.INTEGER);
            }
 
            // 0 means "no supplier" — store as NULL to avoid FK violation
            if (product.getSupplierId() > 0) {
                ps.setInt(9, product.getSupplierId());
            } else {
                ps.setNull(9, Types.INTEGER);
            }
 
            int rows = ps.executeUpdate();
            if (rows > 0) {
                ResultSet keys = ps.getGeneratedKeys();
                if (keys.next()) product.setId(keys.getInt(1));
                return true;
            }
        } catch (SQLException e) {
            System.err.println("❌ Error adding product: " + e.getMessage());
        }
        return false;
    }
 
    // ══════════════════════════════════════════════════════════════════════════
    //  READ — All products
    // ══════════════════════════════════════════════════════════════════════════
 
    public List<Product> getAllProducts() {
        List<Product> products = new ArrayList<>();
        String sql = "SELECT * FROM products ORDER BY id";
 
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
 
            while (rs.next()) {
                products.add(mapRow(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error fetching products: " + e.getMessage());
        }
        return products;
    }
 
    // ══════════════════════════════════════════════════════════════════════════
    //  READ — Single product by ID
    // ══════════════════════════════════════════════════════════════════════════
 
    public Product getProductById(int id) {
        String sql = "SELECT * FROM products WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapRow(rs);
        } catch (SQLException e) {
            System.err.println("Error finding product: " + e.getMessage());
        }
        return null;
    }
 
    // ══════════════════════════════════════════════════════════════════════════
    //  UPDATE — Quantity
    // ══════════════════════════════════════════════════════════════════════════
 
    public boolean updateQuantity(int productId, int newQuantity) {
        String sql = "UPDATE products SET quantity = ? WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, newQuantity);
            ps.setInt(2, productId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error updating quantity: " + e.getMessage());
        }
        return false;
    }
 
    // ══════════════════════════════════════════════════════════════════════════
    //  UPDATE — Full product details
    // ══════════════════════════════════════════════════════════════════════════
 
    public boolean updateProduct(Product product) {
        String sql = "UPDATE products SET name=?, category=?, price=?, quantity=?, "
                   + "reorder_level=?, expiry_date=?, shelf_life_days=? WHERE id=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, product.getName());
            ps.setString(2, product.getCategory());
            ps.setDouble(3, product.getPrice());
            ps.setInt   (4, product.getQuantity());
            ps.setInt   (5, product.getReorderLevel());
 
            if (product instanceof PerishableProduct p && p.getExpiryDate() != null) {
                ps.setDate(6, Date.valueOf(p.getExpiryDate()));
                ps.setNull(7, Types.INTEGER);
            } else if (product instanceof NonPerishableProduct np) {
                ps.setNull(6, Types.DATE);
                ps.setInt (7, np.getShelfLifeDays());
            } else {
                ps.setNull(6, Types.DATE);
                ps.setNull(7, Types.INTEGER);
            }
            ps.setInt(8, product.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error updating product: " + e.getMessage());
        }
        return false;
    }
 
    // ══════════════════════════════════════════════════════════════════════════
    //  DELETE
    // ══════════════════════════════════════════════════════════════════════════
 
    public boolean deleteProduct(int id) {
        String sql = "DELETE FROM products WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error deleting product: " + e.getMessage());
        }
        return false;
    }
 
    // ══════════════════════════════════════════════════════════════════════════
    //  SEARCH & FILTER
    // ══════════════════════════════════════════════════════════════════════════
 
    public List<Product> searchByName(String keyword) {
        return searchBy("name", keyword);
    }
 
    public List<Product> searchByCategory(String keyword) {
        return searchBy("category", keyword);
    }
 
    private List<Product> searchBy(String column, String keyword) {
        List<Product> results = new ArrayList<>();
        String sql = "SELECT * FROM products WHERE " + column + " LIKE ? ORDER BY name";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, "%" + keyword + "%");
            ResultSet rs = ps.executeQuery();
            while (rs.next()) results.add(mapRow(rs));
        } catch (SQLException e) {
            System.err.println("❌ Error searching products: " + e.getMessage());
        }
        return results;
    }
 
    public List<Product> getByType(String type) {
        List<Product> results = new ArrayList<>();
        String sql = "SELECT * FROM products WHERE product_type = ? ORDER BY name";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, type);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) results.add(mapRow(rs));
        } catch (SQLException e) {
            System.err.println("Error fetching by type: " + e.getMessage());
        }
        return results;
    }
 
    // ══════════════════════════════════════════════════════════════════════════
    //  HELPER — Map ResultSet row → correct Product subclass (POLYMORPHISM)
    // ══════════════════════════════════════════════════════════════════════════
 
    private Product mapRow(ResultSet rs) throws SQLException {
        int    id          = rs.getInt   ("id");
        String name        = rs.getString("name");
        String category    = rs.getString("category");
        double price       = rs.getDouble("price");
        int    quantity    = rs.getInt   ("quantity");
        int    reorder     = rs.getInt   ("reorder_level");
        int    supplierId  = rs.getInt   ("supplier_id");
        String type        = rs.getString("product_type");
 
        // POLYMORPHISM: instantiate the correct subclass based on product_type
        return switch (type) {
            case "PERISHABLE" -> {
                Date sqlDate    = rs.getDate("expiry_date");
                LocalDate expiry = sqlDate != null ? sqlDate.toLocalDate() : null;
                yield new PerishableProduct(id, name, category, price, quantity, reorder, supplierId, expiry);
            }
            case "NON_PERISHABLE" -> {
                int shelfLife = rs.getInt("shelf_life_days");
                yield new NonPerishableProduct(id, name, category, price, quantity, reorder, supplierId, shelfLife);
            }
            default -> throw new SQLException("Unknown product type: " + type);
        };
    }
}
