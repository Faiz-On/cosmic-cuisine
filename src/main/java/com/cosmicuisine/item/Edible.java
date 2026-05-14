package com.cosmicuisine.item;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.Sprite;

public interface Edible {
    boolean isHoldable();
    void setHoldable(boolean v);
    boolean canStack();
    void setCanStack(boolean v);
    boolean isInHand();
    void setInHand(boolean v);
    boolean isServable();
    void setServable(boolean v);
    void setPosition(float x, float y);
    float getX();
    float getY();
    Sprite getSprite();
    void render(SpriteBatch batch);
    void dispose();
}
