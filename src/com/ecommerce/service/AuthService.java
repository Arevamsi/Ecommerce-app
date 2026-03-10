package com.ecommerce.service;

import com.ecommerce.database.UserDAO;
import com.ecommerce.model.User;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Optional;

public class AuthService {
    private static User currentUser;
    private static UserDAO userDAO;
    
    static {
        userDAO = new UserDAO();
    }
    
    public static boolean register(String username, String email, String password, String fullName) {
        if (username == null || username.trim().isEmpty() ||
            email == null || email.trim().isEmpty() ||
            password == null || password.trim().isEmpty()) {
            return false;
        }
        
        if (userDAO.isUsernameExists(username)) {
            System.out.println("Username already exists!");
            return false;
        }
        
        if (userDAO.isEmailExists(email)) {
            System.out.println("Email already exists!");
            return false;
        }
        
        if (password.length() < 6) {
            System.out.println("Password must be at least 6 characters long!");
            return false;
        }
        
        String passwordHash = hashPassword(password);
        User user = new User(username, email, passwordHash, fullName);
        
        if (userDAO.createUser(user)) {
            System.out.println("User registered successfully!");
            return true;
        }
        
        return false;
    }
    
    public static boolean login(String username, String password) {
        if (username == null || username.trim().isEmpty() ||
            password == null || password.trim().isEmpty()) {
            return false;
        }
        
        Optional<User> userOpt = userDAO.getUserByUsername(username);
        
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            String inputPasswordHash = hashPassword(password);
            
            if (user.getPasswordHash().equals(inputPasswordHash)) {
                currentUser = user;
                System.out.println("Login successful! Welcome, " + user.getUsername());
                return true;
            }
        }
        
        System.out.println("Invalid username or password!");
        return false;
    }
    
    public static void logout() {
        if (currentUser != null) {
            System.out.println("Goodbye, " + currentUser.getUsername() + "!");
            currentUser = null;
        }
    }
    
    public static User getCurrentUser() {
        return currentUser;
    }
    
    public static boolean isLoggedIn() {
        return currentUser != null;
    }
    
    public static boolean updateProfile(String fullName, String email) {
        if (!isLoggedIn()) {
            return false;
        }
        
        if (email != null && !email.equals(currentUser.getEmail())) {
            if (userDAO.isEmailExists(email)) {
                System.out.println("Email already exists!");
                return false;
            }
        }
        
        currentUser.setFullName(fullName);
        if (email != null) {
            currentUser.setEmail(email);
        }
        
        if (userDAO.updateUser(currentUser)) {
            System.out.println("Profile updated successfully!");
            return true;
        }
        
        System.out.println("Failed to update profile!");
        return false;
    }
    
    public static boolean changePassword(String currentPassword, String newPassword) {
        if (!isLoggedIn()) {
            return false;
        }
        
        if (currentPassword == null || newPassword == null ||
            currentPassword.trim().isEmpty() || newPassword.trim().isEmpty()) {
            return false;
        }
        
        String currentPasswordHash = hashPassword(currentPassword);
        if (!currentUser.getPasswordHash().equals(currentPasswordHash)) {
            System.out.println("Current password is incorrect!");
            return false;
        }
        
        if (newPassword.length() < 6) {
            System.out.println("New password must be at least 6 characters long!");
            return false;
        }
        
        currentUser.setPasswordHash(hashPassword(newPassword));
        
        if (userDAO.updateUser(currentUser)) {
            System.out.println("Password changed successfully!");
            return true;
        }
        
        System.out.println("Failed to change password!");
        return false;
    }
    
    private static String hashPassword(String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hashedBytes = md.digest(password.getBytes());
            
            StringBuilder sb = new StringBuilder();
            for (byte b : hashedBytes) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            System.err.println("Error hashing password: " + e.getMessage());
            return password;
        }
    }
    
    public static boolean validateEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            return false;
        }
        
        String emailRegex = "^[a-zA-Z0-9_+&*-]+(?:\\.[a-zA-Z0-9_+&*-]+)*@(?:[a-zA-Z0-9-]+\\.)+[a-zA-Z]{2,7}$";
        return email.matches(emailRegex);
    }
    
    public static boolean validateUsername(String username) {
        if (username == null || username.trim().isEmpty()) {
            return false;
        }
        
        if (username.length() < 3 || username.length() > 20) {
            return false;
        }
        
        return username.matches("^[a-zA-Z0-9_]+$");
    }
}
