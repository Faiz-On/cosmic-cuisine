package com.cosmicuisine.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;

public class RoundButton {
    private float x, y, radius;
    private String label;
    private boolean hovered = false;
    private boolean enabled = true;
    private boolean iconMenu = false;
    private Texture backgroundTexture = null;
    private float labelScale = 1f;
    private float hoverScaleMultiplier = 1.12f;

    public RoundButton(float x, float y, float radius, String label) {
        this.x = x;
        this.y = y;
        this.radius = radius;
        this.label = label;
    }

    public RoundButton(float x, float y, float radius, boolean iconMenu) {
        this(x, y, radius, null);
        this.iconMenu = iconMenu;
    }

    public RoundButton(float x, float y, float radius, String label, String imagePath) {
        this(x, y, radius, label);
        if (imagePath != null && !imagePath.isEmpty()) {
            this.backgroundTexture = new Texture(Gdx.files.internal(imagePath));
        }
    }

    public void setPosition(float x, float y) { this.x = x; this.y = y; }
    public void setRadius(float r) { this.radius = r; }
    public void setLabelScale(float scale) { this.labelScale = Math.max(0.01f, scale); }
    public void setHoverScaleMultiplier(float multiplier) { this.hoverScaleMultiplier = Math.max(1f, multiplier); }

    public boolean isClicked(float mx, float my) {
        if (!enabled) return false;
        float dx = mx - x; float dy = my - y;
        return dx*dx + dy*dy <= radius*radius;
    }

    public void updateHover(float mx, float my) {
        float dx = mx - x; float dy = my - y;
        hovered = enabled && (dx*dx + dy*dy <= radius*radius);
    }

    public void setEnabled(boolean v) { enabled = v; if(!v) hovered = false; }

    public void dispose() {
        if (backgroundTexture != null) {
            backgroundTexture.dispose();
            backgroundTexture = null;
        }
    }

    public void render(ShapeRenderer shapes, SpriteBatch batch, BitmapFont font) {
        if (hovered){
            setRadius(radius * hoverScaleMultiplier);
        }
        if (backgroundTexture != null) {
            batch.begin();
            batch.setColor(!enabled ? new Color(1f, 1f, 1f, 0.45f) : Color.WHITE);
            batch.draw(backgroundTexture, x - radius, y - radius, radius * 2f, radius * 2f);
            batch.setColor(Color.WHITE);
            batch.end();
        }

        shapes.begin(ShapeRenderer.ShapeType.Filled);
        if (backgroundTexture == null) {
            Color bg = !enabled ? new Color(0.18f,0.18f,0.22f,1f) : hovered ? new Color(0.2f,0.6f,1f,1f) : new Color(0.12f,0.5f,0.38f,0.9f);
            shapes.setColor(bg);
            shapes.circle(x, y, radius);
        }

        if (iconMenu) {
            float barWidth = radius * 0.95f;
            float barHeight = Math.max(4f, radius * 0.14f);
            float barX = x - barWidth / 2f;
            float barY = y + radius * 0.30f;
            shapes.setColor(Color.WHITE);
            shapes.rect(barX, barY, barWidth, barHeight);
            shapes.rect(barX, barY - radius * 0.32f, barWidth, barHeight);
            shapes.rect(barX, barY - radius * 0.64f, barWidth, barHeight);
        }
        shapes.end();

        shapes.begin(ShapeRenderer.ShapeType.Line);
        shapes.setColor(enabled ? Color.GOLDENROD : Color.DARK_GRAY);
        shapes.circle(x, y, radius);
        shapes.end();

        if (!iconMenu && label != null) {
            batch.begin();
            font.setColor(!enabled ? Color.DARK_GRAY : hovered ? Color.GOLDENROD : Color.BLACK);
            float origX = font.getData().scaleX;
            float origY = font.getData().scaleY;
            float scale = labelScale * (hovered ? hoverScaleMultiplier : 1f);
            font.getData().setScale(origX * scale, origY * scale);
            GlyphLayout layout = new GlyphLayout(font, label);
            font.draw(batch, label, x - layout.width/2f, y + layout.height/2f);
            font.getData().setScale(origX, origY);
            batch.end();
        }
    }
}
