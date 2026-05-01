package com.cakeshop;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.cakeshop.screens.MainMenuScreen;

public class CakeShopGame extends Game {
    public SpriteBatch batch;
    public BitmapFont font;
    public BitmapFont bigFont;
    public ShapeRenderer shapeRenderer;

    @Override
    public void create() {
        batch = new SpriteBatch();
        font = new BitmapFont();
        font.getData().setScale(1.5f);
        bigFont = new BitmapFont();
        bigFont.getData().setScale(3f);
        shapeRenderer = new ShapeRenderer();
        setScreen(new MainMenuScreen(this));
    }

    @Override
    public void render() {
        super.render();
    }

    @Override
    public void dispose() {
        batch.dispose();
        font.dispose();
        bigFont.dispose();
        shapeRenderer.dispose();
    }
}
