package com.ecommerce.ui;

import com.ecommerce.model.Product;
import com.ecommerce.service.ProductService;
import com.ecommerce.service.ShoppingCartService;
import com.ecommerce.service.AuthService;
import com.ecommerce.util.CartPersistence;

import com.formdev.flatlaf.FlatClientProperties;
import com.formdev.flatlaf.FlatLightLaf;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class ModernECommerceGUI extends JFrame {
    private ProductService productService;
    private ShoppingCartService cartService;
    
    private JTable productTable;
    private DefaultTableModel productTableModel;
    private JTable cartTable;
    private DefaultTableModel cartTableModel;
    
    private JLabel totalItemsLabel;
    private JLabel totalPriceLabel;
    private JLabel userLabel;
    private JTextField searchField;
    private JComboBox<String> categoryComboBox;
    private JTabbedPane tabbedPane;
    
    public ModernECommerceGUI() {
        productService = new ProductService();
        cartService = new ShoppingCartService();
        
        initializeUI();
        loadPreviousCart();
        refreshProducts();
        refreshCart();
    }
    
    private void initializeUI() {
        setTitle("E-Commerce - Store");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 800);
        setLocationRelativeTo(null);
        
        tabbedPane = new JTabbedPane();
        
        JPanel mainPanel = new JPanel(new BorderLayout());
        
        // Sidebar
        JPanel sidebar = createSidebar();
        mainPanel.add(sidebar, BorderLayout.WEST);
        
        // Content Area
        JPanel contentArea = createContentArea();
        mainPanel.add(contentArea, BorderLayout.CENTER);
        
        add(mainPanel);
        
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent windowEvent) {
                logoutAndSave();
                System.exit(0);
            }
        });
    }

    private JPanel createSidebar() {
        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setPreferredSize(new Dimension(250, getHeight()));
        sidebar.setBorder(new EmptyBorder(20, 20, 20, 20));
        sidebar.putClientProperty(FlatClientProperties.STYLE, "background: #2c3e50");

        // User Panel
        JPanel userPanel = new JPanel(new BorderLayout());
        userPanel.setOpaque(false);
        userPanel.setBorder(new EmptyBorder(10, 10, 20, 10));

        JLabel avatarLabel = new JLabel("U", SwingConstants.CENTER);
        avatarLabel.setFont(new Font("Segoe UI", Font.BOLD, 48));
        avatarLabel.setForeground(Color.WHITE);

        userLabel = new JLabel("", SwingConstants.CENTER);
        userLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        userLabel.setForeground(Color.WHITE);
        updateUserLabel();

        JButton logoutButton = new JButton("Logout");
        logoutButton.putClientProperty(FlatClientProperties.STYLE, "background: #e74c3c; foreground: #ffffff; borderWidth: 0; focusWidth: 0; margin: 8, 15, 8, 15");
        logoutButton.addActionListener(e -> logout());

        JPanel infoPanel = new JPanel(new GridLayout(2, 1, 0, 5));
        infoPanel.setOpaque(false);
        infoPanel.add(userLabel);
        
        JLabel statusLabel = new JLabel("Premium Member", SwingConstants.CENTER);
        statusLabel.setForeground(new Color(255, 255, 255, 180));
        infoPanel.add(statusLabel);

        userPanel.add(avatarLabel, BorderLayout.NORTH);
        userPanel.add(infoPanel, BorderLayout.CENTER);
        userPanel.add(logoutButton, BorderLayout.SOUTH);

        // Navigation
        JPanel navPanel = new JPanel(new GridLayout(5, 1, 0, 10));
        navPanel.setOpaque(false);
        navPanel.setBorder(new EmptyBorder(30, 0, 0, 0));

        String[] menuItems = {"Products", "Shopping Cart", "Profile"};
        for (int i = 0; i < menuItems.length; i++) {
            String item = menuItems[i];
            JButton menuButton = new JButton(item);
            menuButton.setHorizontalAlignment(SwingConstants.LEFT);
            menuButton.putClientProperty(FlatClientProperties.STYLE, "background: #2c3e50; hoverBackground: #34495e; pressedBackground: #2980b9; foreground: #ffffff; borderWidth: 0; focusWidth: 0; margin: 10, 20, 10, 20");
            
            final int tabIndex = i;
            menuButton.addActionListener(e -> {
                if (tabIndex < tabbedPane.getTabCount()) {
                    tabbedPane.setSelectedIndex(tabIndex);
                }
            });
            
            navPanel.add(menuButton);
        }

        sidebar.add(userPanel, BorderLayout.NORTH);
        sidebar.add(navPanel, BorderLayout.CENTER);

        return sidebar;
    }

    private JPanel createContentArea() {
        JPanel contentArea = new JPanel(new BorderLayout());
        contentArea.setBorder(new EmptyBorder(20, 20, 20, 20));

        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setBorder(new EmptyBorder(0, 0, 20, 0));
        
        JLabel titleLabel = new JLabel("Modern E-Commerce Store");
        titleLabel.putClientProperty(FlatClientProperties.STYLE, "font: bold +14; foreground: #2980b9");
        
        JLabel subtitleLabel = new JLabel("Discover amazing products at great prices");
        subtitleLabel.putClientProperty(FlatClientProperties.STYLE, "foreground: $Label.disabledForeground");

        JPanel titlePanel = new JPanel(new GridLayout(2, 1));
        titlePanel.add(titleLabel);
        titlePanel.add(subtitleLabel);
        header.add(titlePanel, BorderLayout.WEST);

        // Tabs
        tabbedPane.putClientProperty(FlatClientProperties.STYLE, "tabHeight: 40; showTabSeparators: true");
        
        tabbedPane.addTab("Products", createProductsPanel());
        tabbedPane.addTab("Shopping Cart", createCartPanel());
        tabbedPane.addTab("Profile", createProfilePanel());

        contentArea.add(header, BorderLayout.NORTH);
        contentArea.add(tabbedPane, BorderLayout.CENTER);

        return contentArea;
    }

    private JPanel createProductsPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 20));
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));

        // Search Panel
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 0));
        
        searchField = new JTextField(20);
        searchField.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Search products...");
        searchField.putClientProperty(FlatClientProperties.TEXT_FIELD_SHOW_CLEAR_BUTTON, true);
        
        categoryComboBox = new JComboBox<>(new String[]{"All", "Electronics", "Accessories"});
        
        JButton searchButton = new JButton("Search");
        searchButton.putClientProperty(FlatClientProperties.STYLE, "background: #2980b9; foreground: #ffffff; borderWidth: 0; focusWidth: 0; margin: 6, 15, 6, 15");
        searchButton.addActionListener(e -> filterProducts());
        
        JButton resetButton = new JButton("Reset");
        resetButton.addActionListener(e -> {
            searchField.setText("");
            categoryComboBox.setSelectedIndex(0);
            refreshProducts();
        });

        searchPanel.add(searchField);
        searchPanel.add(categoryComboBox);
        searchPanel.add(searchButton);
        searchPanel.add(resetButton);

        // Table
        productTableModel = new DefaultTableModel(new Object[]{"ID", "Name", "Price", "Category", "Action"}, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        productTable = new JTable(productTableModel);
        productTable.setRowHeight(35);
        
        // Handle double click for add to cart
        productTable.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2 && productTable.getSelectedRow() != -1) {
                    addToCartFromTable();
                }
            }
        });

        panel.add(searchPanel, BorderLayout.NORTH);
        panel.add(new JScrollPane(productTable), BorderLayout.CENTER);

        // Help text
        JLabel helpLabel = new JLabel("Double-click a product to add to cart");
        helpLabel.putClientProperty(FlatClientProperties.STYLE, "foreground: $Label.disabledForeground");
        panel.add(helpLabel, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel createCartPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 20));
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));

        cartTableModel = new DefaultTableModel(new Object[]{"Product", "Quantity", "Price", "Subtotal"}, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        cartTable = new JTable(cartTableModel);
        cartTable.setRowHeight(35);
        
        cartTable.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2 && cartTable.getSelectedRow() != -1) {
                    updateCartItemFromTable();
                }
            }
        });

        panel.add(new JScrollPane(cartTable), BorderLayout.CENTER);

        JPanel summaryPanel = new JPanel(new BorderLayout());
        
        JPanel totalsPanel = new JPanel(new GridLayout(2, 1, 0, 5));
        totalItemsLabel = new JLabel("Total Items: 0");
        totalItemsLabel.putClientProperty(FlatClientProperties.STYLE, "font: bold +2; foreground: #2980b9");
        totalPriceLabel = new JLabel("Total Price: ₹0.00");
        totalPriceLabel.putClientProperty(FlatClientProperties.STYLE, "font: bold +6; foreground: #27ae60");
        totalsPanel.add(totalItemsLabel);
        totalsPanel.add(totalPriceLabel);
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 0));
        JButton clearCartButton = new JButton("Clear Cart");
        clearCartButton.putClientProperty(FlatClientProperties.STYLE, "background: #e74c3c; foreground: #ffffff; borderWidth: 0; focusWidth: 0; margin: 8, 20, 8, 20");
        clearCartButton.addActionListener(e -> {
            if (JOptionPane.showConfirmDialog(this, "Clear the cart?", "Confirm", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                cartService.clearCart();
                refreshCart();
            }
        });
        
        JButton checkoutButton = new JButton("Checkout");
        checkoutButton.putClientProperty(FlatClientProperties.STYLE, "background: #27ae60; foreground: #ffffff; borderWidth: 0; focusWidth: 0; margin: 8, 20, 8, 20");
        checkoutButton.addActionListener(e -> performCheckout());
        
        buttonPanel.add(clearCartButton);
        buttonPanel.add(checkoutButton);

        JLabel helpLabel = new JLabel("Double-click an item to update quantity or remove");
        helpLabel.putClientProperty(FlatClientProperties.STYLE, "foreground: $Label.disabledForeground");

        JPanel bottomContainer = new JPanel(new BorderLayout());
        bottomContainer.add(helpLabel, BorderLayout.NORTH);
        bottomContainer.add(totalsPanel, BorderLayout.WEST);
        bottomContainer.add(buttonPanel, BorderLayout.EAST);

        summaryPanel.add(bottomContainer, BorderLayout.CENTER);
        panel.add(summaryPanel, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel createProfilePanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel titleLabel = new JLabel("User Profile", SwingConstants.CENTER);
        titleLabel.putClientProperty(FlatClientProperties.STYLE, "font: bold +8; foreground: #2980b9");
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        panel.add(titleLabel, gbc);
        
        gbc.gridwidth = 1;
        gbc.gridy = 1; panel.add(new JLabel("Username:"), gbc);
        JTextField usernameField = new JTextField(20);
        if (AuthService.getCurrentUser() != null) usernameField.setText(AuthService.getCurrentUser().getUsername());
        usernameField.setEditable(false);
        gbc.gridx = 1; panel.add(usernameField, gbc);

        gbc.gridx = 0; gbc.gridy = 2; panel.add(new JLabel("Email:"), gbc);
        JTextField emailField = new JTextField(20);
        if (AuthService.getCurrentUser() != null) emailField.setText(AuthService.getCurrentUser().getEmail());
        gbc.gridx = 1; panel.add(emailField, gbc);

        gbc.gridx = 0; gbc.gridy = 3; panel.add(new JLabel("Full Name:"), gbc);
        JTextField fullNameField = new JTextField(20);
        if (AuthService.getCurrentUser() != null) fullNameField.setText(AuthService.getCurrentUser().getFullName());
        gbc.gridx = 1; panel.add(fullNameField, gbc);

        gbc.gridx = 0; gbc.gridy = 4; panel.add(new JLabel("New Password:"), gbc);
        JPasswordField newPasswordField = new JPasswordField(20);
        newPasswordField.putClientProperty(FlatClientProperties.STYLE, "showRevealButton: true");
        gbc.gridx = 1; panel.add(newPasswordField, gbc);

        gbc.gridx = 0; gbc.gridy = 5; panel.add(new JLabel("Current Password:"), gbc);
        JPasswordField currentPasswordField = new JPasswordField(20);
        currentPasswordField.putClientProperty(FlatClientProperties.STYLE, "showRevealButton: true");
        gbc.gridx = 1; panel.add(currentPasswordField, gbc);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 0));
        JButton updateProfileBtn = new JButton("Update Profile");
        updateProfileBtn.putClientProperty(FlatClientProperties.STYLE, "background: #2980b9; foreground: #ffffff; borderWidth: 0; focusWidth: 0; margin: 8, 15, 8, 15");
        updateProfileBtn.addActionListener(e -> {
            if (AuthService.updateProfile(fullNameField.getText().trim(), emailField.getText().trim())) {
                updateUserLabel();
                showModernSuccess("Profile updated successfully!");
            }
        });
        
        JButton changePwdBtn = new JButton("Change Password");
        changePwdBtn.putClientProperty(FlatClientProperties.STYLE, "background: #27ae60; foreground: #ffffff; borderWidth: 0; focusWidth: 0; margin: 8, 15, 8, 15");
        changePwdBtn.addActionListener(e -> {
            if (AuthService.changePassword(new String(currentPasswordField.getPassword()), new String(newPasswordField.getPassword()))) {
                currentPasswordField.setText("");
                newPasswordField.setText("");
                showModernSuccess("Password changed successfully!");
            }
        });

        buttonPanel.add(updateProfileBtn);
        buttonPanel.add(changePwdBtn);
        
        gbc.gridx = 0; gbc.gridy = 6; gbc.gridwidth = 2;
        panel.add(buttonPanel, gbc);

        // Wrap in another panel to align top
        JPanel container = new JPanel(new BorderLayout());
        container.add(panel, BorderLayout.NORTH);
        return container;
    }

    private void refreshProducts() {
        productTableModel.setRowCount(0);
        for (Product product : productService.getAllProducts()) {
            productTableModel.addRow(new Object[]{
                product.getId(), product.getName(), String.format("₹%.2f", product.getPrice()), product.getCategory(), "Double-click to Add"
            });
        }
    }

    private void filterProducts() {
        String searchTerm = searchField.getText().trim();
        String selectedCategory = (String) categoryComboBox.getSelectedItem();
        List<Product> products;
        
        if (searchTerm.isEmpty() && "All".equals(selectedCategory)) {
            products = productService.getAllProducts();
        } else if (!searchTerm.isEmpty() && "All".equals(selectedCategory)) {
            products = productService.searchProducts(searchTerm);
        } else if (searchTerm.isEmpty() && !"All".equals(selectedCategory)) {
            products = productService.getProductsByCategory(selectedCategory);
        } else {
            products = productService.searchProducts(searchTerm).stream()
                    .filter(p -> p.getCategory().equals(selectedCategory)).toList();
        }
        
        productTableModel.setRowCount(0);
        for (Product product : products) {
            productTableModel.addRow(new Object[]{
                product.getId(), product.getName(), String.format("₹%.2f", product.getPrice()), product.getCategory(), "Double-click to Add"
            });
        }
    }

    private void refreshCart() {
        cartTableModel.setRowCount(0);
        for (var item : cartService.getCartItems()) {
            cartTableModel.addRow(new Object[]{
                item.getProduct().getName(), item.getQuantity(), String.format("₹%.2f", item.getProduct().getPrice()), String.format("₹%.2f", item.getSubtotal())
            });
        }
        totalItemsLabel.setText("Total Items: " + cartService.getTotalItems());
        totalPriceLabel.setText(String.format("Total Price: ₹%.2f", cartService.getTotalPrice()));
    }

    private void addToCartFromTable() {
        int row = productTable.getSelectedRow();
        int productId = (int) productTableModel.getValueAt(row, 0);
        Product product = productService.getAllProducts().stream().filter(p -> p.getId() == productId).findFirst().orElse(null);
        if (product != null) {
            String qtyStr = JOptionPane.showInputDialog(this, "Enter quantity for " + product.getName() + ":", "1");
            if (qtyStr != null && !qtyStr.trim().isEmpty()) {
                try {
                    int qty = Integer.parseInt(qtyStr.trim());
                    if (qty > 0) {
                        cartService.addToCart(product, qty);
                        refreshCart();
                        showModernSuccess("Added to cart!");
                    } else {
                        showModernError("Quantity must be positive");
                    }
                } catch (NumberFormatException ex) {
                    showModernError("Invalid quantity");
                }
            }
        }
    }

    private void updateCartItemFromTable() {
        int row = cartTable.getSelectedRow();
        String productName = (String) cartTableModel.getValueAt(row, 0);
        Product product = productService.getAllProducts().stream().filter(p -> p.getName().equals(productName)).findFirst().orElse(null);
        
        if (product != null) {
            Object[] options = {"Increase", "Decrease", "Remove", "Cancel"};
            int choice = JOptionPane.showOptionDialog(this, "Update " + productName, "Update Cart", JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE, null, options, options[0]);
            
            if (choice == 0) cartService.incrementQuantity(product);
            else if (choice == 1) cartService.decrementQuantity(product);
            else if (choice == 2) cartService.removeFromCart(product);
            refreshCart();
        }
    }

    private void loadPreviousCart() { CartPersistence.loadCart(cartService, productService); }

    private void performCheckout() {
        if (cartService.isEmpty()) { showModernError("Your cart is empty!"); return; }
        
        String address = JOptionPane.showInputDialog(this, "Enter your shipping address:", "Shipping Address", JOptionPane.PLAIN_MESSAGE);
        if (address == null || address.trim().isEmpty()) {
            showModernError("Checkout cancelled. Address is required.");
            return;
        }

        StringBuilder receipt = new StringBuilder("=== CHECKOUT RECEIPT ===\n\n");
        receipt.append("Shipping Address:\n").append(address.trim()).append("\n\n");
        
        for (var item : cartService.getCartItems()) {
            receipt.append(String.format("%s x%d = ₹%.2f\n", item.getProduct().getName(), item.getQuantity(), item.getSubtotal()));
        }
        receipt.append(String.format("\nTotal Items: %d\nTotal Price: ₹%.2f\n\nThank you!", cartService.getTotalItems(), cartService.getTotalPrice()));
        showModernSuccess(receipt.toString());
        cartService.clearCart();
        refreshCart();
        CartPersistence.saveCart(cartService);
    }

    private void updateUserLabel() {
        if (AuthService.isLoggedIn()) userLabel.setText("Welcome, " + AuthService.getCurrentUser().getUsername() + "!");
    }

    private void logout() {
        if (JOptionPane.showConfirmDialog(this, "Logout?", "Logout", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            logoutAndSave();
            dispose();
            SwingUtilities.invokeLater(() -> new ModernLoginFrame().setVisible(true));
        }
    }

    private void logoutAndSave() {
        CartPersistence.saveCart(cartService);
        AuthService.logout();
    }

    private void showModernSuccess(String msg) { JOptionPane.showMessageDialog(this, msg, "Success", JOptionPane.INFORMATION_MESSAGE); }
    private void showModernError(String msg) { JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE); }

    public static void main(String[] args) {
        FlatLightLaf.setup();
        UIManager.put( "Button.arc", 10 );
        UIManager.put( "Component.arc", 10 );
        UIManager.put( "ProgressBar.arc", 10 );
        UIManager.put( "TextComponent.arc", 10 );
        SwingUtilities.invokeLater(() -> new ModernECommerceGUI().setVisible(true));
    }
}
