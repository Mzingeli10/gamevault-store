package com.gamevault.logicLayer;

import com.gamevault.dataLayer.OrderRepository;
import com.gamevault.dataLayer.ProductRepository;
import com.gamevault.dataLayer.UserRepository;
import com.gamevault.models.Product;
import com.gamevault.models.User;
import java.util.List;

public class AdminService {

    private static AdminService instance;
    private final ProductRepository productRepo = new ProductRepository();
    private final UserRepository userRepo = new UserRepository();
    private final OrderRepository orderRepo = new OrderRepository();

    private AdminService() {}
    public static AdminService getInstance() {
        if (instance == null) instance = new AdminService();
        return instance;
    }

    // ── Products ──────────────────────────────────────────────
    public List<Product> getAllProducts()  { return productRepo.getAll(); }
    public Product getProduct(int id)      { return productRepo.getById(id); }

    public record ProductResult(boolean success, String message) {}

    public ProductResult addProduct(Product p) {
        var v = validateProduct(p);
        if (!v.success()) return v;
        int id = productRepo.add(p);
        return id > 0
            ? new ProductResult(true, "Product \"" + p.getName() + "\" added successfully.")
            : new ProductResult(false, "Failed to add product.");
    }

    public ProductResult updateProduct(Product p) {
        var v = validateProduct(p);
        if (!v.success()) return v;
        productRepo.update(p);
        return new ProductResult(true, "Product updated successfully.");
    }

    public ProductResult deleteProduct(int id) {
        Product p = productRepo.getById(id);
        if (p == null) return new ProductResult(false, "Product not found.");
        productRepo.delete(id);
        return new ProductResult(true, "\"" + p.getName() + "\" deleted.");
    }

    // ── Users ─────────────────────────────────────────────────
    public List<User> getAllUsers()         { return userRepo.getAll(); }

    // ── Dashboard stats ───────────────────────────────────────
    public DashboardStats getDashboardStats() {
        return new DashboardStats(
            productRepo.getTotalCount(),
            userRepo.getTotalCount(),
            orderRepo.getTotalOrderCount(),
            orderRepo.getTotalRevenue(),
            productRepo.getLowStockCount()
        );
    }

    public record DashboardStats(int totalProducts, int totalCustomers,
                                  int totalOrders, double totalRevenue, int lowStockCount) {
        public String getFormattedRevenue() { return String.format("R %.2f", totalRevenue); }
    }

    // ── Validation ────────────────────────────────────────────
    private ProductResult validateProduct(Product p) {
        if (p.getName() == null || p.getName().isBlank())
            return new ProductResult(false, "Product name is required.");
        if (p.getPrice() <= 0)
            return new ProductResult(false, "Price must be greater than zero.");
        if (p.getStock() < 0)
            return new ProductResult(false, "Stock cannot be negative.");
        if (p.getCategory() == null || p.getCategory().isBlank())
            return new ProductResult(false, "Category is required.");
        return new ProductResult(true, "");
    }
}
