package com.ecommerce.ui;

import com.ecommerce.database.DatabaseConnection;
import com.ecommerce.service.AuthService;
import com.formdev.flatlaf.FlatClientProperties;
import com.formdev.flatlaf.FlatLightLaf;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionEvent;

public class ModernLoginFrame extends JFrame {
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JTextField emailField;
    private JTextField fullNameField;
    
    private JPanel loginPanel;
    private JPanel registerPanel;
    private CardLayout cardLayout;
    private JPanel mainPanel;
    
    // Modern colors
    private static final Color PRIMARY_COLOR = new Color(41, 128, 185);
    private static final Color ACCENT_COLOR = new Color(231, 76, 60);
    private static final Color SUCCESS_COLOR = new Color(39, 174, 96);
    
    public ModernLoginFrame() {
        setTitle("E-Commerce - Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(450, 550);
        setLocationRelativeTo(null);
        setResizable(false);
        
        initializeUI();
    }
    
    private void initializeUI() {
        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);
        
        loginPanel = createLoginPanel();
        registerPanel = createRegisterPanel();
        
        mainPanel.add(loginPanel, "login");
        mainPanel.add(registerPanel, "register");
        
        add(mainPanel);
    }
    
    private JPanel createLoginPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(new EmptyBorder(20, 40, 20, 40));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0;
        
        // Title section
        JLabel titleLabel = new JLabel("Welcome Back", SwingConstants.CENTER);
        titleLabel.putClientProperty(FlatClientProperties.STYLE, "font: bold +10");
        gbc.gridy = 0;
        panel.add(titleLabel, gbc);
        
        JLabel subtitleLabel = new JLabel("Login to your account", SwingConstants.CENTER);
        subtitleLabel.putClientProperty(FlatClientProperties.STYLE, "foreground: $Label.disabledForeground");
        gbc.gridy = 1;
        gbc.insets = new Insets(0, 10, 30, 10);
        panel.add(subtitleLabel, gbc);
        
        gbc.insets = new Insets(10, 10, 5, 10);
        
        // Form fields
        usernameField = new JTextField();
        usernameField.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Username");
        usernameField.putClientProperty(FlatClientProperties.TEXT_FIELD_SHOW_CLEAR_BUTTON, true);
        gbc.gridy = 2;
        panel.add(usernameField, gbc);
        
        passwordField = new JPasswordField();
        passwordField.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Password");
        passwordField.putClientProperty(FlatClientProperties.STYLE, "showRevealButton: true");
        gbc.gridy = 3;
        panel.add(passwordField, gbc);
        
        gbc.insets = new Insets(20, 10, 10, 10);
        
        // Buttons
        JButton loginButton = new JButton("Sign In");
        loginButton.putClientProperty(FlatClientProperties.STYLE, "background: #2980b9; foreground: #ffffff; font: bold; margin: 8, 20, 8, 20; borderWidth: 0; focusWidth: 0;");
        loginButton.addActionListener(e -> performLogin());
        gbc.gridy = 4;
        panel.add(loginButton, gbc);
        
        JButton registerButton = new JButton("Register New User");
        registerButton.putClientProperty(FlatClientProperties.STYLE, "background: #e74c3c; foreground: #ffffff; font: bold; margin: 8, 20, 8, 20; borderWidth: 0; focusWidth: 0;");
        registerButton.addActionListener(e -> cardLayout.show(mainPanel, "register"));
        gbc.gridy = 5;
        panel.add(registerButton, gbc);
        
        return panel;
    }
    
    private JPanel createRegisterPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(new EmptyBorder(20, 40, 20, 40));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0;
        
        // Title section
        JLabel titleLabel = new JLabel("Create Account", SwingConstants.CENTER);
        titleLabel.putClientProperty(FlatClientProperties.STYLE, "font: bold +10");
        gbc.gridy = 0;
        panel.add(titleLabel, gbc);
        
        JLabel subtitleLabel = new JLabel("Join our shopping community", SwingConstants.CENTER);
        subtitleLabel.putClientProperty(FlatClientProperties.STYLE, "foreground: $Label.disabledForeground");
        gbc.gridy = 1;
        gbc.insets = new Insets(0, 10, 20, 10);
        panel.add(subtitleLabel, gbc);
        
        gbc.insets = new Insets(5, 10, 5, 10);
        
        // Form fields
        JTextField regUsernameField = new JTextField();
        regUsernameField.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Username");
        gbc.gridy = 2;
        panel.add(regUsernameField, gbc);
        
        emailField = new JTextField();
        emailField.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Email");
        gbc.gridy = 3;
        panel.add(emailField, gbc);
        
        fullNameField = new JTextField();
        fullNameField.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Full Name");
        gbc.gridy = 4;
        panel.add(fullNameField, gbc);
        
        JPasswordField regPasswordField = new JPasswordField();
        regPasswordField.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Password");
        regPasswordField.putClientProperty(FlatClientProperties.STYLE, "showRevealButton: true");
        gbc.gridy = 5;
        panel.add(regPasswordField, gbc);
        
        JPasswordField confirmPasswordField = new JPasswordField();
        confirmPasswordField.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Confirm Password");
        confirmPasswordField.putClientProperty(FlatClientProperties.STYLE, "showRevealButton: true");
        gbc.gridy = 6;
        panel.add(confirmPasswordField, gbc);
        
        gbc.insets = new Insets(20, 10, 10, 10);
        
        // Buttons
        JButton registerButton = new JButton("Sign Up");
        registerButton.putClientProperty(FlatClientProperties.STYLE, "background: #27ae60; foreground: #ffffff; font: bold; margin: 8, 20, 8, 20; borderWidth: 0; focusWidth: 0;");
        registerButton.addActionListener(e -> {
            String username = regUsernameField.getText().trim();
            String email = emailField.getText().trim();
            String fullName = fullNameField.getText().trim();
            String password = new String(regPasswordField.getPassword());
            String confirmPassword = new String(confirmPasswordField.getPassword());
            
            if (!password.equals(confirmPassword)) {
                showModernError("Passwords do not match!");
                return;
            }
            
            if (AuthService.register(username, email, password, fullName)) {
                showModernSuccess("Registration successful! Please login.");
                cardLayout.show(mainPanel, "login");
                usernameField.setText(username);
            } else {
                showModernError("Registration failed! Please check your input.");
            }
        });
        gbc.gridy = 7;
        panel.add(registerButton, gbc);
        
        JButton backButton = new JButton("Cancel");
        backButton.putClientProperty(FlatClientProperties.STYLE, "font: bold; margin: 8, 20, 8, 20;");
        backButton.addActionListener(e -> cardLayout.show(mainPanel, "login"));
        gbc.gridy = 8;
        panel.add(backButton, gbc);
        
        return panel;
    }
    
    private void performLogin() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());
        
        if (username.isEmpty() || password.isEmpty()) {
            showModernError("Please enter username and password!");
            return;
        }
        
        if (AuthService.login(username, password)) {
            showModernSuccess("Login successful!");
            
            dispose();
            SwingUtilities.invokeLater(() -> {
                new ModernECommerceGUI().setVisible(true);
            });
        } else {
            showModernError("Invalid username or password!");
            passwordField.setText("");
        }
    }
    
    private void showModernSuccess(String message) {
        JOptionPane.showMessageDialog(this, message, "Success", JOptionPane.INFORMATION_MESSAGE);
    }
    
    private void showModernError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }
    
    public static void main(String[] args) {
        FlatLightLaf.setup();
        UIManager.put( "Button.arc", 10 );
        UIManager.put( "Component.arc", 10 );
        UIManager.put( "ProgressBar.arc", 10 );
        UIManager.put( "TextComponent.arc", 10 );
        
        SwingUtilities.invokeLater(() -> {
            try {
                if (!DatabaseConnection.testConnection()) {
                    JOptionPane.showMessageDialog(null, 
                        "Failed to connect to database!\n" +
                        "Please ensure MySQL is running and database 'ecommerce_db' exists.\n" +
                        "Check DatabaseConnection.java for connection settings.", 
                        "Database Error", JOptionPane.ERROR_MESSAGE);
                    System.exit(1);
                }
                
                DatabaseConnection.initializeDatabase();
                
                new ModernLoginFrame().setVisible(true);
            } catch (Exception e) {
                JOptionPane.showMessageDialog(null, 
                    "Error initializing application: " + e.getMessage(), 
                    "Initialization Error", JOptionPane.ERROR_MESSAGE);
                System.exit(1);
            }
        });
    }
}
