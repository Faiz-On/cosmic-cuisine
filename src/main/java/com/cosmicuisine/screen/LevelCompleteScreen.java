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
import com.cosmicuisine.CosmicCuisineGame;
import com.cosmicuisine.ui.RoundRectButton;

public class LevelCompleteScreen implements Screen {
    private final CosmicCuisineGame game;
    private final BitmapFont titleFont;
    private final BitmapFont textFont;
    private final GlyphLayout layout = new GlyphLayout();
    private final RoundRectButton continueButton;
    private final float completionTime;
    private final int totalCustomers;
    private final int customersSatisfied;
    private final float satisfactionRate;
    private Texture backgroundTexture;
    private Sprite backgroundSprite;
    private boolean levelComplete;

    public LevelCompleteScreen(CosmicCuisineGame game, float completionTime, int totalCustomers, int customersSatisfied, boolean levelComplete) {
        this.game = game;
        this.completionTime = completionTime;
        this.totalCustomers = totalCustomers;
        this.customersSatisfied = customersSatisfied;
        this.satisfactionRate = totalCustomers > 0 ? (customersSatisfied * 100f) / totalCustomers : 0f;
        this.levelComplete = levelComplete;

        titleFont = new BitmapFont(Gdx.files.internal("assets/font2.fnt"));
        titleFont.getData().setScale(1.9f);
        textFont = new BitmapFont(Gdx.files.internal("assets/font2.fnt"));
        textFont.getData().setScale(0.82f);
        continueButton = new RoundRectButton(0f, 0f, 0f, 0f, "CONTINUE");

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
    }

    public LevelCompleteScreen(CosmicCuisineGame game, float completionTime, int totalCustomers, int customersSatisfied) {
        this(game, completionTime, totalCustomers, customersSatisfied, true);
    }

    @Override
    public void update(float deltaTime) {
        int mouseX = Gdx.input.getX();
        int mouseY = Gdx.graphics.getHeight() - Gdx.input.getY();
        float buttonW = CosmicCuisineGame.SCREEN_WIDTH * 0.18f;
        float buttonH = 58f;
        continueButton.setBounds((CosmicCuisineGame.SCREEN_WIDTH - buttonW) / 2f, CosmicCuisineGame.SCREEN_HEIGHT * 0.12f, buttonW, buttonH);
        continueButton.updateHover(mouseX, mouseY);

        if (Gdx.input.isButtonJustPressed(Input.Buttons.LEFT) && continueButton.isClicked(mouseX, mouseY)) {
            game.setScreen(new LevelSelectorScreen(game));
        }

        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            game.setScreen(new LevelSelectorScreen(game));
        }
    }

    @Override
    public void render(SpriteBatch batch, ShapeRenderer shapeRenderer) {
        game.playMenuMusic();

        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        if (backgroundSprite == null) {
            shapeRenderer.setColor(0.04f, 0.04f, 0.1f, 1f);
            shapeRenderer.rect(0f, 0f, CosmicCuisineGame.SCREEN_WIDTH, CosmicCuisineGame.SCREEN_HEIGHT);
        }
        shapeRenderer.setColor(0f, 0f, 0f, 0.78f);
        shapeRenderer.rect(0f, 0f, CosmicCuisineGame.SCREEN_WIDTH, CosmicCuisineGame.SCREEN_HEIGHT);
        shapeRenderer.setColor(0.11f, 0.12f, 0.2f, 0.95f);
        float panelW = CosmicCuisineGame.SCREEN_WIDTH * 0.56f;
        float panelH = CosmicCuisineGame.SCREEN_HEIGHT * 0.5f;
        float panelX = (CosmicCuisineGame.SCREEN_WIDTH - panelW) / 2f;
        float panelY = CosmicCuisineGame.SCREEN_HEIGHT * 0.24f;
        shapeRenderer.rect(panelX, panelY, panelW, panelH);
        shapeRenderer.end();

        batch.begin();
        if (backgroundSprite != null) {
            backgroundSprite.draw(batch);
        }
        if(levelComplete) {
            titleFont.setColor(Color.GREEN);
            layout.setText(titleFont, "LEVEL COMPLETED !");
            titleFont.draw(batch, "LEVEL COMPLETED !", (CosmicCuisineGame.SCREEN_WIDTH - layout.width) / 2f, CosmicCuisineGame.SCREEN_HEIGHT * 0.76f);
        } else {
            titleFont.setColor(Color.RED);
            layout.setText(titleFont, "TIME UP!");
            titleFont.draw(batch, "TIME UP!", (CosmicCuisineGame.SCREEN_WIDTH - layout.width) / 2f, CosmicCuisineGame.SCREEN_HEIGHT * 0.76f);
        }
       

        float textX = CosmicCuisineGame.SCREEN_WIDTH * 0.28f;
        float startY = CosmicCuisineGame.SCREEN_HEIGHT * 0.62f;
        float lineGap = 42f;
        textFont.setColor(Color.WHITE);
        textFont.draw(batch, "Completion Time: " + String.format("%.1fs", completionTime), textX, startY);
        textFont.draw(batch, "Total Customers: " + totalCustomers, textX, startY - lineGap);
        textFont.draw(batch, "Customers Satisfied: " + customersSatisfied, textX, startY - lineGap * 2f);
        textFont.draw(batch, "Satisfiability Rate: " + String.format("%.1f%%", satisfactionRate), textX, startY - lineGap * 3f);

        textFont.getData().setScale(0.68f);
        batch.end();

        float buttonW = CosmicCuisineGame.SCREEN_WIDTH * 0.18f;
        float buttonH = 58f;
        continueButton.setBounds((CosmicCuisineGame.SCREEN_WIDTH - buttonW) / 2f, CosmicCuisineGame.SCREEN_HEIGHT * 0.12f, buttonW, buttonH);
        continueButton.render(shapeRenderer, batch, textFont);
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