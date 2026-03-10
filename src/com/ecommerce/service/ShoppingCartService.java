package com.ecommerce.service;

import com.ecommerce.model.CartItem;
import com.ecommerce.model.Product;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ShoppingCartService {
    private List<CartItem> cartItems;
    
    public ShoppingCartService() {
        this.cartItems = new ArrayList<>();
    }
    
    public void addToCart(Product product, int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be positive");
        }
        
        Optional<CartItem> existingItem = cartItems.stream()
                .filter(item -> item.getProduct().equals(product))
                .findFirst();
        
        if (existingItem.isPresent()) {
            CartItem item = existingItem.get();
            item.setQuantity(item.getQuantity() + quantity);
        } else {
            cartItems.add(new CartItem(product, quantity));
        }
    }
    
    public void removeFromCart(Product product) {
        cartItems.removeIf(item -> item.getProduct().equals(product));
    }
    
    public void updateQuantity(Product product, int quantity) {
        if (quantity <= 0) {
            removeFromCart(product);
            return;
        }
        
        Optional<CartItem> existingItem = cartItems.stream()
                .filter(item -> item.getProduct().equals(product))
                .findFirst();
        
        if (existingItem.isPresent()) {
            existingItem.get().setQuantity(quantity);
        }
    }
    
    public void incrementQuantity(Product product) {
        Optional<CartItem> existingItem = cartItems.stream()
                .filter(item -> item.getProduct().equals(product))
                .findFirst();
        
        if (existingItem.isPresent()) {
            existingItem.get().incrementQuantity();
        }
    }
    
    public void decrementQuantity(Product product) {
        Optional<CartItem> existingItem = cartItems.stream()
                .filter(item -> item.getProduct().equals(product))
                .findFirst();
        
        if (existingItem.isPresent()) {
            CartItem item = existingItem.get();
            if (item.getQuantity() <= 1) {
                removeFromCart(product);
            } else {
                item.decrementQuantity();
            }
        }
    }
    
    public void clearCart() {
        cartItems.clear();
    }
    
    public List<CartItem> getCartItems() {
        return new ArrayList<>(cartItems);
    }
    
    public int getTotalItems() {
        return cartItems.stream()
                .mapToInt(CartItem::getQuantity)
                .sum();
    }
    
    public double getTotalPrice() {
        return cartItems.stream()
                .mapToDouble(CartItem::getSubtotal)
                .sum();
    }
    
    public boolean isEmpty() {
        return cartItems.isEmpty();
    }
    
    public boolean containsProduct(Product product) {
        return cartItems.stream()
                .anyMatch(item -> item.getProduct().equals(product));
    }
    
    public Optional<CartItem> getCartItem(Product product) {
        return cartItems.stream()
                .filter(item -> item.getProduct().equals(product))
                .findFirst();
    }
}
