package com.cosmicuisine.screen;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.graphics.Texture;
import com.cosmicuisine.CosmicCuisineGame;
import com.cosmicuisine.ui.Button;

public class TitleScreen implements Screen {
    private CosmicCuisineGame game;
    private BitmapFont titleFont;
    private BitmapFont buttonFont;
    private Button playButton;
    private Button optionsButton;
    private Button creditsButton;
    private Button quitButton;
    private Texture backgroundTexture;
    private Sprite backgroundSprite;
    private float animationTime = 0;
    
    
    public TitleScreen(CosmicCuisineGame game) {
        this.game = game;
        
        // Load fonts
        titleFont = new BitmapFont(Gdx.files.internal("assets/font2.fnt"));
        titleFont.getData().setScale(2.4f);
        buttonFont = new BitmapFont(Gdx.files.internal("assets/font2.fnt"));
        buttonFont.getData().setScale(0.60f);
        
        // Create buttons at the bottom of the screen in a row
        float buttonWidth = 150;
        float buttonHeight = 50;
        float buttonY = 80;
        float spacing = 20;
        float totalButtonsWidth = (buttonWidth * 4) + (spacing * 3);
        float startX = (CosmicCuisineGame.SCREEN_WIDTH - totalButtonsWidth) / 2;
        
        playButton = new Button(startX, buttonY, buttonWidth, buttonHeight, "PLAY");
        optionsButton = new Button(startX + buttonWidth + spacing, buttonY, buttonWidth, buttonHeight, "OPTIONS");
        creditsButton = new Button(startX + (buttonWidth + spacing) * 2, buttonY, buttonWidth, buttonHeight, "CREDITS");
        quitButton = new Button(startX + (buttonWidth + spacing) * 3, buttonY, buttonWidth, buttonHeight, "QUIT");
        
        // Try to load background image
        try {
            backgroundTexture = new Texture(Gdx.files.internal("assets/images/title_screen.png"));
            backgroundSprite = new Sprite(backgroundTexture);
            backgroundSprite.setPosition(0, 0);
            backgroundSprite.setSize(CosmicCuisineGame.SCREEN_WIDTH, CosmicCuisineGame.SCREEN_HEIGHT);
        } catch (Exception e) {
            System.out.println("Warning: Could not load title_screen.png. Using fallback background.");
            backgroundTexture = null;
        }
        game.playMenuMusic();
    }
    
    @Override
    public void update(float deltaTime) {
        animationTime += deltaTime;
        
        int mouseX = Gdx.input.getX();
        int mouseY = Gdx.graphics.getHeight() - Gdx.input.getY();
        
        // Update button hover states
        playButton.updateHover(mouseX, mouseY);
        optionsButton.updateHover(mouseX, mouseY);
        creditsButton.updateHover(mouseX, mouseY);
        quitButton.updateHover(mouseX, mouseY);
        
        // Handle button clicks
        if (Gdx.input.isButtonJustPressed(Input.Buttons.LEFT)) {
            if (playButton.isClicked(mouseX, mouseY)) {
                game.setScreen(new ModeSelectorScreen(game));
            } else if (optionsButton.isClicked(mouseX, mouseY)) {
                game.setScreen(new OptionsScreen(game));
            } else if (creditsButton.isClicked(mouseX, mouseY)) {
                game.setScreen(new CreditsScreen(game));
            } else if (quitButton.isClicked(mouseX, mouseY)) {
                Gdx.app.exit();
            }
        }

        game.checkCheatActivated();
    }
    
    @Override
    public void render(SpriteBatch batch, ShapeRenderer shapeRenderer) {
        // Draw background
        batch.begin();
        
        if (backgroundSprite != null) {
            backgroundSprite.draw(batch);
        } else {
            // Fallback: Draw gradient background (must end batch first)
            batch.end();
            shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
            
            // Create a space gradient effect
            for (int i = 0; i < CosmicCuisineGame.SCREEN_HEIGHT; i++) {
                float ratio = (float) i / CosmicCuisineGame.SCREEN_HEIGHT;
                shapeRenderer.setColor(0.02f * ratio, 0.02f * ratio, 0.15f + ratio * 0.1f, 1f);
                shapeRenderer.line(0, i, CosmicCuisineGame.SCREEN_WIDTH, i);
            }
            
            shapeRenderer.end();
            batch.begin();
        }
        
        batch.end();
        
        // Draw buttons (each button manages its own batch state)
        playButton.render(shapeRenderer, batch, buttonFont);
        optionsButton.render(shapeRenderer, batch, buttonFont);
        creditsButton.render(shapeRenderer, batch, buttonFont);
        quitButton.render(shapeRenderer, batch, buttonFont);
        
    }
    
    @Override
    public void dispose() {
        titleFont.dispose();
        buttonFont.dispose();
        if (backgroundTexture != null) {
            backgroundTexture.dispose();
        }
    }
}
