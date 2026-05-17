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
import com.cosmicuisine.CosmicCuisineGame;
import com.cosmicuisine.ui.Button;
import com.cosmicuisine.ui.RoundButton;

public class LevelSelectorScreen implements Screen {
    private final CosmicCuisineGame game;
    private final BitmapFont titleFont;
    private final BitmapFont textFont;
    private final Button backButton;
    private final RoundButton[] levelButtons;
    private final GlyphLayout layout = new GlyphLayout();
    private float titleX;
    private float titleY;
    private float subtitleX;
    private float subtitleY;
    private float unlockTextX;
    private float unlockTextY;
    private float panelX;
    private float panelY;
    private float panelWidth;
    private float panelHeight;
    private Texture backgroundTexture;
    private Sprite backgroundSprite;

    public LevelSelectorScreen(CosmicCuisineGame game) {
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

        levelButtons = new RoundButton[CosmicCuisineGame.MAX_LEVELS];
        float buttonDiameter = 138f;
        float buttonRadius = buttonDiameter / 2f;

        for (int i = 0; i < levelButtons.length; i++) {
            levelButtons[i] = new RoundButton(0f, 0f, buttonRadius, String.valueOf(i + 1), "assets/images/planet.png");
            levelButtons[i].setLabelScale(1.5f);
        }

        layoutUi();
        game.playMenuMusic();
    }

    private void layoutUi() {
        float screenWidth = CosmicCuisineGame.SCREEN_WIDTH;
        float screenHeight = CosmicCuisineGame.SCREEN_HEIGHT;

        titleFont.getData().setScale(1.8f);
        textFont.getData().setScale(0.75f);

        layout.setText(titleFont, "SELECT LEVEL");
        titleX = (screenWidth - layout.width) / 2f;
        titleY = screenHeight * 0.93f;

        layout.setText(textFont, "Beat a level to unlock the next one.");
        subtitleX = (screenWidth - layout.width) / 2f;
        subtitleY = screenHeight * 0.84f;

        layout.setText(textFont, "Unlocked: " + game.getHighestUnlockedLevel() + "/" + CosmicCuisineGame.MAX_LEVELS);
        unlockTextX = (screenWidth - layout.width) / 2f;
        unlockTextY = screenHeight * 0.79f;

        panelWidth = screenWidth * 0.76f;
        panelHeight = screenHeight * 0.48f;
        panelX = (screenWidth - panelWidth) / 2f;
        panelY = screenHeight * 0.26f;

        float buttonDiameter = screenWidth * 0.08f;
        float buttonRadius = buttonDiameter / 2f;
        float gapX = screenWidth * 0.035f;
        float rowY = screenHeight * 0.47f;
        float gridWidth = buttonDiameter * levelButtons.length + gapX * (levelButtons.length - 1);
        float startX = (screenWidth - gridWidth) / 2f;

        for (int i = 0; i < levelButtons.length; i++) {
            float centerX = startX + buttonRadius + i * (buttonDiameter + gapX);
            float centerY = rowY;
            levelButtons[i].setPosition(centerX, centerY);
            levelButtons[i].setRadius(buttonRadius);
        }

        backButton.setBounds(screenWidth * 0.03f, screenHeight * 0.04f, 180f, 52f);
    }

    @Override
    public void update(float deltaTime) {
        layoutUi();

        int mouseX = Gdx.input.getX();
        int mouseY = Gdx.graphics.getHeight() - Gdx.input.getY();

        backButton.updateHover(mouseX, mouseY);

        int highestUnlockedLevel = game.getHighestUnlockedLevel();
        for (int i = 0; i < levelButtons.length; i++) {
            RoundButton levelButton = levelButtons[i];
            levelButton.setEnabled(i + 1 <= highestUnlockedLevel);
            levelButton.updateHover(mouseX, mouseY);
        }

        if (Gdx.input.isButtonJustPressed(Input.Buttons.LEFT)) {
            if (backButton.isClicked(mouseX, mouseY)) {
                game.playMenuMusic();
                game.setScreen(new ModeSelectorScreen(game));
                return;
            }

            for (int i = 0; i < levelButtons.length; i++) {
                if (levelButtons[i].isClicked(mouseX, mouseY)) {
                    game.stopMenuMusic();
                    game.setScreen(new GameScreen(game, i + 1));
                    return;
                }
            }
        }

        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            game.setScreen(new ModeSelectorScreen(game));
        }
        game.checkCheatActivated();
    }

    @Override
    public void render(SpriteBatch batch, ShapeRenderer shapeRenderer) {
        layoutUi();

        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        if (backgroundSprite == null) {
            shapeRenderer.setColor(0.03f, 0.03f, 0.1f, 1f);
            shapeRenderer.rect(0, 0, CosmicCuisineGame.SCREEN_WIDTH, CosmicCuisineGame.SCREEN_HEIGHT);
        }
        shapeRenderer.setColor(0.1f, 0.1f, 0.25f, 1f);
        shapeRenderer.rect(panelX, panelY, panelWidth, panelHeight);
        shapeRenderer.end();

        batch.begin();
        if (backgroundSprite != null) {
            backgroundSprite.draw(batch);
        }
        titleFont.setColor(Color.CYAN);
        titleFont.draw(batch, "SELECT LEVEL", titleX, titleY);

        textFont.setColor(Color.WHITE);
        textFont.draw(batch, "Beat a level to unlock the next one.", subtitleX, subtitleY);
        textFont.draw(batch, "Unlocked: " + game.getHighestUnlockedLevel() + "/" + CosmicCuisineGame.MAX_LEVELS, unlockTextX, unlockTextY);
        batch.end();

        for (RoundButton levelButton : levelButtons) {
            levelButton.render(shapeRenderer, batch, textFont);
        }

        backButton.render(shapeRenderer, batch, textFont);
    }

    @Override
    public void dispose() {
        titleFont.dispose();
        textFont.dispose();
        for (RoundButton levelButton : levelButtons) {
            levelButton.dispose();
        }
        if (backgroundTexture != null) {
            backgroundTexture.dispose();
        }
    }
}