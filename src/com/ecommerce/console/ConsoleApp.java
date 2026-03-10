package com.ecommerce.console;

import com.ecommerce.model.Product;
import com.ecommerce.service.ProductService;
import com.ecommerce.service.ShoppingCartService;
import com.ecommerce.util.CartPersistence;

import java.util.List;
import java.util.Scanner;

public class ConsoleApp {
    private static ProductService productService = new ProductService();
    private static ShoppingCartService cartService = new ShoppingCartService();
    private static Scanner scanner = new Scanner(System.in);
    
    public static void main(String[] args) {
        System.out.println("=================================");
        System.out.println("  E-Commerce Shopping Console");
        System.out.println("=================================");
        
        loadPreviousCart();
        
        while (true) {
            displayMenu();
            int choice = getIntInput("Enter your choice: ");
            
            switch (choice) {
                case 1:
                    displayProducts();
                    break;
                case 2:
                    addToCart();
                    break;
                case 3:
                    removeFromCart();
                    break;
                case 4:
                    updateQuantity();
                    break;
                case 5:
                    viewCart();
                    break;
                case 6:
                    clearCart();
                    break;
                case 7:
                    searchProducts();
                    break;
                case 8:
                    checkout();
                    break;
                case 9:
                    saveAndExit();
                    return;
                default:
                    System.out.println("Invalid choice! Please try again.");
            }
            System.out.println();
        }
    }
    
    private static void displayMenu() {
        System.out.println("\n=== MAIN MENU ===");
        System.out.println("1. View All Products");
        System.out.println("2. Add to Cart");
        System.out.println("3. Remove from Cart");
        System.out.println("4. Update Quantity");
        System.out.println("5. View Cart");
        System.out.println("6. Clear Cart");
        System.out.println("7. Search Products");
        System.out.println("8. Checkout");
        System.out.println("9. Exit");
        System.out.println("==================");
    }
    
    private static void displayProducts() {
        System.out.println("\n=== AVAILABLE PRODUCTS ===");
        List<Product> products = productService.getAllProducts();
        
        for (Product product : products) {
            System.out.println(product);
        }
        System.out.println("===========================");
    }
    
    private static void addToCart() {
        displayProducts();
        
        int productId = getIntInput("Enter Product ID: ");
        Product product = productService.getProductById(productId).orElse(null);
        
        if (product == null) {
            System.out.println("Product not found!");
            return;
        }
        
        int quantity = getIntInput("Enter Quantity: ");
        
        try {
            cartService.addToCart(product, quantity);
            System.out.println("Item added successfully!");
        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
    
    private static void removeFromCart() {
        if (cartService.isEmpty()) {
            System.out.println("Your cart is empty!");
            return;
        }
        
        viewCart();
        int productId = getIntInput("Enter Product ID to remove: ");
        
        Product product = productService.getProductById(productId).orElse(null);
        if (product != null && cartService.containsProduct(product)) {
            cartService.removeFromCart(product);
            System.out.println("Item removed from cart!");
        } else {
            System.out.println("Product not found in cart!");
        }
    }
    
    private static void updateQuantity() {
        if (cartService.isEmpty()) {
            System.out.println("Your cart is empty!");
            return;
        }
        
        viewCart();
        int productId = getIntInput("Enter Product ID to update: ");
        
        Product product = productService.getProductById(productId).orElse(null);
        if (product != null && cartService.containsProduct(product)) {
            int newQuantity = getIntInput("Enter new quantity (0 to remove): ");
            cartService.updateQuantity(product, newQuantity);
            System.out.println("Quantity updated!");
        } else {
            System.out.println("Product not found in cart!");
        }
    }
    
    private static void viewCart() {
        if (cartService.isEmpty()) {
            System.out.println("Your cart is empty!");
            return;
        }
        
        System.out.println("\n=== YOUR CART ===");
        for (var item : cartService.getCartItems()) {
            System.out.println(item);
        }
        System.out.println("\nTotal Items: " + cartService.getTotalItems());
        System.out.printf("Total Price: ₹%.2f\n", cartService.getTotalPrice());
        System.out.println("==================");
    }
    
    private static void clearCart() {
        if (cartService.isEmpty()) {
            System.out.println("Your cart is already empty!");
            return;
        }
        
        String confirm = getStringInput("Are you sure you want to clear the cart? (yes/no): ");
        if (confirm.equalsIgnoreCase("yes")) {
            cartService.clearCart();
            System.out.println("Cart cleared!");
        }
    }
    
    private static void searchProducts() {
        String searchTerm = getStringInput("Enter search term: ");
        List<Product> results = productService.searchProducts(searchTerm);
        
        if (results.isEmpty()) {
            System.out.println("No products found matching your search.");
        } else {
            System.out.println("\n=== SEARCH RESULTS ===");
            for (Product product : results) {
                System.out.println(product);
            }
            System.out.println("======================");
        }
    }
    
    private static void checkout() {
        if (cartService.isEmpty()) {
            System.out.println("Your cart is empty!");
            return;
        }
        
        System.out.println("\n=== CHECKOUT RECEIPT ===");
        for (var item : cartService.getCartItems()) {
            System.out.println(item);
        }
        System.out.println("\nTotal Items: " + cartService.getTotalItems());
        System.out.printf("Total Price: ₹%.2f\n", cartService.getTotalPrice());
        System.out.println("=========================");
        System.out.println("Thank you for your purchase!");
        
        cartService.clearCart();
        CartPersistence.saveCart(cartService);
    }
    
    private static void loadPreviousCart() {
        if (CartPersistence.loadCart(cartService, productService)) {
            System.out.println("Previous cart data restored!");
            viewCart();
        }
    }
    
    private static void saveAndExit() {
        CartPersistence.saveCart(cartService);
        System.out.println("Cart data saved. Goodbye!");
    }
    
    private static int getIntInput(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                return Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Invalid input! Please enter a number.");
            }
        }
    }
    
    private static String getStringInput(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }
}
