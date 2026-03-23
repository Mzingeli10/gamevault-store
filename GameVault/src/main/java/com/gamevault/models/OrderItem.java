package com.gamevault.models;

public class OrderItem {
    private int id;
    private int orderId;
    private int productId;
    private String productName;
    private double unitPrice;
    private int quantity;

    public OrderItem() {}
    public OrderItem(int productId, String productName, double unitPrice, int quantity) {
        this.productId   = productId;
        this.productName = productName;
        this.unitPrice   = unitPrice;
        this.quantity    = quantity;
    }

    public double getSubtotal()             { return unitPrice * quantity; }
    public String getFormattedSubtotal()    { return String.format("R %.2f", getSubtotal()); }
    public String getFormattedUnitPrice()   { return String.format("R %.2f", unitPrice); }

    public int getId()                      { return id; }
    public void setId(int id)               { this.id = id; }
    public int getOrderId()                 { return orderId; }
    public void setOrderId(int o)           { this.orderId = o; }
    public int getProductId()               { return productId; }
    public void setProductId(int p)         { this.productId = p; }
    public String getProductName()          { return productName; }
    public void setProductName(String p)    { this.productName = p; }
    public double getUnitPrice()            { return unitPrice; }
    public void setUnitPrice(double u)      { this.unitPrice = u; }
    public int getQuantity()                { return quantity; }
    public void setQuantity(int q)          { this.quantity = q; }
}
