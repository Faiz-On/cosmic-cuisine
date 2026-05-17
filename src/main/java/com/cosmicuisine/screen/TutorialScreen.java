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
import com.cosmicuisine.ui.Button;

public class TutorialScreen implements Screen {
    private final CosmicCuisineGame game;
    private final BitmapFont titleFont;
    private final BitmapFont textFont;
    private final GlyphLayout layout = new GlyphLayout();
    private final Button backButton;
    private Texture backgroundTexture;
    private Sprite backgroundSprite;

    public TutorialScreen(CosmicCuisineGame game) {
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
        game.playMenuMusic();
    }

    @Override
    public void update(float deltaTime) {
        int mx = Gdx.input.getX();
        int my = Gdx.graphics.getHeight() - Gdx.input.getY();
        backButton.updateHover(mx, my);
        if (Gdx.input.isButtonJustPressed(Input.Buttons.LEFT) && backButton.isClicked(mx, my)) {
            game.setScreen(new OptionsScreen(game));
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            game.setScreen(new OptionsScreen(game));
        }
    }

    @Override
    public void render(SpriteBatch batch, ShapeRenderer shapeRenderer) {
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        if (backgroundSprite == null) {
            shapeRenderer.setColor(0.04f, 0.04f, 0.1f, 1f);
            shapeRenderer.rect(0, 0, CosmicCuisineGame.SCREEN_WIDTH, CosmicCuisineGame.SCREEN_HEIGHT);
        }
        shapeRenderer.end();

        batch.begin();
        if (backgroundSprite != null) backgroundSprite.draw(batch);
        titleFont.setColor(Color.CYAN);
        titleFont.draw(batch, "HOW TO PLAY", 60f, CosmicCuisineGame.SCREEN_HEIGHT - 60f);

        textFont.setColor(Color.WHITE);
        float x = 80f;
        float y = CosmicCuisineGame.SCREEN_HEIGHT - 200f;
        String[] lines = new String[]{
            "Press ESC to open the in-game menu during a level.",
            "Press Ctrl + D to enable debug mode which displays hitboxes.",
            "A secret cheat code to unlock all levels is also given. Hope you've read Ali baba and the 40 thieves :)",
            "CHEF MODE",
            "Use mouse to pick up and place ingredients on counters and stove.",
            "Right-click to split stacks. Left-click to pick/place.",
            "Right-click the bun stack to get upper bun and Left-click it to get lower bun.",
            "Use the electromagnetic radiation stove to cook steak. Make sure not to overcook it, you won't find many customers for that.",
            "Serve alien customers by dragging the correct dish to their character.",
            "Serve the required number of customers before clock runs out.",
            "INVENTORY MODE",
            "The bucket moves with your mouse. Catch as many ingredients as you can.",
        };
        for (String line : lines) {
            layout.setText(textFont, line);
            textFont.draw(batch, line, x, y);
            y -= layout.height + 20f;
        }
        batch.end();

        backButton.render(shapeRenderer, batch, textFont);
    }

    @Override
    public void dispose() {
        titleFont.dispose();
        textFont.dispose();
        if (backgroundTexture != null) backgroundTexture.dispose();
    }
}
