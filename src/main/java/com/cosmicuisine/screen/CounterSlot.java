package com.cosmicuisine.screen;

import com.cosmicuisine.item.Edible;
import com.cosmicuisine.item.IngredientStack;

public class CounterSlot {
    public float x;
    public float y;
    public float width;
    public float height;
    public boolean canStack = true;
    private IngredientStack entity;

    public CounterSlot(float x, float y, float width, float height) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
    }

    public void setBounds(float x, float y, float width, float height) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
    }

    public boolean contains(float px, float py) {
        return px >= x && px <= x + width && py >= y && py <= y + height;
    }

    public boolean isEmpty() {
        return entity == null || entity.isEmpty();
    }

    public IngredientStack getEntity() {
        return entity;
    }

    public void setEntity(IngredientStack entity) {
        this.entity = entity;
        if (this.entity != null) {
            this.entity.setPosition(x, y);
        }
    }

    public IngredientStack takeEntity() {
        IngredientStack current = entity;
        entity = null;
        return current;
    }

    public Edible getTop() {
        return entity == null ? null : entity.peekTop();
    }
}
