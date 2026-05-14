package com.cosmicuisine.item;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.cosmicuisine.CosmicCuisineGame;

public class LowerBun extends BaseEdible {
    public LowerBun() {
        try {
            texture = new Texture(Gdx.files.internal("assets/images/lowerBun.png"));
            sprite = new Sprite(texture);
            sprite.setSize(CosmicCuisineGame.SCREEN_WIDTH * 0.08f, CosmicCuisineGame.SCREEN_HEIGHT * 0.08f);
            canStack = true;
        } catch (Exception e) {
            texture = null;
            sprite = null;
        }
    }
}
