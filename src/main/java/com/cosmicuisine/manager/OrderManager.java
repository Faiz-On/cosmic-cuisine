package com.cosmicuisine.manager;

import com.cosmicuisine.entity.Order;

import java.util.ArrayList;
import java.util.List;

public class OrderManager {
    private List<Order> activeOrders;
    private List<Order> completedOrders;
    private Order lastOrder;
    
    public OrderManager() {
        this.activeOrders = new ArrayList<>();
        this.completedOrders = new ArrayList<>();
    }
    
    public void addOrder(Order order) {
        activeOrders.add(order);
        this.lastOrder = order;
    }
    
    public void update(float deltaTime) {
        for (int i = activeOrders.size() - 1; i >= 0; i--) {
            Order order = activeOrders.get(i);
            order.update(deltaTime);
            
            if (order.isCompleted()) {
                completedOrders.add(order);
                activeOrders.remove(i);
            }
        }
    }
    
    public List<Order> getCompletedOrders() {
        return completedOrders;
    }
    
    public void clearCompletedOrders() {
        completedOrders.clear();
    }
    
    public int getActiveOrderCount() {
        return activeOrders.size();
    }
    
    public Order getLastOrder() {
        return lastOrder;
    }
}
