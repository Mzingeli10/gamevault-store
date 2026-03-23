package com.gamevault.models;

public class Product {
    private int id;
    private String name;
    private String description;
    private String category;   // GAME, CONTROLLER, HEADSET, KEYBOARD, MOUSE, MONITOR, CHAIR, OTHER
    private String platform;   // PC, PS5, XBOX, NINTENDO, ALL
    private String genre;      // ACTION, RPG, SPORTS, STRATEGY, FPS, HORROR, SIMULATION, OTHER
    private double price;
    private int stock;
    private String publisher;
    private String releaseYear;
    private double rating;     // 0.0 - 5.0
    private boolean featured;

    public Product() {}

    // OOP computed properties
    public boolean isInStock()      { return stock > 0; }
    public boolean isLowStock()     { return stock > 0 && stock <= 5; }
    public String getStockStatus()  {
        if (stock == 0)    return "Out of Stock";
        if (stock <= 5)    return "Low Stock (" + stock + ")";
        return "In Stock (" + stock + ")";
    }
    public String getFormattedPrice() { return String.format("R %.2f", price); }
    public String getRatingStars() {
        int stars = (int) Math.round(rating);
        return "★".repeat(stars) + "☆".repeat(5 - stars);
    }

    // Getters and setters
    public int getId()                      { return id; }
    public void setId(int id)               { this.id = id; }
    public String getName()                 { return name; }
    public void setName(String n)           { this.name = n; }
    public String getDescription()          { return description; }
    public void setDescription(String d)    { this.description = d; }
    public String getCategory()             { return category; }
    public void setCategory(String c)       { this.category = c; }
    public String getPlatform()             { return platform; }
    public void setPlatform(String p)       { this.platform = p; }
    public String getGenre()                { return genre; }
    public void setGenre(String g)          { this.genre = g; }
    public double getPrice()                { return price; }
    public void setPrice(double p)          { this.price = p; }
    public int getStock()                   { return stock; }
    public void setStock(int s)             { this.stock = s; }
    public String getPublisher()            { return publisher; }
    public void setPublisher(String p)      { this.publisher = p; }
    public String getReleaseYear()          { return releaseYear; }
    public void setReleaseYear(String r)    { this.releaseYear = r; }
    public double getRating()               { return rating; }
    public void setRating(double r)         { this.rating = r; }
    public boolean isFeatured()             { return featured; }
    public void setFeatured(boolean f)      { this.featured = f; }

    @Override
    public String toString() { return name + " - " + getFormattedPrice(); }
}
