package com.ecommerce.ui;

import com.ecommerce.model.Product;
import com.ecommerce.service.ProductService;
import com.ecommerce.service.ShoppingCartService;
import com.ecommerce.service.AuthService;
import com.ecommerce.util.CartPersistence;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

public class ECommerceGUI extends JFrame {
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
    
    public ECommerceGUI() {
        productService = new ProductService();
        cartService = new ShoppingCartService();
        
        initializeUI();
        loadPreviousCart();
        refreshProducts();
        refreshCart();
    }
    
    private void initializeUI() {
        setTitle("E-Commerce Shopping Application");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 800);
        setLocationRelativeTo(null);
        
        // Create user info panel
        JPanel userPanel = createUserPanel();
        
        JTabbedPane tabbedPane = new JTabbedPane();
        
        JPanel productsPanel = createProductsPanel();
        JPanel cartPanel = createCartPanel();
        JPanel profilePanel = createProfilePanel();
        
        tabbedPane.addTab("Products", productsPanel);
        tabbedPane.addTab("Shopping Cart", cartPanel);
        tabbedPane.addTab("Profile", profilePanel);
        
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.add(userPanel, BorderLayout.NORTH);
        mainPanel.add(tabbedPane, BorderLayout.CENTER);
        
        add(mainPanel);
        
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent windowEvent) {
                logoutAndSave();
                System.exit(0);
            }
        });
    }
    
    private JPanel createProductsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));
        
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        
        searchField = new JTextField(20);
        searchField.setToolTipText("Search products by name or category");
        
        String[] categories = {"All", "Electronics", "Accessories"};
        categoryComboBox = new JComboBox<>(categories);
        
        JButton searchButton = new JButton("Search");
        searchButton.addActionListener(e -> filterProducts());
        
        JButton resetButton = new JButton("Reset");
        resetButton.addActionListener(e -> {
            searchField.setText("");
            categoryComboBox.setSelectedIndex(0);
            refreshProducts();
        });
        
        searchPanel.add(new JLabel("Search:"));
        searchPanel.add(searchField);
        searchPanel.add(new JLabel("Category:"));
        searchPanel.add(categoryComboBox);
        searchPanel.add(searchButton);
        searchPanel.add(resetButton);
        
        productTableModel = new DefaultTableModel(new Object[]{"ID", "Name", "Price", "Category", "Action"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 4;
            }
        };
        
        productTable = new JTable(productTableModel);
        productTable.setRowHeight(25);
        productTable.getColumnModel().getColumn(4).setCellEditor(new ButtonEditor(new JCheckBox()));
        
        JScrollPane scrollPane = new JScrollPane(productTable);
        scrollPane.setPreferredSize(new Dimension(800, 400));
        
        panel.add(searchPanel, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        return panel;
    }
    
    private JPanel createCartPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));
        
        cartTableModel = new DefaultTableModel(new Object[]{"Product", "Quantity", "Price", "Subtotal", "Actions"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 4;
            }
        };
        
        cartTable = new JTable(cartTableModel);
        cartTable.setRowHeight(25);
        cartTable.getColumnModel().getColumn(4).setCellEditor(new CartButtonEditor(new JCheckBox()));
        
        JScrollPane scrollPane = new JScrollPane(cartTable);
        scrollPane.setPreferredSize(new Dimension(800, 400));
        
        JPanel summaryPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        totalItemsLabel = new JLabel("Total Items: 0");
        totalPriceLabel = new JLabel("Total Price: ₹0.00");
        
        JButton clearCartButton = new JButton("Clear Cart");
        clearCartButton.addActionListener(e -> {
            int result = JOptionPane.showConfirmDialog(this, 
                "Are you sure you want to clear the cart?", 
                "Clear Cart", 
                JOptionPane.YES_NO_OPTION);
            if (result == JOptionPane.YES_OPTION) {
                cartService.clearCart();
                refreshCart();
            }
        });
        
        JButton checkoutButton = new JButton("Checkout");
        checkoutButton.addActionListener(e -> performCheckout());
        
        summaryPanel.add(totalItemsLabel);
        summaryPanel.add(totalPriceLabel);
        summaryPanel.add(clearCartButton);
        summaryPanel.add(checkoutButton);
        
        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(summaryPanel, BorderLayout.SOUTH);
        
        return panel;
    }
    
    private JPanel createUserPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        panel.setBorder(new EmptyBorder(5, 5, 5, 5));
        
        userLabel = new JLabel();
        updateUserLabel();
        
        JButton logoutButton = new JButton("Logout");
        logoutButton.addActionListener(e -> logout());
        
        panel.add(userLabel);
        panel.add(logoutButton);
        
        return panel;
    }
    
    private JPanel createProfilePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));
        
        JLabel titleLabel = new JLabel("User Profile", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 20));
        panel.add(titleLabel, BorderLayout.NORTH);
        
        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(new JLabel("Username:"), gbc);
        gbc.gridx = 1;
        JTextField usernameField = new JTextField(20);
        if (AuthService.getCurrentUser() != null) {
            usernameField.setText(AuthService.getCurrentUser().getUsername());
        }
        usernameField.setEditable(false);
        formPanel.add(usernameField, gbc);
        
        gbc.gridx = 0; gbc.gridy = 1;
        formPanel.add(new JLabel("Email:"), gbc);
        gbc.gridx = 1;
        JTextField emailField = new JTextField(20);
        if (AuthService.getCurrentUser() != null) {
            emailField.setText(AuthService.getCurrentUser().getEmail());
        }
        formPanel.add(emailField, gbc);
        
        gbc.gridx = 0; gbc.gridy = 2;
        formPanel.add(new JLabel("Full Name:"), gbc);
        gbc.gridx = 1;
        JTextField fullNameField = new JTextField(20);
        if (AuthService.getCurrentUser() != null) {
            fullNameField.setText(AuthService.getCurrentUser().getFullName());
        }
        formPanel.add(fullNameField, gbc);
        
        gbc.gridx = 0; gbc.gridy = 3;
        formPanel.add(new JLabel("New Password:"), gbc);
        gbc.gridx = 1;
        JPasswordField newPasswordField = new JPasswordField(20);
        formPanel.add(newPasswordField, gbc);
        
        gbc.gridx = 0; gbc.gridy = 4;
        formPanel.add(new JLabel("Current Password:"), gbc);
        gbc.gridx = 1;
        JPasswordField currentPasswordField = new JPasswordField(20);
        formPanel.add(currentPasswordField, gbc);
        
        panel.add(formPanel, BorderLayout.CENTER);
        
        JPanel buttonPanel = new JPanel(new FlowLayout());
        
        JButton updateProfileButton = new JButton("Update Profile");
        updateProfileButton.addActionListener(e -> {
            String email = emailField.getText().trim();
            String fullName = fullNameField.getText().trim();
            
            if (AuthService.updateProfile(fullName, email)) {
                updateUserLabel();
                JOptionPane.showMessageDialog(this, "Profile updated successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            }
        });
        buttonPanel.add(updateProfileButton);
        
        JButton changePasswordButton = new JButton("Change Password");
        changePasswordButton.addActionListener(e -> {
            String currentPassword = new String(currentPasswordField.getPassword());
            String newPassword = new String(newPasswordField.getPassword());
            
            if (AuthService.changePassword(currentPassword, newPassword)) {
                currentPasswordField.setText("");
                newPasswordField.setText("");
                JOptionPane.showMessageDialog(this, "Password changed successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            }
        });
        buttonPanel.add(changePasswordButton);
        
        panel.add(buttonPanel, BorderLayout.SOUTH);
        
        return panel;
    }
    
    private void updateUserLabel() {
        if (AuthService.isLoggedIn()) {
            userLabel.setText("Welcome, " + AuthService.getCurrentUser().getUsername() + "!");
        }
    }
    
    private void logout() {
        int result = JOptionPane.showConfirmDialog(this, 
            "Are you sure you want to logout?", 
            "Logout", 
            JOptionPane.YES_NO_OPTION);
        
        if (result == JOptionPane.YES_OPTION) {
            logoutAndSave();
            dispose();
            SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
        }
    }
    
    private void logoutAndSave() {
        CartPersistence.saveCart(cartService);
        AuthService.logout();
    }
    
    private void refreshProducts() {
        productTableModel.setRowCount(0);
        List<Product> products = productService.getAllProducts();
        
        for (Product product : products) {
            Object[] row = {
                product.getId(),
                product.getName(),
                String.format("₹%.2f", product.getPrice()),
                product.getCategory(),
                "Add to Cart"
            };
            productTableModel.addRow(row);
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
                    .filter(p -> p.getCategory().equals(selectedCategory))
                    .toList();
        }
        
        productTableModel.setRowCount(0);
        for (Product product : products) {
            Object[] row = {
                product.getId(),
                product.getName(),
                String.format("₹%.2f", product.getPrice()),
                product.getCategory(),
                "Add to Cart"
            };
            productTableModel.addRow(row);
        }
    }
    
    private void refreshCart() {
        cartTableModel.setRowCount(0);
        
        for (var item : cartService.getCartItems()) {
            Object[] row = {
                item.getProduct().getName(),
                item.getQuantity(),
                String.format("₹%.2f", item.getProduct().getPrice()),
                String.format("₹%.2f", item.getSubtotal()),
                "Update"
            };
            cartTableModel.addRow(row);
        }
        
        totalItemsLabel.setText("Total Items: " + cartService.getTotalItems());
        totalPriceLabel.setText(String.format("Total Price: ₹%.2f", cartService.getTotalPrice()));
    }
    
    private void loadPreviousCart() {
        CartPersistence.loadCart(cartService, productService);
    }
    
    private void performCheckout() {
        if (cartService.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Your cart is empty!", "Checkout", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        
        StringBuilder receipt = new StringBuilder();
        receipt.append("=== CHECKOUT RECEIPT ===\n\n");
        
        for (var item : cartService.getCartItems()) {
            receipt.append(String.format("%s x%d = ₹%.2f\n", 
                item.getProduct().getName(), 
                item.getQuantity(), 
                item.getSubtotal()));
        }
        
        receipt.append("\n");
        receipt.append(String.format("Total Items: %d\n", cartService.getTotalItems()));
        receipt.append(String.format("Total Price: ₹%.2f\n", cartService.getTotalPrice()));
        receipt.append("\nThank you for your purchase!");
        
        JOptionPane.showMessageDialog(this, receipt.toString(), "Checkout Complete", JOptionPane.INFORMATION_MESSAGE);
        
        cartService.clearCart();
        refreshCart();
        CartPersistence.saveCart(cartService);
    }
    
    class ButtonEditor extends DefaultCellEditor {
        private JButton button;
        private String label;
        private boolean isPushed;
        private int currentRow;
        
        public ButtonEditor(JCheckBox checkBox) {
            super(checkBox);
            button = new JButton();
            button.setOpaque(true);
            button.addActionListener(e -> fireEditingStopped());
        }
        
        @Override
        public Component getTableCellEditorComponent(JTable table, Object value, boolean isSelected, int row, int column) {
            label = (value == null) ? "" : value.toString();
            button.setText(label);
            isPushed = true;
            currentRow = row;
            return button;
        }
        
        @Override
        public Object getCellEditorValue() {
            if (isPushed) {
                int productId = (int) productTableModel.getValueAt(currentRow, 0);
                String productName = (String) productTableModel.getValueAt(currentRow, 1);
                double productPrice = Double.parseDouble(((String) productTableModel.getValueAt(currentRow, 2)).replace("₹", "").replace(",", ""));
                String productCategory = (String) productTableModel.getValueAt(currentRow, 3);
                
                Product product = new Product(productId, productName, productPrice, productCategory);
                
                String quantityStr = JOptionPane.showInputDialog(ECommerceGUI.this, 
                    "Enter quantity:", "Add to Cart", JOptionPane.QUESTION_MESSAGE);
                
                if (quantityStr != null && !quantityStr.trim().isEmpty()) {
                    try {
                        int quantity = Integer.parseInt(quantityStr.trim());
                        if (quantity > 0) {
                            cartService.addToCart(product, quantity);
                            refreshCart();
                            JOptionPane.showMessageDialog(ECommerceGUI.this, 
                                "Item added to cart!", "Success", JOptionPane.INFORMATION_MESSAGE);
                        } else {
                            JOptionPane.showMessageDialog(ECommerceGUI.this, 
                                "Quantity must be positive!", "Error", JOptionPane.ERROR_MESSAGE);
                        }
                    } catch (NumberFormatException ex) {
                        JOptionPane.showMessageDialog(ECommerceGUI.this, 
                            "Invalid quantity!", "Error", JOptionPane.ERROR_MESSAGE);
                    }
                }
            }
            isPushed = false;
            return label;
        }
    }
    
    class CartButtonEditor extends DefaultCellEditor {
        private JButton button;
        private String label;
        private boolean isPushed;
        private int currentRow;
        
        public CartButtonEditor(JCheckBox checkBox) {
            super(checkBox);
            button = new JButton();
            button.setOpaque(true);
            button.addActionListener(e -> fireEditingStopped());
        }
        
        @Override
        public Component getTableCellEditorComponent(JTable table, Object value, boolean isSelected, int row, int column) {
            label = (value == null) ? "" : value.toString();
            button.setText(label);
            isPushed = true;
            currentRow = row;
            return button;
        }
        
        @Override
        public Object getCellEditorValue() {
            if (isPushed) {
                String productName = (String) cartTableModel.getValueAt(currentRow, 0);
                
                Object[] options = {"Increase Quantity", "Decrease Quantity", "Remove Item", "Cancel"};
                int choice = JOptionPane.showOptionDialog(ECommerceGUI.this,
                    "What would you like to do with " + productName + "?",
                    "Update Cart Item",
                    JOptionPane.DEFAULT_OPTION,
                    JOptionPane.QUESTION_MESSAGE,
                    null,
                    options,
                    options[0]);
                
                Product product = productService.getAllProducts().stream()
                        .filter(p -> p.getName().equals(productName))
                        .findFirst()
                        .orElse(null);
                
                if (product != null) {
                    switch (choice) {
                        case 0: // Increase Quantity
                            cartService.incrementQuantity(product);
                            break;
                        case 1: // Decrease Quantity
                            cartService.decrementQuantity(product);
                            break;
                        case 2: // Remove Item
                            cartService.removeFromCart(product);
                            break;
                    }
                    refreshCart();
                }
            }
            isPushed = false;
            return label;
        }
    }
    
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new ECommerceGUI().setVisible(true);
        });
    }
}
