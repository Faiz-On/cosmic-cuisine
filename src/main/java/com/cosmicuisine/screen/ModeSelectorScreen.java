package com.cosmicuisine.screen;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.cosmicuisine.CosmicCuisineGame;
import com.cosmicuisine.ui.Button;

public class ModeSelectorScreen implements Screen {
    private final CosmicCuisineGame game;
    private final BitmapFont titleFont;
    private final BitmapFont buttonFont;
    private final BitmapFont bodyFont;
    private final Button chefModeButton;
    private final Button inventoryModeButton;
    private final Button backButton;
    private final GlyphLayout layout = new GlyphLayout();
    private Texture backgroundTexture;
    private Sprite backgroundSprite;
    private float titleX;
    private float titleY;
    private float buttonWidth;
    private float buttonHeight;
    private float chefButtonX;
    private float chefButtonY;
    private float inventoryButtonX;
    private float inventoryButtonY;
    private float descPanelX;
    private float descPanelY;
    private float descPanelW;
    private float descPanelH;

    private float descTitleY;
    private float descLineY;

    public ModeSelectorScreen(CosmicCuisineGame game) {
        this.game = game;

        titleFont = new BitmapFont(Gdx.files.internal("assets/font2.fnt"));
        titleFont.getData().setScale(1.9f);
        buttonFont = new BitmapFont(Gdx.files.internal("assets/font2.fnt"));
        buttonFont.getData().setScale(1.25f);
        bodyFont = new BitmapFont(Gdx.files.internal("assets/font2.fnt"));
        bodyFont.getData().setScale(0.68f);

        chefModeButton = new Button(0f, 0f, 0f, 0f, "CHEF MODE");
        inventoryModeButton = new Button(0f, 0f, 0f, 0f, "INVENTORY MODE");
        backButton = new Button(50f, 50f, 150f, 50f, "BACK");

        try {
            backgroundTexture = new Texture(Gdx.files.internal("assets/images/bg1.png"));
            backgroundSprite = new Sprite(backgroundTexture);
            backgroundSprite.setPosition(0f, 0f);
            backgroundSprite.setSize(CosmicCuisineGame.SCREEN_WIDTH, CosmicCuisineGame.SCREEN_HEIGHT);
        } catch (Exception e) {
            backgroundTexture = null;
            backgroundSprite = null;
        }

        layoutUi();
        game.playMenuMusic();
    }

    private void layoutUi() {
        float screenWidth = CosmicCuisineGame.SCREEN_WIDTH;
        float screenHeight = CosmicCuisineGame.SCREEN_HEIGHT;

        titleFont.getData().setScale(1.9f);
        buttonFont.getData().setScale(0.75f);
        bodyFont.getData().setScale(0.68f);

        layout.setText(titleFont, "SELECT MODE");
        titleX = (screenWidth - layout.width) / 2f;
        titleY = screenHeight * 0.92f;

        buttonWidth = screenWidth * 0.23f;
        buttonHeight = screenHeight * 0.12f;
        float buttonGap = 10f;
        chefButtonX = 5f;
        inventoryButtonX = chefButtonX;
        chefButtonY = screenHeight * 0.585f;
        inventoryButtonY = chefButtonY - buttonHeight - buttonGap;

        chefModeButton.setBounds(chefButtonX, chefButtonY, buttonWidth, buttonHeight);
        inventoryModeButton.setBounds(inventoryButtonX, inventoryButtonY, buttonWidth, buttonHeight);

        descPanelX = buttonWidth + 10f;
        descPanelY = (screenHeight * 0.08f);
        descPanelW = screenWidth * 0.6f;
        descPanelH = screenHeight * 0.65f;
        
        backButton.setBounds(screenWidth * 0.03f, screenHeight * 0.04f, 180f, 52f);
    }

    @Override
    public void update(float deltaTime) {
        layoutUi();

        int mouseX = Gdx.input.getX();
        int mouseY = Gdx.graphics.getHeight() - Gdx.input.getY();

        chefModeButton.updateHover(mouseX, mouseY);
        inventoryModeButton.updateHover(mouseX, mouseY);
        backButton.updateHover(mouseX, mouseY);

        if (Gdx.input.isButtonJustPressed(Input.Buttons.LEFT)) {
            if (chefModeButton.isClicked(mouseX, mouseY)) {
                game.setScreen(new LevelSelectorScreen(game));
                return;
            }
            if (inventoryModeButton.isClicked(mouseX, mouseY)) {
                game.stopMenuMusic();
                game.setScreen(new InventoryModeScreen(game));
                return;
            }
            if (backButton.isClicked(mouseX, mouseY)) {
                game.setScreen(new TitleScreen(game));
                return;
            }
        }

        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            game.setScreen(new TitleScreen(game));
        }

        game.checkCheatActivated();
    }

    @Override
    public void render(SpriteBatch batch, ShapeRenderer shapeRenderer) {
        layoutUi();

        batch.begin();
        if (backgroundSprite != null) {
            backgroundSprite.draw(batch);
        }
        batch.end();

        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        if (backgroundSprite == null) {
            shapeRenderer.setColor(0.04f, 0.04f, 0.1f, 1f);
            shapeRenderer.rect(0f, 0f, CosmicCuisineGame.SCREEN_WIDTH, CosmicCuisineGame.SCREEN_HEIGHT);
        }
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        shapeRenderer.setColor(0.18f, 0.12f, 0.08f, 0.75f);
        shapeRenderer.rect(descPanelX, descPanelY, descPanelW, descPanelH);
        if (chefModeButton.isClicked(Gdx.input.getX(), Gdx.graphics.getHeight() - Gdx.input.getY())) {
            shapeRenderer.setColor(0.2f, 0.5f, 0.95f, 0.12f);
            shapeRenderer.rect(chefButtonX - 8f, chefButtonY - 8f, buttonWidth + 16f, buttonHeight + 16f);
        }
        if (inventoryModeButton.isClicked(Gdx.input.getX(), Gdx.graphics.getHeight() - Gdx.input.getY())) {
            shapeRenderer.setColor(0.2f, 0.5f, 0.95f, 0.12f);
            shapeRenderer.rect(inventoryButtonX - 8f, inventoryButtonY - 8f, buttonWidth + 16f, buttonHeight + 16f);
        }
        shapeRenderer.end();

        float lineGap = 40f;
        batch.begin();

        titleFont.setColor(Color.CYAN);
        titleFont.draw(batch, "SELECT MODE", titleX, titleY);

        bodyFont.setColor(Color.WHITE);

        if(chefModeButton.getHovered()){
           
            bodyFont.draw(batch, "Classic restaurant levels.", descPanelX + 32f, descPanelY + descPanelH - 32f);
            bodyFont.draw(batch, "Serve customers and unlock stages.", descPanelX + 32f, descPanelY + descPanelH - 32f - lineGap);
        }else if(inventoryModeButton.getHovered()){
            
            bodyFont.draw(batch, "Catch falling food in a bucket.", descPanelX + 32f, descPanelY + descPanelH - 32f);
            bodyFont.draw(batch, "Gravity shifts between strong, normal, and zero.", descPanelX + 32f, descPanelY + descPanelH - 32f - lineGap);
        }
        else{
            bodyFont.draw(batch, "Hover over a mode to see its description.", descPanelX + 32f, descPanelY + descPanelH - 32f);
        }
        batch.end();

        chefModeButton.render(shapeRenderer, batch, buttonFont);
        inventoryModeButton.render(shapeRenderer, batch, buttonFont);
        backButton.render(shapeRenderer, batch, bodyFont);
    }

    @Override
    public void dispose() {
        titleFont.dispose();
        buttonFont.dispose();
        bodyFont.dispose();
        if (backgroundTexture != null) {
            backgroundTexture.dispose();
        }
    }
}