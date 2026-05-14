package com.cosmicuisine.item;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.cosmicuisine.CosmicCuisineGame;

public class OvercookedSteak extends BaseEdible {
    public OvercookedSteak() {
        try {
            texture = new Texture(Gdx.files.internal("assets/images/overcookedSteak.png"));
            sprite = new Sprite(texture);
            sprite.setSize(CosmicCuisineGame.SCREEN_WIDTH * 0.07f, CosmicCuisineGame.SCREEN_HEIGHT * 0.05f);
            canStack = true;
        } catch (Exception e) {
            texture = null;
            sprite = null;
        }
    }
}
