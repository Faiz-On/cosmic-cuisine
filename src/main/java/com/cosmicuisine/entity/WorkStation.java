package com.cosmicuisine.entity;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;

public class WorkStation {
    private float x;
    private float y;
    private String type;
    private int id;
    private float width = 100;
    private float height = 80;
    private Order currentOrder = null;
    private float energy = 100;
    
    public WorkStation(float x, float y, String type, int id) {
        this.x = x;
        this.y = y;
        this.type = type;
        this.id = id;
    }

    public void setPosition(float x, float y) {
        this.x = x;
        this.y = y;
    }
    
    public void update(float deltaTime) {
        if (currentOrder != null) {
            currentOrder.update(deltaTime);
            if (currentOrder.isCompleted()) {
                energy -= 10;
                currentOrder = null;
            }
        }
        
        // Regenerate energy
        if (energy < 100) {
            energy += deltaTime * 5;
        }
    }
    
    public void render(ShapeRenderer shapeRenderer) {
        // Draw station background
        shapeRenderer.setColor(0.15f, 0.15f, 0.4f, 1f);
        shapeRenderer.rect(x, y, width, height);
        
        // Draw highlight if busy
        if (isBusy()) {
            shapeRenderer.setColor(1f, 0.5f, 0f, 0.3f);
            shapeRenderer.rect(x, y, width, height);
        }
        
        // Draw border
        shapeRenderer.setColor(Color.CYAN);
        shapeRenderer.line(x, y, x + width, y);
        shapeRenderer.line(x + width, y, x + width, y + height);
        shapeRenderer.line(x + width, y + height, x, y + height);
        shapeRenderer.line(x, y + height, x, y);
        
        // Draw energy bar background
        shapeRenderer.setColor(0.2f, 0.2f, 0.2f, 1f);
        shapeRenderer.rect(x + 5, y + height + 8, width - 10, 6);
        
        // Draw energy bar fill
        float energyPercent = energy / 100f;
        shapeRenderer.setColor(0.2f, 0.8f, 0.2f, 1f);
        shapeRenderer.rect(x + 5, y + height + 8, (width - 10) * energyPercent, 6);
    }
    
    public boolean contains(float px, float py) {
        return px >= x && px <= x + width && py >= y && py <= y + height;
    }
    
    public void setCurrentOrder(Order order) {
        this.currentOrder = order;
    }
    
    public Order getCurrentOrder() {
        return currentOrder;
    }
    
    public boolean isBusy() {
        return currentOrder != null;
    }
    
    public float getX() { return x; }
    public float getY() { return y; }
    public String getType() { return type; }
    public int getId() { return id; }
    public float getEnergy() { return energy; }
}
