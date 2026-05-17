package com.cosmicuisine.screen;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.audio.Music;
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
import com.cosmicuisine.ui.RoundButton;
import com.cosmicuisine.ui.RoundRectButton;
import com.badlogic.gdx.graphics.GL20;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

public class InventoryModeScreen implements Screen {
    private static final float EVENT_DURATION_MIN = 6f;
    private static final float EVENT_DURATION_MAX = 10f;
    private static final float SPAWN_INTERVAL_MIN = 0.55f;
    private static final float SPAWN_INTERVAL_MAX = 1.1f;

    private final CosmicCuisineGame game;
    private final BitmapFont titleFont;
    private final BitmapFont hudFont;
    private final BitmapFont smallFont;
    private final GlyphLayout layout = new GlyphLayout();
    private final Button backButton;
    private final List<FallingFood> fallingFoods = new ArrayList<>();
    private final Map<FoodKind, Texture> foodTextures = new HashMap<>();
    private Texture backgroundTexture;
    private Sprite backgroundSprite;
    private Music bgmA3;
    private GravityMode gravityMode = GravityMode.NORMAL;
    private float gravityTimer = 0f;
    private float spawnTimer = 0f;
    private float bucketX;
    private float bucketY;
    private float bucketWidth;
    private float bucketHeight;
    private Texture bucketTexture;
    private Sprite bucketSprite;

    // menu
    private RoundButton menuButton;
    private boolean paused = false;
    private boolean menuOpen = false;
    private boolean menuOptionsOpen = false;
    private final RoundRectButton menuResumeBtn;
    private final RoundRectButton menuOptionsBtn;
    private final RoundRectButton menuQuitBtn;
    private int caughtCount = 0;
    private int missedCount = 0;
    private float scorePulse = 0f;

    public InventoryModeScreen(CosmicCuisineGame game) {
        this.game = game;

        titleFont = new BitmapFont(Gdx.files.internal("assets/font2.fnt"));
        titleFont.getData().setScale(1.7f);
        hudFont = new BitmapFont(Gdx.files.internal("assets/font2.fnt"));
        hudFont.getData().setScale(0.84f);
        smallFont = new BitmapFont(Gdx.files.internal("assets/font2.fnt"));
        smallFont.getData().setScale(0.64f);
        backButton = new Button(50f, 50f, 150f, 50f, "BACK");
        menuButton = new RoundButton(20f, 650f, 26f, true);

        try {
            backgroundTexture = new Texture(Gdx.files.internal("assets/images/bg1.png"));
            backgroundSprite = new Sprite(backgroundTexture);
            backgroundSprite.setPosition(0f, 0f);
            backgroundSprite.setSize(CosmicCuisineGame.SCREEN_WIDTH, CosmicCuisineGame.SCREEN_HEIGHT);
        } catch (Exception e) {
            backgroundTexture = null;
            backgroundSprite = null;
        }

        try {
            bucketTexture = new Texture(Gdx.files.internal("assets/images/bucket.png"));
            bucketSprite = new Sprite(bucketTexture);
        } catch (Exception ignored) {
            bucketTexture = null;
            bucketSprite = null;
        }

        loadFoodTextures();
        layoutUi();
        pickNewGravityMode(true);

        try {
            bgmA3 = Gdx.audio.newMusic(Gdx.files.internal("assets/music/A3.mp3"));
            bgmA3.setLooping(true);
            bgmA3.setVolume(game.getMasterVolume() * game.getMusicVolume() * 0.25f);
            bgmA3.play();
        } catch (Exception ignored) {
            bgmA3 = null;
        }

        // menu buttons
        menuResumeBtn = new RoundRectButton(0f,0f,0f,0f,"RESUME");
        menuOptionsBtn = new RoundRectButton(0f,0f,0f,0f,"OPTIONS");
        menuQuitBtn = new RoundRectButton(0f,0f,0f,0f,"QUIT");
    }

    private void layoutUi() {
        float screenWidth = CosmicCuisineGame.SCREEN_WIDTH;
        float screenHeight = CosmicCuisineGame.SCREEN_HEIGHT;
        bucketWidth = screenWidth * 0.15f;
        bucketHeight = screenHeight * 0.20f;
        bucketY = screenHeight * 0.05f;
        bucketX = MathUtils.clamp(bucketX, 0f, screenWidth - bucketWidth);

        backButton.setBounds(screenWidth * 0.03f, screenHeight * 0.04f, 180f, 52f);

        // menu button layout
        float menuButtonRadius = screenHeight * 0.03f;
        float menuButtonX = screenWidth * 0.04f;
        float menuButtonY = screenHeight * 0.915f;
        menuButton.setPosition(menuButtonX, menuButtonY);
        menuButton.setRadius(menuButtonRadius);

        // bucket sprite sizing
        if (bucketSprite != null) {
            bucketSprite.setSize(bucketWidth, bucketHeight);
            bucketSprite.setPosition(bucketX, bucketY);
        }
    }

    @Override
    public void update(float deltaTime) {
        layoutUi();

        if (bgmA3 != null) {
            bgmA3.setVolume(game.getMasterVolume() * game.getMusicVolume() * 0.25f);
        }

        int mouseX = Gdx.input.getX();
        int mouseY = Gdx.graphics.getHeight() - Gdx.input.getY();
        backButton.updateHover(mouseX, mouseY);
        menuButton.updateHover(mouseX, mouseY);

        // update menu hover for overlay buttons
        menuResumeBtn.updateHover(mouseX, mouseY);
        menuOptionsBtn.updateHover(mouseX, mouseY);
        menuQuitBtn.updateHover(mouseX, mouseY);

        boolean leftClicked = Gdx.input.isButtonJustPressed(Input.Buttons.LEFT);

        if (leftClicked && backButton.isClicked(mouseX, mouseY)) {
            game.setScreen(new ModeSelectorScreen(game));
            return;
        }

        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            if (menuOptionsOpen) {
                menuOptionsOpen = false;
            } else if (menuOpen) {
                menuOpen = false;
                paused = false;
            } else {
                menuOpen = true;
                paused = true;
            }
            return;
        }

        game.checkCheatActivated();

        if (leftClicked && menuButton.isClicked(mouseX, mouseY)) {
            menuOpen = !menuOpen;
            paused = menuOpen;
            if (!menuOpen) {
                menuOptionsOpen = false;
            }
        }

        
        if (!paused) {
            bucketX = MathUtils.clamp(mouseX - bucketWidth / 2f, 0f, CosmicCuisineGame.SCREEN_WIDTH - bucketWidth);
            gravityTimer -= deltaTime;
            if (gravityTimer <= 0f) {
                pickNewGravityMode(false);
            }

            spawnTimer -= deltaTime;
            if (spawnTimer <= 0f) {
                spawnFood();
                spawnTimer = getSpawnInterval();
            }

            updateFoods(deltaTime);
        }

        if (bgmA3 != null) {
            scorePulse += deltaTime;
        }
    }

    @Override
    public void render(SpriteBatch batch, ShapeRenderer shapeRenderer) {
        layoutUi();

        batch.begin();
        if (backgroundSprite != null) {
            backgroundSprite.draw(batch);
        }
        for (FallingFood food : fallingFoods) {
            Texture texture = foodTextures.get(food.kind);
            if (texture != null) {
                batch.draw(texture, food.x, food.y, food.width, food.height);
            }
        }
        // draw bucket sprite over foods
        if (bucketSprite != null) {
            bucketSprite.setPosition(bucketX, bucketY);
            bucketSprite.setSize(bucketWidth, bucketHeight);
            bucketSprite.draw(batch);
        }
        batch.end();

        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        if (backgroundSprite == null) {
            shapeRenderer.setColor(0.04f, 0.04f, 0.1f, 1f);
            shapeRenderer.rect(0f, 0f, CosmicCuisineGame.SCREEN_WIDTH, CosmicCuisineGame.SCREEN_HEIGHT);
        }


        shapeRenderer.end();

        batch.begin();
        
        hudFont.setColor(Color.WHITE);
        hudFont.draw(batch, "Caught: " + caughtCount, 125f, CosmicCuisineGame.SCREEN_HEIGHT - 50f);
        hudFont.draw(batch, "Missed: " + missedCount, 125f, CosmicCuisineGame.SCREEN_HEIGHT - 100f);
        hudFont.draw(batch, "Gravity: " + gravityMode.displayName, CosmicCuisineGame.SCREEN_WIDTH - 480f, CosmicCuisineGame.SCREEN_HEIGHT - 50f);
        hudFont.draw(batch, String.format("Next shift in %.1fs", Math.max(0f, gravityTimer)), CosmicCuisineGame.SCREEN_WIDTH - 480f, CosmicCuisineGame.SCREEN_HEIGHT - 100f);

        batch.end();

        backButton.render(shapeRenderer, batch, smallFont);

        // menu button
        menuButton.render(shapeRenderer, batch, smallFont);

        // render menu overlay when open
        if (menuOpen) {
            Gdx.gl.glEnable(GL20.GL_BLEND);
            Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
            float panelW = CosmicCuisineGame.SCREEN_WIDTH * 0.30f;
            float panelH = CosmicCuisineGame.SCREEN_HEIGHT * 0.5f;
            float panelX = (CosmicCuisineGame.SCREEN_WIDTH - panelW) / 2f;
            float panelY = (CosmicCuisineGame.SCREEN_HEIGHT - panelH) / 2f;

            

            float btnW = panelW * 0.66f;
            float btnH = panelH * 0.12f;
            float cx = panelX + (panelW - btnW) / 2f;
            float y1 = panelY + panelH * 0.65f;
            float y2 = y1 - btnH - panelH * 0.06f;
            float y3 = y2 - btnH - panelH * 0.06f;
            menuOptionsBtn.setBounds(cx, y1, btnW, btnH);
            menuResumeBtn.setBounds(cx, y2, btnW, btnH);
            menuQuitBtn.setBounds(cx, y3, btnW, btnH);

            menuResumeBtn.render(shapeRenderer, batch, smallFont);
            menuOptionsBtn.render(shapeRenderer, batch, smallFont);
            menuQuitBtn.render(shapeRenderer, batch, smallFont);

            int mx = Gdx.input.getX();
            int my = Gdx.graphics.getHeight() - Gdx.input.getY();
            menuResumeBtn.updateHover(mx, my);
            menuOptionsBtn.updateHover(mx, my);
            menuQuitBtn.updateHover(mx, my);
            if (Gdx.input.isButtonJustPressed(Input.Buttons.LEFT)) {
                if (menuResumeBtn.isClicked(mx, my)) {
                    menuOpen = false;
                    paused = false;
                } else if (menuOptionsBtn.isClicked(mx, my)) {
                    menuOptionsOpen = !menuOptionsOpen;
                } else if (menuQuitBtn.isClicked(mx, my)) {
                    game.setScreen(new TitleScreen(game));
                }
            }

            if (menuOptionsOpen) {
                float sliderX = panelX + panelW * 0.12f;
                float sliderY = panelY + panelH * 0.6f + 125f;
                float sliderW = panelW * 0.76f;
                float sliderH = 16f;
                shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
                shapeRenderer.setColor(0.12f,0.12f,0.12f,1f);
                shapeRenderer.rect(sliderX, sliderY, sliderW, sliderH);
                shapeRenderer.setColor(Color.CYAN);
                shapeRenderer.rect(sliderX, sliderY, sliderW * game.getMasterVolume(), sliderH);
                shapeRenderer.end();
                float kx = sliderX + sliderW * game.getMasterVolume();
                shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
                shapeRenderer.setColor(Color.WHITE);
                shapeRenderer.circle(kx, sliderY + sliderH/2f, 10f);
                shapeRenderer.end();

                boolean mouseOn = Gdx.input.getX() >= sliderX - 24f && Gdx.input.getX() <= sliderX + sliderW + 24f && Gdx.graphics.getHeight() - Gdx.input.getY() >= sliderY - 24f && Gdx.graphics.getHeight() - Gdx.input.getY() <= sliderY + sliderH + 24f;
                if (mouseOn && Gdx.input.isButtonPressed(Input.Buttons.LEFT)) {
                    float vol = (Gdx.input.getX() - sliderX) / sliderW;
                    game.setMasterVolume(MathUtils.clamp(vol,0f,1f));
                }

                batch.begin();
                smallFont.setColor(Color.WHITE);
                smallFont.draw(batch, "Volume: " + Math.round(game.getMasterVolume()*100f) + "%", panelX + panelW*0.12f, panelY + panelH*0.78f + 100f);
                batch.end();
            }
        }
    }

    @Override
    public void dispose() {
        titleFont.dispose();
        hudFont.dispose();
        smallFont.dispose();
        if (bgmA3 != null) {
            bgmA3.stop();
            bgmA3.dispose();
        }
        for (Texture texture : foodTextures.values()) {
            texture.dispose();
        }
        foodTextures.clear();
        if (backgroundTexture != null) {
            backgroundTexture.dispose();
        }
    }

    private void loadFoodTextures() {
        for (FoodKind kind : FoodKind.values()) {
            foodTextures.put(kind, new Texture(Gdx.files.internal(kind.path)));
        }
    }

    private void pickNewGravityMode(boolean initial) {
        if(caughtCount == 0 && missedCount == 0) {
            // first mode is always normal gravity
            gravityMode = GravityMode.NORMAL;
            gravityTimer = MathUtils.random(EVENT_DURATION_MIN, EVENT_DURATION_MAX);
            spawnTimer = getSpawnInterval();
            return;
        }
        int roll = MathUtils.random(100);
        if (roll < 25) {
            gravityMode = GravityMode.ZERO;
        } else if (roll < 60) {
            gravityMode = GravityMode.STRONG;
        } else {
            gravityMode = GravityMode.NORMAL;
        }

        gravityTimer = MathUtils.random(EVENT_DURATION_MIN, EVENT_DURATION_MAX);
        if (initial) {
            spawnTimer = 0f;
        }
    }

    private float getSpawnInterval() {
        switch (gravityMode) {
            case ZERO:
                return MathUtils.random(SPAWN_INTERVAL_MAX, SPAWN_INTERVAL_MAX + 0.45f);
            case STRONG:
                return MathUtils.random(SPAWN_INTERVAL_MIN, 0.85f);
            default:
                return MathUtils.random(0.75f, SPAWN_INTERVAL_MAX);
        }
    }

    private void spawnFood() {
        FoodKind[] kinds = FoodKind.values();
        FoodKind kind = kinds[MathUtils.random(kinds.length - 1)];
        float width = kind.getWidth();
        float height = kind.getHeight();
        float x = MathUtils.random(40f, CosmicCuisineGame.SCREEN_WIDTH - width - 40f);
        float y = CosmicCuisineGame.SCREEN_HEIGHT + 20f;
        float baseFallSpeed;
        float gravityAcceleration;
        float vx;

        switch (gravityMode) {
            case ZERO:
                baseFallSpeed = MathUtils.random(45f, 85f);
                gravityAcceleration = 0f;
                vx = MathUtils.random(-90f, 90f);
                break;
            case STRONG:
                baseFallSpeed = MathUtils.random(130f, 190f);
                gravityAcceleration = MathUtils.random(800f, 980f);
                vx = MathUtils.random(-35f, 35f);
                break;
            default:
                baseFallSpeed = MathUtils.random(95f, 140f);
                gravityAcceleration = MathUtils.random(420f, 560f);
                vx = MathUtils.random(-55f, 55f);
                break;
        }

        fallingFoods.add(new FallingFood(kind, x, y, width, height, vx, baseFallSpeed, gravityAcceleration));
    }

    private void updateFoods(float deltaTime) {
        Iterator<FallingFood> iterator = fallingFoods.iterator();
        while (iterator.hasNext()) {
            FallingFood food = iterator.next();

            if (gravityMode == GravityMode.ZERO) {
                food.x += food.vx * deltaTime;
                food.vx *= 0.998f;
            } else {
                food.vy += food.gravityAcceleration * deltaTime;
                food.y -= food.vy * deltaTime;
                food.x += food.vx * deltaTime;
            }

            if (food.x < 0f) {
                food.x = 0f;
                food.vx = Math.abs(food.vx) * 0.7f;
            } else if (food.x + food.width > CosmicCuisineGame.SCREEN_WIDTH) {
                food.x = CosmicCuisineGame.SCREEN_WIDTH - food.width;
                food.vx = -Math.abs(food.vx) * 0.7f;
            }

            if (gravityMode != GravityMode.ZERO) {
                if (rectsIntersect(food.x, food.y, food.width, food.height, bucketX, bucketY, bucketWidth, bucketHeight)) {
                    caughtCount++;
                    iterator.remove();
                    continue;
                }

                if (food.y + food.height < 0f) {
                    missedCount++;
                    iterator.remove();
                }
            } else {
                if (food.y + food.height < 0f) {
                    missedCount++;
                    iterator.remove();
                }
                if (rectsIntersect(food.x, food.y, food.width, food.height, bucketX, bucketY, bucketWidth, bucketHeight)) {
                    caughtCount++;
                    iterator.remove();
                }
            }
        }
    }

    private boolean rectsIntersect(float ax, float ay, float aw, float ah, float bx, float by, float bw, float bh) {
        return ax < bx + bw && ax + aw > bx && ay < by + bh && ay + ah > by;
    }

    private enum GravityMode {
        STRONG("STRONG"),
        NORMAL("NORMAL"),
        ZERO("ZERO");

        private final String displayName;

        GravityMode(String displayName) {
            this.displayName = displayName;
        }
    }

    private enum FoodKind {
        STEAK("assets/images/steak.png", 0.07f, 0.05f),
        COOKED_STEAK("assets/images/cookedSteak.png", 0.07f, 0.05f),
        OVERCOOKED_STEAK("assets/images/overcookedSteak.png", 0.07f, 0.05f),
        CHEESE("assets/images/cheese.png", 0.10f, 0.07f),
        LOWER_BUN("assets/images/lowerBun.png", 0.08f, 0.08f),
        UPPER_BUN("assets/images/upperBun.png", 0.08f, 0.08f),
        EMPTY_GLASS("assets/images/emptyGlass.png", 100f / CosmicCuisineGame.SCREEN_WIDTH, 100f / CosmicCuisineGame.SCREEN_HEIGHT);

        private final String path;
        private final float widthRatio;
        private final float heightRatio;

        FoodKind(String path, float widthRatio, float heightRatio) {
            this.path = path;
            this.widthRatio = widthRatio;
            this.heightRatio = heightRatio;
        }

        float getWidth() {
            return CosmicCuisineGame.SCREEN_WIDTH * widthRatio;
        }

        float getHeight() {
            return CosmicCuisineGame.SCREEN_HEIGHT * heightRatio;
        }
    }

    private static final class FallingFood {
        private final FoodKind kind;
        private float x;
        private float y;
        private final float width;
        private final float height;
        private float vx;
        private float vy;
        private final float gravityAcceleration;

        private FallingFood(FoodKind kind, float x, float y, float width, float height, float vx, float vy, float gravityAcceleration) {
            this.kind = kind;
            this.x = x;
            this.y = y;
            this.width = width;
            this.height = height;
            this.vx = vx;
            this.vy = vy;
            this.gravityAcceleration = gravityAcceleration;
        }
    }
}