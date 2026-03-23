package com.gamevault.models;

import java.util.ArrayList;
import java.util.List;

public class Order {
    private int id;
    private int userId;
    private String status;   // PENDING, COMPLETED, CANCELLED
    private double total;
    private String createdAt;
    private List<OrderItem> items = new ArrayList<>();

    public Order() {}
    public Order(int userId) { this.userId = userId; this.status = "PENDING"; }

    public double calculateTotal() {
        return items.stream().mapToDouble(OrderItem::getSubtotal).sum();
    }

    public int getTotalItems() {
        return items.stream().mapToInt(OrderItem::getQuantity).sum();
    }

    // Getters and setters
    public int getId()                          { return id; }
    public void setId(int id)                   { this.id = id; }
    public int getUserId()                      { return userId; }
    public void setUserId(int u)                { this.userId = u; }
    public String getStatus()                   { return status; }
    public void setStatus(String s)             { this.status = s; }
    public double getTotal()                    { return total; }
    public void setTotal(double t)              { this.total = t; }
    public String getCreatedAt()                { return createdAt; }
    public void setCreatedAt(String c)          { this.createdAt = c; }
    public List<OrderItem> getItems()           { return items; }
    public void setItems(List<OrderItem> items) { this.items = items; }
    public void addItem(OrderItem item)         { this.items.add(item); }
    public String getFormattedTotal()           { return String.format("R %.2f", total); }
}
