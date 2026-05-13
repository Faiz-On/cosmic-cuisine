package com.cosmicuisine.screen;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.cosmicuisine.CosmicCuisineGame;

public class MenuScreen implements Screen {
    private CosmicCuisineGame game;
    private BitmapFont titleFont;
    private BitmapFont buttonFont;
    private float buttonHoverTime = 0;
    
    public MenuScreen(CosmicCuisineGame game) {
        this.game = game;
        titleFont = new BitmapFont(Gdx.files.internal("assets/font2.fnt"));
        titleFont.getData().setScale(1.8f);
        buttonFont = new BitmapFont(Gdx.files.internal("assets/font2.fnt"));
        buttonFont.getData().setScale(1.2f);
    }
    
    @Override
    public void update(float deltaTime) {
        buttonHoverTime += deltaTime;
        
        if (Gdx.input.isKeyJustPressed(Input.Keys.SPACE)) {
            game.setScreen(new GameScreen(game, 1));
        }
    }
    
    @Override
    public void render(SpriteBatch batch, ShapeRenderer shapeRenderer) {
        batch.begin();
        
        
        // Instructions
        buttonFont.setColor(Color.WHITE);
        buttonFont.draw(batch, "Press SPACE to start", 400, 300);
        
        // Decorative elements
        batch.end();
        
        shapeRenderer.begin(ShapeRenderer.ShapeType.Line);
        shapeRenderer.setColor(Color.CYAN);
        shapeRenderer.rect(100, 150, 1080, 500);
        shapeRenderer.end();
    }
    
    @Override
    public void dispose() {
        titleFont.dispose();
        buttonFont.dispose();
    }
}
