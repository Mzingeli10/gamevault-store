package com.gamevault.dataLayer;

import com.gamevault.models.Product;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ProductRepository {

    public List<Product> getAll() {
        return query("SELECT * FROM Products ORDER BY name");
    }

    public List<Product> getFeatured() {
        return query("SELECT * FROM Products WHERE featured = 1 ORDER BY rating DESC");
    }

    public List<Product> search(String term, String category, String platform,
                                 String genre, double maxPrice, String sortBy) {
        StringBuilder sql = new StringBuilder("SELECT * FROM Products WHERE 1=1");
        List<Object> params = new ArrayList<>();

        if (term != null && !term.isBlank()) {
            sql.append(" AND (name LIKE ? OR description LIKE ? OR publisher LIKE ?)");
            params.add("%" + term + "%");
            params.add("%" + term + "%");
            params.add("%" + term + "%");
        }
        if (category != null && !category.equals("ALL")) {
            sql.append(" AND category = ?");
            params.add(category);
        }
        if (platform != null && !platform.equals("ALL")) {
            sql.append(" AND (platform = ? OR platform = 'ALL')");
            params.add(platform);
        }
        if (genre != null && !genre.equals("ALL")) {
            sql.append(" AND genre = ?");
            params.add(genre);
        }
        if (maxPrice > 0) {
            sql.append(" AND price <= ?");
            params.add(maxPrice);
        }

        sql.append(" ORDER BY ").append(switch (sortBy != null ? sortBy : "NAME") {
            case "PRICE_ASC"  -> "price ASC";
            case "PRICE_DESC" -> "price DESC";
            case "RATING"     -> "rating DESC";
            case "NEWEST"     -> "releaseYear DESC";
            default           -> "name ASC";
        });

        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                Object p = params.get(i);
                if (p instanceof String)  ps.setString(i + 1, (String) p);
                if (p instanceof Double)  ps.setDouble(i + 1, (Double) p);
            }
            ResultSet rs = ps.executeQuery();
            List<Product> products = new ArrayList<>();
            while (rs.next()) products.add(mapProduct(rs));
            return products;
        } catch (SQLException e) { e.printStackTrace(); return new ArrayList<>(); }
    }

    public Product getById(int id) {
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT * FROM Products WHERE id = ?")) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapProduct(rs);
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    public int add(Product p) {
        String sql = """
            INSERT INTO Products (name, description, category, platform, genre,
                                  price, stock, publisher, releaseYear, rating, featured)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)""";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            setProductParams(ps, p);
            ps.executeUpdate();
            ResultSet keys = ps.getGeneratedKeys();
            return keys.next() ? keys.getInt(1) : -1;
        } catch (SQLException e) { e.printStackTrace(); return -1; }
    }

    public void update(Product p) {
        String sql = """
            UPDATE Products SET name=?, description=?, category=?, platform=?, genre=?,
                price=?, stock=?, publisher=?, releaseYear=?, rating=?, featured=?
            WHERE id=?""";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            setProductParams(ps, p);
            ps.setInt(12, p.getId());
            ps.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    public void delete(int id) {
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement("DELETE FROM Products WHERE id = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    public void decrementStock(int productId, int quantity) {
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "UPDATE Products SET stock = stock - ? WHERE id = ?")) {
            ps.setInt(1, quantity);
            ps.setInt(2, productId);
            ps.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    public int getTotalCount() {
        try (Connection conn = DatabaseHelper.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM Products")) {
            return rs.getInt(1);
        } catch (SQLException e) { return 0; }
    }

    public int getLowStockCount() {
        try (Connection conn = DatabaseHelper.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM Products WHERE stock <= 5")) {
            return rs.getInt(1);
        } catch (SQLException e) { return 0; }
    }

    private List<Product> query(String sql) {
        List<Product> list = new ArrayList<>();
        try (Connection conn = DatabaseHelper.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) list.add(mapProduct(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    private void setProductParams(PreparedStatement ps, Product p) throws SQLException {
        ps.setString(1,  p.getName());
        ps.setString(2,  p.getDescription());
        ps.setString(3,  p.getCategory());
        ps.setString(4,  p.getPlatform());
        ps.setString(5,  p.getGenre());
        ps.setDouble(6,  p.getPrice());
        ps.setInt(7,     p.getStock());
        ps.setString(8,  p.getPublisher());
        ps.setString(9,  p.getReleaseYear());
        ps.setDouble(10, p.getRating());
        ps.setInt(11,    p.isFeatured() ? 1 : 0);
    }

    private Product mapProduct(ResultSet rs) throws SQLException {
        Product p = new Product();
        p.setId(rs.getInt("id"));
        p.setName(rs.getString("name"));
        p.setDescription(rs.getString("description"));
        p.setCategory(rs.getString("category"));
        p.setPlatform(rs.getString("platform"));
        p.setGenre(rs.getString("genre"));
        p.setPrice(rs.getDouble("price"));
        p.setStock(rs.getInt("stock"));
        p.setPublisher(rs.getString("publisher"));
        p.setReleaseYear(rs.getString("releaseYear"));
        p.setRating(rs.getDouble("rating"));
        p.setFeatured(rs.getInt("featured") == 1);
        return p;
    }
}
