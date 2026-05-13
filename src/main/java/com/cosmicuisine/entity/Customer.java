package com.cosmicuisine.entity;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;

public class Customer {
    private float x;
    private float y;
    private int alienType; // 0=Zephoid, 1=Crystallian, 2=Nebulian
    private float waitTime = 0;
    private float maxWaitTime = 20; // seconds before getting upset
    private boolean fulfilled = false;
    private int orderType;
    private float sizeScale;
    
    private static final String[] ALIEN_NAMES = {"Zephoid", "Crystallian", "Nebulian"};
    private static final Color[] ALIEN_COLORS = {Color.CYAN, Color.MAGENTA, Color.YELLOW};
    private static final String[] ALIEN_FOODS = {"Stellar Steak", "Quantum Quiche", "Nebula Nuggets"};
    
    public Customer(float x, float y, int alienType) {
        this.x = x;
        this.y = y;
        this.alienType = alienType;
        this.orderType = MathUtils.random(0, 2);
        this.sizeScale = 0.8f + MathUtils.random() * 0.4f;
    }
    
    public void update(float deltaTime) {
        if (!fulfilled) {
            waitTime += deltaTime;
        }
    }
    
    public void render(SpriteBatch batch, BitmapFont font) {
        // Draw name above customer
        font.setColor(Color.WHITE);
        font.draw(batch, ALIEN_NAMES[alienType], x - 25, y + 35);
        
        // Draw wait time with color indicator
        Color waitColor = waitTime < maxWaitTime * 0.5f ? Color.GREEN : 
                         waitTime < maxWaitTime ? Color.ORANGE : Color.RED;
        font.setColor(waitColor);
        font.draw(batch, String.format("%.0fs", Math.max(0, maxWaitTime - waitTime)), x - 20, y + 18);
    }
    
    public void renderCircle(ShapeRenderer shapeRenderer) {
        shapeRenderer.setColor(ALIEN_COLORS[alienType]);
        shapeRenderer.circle(x, y, 20 * sizeScale);
    }
    
    public boolean contains(float px, float py) {
        float dist = (float)Math.sqrt((px - x) * (px - x) + (py - y) * (py - y));
        return dist <= 20 * sizeScale;
    }
    
    public void setOrderFulfilled() {
        this.fulfilled = true;
    }
    
    public boolean hasOrder() {
        return !fulfilled;
    }
    
    public boolean isTimedOut() {
        return waitTime > maxWaitTime;
    }
    
    public float getX() { return x; }
    public float getY() { return y; }
    public int getAlienType() { return alienType; }
    public float getWaitTime() { return waitTime; }
    public int getOrderType() { return orderType; }
    public String getOrderName() { return ALIEN_FOODS[orderType]; }
}
