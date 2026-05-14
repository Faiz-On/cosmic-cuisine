package com.cosmicuisine.entity;

import com.badlogic.gdx.graphics.g2d.Sprite;
import com.cosmicuisine.item.Edible;

import java.util.ArrayList;
import java.util.List;

public class Customer {
    private static final String[] CUSTOMER_NAMES = {"plorp", "glorp", "ylorp"};

    private float x;
    private float y;
    private final int customerType;
    private final Sprite sprite;
    private final List<Integer> orderIds;
    private final List<Class<? extends Edible>> requiredIngredients;
    private final float maxWaitTime;
    private float waitTime = 0f;
    private boolean fulfilled = false;

    public Customer(float x, float y, int customerType, Sprite sprite, List<Integer> orderIds, List<Class<? extends Edible>> requiredIngredients, float maxWaitTime) {
        this.x = x;
        this.y = y;
        this.customerType = customerType;
        this.sprite = sprite;
        this.orderIds = new ArrayList<>(orderIds);
        this.requiredIngredients = new ArrayList<>(requiredIngredients);
        this.maxWaitTime = maxWaitTime;
        if (this.sprite != null) {
            this.sprite.setPosition(x, y);
        }
    }

    public void update(float deltaTime) {
        if (!fulfilled) {
            waitTime += deltaTime;
        }
    }

    public boolean contains(float px, float py) {
        if (sprite == null) {
            return false;
        }
        return px >= sprite.getX() && px <= sprite.getX() + sprite.getWidth() && py >= sprite.getY() && py <= sprite.getY() + sprite.getHeight();
    }

    public void setOrderFulfilled() {
        fulfilled = true;
    }

    public boolean hasOrder() {
        return !fulfilled;
    }

    public boolean isTimedOut() {
        return waitTime >= maxWaitTime;
    }

    public float getRemainingWaitTime() {
        return Math.max(0f, maxWaitTime - waitTime);
    }

    public float getX() {
        return x;
    }

    public float getY() {
        return y;
    }

    public void setPosition(float x, float y) {
        this.x = x;
        this.y = y;
        if (sprite != null) {
            sprite.setPosition(x, y);
        }
    }

    public int getCustomerType() {
        return customerType;
    }

    public String getCustomerName() {
        return CUSTOMER_NAMES[Math.max(0, Math.min(customerType, CUSTOMER_NAMES.length - 1))];
    }

    public Sprite getSprite() {
        return sprite;
    }

    public float getWaitTime() {
        return waitTime;
    }

    public float getMaxWaitTime() {
        return maxWaitTime;
    }

    public List<Integer> getOrderIds() {
        return new ArrayList<>(orderIds);
    }

    public List<Class<? extends Edible>> getRequiredIngredients() {
        return new ArrayList<>(requiredIngredients);
    }

    public int getOrderType() {
        return orderIds.isEmpty() ? -1 : orderIds.get(0);
    }

    public String getOrderName() {
        if (orderIds.isEmpty()) {
            return "";
        }
        return "Menu " + orderIds.get(0);
    }

    public boolean removeServedOrder(int menuId) {
        if (orderIds.remove((Integer) menuId)) {
            return !orderIds.isEmpty();
        }
        return false;
    }

    public void rebuildRequiredIngredients(List<Class<? extends Edible>> newIngredients) {
        requiredIngredients.clear();
        requiredIngredients.addAll(newIngredients);
    }
}
