package com.cosmicuisine.ui;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;

public class RoundRectButton {
    private float x, y, width, height, radius;
    private String label;
    private boolean hovered = false;
    private boolean enabled = true;

    public RoundRectButton(float x, float y, float width, float height, String label) {
        this.x = x; this.y = y; this.width = width; this.height = height; this.label = label;
        this.radius = Math.min(width, height) * 0.2f;
    }

    public void setBounds(float x, float y, float width, float height) {
        this.x = x; this.y = y; this.width = width; this.height = height; this.radius = Math.min(width, height) * 0.2f;
    }

    public boolean isClicked(float mx, float my) {
        if (!enabled) return false;
        return mx >= x && mx <= x + width && my >= y && my <= y + height;
    }

    public void updateHover(float mx, float my) {
        hovered = enabled && isClicked(mx, my);
    }

    public void setEnabled(boolean v) { enabled = v; if(!v) hovered = false; }

    public void render(ShapeRenderer shapes, SpriteBatch batch, BitmapFont font) {
        // Draw rounded rectangle by combining rect + corner circles
        shapes.begin(ShapeRenderer.ShapeType.Filled);
        Color bg = !enabled ? new Color(0.18f,0.18f,0.22f,1f) : hovered ? new Color(0.2f,0.6f,1f,1f) : new Color(0.12f,0.5f,0.38f,0.9f);
        shapes.setColor(bg);
        // center rect
        shapes.rect(x + radius, y, width - 2*radius, height);
        // left and right rects to fill vertical center
        shapes.rect(x, y + radius, radius, height - 2*radius);
        shapes.rect(x + width - radius, y + radius, radius, height - 2*radius);
        // corner circles
        shapes.circle(x + radius, y + radius, radius);
        shapes.circle(x + width - radius, y + radius, radius);
        shapes.circle(x + radius, y + height - radius, radius);
        shapes.circle(x + width - radius, y + height - radius, radius);
        shapes.end();

        shapes.begin(ShapeRenderer.ShapeType.Line);
        shapes.setColor(enabled ? Color.WHITE : Color.DARK_GRAY);
        // outline: draw same components as lines
        shapes.rect(x + radius, y, width - 2*radius, height);
        shapes.circle(x + radius, y + radius, radius);
        shapes.circle(x + width - radius, y + radius, radius);
        shapes.circle(x + radius, y + height - radius, radius);
        shapes.circle(x + width - radius, y + height - radius, radius);
        shapes.end();

        batch.begin();
        font.setColor(!enabled ? Color.LIGHT_GRAY : hovered ? Color.YELLOW : Color.WHITE);
        float orig = font.getData().scaleX;
        if (hovered) font.getData().setScale(orig * 1.1f);
        GlyphLayout g = new GlyphLayout(font, label);
        font.draw(batch, label, x + (width - g.width)/2f, y + (height + g.height)/2f);
        font.getData().setScale(orig);
        batch.end();
    }
}
