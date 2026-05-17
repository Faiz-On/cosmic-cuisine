package com.cosmicuisine.screen;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;
import com.cosmicuisine.CosmicCuisineGame;
import com.cosmicuisine.ui.Button;

public class OptionsScreen implements Screen {
    private final CosmicCuisineGame game;
    private final BitmapFont titleFont;
    private final BitmapFont labelFont;
    private final BitmapFont hintFont;
    private final Button backButton;
    private final Button howToPlayButton;
    private final GlyphLayout layout = new GlyphLayout();
    private final Slider masterSlider = new Slider();
    private final Slider musicSlider = new Slider();
    private final Slider sfxSlider = new Slider();
    private Texture backgroundTexture;
    private Sprite backgroundSprite;
    private float titleX;
    private float titleY;
    private float panelX;
    private float panelY;
    private float panelWidth;
    private float panelHeight;

    public OptionsScreen(CosmicCuisineGame game) {
        this.game = game;

        titleFont = new BitmapFont(Gdx.files.internal("assets/font2.fnt"));
        titleFont.getData().setScale(1.9f);
        labelFont = new BitmapFont(Gdx.files.internal("assets/font2.fnt"));
        labelFont.getData().setScale(0.82f);
        hintFont = new BitmapFont(Gdx.files.internal("assets/font2.fnt"));
        hintFont.getData().setScale(0.62f);

        backButton = new Button(0f, 0f, 0f, 0f, "BACK");
        howToPlayButton = new Button(0f,0f,0f,0f,"HOW TO PLAY");
        try {
            backgroundTexture = new Texture(Gdx.files.internal("assets/images/bg1.png"));
            backgroundSprite = new Sprite(backgroundTexture);
            backgroundSprite.setPosition(0f, 0f);
            backgroundSprite.setSize(CosmicCuisineGame.SCREEN_WIDTH, CosmicCuisineGame.SCREEN_HEIGHT);
        } catch (Exception e) {
            backgroundTexture = null;
            backgroundSprite = null;
        }

        game.playMenuMusic();

        layoutUi();
    }

    private void layoutUi() {
        float screenWidth = CosmicCuisineGame.SCREEN_WIDTH;
        float screenHeight = CosmicCuisineGame.SCREEN_HEIGHT;

        titleFont.getData().setScale(1.9f);
        labelFont.getData().setScale(0.82f);
        hintFont.getData().setScale(0.62f);

        layout.setText(titleFont, "OPTIONS");
        titleX = (screenWidth - layout.width) / 2f;
        titleY = screenHeight * 0.92f;

        panelWidth = screenWidth * 0.56f;
        panelHeight = screenHeight * 0.52f;
        panelX = (screenWidth - panelWidth) / 2f;
        panelY = screenHeight * 0.23f;

        float left = panelX + panelWidth * 0.12f;
        float right = panelX + panelWidth * 0.88f;
        float sliderWidth = right - left;
        float sliderHeight = 18f;
        float sliderTop = panelY + panelHeight * 0.65f;
        float rowGap = 92f;

        masterSlider.setBounds(left, sliderTop, sliderWidth, sliderHeight);
        musicSlider.setBounds(left, sliderTop - rowGap, sliderWidth, sliderHeight);
        sfxSlider.setBounds(left, sliderTop - rowGap * 2f, sliderWidth, sliderHeight);

        backButton.setBounds(screenWidth * 0.03f, screenHeight * 0.04f, 180f, 52f);
        howToPlayButton.setBounds(left, panelY + panelHeight * 0.08f, panelWidth * 0.32f, 96f);
    }

    @Override
    public void update(float deltaTime) {
        layoutUi();

        int mouseX = Gdx.input.getX();
        int mouseY = Gdx.graphics.getHeight() - Gdx.input.getY();

        backButton.updateHover(mouseX, mouseY);
        howToPlayButton.updateHover(mouseX, mouseY);
        masterSlider.updateHover(mouseX, mouseY);
        musicSlider.updateHover(mouseX, mouseY);
        sfxSlider.updateHover(mouseX, mouseY);

        if (Gdx.input.isButtonPressed(Input.Buttons.LEFT)) {
            if (masterSlider.isHovered()) {
                game.setMasterVolume(masterSlider.valueFromMouse(mouseX));
            } else if (musicSlider.isHovered()) {
                game.setMusicVolume(musicSlider.valueFromMouse(mouseX));
            } else if (sfxSlider.isHovered()) {
                game.setSfxVolume(sfxSlider.valueFromMouse(mouseX));
            }
        }

        if (Gdx.input.isButtonJustPressed(Input.Buttons.LEFT) && backButton.isClicked(mouseX, mouseY)) {
            game.setScreen(new TitleScreen(game));
        }

        if (Gdx.input.isButtonJustPressed(Input.Buttons.LEFT) && howToPlayButton.isClicked(mouseX, mouseY)) {
            game.setScreen(new TutorialScreen(game));
        }

        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            game.setScreen(new TitleScreen(game));
        }
    }

    @Override
    public void render(SpriteBatch batch, ShapeRenderer shapeRenderer) {
        layoutUi();

        game.playMenuMusic();

        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        if (backgroundSprite == null) {
            shapeRenderer.setColor(0.04f, 0.04f, 0.1f, 1f);
            shapeRenderer.rect(0f, 0f, CosmicCuisineGame.SCREEN_WIDTH, CosmicCuisineGame.SCREEN_HEIGHT);
        }
        shapeRenderer.setColor(0.09f, 0.1f, 0.18f, 0.96f);
        shapeRenderer.rect(panelX, panelY, panelWidth, panelHeight);
        shapeRenderer.setColor(0.18f, 0.2f, 0.28f, 0.95f);
        shapeRenderer.rect(panelX + 12f, panelY + 12f, panelWidth - 24f, panelHeight - 24f);
        shapeRenderer.end();

        batch.begin();
        if (backgroundSprite != null) {
            backgroundSprite.draw(batch);
        }

        titleFont.setColor(Color.CYAN);
        titleFont.draw(batch, "OPTIONS", titleX, titleY);

        float labelX = panelX + panelWidth * 0.12f;
        float masterLabelY = panelY + panelHeight * 0.77f;
        float musicLabelY = masterLabelY - 92f;
        float sfxLabelY = musicLabelY - 92f;

        labelFont.setColor(Color.WHITE);
        labelFont.draw(batch, "Master Volume: " + Math.round(game.getMasterVolume() * 100f) + "%", labelX, masterLabelY);
        labelFont.draw(batch, "Music Volume: " + Math.round(game.getMusicVolume() * 100f) + "%", labelX, musicLabelY);
        labelFont.draw(batch, "SFX Volume: " + Math.round(game.getSfxVolume() * 100f) + "%", labelX, sfxLabelY);

        batch.end();

        drawSlider(shapeRenderer, masterSlider, game.getMasterVolume(), Color.SKY);
        drawSlider(shapeRenderer, musicSlider, game.getMusicVolume(), Color.CYAN);
        drawSlider(shapeRenderer, sfxSlider, game.getSfxVolume(), Color.ORANGE);

        backButton.render(shapeRenderer, batch, labelFont);
        howToPlayButton.render(shapeRenderer, batch, labelFont);
    }

    private void drawSlider(ShapeRenderer shapeRenderer, Slider slider, float value, Color fillColor) {
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        shapeRenderer.setColor(0.14f, 0.14f, 0.18f, 1f);
        shapeRenderer.rect(slider.x, slider.y, slider.width, slider.height);
        shapeRenderer.setColor(fillColor);
        shapeRenderer.rect(slider.x, slider.y, slider.width * value, slider.height);
        shapeRenderer.setColor(Color.WHITE);
        float knobX = slider.x + slider.width * value;
        shapeRenderer.circle(knobX, slider.y + slider.height / 2f, 12f);
        shapeRenderer.end();
    }

    @Override
    public void dispose() {
        titleFont.dispose();
        labelFont.dispose();
        hintFont.dispose();
        if (backgroundTexture != null) {
            backgroundTexture.dispose();
        }
    }

    private static final class Slider {
        private float x;
        private float y;
        private float width;
        private float height;
        private boolean hovered;

        void setBounds(float x, float y, float width, float height) {
            this.x = x;
            this.y = y;
            this.width = width;
            this.height = height;
        }

        void updateHover(float mouseX, float mouseY) {
            hovered = mouseX >= x - 20f && mouseX <= x + width + 20f && mouseY >= y - 20f && mouseY <= y + height + 20f;
        }

        boolean isHovered() {
            return hovered;
        }

        float valueFromMouse(float mouseX) {
            return MathUtils.clamp((mouseX - x) / width, 0f, 1f);
        }
    }
}
