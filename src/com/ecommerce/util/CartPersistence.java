package com.ecommerce.util;

import com.ecommerce.model.CartItem;
import com.ecommerce.model.Product;
import com.ecommerce.service.ShoppingCartService;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class CartPersistence {
    private static final String CART_FILE = "cart_data.ser";
    
    public static void saveCart(ShoppingCartService cartService) {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(CART_FILE))) {
            List<CartItemData> cartData = new ArrayList<>();
            for (CartItem item : cartService.getCartItems()) {
                cartData.add(new CartItemData(
                    item.getProduct().getId(),
                    item.getProduct().getName(),
                    item.getProduct().getPrice(),
                    item.getProduct().getCategory(),
                    item.getQuantity()
                ));
            }
            oos.writeObject(cartData);
            System.out.println("Cart saved successfully!");
        } catch (IOException e) {
            System.err.println("Error saving cart: " + e.getMessage());
        }
    }
    
    public static boolean loadCart(ShoppingCartService cartService, com.ecommerce.service.ProductService productService) {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(CART_FILE))) {
            @SuppressWarnings("unchecked")
            List<CartItemData> cartData = (List<CartItemData>) ois.readObject();
            
            if (cartData != null) {
                for (CartItemData itemData : cartData) {
                    Product product = new Product(
                        itemData.productId,
                        itemData.productName,
                        itemData.productPrice,
                        itemData.productCategory
                    );
                    cartService.addToCart(product, itemData.quantity);
                }
                System.out.println("Cart restored successfully!");
                return true;
            }
        } catch (FileNotFoundException e) {
            System.out.println("No previous cart data found. Starting with empty cart.");
        } catch (Exception e) {
            System.err.println("Error loading cart: " + e.getMessage());
        }
        return false;
    }
    
    private static class CartItemData implements Serializable {
        private static final long serialVersionUID = 1L;
        int productId;
        String productName;
        double productPrice;
        String productCategory;
        int quantity;
        
        public CartItemData() {}
        
        public CartItemData(int productId, String productName, double productPrice, 
                          String productCategory, int quantity) {
            this.productId = productId;
            this.productName = productName;
            this.productPrice = productPrice;
            this.productCategory = productCategory;
            this.quantity = quantity;
        }
    }
}
