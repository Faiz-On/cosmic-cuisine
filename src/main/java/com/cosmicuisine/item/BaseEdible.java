package com.cosmicuisine.item;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;

public abstract class BaseEdible implements Edible {
    protected Sprite sprite;
    protected Texture texture;
    protected boolean holdable = true;
    protected boolean canStack = true;
    protected boolean inHand = false;
    protected boolean servable = true;

    @Override
    public boolean isHoldable() { return holdable; }
    @Override
    public void setHoldable(boolean v) { holdable = v; }
    @Override
    public boolean canStack() { return canStack; }
    @Override
    public void setCanStack(boolean v) { canStack = v; }
    @Override
    public boolean isInHand() { return inHand; }
    @Override
    public void setInHand(boolean v) { inHand = v; }
    @Override
    public boolean isServable() { return servable; }
    @Override
    public void setServable(boolean v) { servable = v; }

    @Override
    public void setPosition(float x, float y) {
        if (sprite != null) sprite.setPosition(x, y);
    }

    @Override
    public float getX() { return sprite != null ? sprite.getX() : 0f; }
    @Override
    public float getY() { return sprite != null ? sprite.getY() : 0f; }

    @Override
    public Sprite getSprite() { return sprite; }

    @Override
    public void render(SpriteBatch batch) {
        if (sprite != null) sprite.draw(batch);
    }

    @Override
    public void dispose() {
        if (texture != null) texture.dispose();
        texture = null;
        sprite = null;
    }
}
