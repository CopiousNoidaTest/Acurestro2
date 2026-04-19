package com.acural.acurestro.model;

// CancelItemRequest.java

import java.util.List;

public class CancelItemRequest {
    private String order_no;
    private List<Item> items;

    public CancelItemRequest(String order_no, List<Item> items) {
        this.order_no = order_no;
        this.items = items;
    }

    public static class Item {
        private String product_name;

        public Item(String product_name) {
            this.product_name = product_name;
        }
    }
}

