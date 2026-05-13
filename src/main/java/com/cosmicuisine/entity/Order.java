package com.cosmicuisine.entity;

public class Order {
    private Customer customer;
    private WorkStation workStation;
    private int foodType;
    private float preparationTime = 0;
    private float maxPreparationTime = 5; // seconds to prepare
    private boolean completed = false;
    
    public Order(Customer customer, WorkStation workStation, int foodType) {
        this.customer = customer;
        this.workStation = workStation;
        this.foodType = foodType;
    }
    
    public void update(float deltaTime) {
        if (!completed) {
            preparationTime += deltaTime;
            if (preparationTime >= maxPreparationTime) {
                completed = true;
            }
        }
    }
    
    public boolean isCompleted() {
        return completed;
    }
    
    public Customer getCustomer() {
        return customer;
    }
    
    public WorkStation getWorkStation() {
        return workStation;
    }
    
    public int getFoodType() {
        return foodType;
    }
    
    public float getPreparationProgress() {
        return Math.min(1f, preparationTime / maxPreparationTime);
    }
}
