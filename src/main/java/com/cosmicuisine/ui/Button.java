package com.cosmicuisine.ui;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;


public class Button {
    private float x;
    private float y;
    private float width;
    private float height;
    private String label;
    private boolean hovered = false;
    private boolean enabled = true;
    
    public Button(float x, float y, float width, float height, String label) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.label = label;
    }

    public void setBounds(float x, float y, float width, float height) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
    }

    public float getX() {
        return x;
    }

    public float getY() {
        return y;
    }

    public float getWidth() {
        return width;
    }

    public float getHeight() {
        return height;
    }
    
    public boolean isClicked(float mouseX, float mouseY) {
        if (!enabled) {
            return false;
        }
        return mouseX >= x && mouseX <= x + width && 
               mouseY >= y && mouseY <= y + height;
    }
    
    public void updateHover(float mouseX, float mouseY) {
        hovered = enabled && isClicked(mouseX, mouseY);
    }
    public boolean getHovered() {
        return hovered;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
        if (!enabled) {
            hovered = false;
        }
    }

    public boolean isEnabled() {
        return enabled;
    }
    
    public void render(ShapeRenderer shapeRenderer, SpriteBatch batch, BitmapFont font) {
        // Draw button background with ShapeRenderer
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        
        // Button body
        Color buttonColor = !enabled ? new Color(0.18f, 0.18f, 0.22f, 1f) //if not enabled make it gray, if enable check hover
                : hovered ? Color.CYAN : new Color(0.15f, 0.96f, 0.76f, 0.8f); //if hovering make it cyan, if not hovering make it light blue
        shapeRenderer.setColor(buttonColor);
        shapeRenderer.rect(x, y, width, height);
        
        // Button border
        shapeRenderer.setColor(enabled ? Color.WHITE : Color.DARK_GRAY);
        shapeRenderer.rectLine(x, y, x + width, y, 5f);
        shapeRenderer.rectLine(x + width, y, x + width, y + height, 5f);
        shapeRenderer.rectLine(x + width, y + height, x, y + height, 5f);
        shapeRenderer.rectLine(x, y + height, x, y, 5f);
        
        shapeRenderer.end();
        
        // Draw text with SpriteBatch - always manage batch state
        batch.begin();

        font.setColor(!enabled ? Color.LIGHT_GRAY : hovered ? Color.GOLDENROD : new Color(0f, 0.30f, 0.42f, 1f));
        
        // Apply hover text scaling
        float originalScale = font.getData().scaleX;
        if (hovered) {
            font.getData().setScale(originalScale * 1.15f);
        }
        
        GlyphLayout layout = new GlyphLayout(font, label);
        float fontX = x + (width - layout.width) / 2;
        float fontY = y + (height + layout.height) / 2;

        font.draw(batch, label, fontX, fontY);
        
        // Reset scale
        font.getData().setScale(originalScale);
        batch.end();
    }
}
