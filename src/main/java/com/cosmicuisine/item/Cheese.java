package com.cosmicuisine.item;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.cosmicuisine.CosmicCuisineGame;

public class Cheese extends BaseEdible {
    public Cheese() {
        try {
            texture = new Texture(Gdx.files.internal("assets/images/cheese.png"));
            sprite = new Sprite(texture);
            sprite.setSize(CosmicCuisineGame.SCREEN_WIDTH * 0.10f, CosmicCuisineGame.SCREEN_HEIGHT * 0.07f);
            canStack = true;
        } catch (Exception e) {
            texture = null;
            sprite = null;
        }
    }
}
