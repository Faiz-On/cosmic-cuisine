package com.cosmicuisine.manager;

import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.cosmicuisine.entity.Customer;

import java.util.ArrayList;
import java.util.List;

public class CustomerManager {
    private List<Customer> customers;
    
    public CustomerManager() {
        this.customers = new ArrayList<>();
    }
    
    public void addCustomer(Customer customer) {
        customers.add(customer);
    }
    
    public void update(float deltaTime) {
        for (int i = customers.size() - 1; i >= 0; i--) {
            Customer customer = customers.get(i);
            customer.update(deltaTime);
            
            // Remove if timed out
            if (customer.isTimedOut()) {
                customers.remove(i);
            }
        }
    }
    
    public void render(SpriteBatch batch, BitmapFont font) {
        for (Customer customer : customers) {
            customer.render(batch, font);
        }
    }
    
    public Customer getCustomerAt(float x, float y) {
        for (Customer customer : customers) {
            if (customer.contains(x, y)) {
                return customer;
            }
        }
        return null;
    }
    
    public int getCustomerCount() {
        return customers.size();
    }
    
    public List<Customer> getCustomers() {
        return new ArrayList<>(customers);
    }
}
