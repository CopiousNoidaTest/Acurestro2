package com.acural.acurestro.adminUI;

import com.acural.acurestro.adminModel.OrderDetailSync;

import java.util.List;

public class OrderRequest {
    private List<OrderDetailSync> orders;

    public OrderRequest(List<OrderDetailSync> orders) {
        this.orders = orders;
    }

    public List<OrderDetailSync> getOrders() {
        return orders;
    }
}