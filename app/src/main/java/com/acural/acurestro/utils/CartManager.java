package com.acural.acurestro.utils;

import java.util.HashMap;
import java.util.Map;

public class   CartManager {
    private static CartManager instance;
    private Map<Integer, String[]> selectedProducts = new HashMap<>();

    private CartManager() {} // Private constructor

    public static synchronized CartManager getInstance() {
        if (instance == null) {
            instance = new CartManager();
        }
        return instance;
    }

    public Map<Integer, String[]> getSelectedProducts() {
        return selectedProducts;
    }

    public void addProduct(int productId, String productName, double price) {
        selectedProducts.put(productId, new String[]{productName, String.valueOf(price)});
    }

    public void removeProduct(int productId) {
        selectedProducts.remove(productId);
    }

    public boolean isProductSelected(int productId) {
        return selectedProducts.containsKey(productId);
    }

    public int getCartSize() {
        return selectedProducts.size();
    }
}

