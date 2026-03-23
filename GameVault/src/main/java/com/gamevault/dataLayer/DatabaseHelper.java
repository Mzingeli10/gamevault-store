package com.gamevault.dataLayer;

import java.sql.*;

public class DatabaseHelper {

    private static final String DB_PATH = "GameVault.db";
    public static final String CONNECTION_STRING = "jdbc:sqlite:" + DB_PATH;

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(CONNECTION_STRING);
    }

    public static void initialise() {
        try (Connection conn = getConnection(); Statement stmt = conn.createStatement()) {

            stmt.executeUpdate("""
                CREATE TABLE IF NOT EXISTS Users (
                    id           INTEGER PRIMARY KEY AUTOINCREMENT,
                    username     TEXT NOT NULL UNIQUE,
                    email        TEXT NOT NULL UNIQUE,
                    passwordHash TEXT NOT NULL,
                    role         TEXT NOT NULL DEFAULT 'CUSTOMER',
                    fullName     TEXT NOT NULL,
                    phone        TEXT,
                    createdAt    TEXT DEFAULT (datetime('now'))
                )""");

            stmt.executeUpdate("""
                CREATE TABLE IF NOT EXISTS Products (
                    id          INTEGER PRIMARY KEY AUTOINCREMENT,
                    name        TEXT NOT NULL,
                    description TEXT,
                    category    TEXT NOT NULL,
                    platform    TEXT NOT NULL DEFAULT 'PC',
                    genre       TEXT DEFAULT 'OTHER',
                    price       REAL NOT NULL,
                    stock       INTEGER NOT NULL DEFAULT 0,
                    publisher   TEXT,
                    releaseYear TEXT,
                    rating      REAL DEFAULT 0.0,
                    featured    INTEGER DEFAULT 0
                )""");

            stmt.executeUpdate("""
                CREATE TABLE IF NOT EXISTS Orders (
                    id        INTEGER PRIMARY KEY AUTOINCREMENT,
                    userId    INTEGER NOT NULL,
                    status    TEXT NOT NULL DEFAULT 'PENDING',
                    total     REAL NOT NULL DEFAULT 0,
                    createdAt TEXT DEFAULT (datetime('now')),
                    FOREIGN KEY (userId) REFERENCES Users(id)
                )""");

            stmt.executeUpdate("""
                CREATE TABLE IF NOT EXISTS OrderItems (
                    id          INTEGER PRIMARY KEY AUTOINCREMENT,
                    orderId     INTEGER NOT NULL,
                    productId   INTEGER NOT NULL,
                    productName TEXT NOT NULL,
                    unitPrice   REAL NOT NULL,
                    quantity    INTEGER NOT NULL,
                    FOREIGN KEY (orderId) REFERENCES Orders(id) ON DELETE CASCADE,
                    FOREIGN KEY (productId) REFERENCES Products(id)
                )""");

            seedData(conn);

        } catch (SQLException e) {
            System.err.println("DB init error: " + e.getMessage());
        }
    }

    private static void seedData(Connection conn) throws SQLException {
        Statement check = conn.createStatement();
        ResultSet rs = check.executeQuery("SELECT COUNT(*) FROM Users");
        if (rs.getInt(1) > 0) return;

        // Seed admin
        PreparedStatement ps = conn.prepareStatement("""
            INSERT INTO Users (username, email, passwordHash, role, fullName, phone)
            VALUES (?, ?, ?, ?, ?, ?)""");

        ps.setString(1, "admin");
        ps.setString(2, "admin@gamevault.co.za");
        ps.setString(3, hashPassword("admin123"));
        ps.setString(4, "ADMIN");
        ps.setString(5, "Admin User");
        ps.setString(6, "011 000 0000");
        ps.executeUpdate();

        // Seed demo customer
        ps.setString(1, "mzingeli");
        ps.setString(2, "mzingeli@gamevault.co.za");
        ps.setString(3, hashPassword("pass123"));
        ps.setString(4, "CUSTOMER");
        ps.setString(5, "Mzingeli Ncube");
        ps.setString(6, "083 111 2222");
        ps.executeUpdate();

        // Seed products
        String productSql = """
            INSERT INTO Products (name, description, category, platform, genre,
                                  price, stock, publisher, releaseYear, rating, featured)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)""";
        PreparedStatement pp = conn.prepareStatement(productSql);

        Object[][] products = {
            {"Cyberpunk 2077",        "Open-world RPG set in Night City",             "GAME",       "PC",    "RPG",        599.99, 45, "CD Projekt Red",   "2020", 4.5, 1},
            {"Elden Ring",            "Challenging open-world action RPG",             "GAME",       "PC",    "RPG",        799.99, 30, "FromSoftware",     "2022", 4.9, 1},
            {"FIFA 24",               "The latest football simulation",                "GAME",       "PC",    "SPORTS",     699.99, 60, "EA Sports",        "2023", 3.8, 0},
            {"Call of Duty MW3",      "Fast-paced military FPS",                       "GAME",       "PC",    "FPS",        749.99, 25, "Activision",       "2023", 4.0, 1},
            {"Hogwarts Legacy",       "Explore the wizarding world",                   "GAME",       "PC",    "RPG",        649.99, 40, "WB Games",         "2023", 4.7, 1},
            {"Spider-Man 2",          "Web-slinging action adventure",                 "GAME",       "PS5",   "ACTION",     899.99, 20, "Insomniac Games",  "2023", 4.8, 1},
            {"Forza Horizon 5",       "Open-world racing in Mexico",                   "GAME",       "XBOX",  "SPORTS",     599.99, 35, "Playground Games", "2021", 4.8, 0},
            {"Zelda: TotK",           "Epic adventure across Hyrule",                  "GAME",       "NINTENDO","RPG",      799.99, 15, "Nintendo",         "2023", 4.9, 1},
            {"Xbox Elite Controller","Professional wireless controller Series 2",      "CONTROLLER", "XBOX",  "OTHER",     2199.99, 18, "Microsoft",       "2019", 4.7, 1},
            {"PS5 DualSense",         "Haptic feedback wireless controller",           "CONTROLLER", "PS5",   "OTHER",     1299.99, 22, "Sony",            "2020", 4.6, 0},
            {"Logitech G Pro X",      "Professional gaming headset with mic",          "HEADSET",    "PC",    "OTHER",     1899.99, 14, "Logitech",        "2022", 4.5, 1},
            {"SteelSeries Arctis 7",  "Wireless lossless gaming headset",              "HEADSET",    "PC",    "OTHER",     2499.99, 8,  "SteelSeries",     "2023", 4.6, 0},
            {"Razer Huntsman V2",     "Optical gaming keyboard",                       "KEYBOARD",   "PC",    "OTHER",     2999.99, 12, "Razer",           "2021", 4.4, 1},
            {"Logitech G502 X",       "High-performance gaming mouse",                 "MOUSE",      "PC",    "OTHER",      899.99, 30, "Logitech",        "2022", 4.7, 0},
            {"Samsung 27\" Curved",   "165Hz 1ms curved gaming monitor",               "MONITOR",    "PC",    "OTHER",     6999.99, 6,  "Samsung",         "2023", 4.8, 1},
            {"Secretlab Titan Evo",   "Premium gaming chair with lumbar support",      "CHAIR",      "ALL",   "OTHER",     8999.99, 4,  "Secretlab",       "2023", 4.9, 1},
            {"Mortal Kombat 1",       "Legendary fighting game rebooted",              "GAME",       "PC",    "ACTION",     599.99, 28, "NetherRealm",     "2023", 4.3, 0},
            {"Starfield",             "Bethesda's epic space RPG",                     "GAME",       "PC",    "RPG",        749.99, 33, "Bethesda",        "2023", 4.1, 1},
        };

        for (Object[] p : products) {
            pp.setString(1, (String) p[0]);
            pp.setString(2, (String) p[1]);
            pp.setString(3, (String) p[2]);
            pp.setString(4, (String) p[3]);
            pp.setString(5, (String) p[4]);
            pp.setDouble(6, (Double)  p[5]);
            pp.setInt(7,    (Integer) p[6]);
            pp.setString(8, (String) p[7]);
            pp.setString(9, (String) p[8]);
            pp.setDouble(10,(Double)  p[9]);
            pp.setInt(11,   (Integer) p[10]);
            pp.executeUpdate();
        }

    }

    public static String hashPassword(String password) {
        // Simple hash for demo — use BCrypt in production
        try {
            java.security.MessageDigest md = java.security.MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(password.getBytes());
            StringBuilder sb = new StringBuilder();
            for (byte b : hash) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (Exception e) {
            return password;
        }
    }
}
