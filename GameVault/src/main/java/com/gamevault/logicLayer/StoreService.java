package com.gamevault.logicLayer;

import com.gamevault.dataLayer.OrderRepository;
import com.gamevault.dataLayer.ProductRepository;
import com.gamevault.models.Order;
import com.gamevault.models.OrderItem;
import com.gamevault.models.Product;
import java.util.*;

public class StoreService {

    private static StoreService instance;
    private final ProductRepository productRepo = new ProductRepository();
    private final OrderRepository orderRepo = new OrderRepository();

    // In-memory cart — key: productId, value: quantity
    private final Map<Integer, Integer> cart = new LinkedHashMap<>();

    private StoreService() {}
    public static StoreService getInstance() {
        if (instance == null) instance = new StoreService();
        return instance;
    }

    // ── Product browsing ──────────────────────────────────────
    public List<Product> getAllProducts() {
        return productRepo.getAll();
    }

    public List<Product> getFeaturedProducts() {
        return productRepo.getFeatured();
    }

    public List<Product> searchProducts(String term, String category, String platform,
                                         String genre, double maxPrice, String sortBy) {
        return productRepo.search(term, category, platform, genre, maxPrice, sortBy);
    }

    public Product getProduct(int id) {
        return productRepo.getById(id);
    }

    // ── Cart management ───────────────────────────────────────
    public void addToCart(int productId, int quantity) {
        cart.merge(productId, quantity, Integer::sum);
    }

    public void removeFromCart(int productId) {
        cart.remove(productId);
    }

    public void updateCartQuantity(int productId, int quantity) {
        if (quantity <= 0) cart.remove(productId);
        else cart.put(productId, quantity);
    }

    public void clearCart() {
        cart.clear();
    }

    public Map<Integer, Integer> getCart() {
        return Collections.unmodifiableMap(cart);
    }

    public int getCartItemCount() {
        return cart.values().stream().mapToInt(Integer::intValue).sum();
    }

    public double getCartTotal() {
        double total = 0;
        for (Map.Entry<Integer, Integer> entry : cart.entrySet()) {
            Product p = productRepo.getById(entry.getKey());
            if (p != null) total += p.getPrice() * entry.getValue();
        }
        return total;
    }

    public List<OrderItem> getCartItems() {
        List<OrderItem> items = new ArrayList<>();
        for (Map.Entry<Integer, Integer> entry : cart.entrySet()) {
            Product p = productRepo.getById(entry.getKey());
            if (p != null) {
                items.add(new OrderItem(p.getId(), p.getName(), p.getPrice(), entry.getValue()));
            }
        }
        return items;
    }

    // ── Checkout ──────────────────────────────────────────────
    public record CheckoutResult(boolean success, String message, int orderId) {}

    public CheckoutResult checkout(int userId) {
        if (cart.isEmpty())
            return new CheckoutResult(false, "Your cart is empty.", -1);

        // Validate stock
        for (Map.Entry<Integer, Integer> entry : cart.entrySet()) {
            Product p = productRepo.getById(entry.getKey());
            if (p == null)
                return new CheckoutResult(false, "A product in your cart no longer exists.", -1);
            if (p.getStock() < entry.getValue())
                return new CheckoutResult(false,
                    p.getName() + " only has " + p.getStock() + " in stock.", -1);
        }

        Order order = new Order(userId);
        order.setStatus("COMPLETED");
        for (OrderItem item : getCartItems()) order.addItem(item);

        int orderId = orderRepo.createOrder(order);
        if (orderId == -1)
            return new CheckoutResult(false, "Checkout failed. Please try again.", -1);

        // Decrement stock
        for (Map.Entry<Integer, Integer> entry : cart.entrySet())
            productRepo.decrementStock(entry.getKey(), entry.getValue());

        clearCart();
        return new CheckoutResult(true,
            "Order #" + orderId + " placed successfully! Thank you for shopping at GameVault.", orderId);
    }

    // ── Order history ─────────────────────────────────────────
    public List<Order> getOrderHistory(int userId) {
        return orderRepo.getOrdersByUser(userId);
    }
}
