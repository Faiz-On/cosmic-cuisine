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

public class CreditsScreen implements Screen {
    private CosmicCuisineGame game;
    private BitmapFont titleFont;
    private BitmapFont textFont;
    private Button backButton;
    private Texture backgroundTexture;
    private Sprite backgroundSprite;
    private float scrollOffset = 0;
    private float scrollSpeed = 50f; // pixels per second
    
    public CreditsScreen(CosmicCuisineGame game) {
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
        // Auto-scroll credits (downward)
        scrollOffset -= scrollSpeed * deltaTime;
        
        int mouseX = Gdx.input.getX();
        int mouseY = Gdx.graphics.getHeight() - Gdx.input.getY();
        
        backButton.updateHover(mouseX, mouseY);
        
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
        // Draw background
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        if (backgroundSprite == null) {
            shapeRenderer.setColor(0.05f, 0.05f, 0.15f, 1f);
            shapeRenderer.rect(0, 0, CosmicCuisineGame.SCREEN_WIDTH, CosmicCuisineGame.SCREEN_HEIGHT);
        }
        shapeRenderer.end();
        
        batch.begin();
        if (backgroundSprite != null) {
            backgroundSprite.draw(batch);
        }
        GlyphLayout layout = new GlyphLayout();

        String[] creditLines = new String[] {
            "CREDITS",
            "",
            "COSMIC CUISINE",
            "A Space Restaurant Management Game",
            "Developed with LibGDX",
            "DEVELOPER",
            "Muhammad Faizan Ali",
            "MUSIC COMPOSER",
            "Hans Zimmer",
            "Caretaker",
            "Graphics generated using gpt-image-2 and nano-banana AI Image models",
            "Huge thanks to the creator of www.remove.bg for making my life easier",
            "SPECIAL THANKS",
            "LibGDX Framework & Community",
            "LWJGL3 - Lightweight Java Game Library",
            "Thank you for playing!"
        };

        boolean[] useTitleFont = new boolean[] {
            true, false, true, false, false, false, false, false, false, false, false, false, false, false, false, false
        };

        float[] lineSpacings = new float[] {
            34f, 38f, 32f, 28f, 44f, 36f, 40f, 36f, 36f, 52f, 36f, 36f, 38f, 28f, 28f, 28f
        };

        float totalHeight = 0f;
        for (int i = 0; i < creditLines.length; i++) {
            BitmapFont font = useTitleFont[i] ? titleFont : textFont;
            layout.setText(font, creditLines[i]);
            totalHeight += layout.height;
            if (i < lineSpacings.length) {
                totalHeight += lineSpacings[i];
            }
        }

        float creditY = ((CosmicCuisineGame.SCREEN_HEIGHT + totalHeight) / 2f) - scrollOffset - 40f;

        for (int i = 0; i < creditLines.length; i++) {
            String line = creditLines[i];
            BitmapFont font = useTitleFont[i] ? titleFont : textFont;

            if (i == 6) {
                font.setColor(Color.GREEN);
            } else if (i == 0 || i == 2 || i == 5 || i == 7 || i == 12) {
                font.setColor(Color.CYAN);
            } else {
                font.setColor(Color.WHITE);
            }

            layout.setText(font, line);
            float textX = (CosmicCuisineGame.SCREEN_WIDTH - layout.width) / 2f;
            font.draw(batch, line, textX, creditY);

            creditY -= layout.height;
            if (i < lineSpacings.length) {
                creditY -= lineSpacings[i];
            }
        }
        
        batch.end();
        
        backButton.render(shapeRenderer, batch, textFont);
    }
    
    private void drawFallbackBackground(ShapeRenderer shapeRenderer) {
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        shapeRenderer.setColor(0.05f, 0.05f, 0.15f, 1f);
        shapeRenderer.rect(0, 0, CosmicCuisineGame.SCREEN_WIDTH, CosmicCuisineGame.SCREEN_HEIGHT);
        shapeRenderer.end();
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
