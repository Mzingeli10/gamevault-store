package com.gamevault.logicLayer;

import com.gamevault.dataLayer.DatabaseHelper;
import com.gamevault.dataLayer.UserRepository;
import com.gamevault.models.User;

public class AuthService {

    private static AuthService instance;
    private static User currentUser;
    private final UserRepository userRepo = new UserRepository();

    private AuthService() {}

    public static AuthService getInstance() {
        if (instance == null) instance = new AuthService();
        return instance;
    }

    public static User getCurrentUser()         { return currentUser; }
    public static boolean isLoggedIn()          { return currentUser != null; }
    public static boolean isAdmin()             { return currentUser != null && currentUser.isAdmin(); }
    public static void logout()                 { currentUser = null; }

    public record LoginResult(boolean success, String message, User user) {}

    public LoginResult login(String username, String password) {
        if (username == null || username.isBlank())
            return new LoginResult(false, "Username is required.", null);
        if (password == null || password.isBlank())
            return new LoginResult(false, "Password is required.", null);

        String hash = DatabaseHelper.hashPassword(password);
        User user = userRepo.findByUsernameAndPassword(username.trim(), hash);

        if (user == null)
            return new LoginResult(false, "Invalid username or password.", null);

        currentUser = user;
        return new LoginResult(true, "Welcome back, " + user.getFullName() + "!", user);
    }

    public record RegisterResult(boolean success, String message) {}

    public RegisterResult register(String username, String email, String password,
                                   String confirmPassword, String fullName, String phone) {
        if (username == null || username.isBlank())   return new RegisterResult(false, "Username is required.");
        if (username.length() < 3)                    return new RegisterResult(false, "Username must be at least 3 characters.");
        if (email == null || !email.contains("@"))    return new RegisterResult(false, "Please enter a valid email address.");
        if (password == null || password.length() < 6) return new RegisterResult(false, "Password must be at least 6 characters.");
        if (!password.equals(confirmPassword))        return new RegisterResult(false, "Passwords do not match.");
        if (fullName == null || fullName.isBlank())   return new RegisterResult(false, "Full name is required.");

        if (userRepo.usernameExists(username.trim()))
            return new RegisterResult(false, "Username already taken. Please choose another.");
        if (userRepo.emailExists(email.trim()))
            return new RegisterResult(false, "An account with this email already exists.");

        User user = new User(
            username.trim(),
            email.trim(),
            DatabaseHelper.hashPassword(password),
            "CUSTOMER",
            fullName.trim(),
            phone != null ? phone.trim() : ""
        );

        int id = userRepo.add(user);
        if (id == -1) return new RegisterResult(false, "Registration failed. Please try again.");

        user.setId(id);
        currentUser = user;
        return new RegisterResult(true, "Account created! Welcome to GameVault, " + fullName + "!");
    }
}
