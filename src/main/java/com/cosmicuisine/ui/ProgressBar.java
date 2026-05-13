package com.cosmicuisine.ui;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;

public class ProgressBar {
    private float x;
    private float y;
    private float width;
    private float height;
    private float progress;
    private Color fillColor;
    
    public ProgressBar(float x, float y, float width, float height, Color fillColor) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.fillColor = fillColor;
        this.progress = 0;
    }
    
    public void setProgress(float progress) {
        this.progress = Math.max(0, Math.min(1, progress));
    }
    
    public void render(ShapeRenderer shapeRenderer) {
        // Draw background
        shapeRenderer.setColor(Color.DARK_GRAY);
        shapeRenderer.rect(x, y, width, height);
        
        // Draw fill
        shapeRenderer.setColor(fillColor);
        shapeRenderer.rect(x, y, width * progress, height);
        
        // Draw border
        shapeRenderer.setColor(Color.WHITE);
        shapeRenderer.line(x, y, x + width, y);
        shapeRenderer.line(x + width, y, x + width, y + height);
        shapeRenderer.line(x + width, y + height, x, y + height);
        shapeRenderer.line(x, y + height, x, y);
    }
}
