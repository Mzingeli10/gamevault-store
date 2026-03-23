package com.gamevault.models;

public class User {
    private int id;
    private String username;
    private String email;
    private String passwordHash;
    private String role; // ADMIN, CUSTOMER
    private String fullName;
    private String phone;
    private String createdAt;

    public User() {}

    public User(String username, String email, String passwordHash,
                String role, String fullName, String phone) {
        this.username     = username;
        this.email        = email;
        this.passwordHash = passwordHash;
        this.role         = role;
        this.fullName     = fullName;
        this.phone        = phone;
    }

    // Getters and setters
    public int getId()                       { return id; }
    public void setId(int id)               { this.id = id; }
    public String getUsername()             { return username; }
    public void setUsername(String u)       { this.username = u; }
    public String getEmail()                { return email; }
    public void setEmail(String e)          { this.email = e; }
    public String getPasswordHash()         { return passwordHash; }
    public void setPasswordHash(String p)   { this.passwordHash = p; }
    public String getRole()                 { return role; }
    public void setRole(String r)           { this.role = r; }
    public String getFullName()             { return fullName; }
    public void setFullName(String f)       { this.fullName = f; }
    public String getPhone()                { return phone; }
    public void setPhone(String p)          { this.phone = p; }
    public String getCreatedAt()            { return createdAt; }
    public void setCreatedAt(String c)      { this.createdAt = c; }

    public boolean isAdmin()                { return "ADMIN".equals(role); }

    @Override
    public String toString() { return fullName + " (" + username + ")"; }
}
