package com.ecommerce.service;

import com.ecommerce.model.Product;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ProductService {
    private List<Product> products;
    
    public ProductService() {
        this.products = new ArrayList<>();
        initializeProducts();
    }
    
    private void initializeProducts() {
        products.add(new Product(101, "Laptop", 50000.00, "Electronics"));
        products.add(new Product(102, "Mouse", 500.00, "Electronics"));
        products.add(new Product(103, "Keyboard", 1500.00, "Electronics"));
        products.add(new Product(104, "Monitor", 12000.00, "Electronics"));
        products.add(new Product(105, "Headphones", 2000.00, "Electronics"));
        products.add(new Product(106, "Webcam", 1500.00, "Electronics"));
        products.add(new Product(107, "USB Cable", 200.00, "Accessories"));
        products.add(new Product(108, "Power Bank", 3000.00, "Accessories"));
        products.add(new Product(109, "Phone Case", 500.00, "Accessories"));
        products.add(new Product(110, "Tablet", 25000.00, "Electronics"));
        products.add(new Product(111, "Smart Watch", 8000.00, "Electronics"));
        products.add(new Product(112, "Bluetooth Speaker", 3500.00, "Electronics"));
    }
    
    public List<Product> getAllProducts() {
        return new ArrayList<>(products);
    }
    
    public Optional<Product> getProductById(int id) {
        return products.stream()
                .filter(product -> product.getId() == id)
                .findFirst();
    }
    
    public List<Product> getProductsByCategory(String category) {
        return products.stream()
                .filter(product -> product.getCategory().equalsIgnoreCase(category))
                .toList();
    }
    
    public List<Product> searchProducts(String searchTerm) {
        String lowerCaseSearch = searchTerm.toLowerCase();
        return products.stream()
                .filter(product -> 
                    product.getName().toLowerCase().contains(lowerCaseSearch) ||
                    product.getCategory().toLowerCase().contains(lowerCaseSearch))
                .toList();
    }
}
