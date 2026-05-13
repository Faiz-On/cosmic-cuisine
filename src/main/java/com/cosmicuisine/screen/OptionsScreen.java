package com.cosmicuisine.screen;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;
import com.cosmicuisine.CosmicCuisineGame;
import com.cosmicuisine.ui.Button;

public class OptionsScreen implements Screen {
    private CosmicCuisineGame game;
    private BitmapFont titleFont;
    private BitmapFont textFont;
    private Button backButton;
    private final GlyphLayout layout = new GlyphLayout();
    private Texture backgroundTexture;
    private Sprite backgroundSprite;
    private float sliderX;
    private float sliderY;
    private float sliderWidth;
    private float sliderHeight;
    private float titleX;
    private float titleY;
    private float volumeLabelX;
    private float volumeLabelY;
    private float resolutionLabelX;
    private float resolutionLabelY;
    private float fullscreenHintX;
    private float fullscreenHintY;
    private float contentPanelX;
    private float contentPanelY;
    private float contentPanelWidth;
    private float contentPanelHeight;
    
    public OptionsScreen(CosmicCuisineGame game) {
        this.game = game;
        
        titleFont = new BitmapFont(Gdx.files.internal("assets/font2.fnt"));
        titleFont.getData().setScale(1.8f);
        textFont = new BitmapFont(Gdx.files.internal("assets/font2.fnt"));
        textFont.getData().setScale(0.75f);
        
        backButton = new Button(50, 50, 150, 50, "BACK");
        try {
            backgroundTexture = new Texture(Gdx.files.internal("assets/images/bg1.png"));
            backgroundSprite = new Sprite(backgroundTexture);
            backgroundSprite.setPosition(0, 0);
            backgroundSprite.setSize(CosmicCuisineGame.SCREEN_WIDTH, CosmicCuisineGame.SCREEN_HEIGHT);
        } catch (Exception e) {
            backgroundTexture = null;
            backgroundSprite = null;
        }
        layoutUi();
    }

    private void layoutUi() {
        float screenWidth = CosmicCuisineGame.SCREEN_WIDTH;
        float screenHeight = CosmicCuisineGame.SCREEN_HEIGHT;

        titleFont.getData().setScale(1.8f);
        textFont.getData().setScale(0.75f);

        layout.setText(titleFont, "OPTIONS");
        titleX = (screenWidth - layout.width) / 2f;
        titleY = screenHeight * 0.93f;

        contentPanelWidth = screenWidth * 0.62f;
        contentPanelHeight = screenHeight * 0.40f;
        contentPanelX = (screenWidth - contentPanelWidth) / 2f;
        contentPanelY = screenHeight * 0.38f;

        layout.setText(textFont, "Volume: 100%");
        volumeLabelX = contentPanelX + screenWidth * 0.08f;
        volumeLabelY = contentPanelY + contentPanelHeight * 0.72f;

        layout.setText(textFont, "Screen Resolution: 1920x1080");
        resolutionLabelX = volumeLabelX;
        resolutionLabelY = contentPanelY + contentPanelHeight * 0.50f;

        layout.setText(textFont, "Press F11 for Fullscreen");
        fullscreenHintX = volumeLabelX;
        fullscreenHintY = contentPanelY + contentPanelHeight * 0.28f;

        sliderX = contentPanelX + screenWidth * 0.12f - 40f;
        sliderY = contentPanelY + contentPanelHeight * 0.62f - 30f;
        sliderWidth = contentPanelWidth * 0.55f;
        sliderHeight = 20f;

        backButton.setBounds(screenWidth * 0.03f, screenHeight * 0.04f, 180f, 52f);
    }
    
    @Override
    public void update(float deltaTime) {
        layoutUi();

        int mouseX = Gdx.input.getX();
        int mouseY = Gdx.graphics.getHeight() - Gdx.input.getY();
        
        backButton.updateHover(mouseX, mouseY);

        boolean mouseOnSlider = mouseX >= sliderX - 24f && mouseX <= sliderX + sliderWidth + 24f
            && mouseY >= sliderY - 24f && mouseY <= sliderY + sliderHeight + 24f;
        if (mouseOnSlider && Gdx.input.isButtonPressed(Input.Buttons.LEFT)) {
            float volume = (mouseX - sliderX) / sliderWidth;
            game.setMasterVolume(MathUtils.clamp(volume, 0f, 1f));
        }

        if (Gdx.input.isButtonJustPressed(Input.Buttons.LEFT)) {
            if (backButton.isClicked(mouseX, mouseY)) {
                game.setScreen(new TitleScreen(game));
            }
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            game.setScreen(new TitleScreen(game));
        }
    }
    
    @Override
    public void render(SpriteBatch batch, ShapeRenderer shapeRenderer) {
        layoutUi();

        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        if (backgroundSprite == null) {
            shapeRenderer.setColor(0.05f, 0.05f, 0.15f, 1f);
            shapeRenderer.rect(0, 0, CosmicCuisineGame.SCREEN_WIDTH, CosmicCuisineGame.SCREEN_HEIGHT);
        }
        shapeRenderer.setColor(0.09f, 0.09f, 0.23f, 1f);
        shapeRenderer.rect(contentPanelX, contentPanelY, contentPanelWidth, contentPanelHeight);
        shapeRenderer.end();
        
        batch.begin();
        if (backgroundSprite != null) {
            backgroundSprite.draw(batch);
        }
        
        titleFont.setColor(Color.CYAN);
        titleFont.draw(batch, "OPTIONS", titleX, titleY);
        
        textFont.setColor(Color.WHITE);
        textFont.draw(batch, "Volume: " + Math.round(game.getMasterVolume() * 100f) + "%", volumeLabelX, volumeLabelY);
        textFont.draw(batch, "Screen Resolution: 1920x1080", resolutionLabelX, resolutionLabelY);
        textFont.draw(batch, "Press F11 for Fullscreen", fullscreenHintX, fullscreenHintY);
        
        batch.end();

        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        shapeRenderer.setColor(0.18f, 0.18f, 0.22f, 1f);
        shapeRenderer.rect(sliderX, sliderY, sliderWidth, sliderHeight);
        shapeRenderer.setColor(Color.CYAN);
        shapeRenderer.rect(sliderX, sliderY, sliderWidth * game.getMasterVolume(), sliderHeight);
        shapeRenderer.end();

        float knobX = sliderX + sliderWidth * game.getMasterVolume();
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        shapeRenderer.setColor(Color.WHITE);
        shapeRenderer.circle(knobX, sliderY + sliderHeight / 2f, 12f);
        shapeRenderer.end();
        
        backButton.render(shapeRenderer, batch, textFont);
    }
    
    @Override
    public void dispose() {
        titleFont.dispose();
        textFont.dispose();
        if (backgroundTexture != null) {
            backgroundTexture.dispose();
        }
    }
}
