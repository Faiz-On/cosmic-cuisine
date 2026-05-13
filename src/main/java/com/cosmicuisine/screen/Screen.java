package com.cosmicuisine.screen;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;

public interface Screen {
    void update(float deltaTime);
    void render(SpriteBatch batch, ShapeRenderer shapeRenderer);
    void dispose();
}
