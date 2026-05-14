package com.cosmicuisine.item;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Sprite;

public class FilledGlass extends BaseEdible {
    public FilledGlass() {
        try {
            texture = new Texture(Gdx.files.internal("assets/images/filledGlass.png"));
            sprite = new Sprite(texture);
            sprite.setSize(100f, 100f);
            canStack = false;
        } catch (Exception e) {
            texture = null;
            sprite = null;
        }
    }
}
