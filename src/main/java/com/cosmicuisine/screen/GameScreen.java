package com.cosmicuisine.screen;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;
import com.cosmicuisine.CosmicCuisineGame;
import com.cosmicuisine.item.Edible;
import com.cosmicuisine.item.UpperBun;
import com.cosmicuisine.item.LowerBun;
import com.cosmicuisine.item.Steak;
import com.cosmicuisine.item.Cheese;
import com.cosmicuisine.item.EmptyGlass;
import com.cosmicuisine.item.FilledGlass;
import com.cosmicuisine.ui.RoundButton;

public class GameScreen implements Screen {
    private CosmicCuisineGame game;
    private BitmapFont font;
    private BitmapFont smallFont;
    private RoundButton menuButton;
    private boolean paused = false;
    private float levelDuration = 180f;
    private float elapsedTime = 0f;
    private boolean timeUp = false;
    private float timeUpTimer = 0f;
    private final GlyphLayout layout = new GlyphLayout();
    private float menuButtonX;
    private float menuButtonY;
    private float menuButtonRadius;
    private float clockX;
    private float clockY;
    private float clockRadius;
    private Texture backgroundTexture;
    private Sprite backgroundSprite;
    private Texture glassesTexture;
    private Sprite glassesSprite;
    // Stacks
    private Texture cheeseStackTexture;
    private Sprite cheeseStackSprite;
    private Texture bunStackTexture;
    private Sprite bunStackSprite;
    // Edible items
    private Edible upperBun;
    private Edible lowerBun;
    private Edible steak;
    private Edible cheese;
    private Edible heldEdible = null;
    // Juicer position and bounds for click detection
    private float juicerX = CosmicCuisineGame.SCREEN_WIDTH * 0.750f;
    private float juicerY = CosmicCuisineGame.SCREEN_HEIGHT * 0.5f - 100f;
    private float juicerWidth = 150f;
    private float juicerHeight = 225f;
    // menu overlay
    private boolean menuOpen = false;
    private boolean menuOptionsOpen = false;
    private final com.cosmicuisine.ui.RoundRectButton menuResumeBtn;
    private final com.cosmicuisine.ui.RoundRectButton menuOptionsBtn;
    private final com.cosmicuisine.ui.RoundRectButton menuQuitBtn;
    // recycle bin
    private float binX;
    private float binY;
    private float binW;
    private float binH;
    
    public GameScreen(CosmicCuisineGame game, int levelNumber) {
        this.game = game;
        font = new BitmapFont(Gdx.files.internal("assets/font2.fnt"));
        font.getData().setScale(1.2f);
        smallFont = new BitmapFont(Gdx.files.internal("assets/font2.fnt"));
        smallFont.getData().setScale(0.60f);

        menuButton = new com.cosmicuisine.ui.RoundButton(20f, 650f, 26f, true);
        try {
            backgroundTexture = new Texture(Gdx.files.internal("assets/images/levelbg.jpeg"));
            backgroundSprite = new Sprite(backgroundTexture);
            backgroundSprite.setPosition(0, 0);
            backgroundSprite.setSize(CosmicCuisineGame.SCREEN_WIDTH, CosmicCuisineGame.SCREEN_HEIGHT);
            glassesTexture = new Texture(Gdx.files.internal("assets/images/glasses.png"));
            glassesSprite = new Sprite(glassesTexture);
            glassesSprite.setSize(CosmicCuisineGame.SCREEN_WIDTH * 0.12f, CosmicCuisineGame.SCREEN_HEIGHT * 0.11f);
            glassesSprite.setPosition(CosmicCuisineGame.SCREEN_WIDTH - 550f , 235f);
            
            // load stacks
            cheeseStackTexture = new Texture(Gdx.files.internal("assets/images/cheeseStack.png"));
            cheeseStackSprite = new Sprite(cheeseStackTexture);
            cheeseStackSprite.setSize(CosmicCuisineGame.SCREEN_WIDTH * 0.08f, CosmicCuisineGame.SCREEN_HEIGHT * 0.12f);
            cheeseStackSprite.setPosition(CosmicCuisineGame.SCREEN_WIDTH * 0.15f, CosmicCuisineGame.SCREEN_HEIGHT * 0.65f);
            
            bunStackTexture = new Texture(Gdx.files.internal("assets/images/bunStack.png"));
            bunStackSprite = new Sprite(bunStackTexture);
            bunStackSprite.setSize(CosmicCuisineGame.SCREEN_WIDTH * 0.10f, CosmicCuisineGame.SCREEN_HEIGHT * 0.13f);
            bunStackSprite.setPosition(CosmicCuisineGame.SCREEN_WIDTH * 0.27f, CosmicCuisineGame.SCREEN_HEIGHT * 0.65f);
            
            // create edible items
            upperBun = new UpperBun();
            lowerBun = new LowerBun();
            steak = new Steak();
            cheese = new Cheese();
            // place them on the left side of the bench
            if (upperBun.getSprite() != null) upperBun.setPosition(120f, 220f);
            if (lowerBun.getSprite() != null) lowerBun.setPosition(200f, 220f);
            if (steak.getSprite() != null) steak.setPosition(280f, 220f);
            if (cheese.getSprite() != null) cheese.setPosition(360f, 220f);
        } catch (Exception e) {
            backgroundTexture = null;
            backgroundSprite = null;
            glassesTexture = null;
            glassesSprite = null;
            cheeseStackTexture = null;
            cheeseStackSprite = null;
            bunStackTexture = null;
            bunStackSprite = null;
        }
        layoutUi();

        // initial menu buttons will be positioned during menu layout
        menuResumeBtn = new com.cosmicuisine.ui.RoundRectButton(0f,0f,0f,0f,"RESUME");
        menuOptionsBtn = new com.cosmicuisine.ui.RoundRectButton(0f,0f,0f,0f,"OPTIONS");
        menuQuitBtn = new com.cosmicuisine.ui.RoundRectButton(0f,0f,0f,0f,"QUIT");
    }

    private void layoutUi() {
        float screenWidth = CosmicCuisineGame.SCREEN_WIDTH;
        float screenHeight = CosmicCuisineGame.SCREEN_HEIGHT;

        
        menuButtonRadius = screenHeight * 0.03f;
        menuButtonX = screenWidth * 0.06f;
        menuButtonY = screenHeight * 0.915f;
        menuButton.setPosition(menuButtonX, menuButtonY);
        menuButton.setRadius(menuButtonRadius);

        // circular clock sits right next to the menu button
        clockRadius = menuButtonRadius * 1.82f;
        clockX = menuButtonX + menuButtonRadius + clockRadius * 1.35f;
        clockY = menuButtonY;

        // recycle bin at lower-right
        binW = screenWidth * 0.08f - 30f;
        binH = 150f;
        binX = screenWidth - 3*binW + 20f;
        binY = 0f;

    
    }
    
    @Override
    public void update(float deltaTime) {
        // Minimal update: layout and handle menu button / pause toggle only
        layoutUi();

        if (timeUp) {
            timeUpTimer += deltaTime;
            if (timeUpTimer >= 1.5f) {
                game.setScreen(new LevelSelectorScreen(game));
            }
            return;
        }

        if (!paused) {
            elapsedTime += deltaTime;
            if (elapsedTime >= levelDuration) {
                elapsedTime = levelDuration;
                timeUp = true;
                timeUpTimer = 0f;
                menuOpen = false;
                menuOptionsOpen = false;
                paused = false;
                return;
            }
        }

        int mouseX = Gdx.input.getX();
        int mouseY = Gdx.graphics.getHeight() - Gdx.input.getY();
        menuButton.updateHover(mouseX, mouseY);

        // Handle glass interactions if menu is not open
        if (!menuOpen) {
            // Check if clicking on glasses sprite to pick up empty glass (only if not holding anything)
            if (Gdx.input.isButtonJustPressed(Input.Buttons.LEFT) && heldEdible == null) {
                if (glassesSprite != null) {
                    float glassesLeft = glassesSprite.getX();
                    float glassesRight = glassesSprite.getX() + glassesSprite.getWidth();
                    float glassesBottom = glassesSprite.getY();
                    float glassesTop = glassesSprite.getY() + glassesSprite.getHeight();
                    if (mouseX >= glassesLeft && mouseX <= glassesRight && mouseY >= glassesBottom && mouseY <= glassesTop) {
                        heldEdible = new EmptyGlass();
                        if (heldEdible.getSprite() != null) {
                            heldEdible.setInHand(true);
                            heldEdible.setPosition(mouseX - heldEdible.getSprite().getWidth() / 2f, mouseY - heldEdible.getSprite().getHeight() / 2f);
                        }
                    }
                }
            }
            // Check if clicking on juicer with empty glass to get filled glass
            if (Gdx.input.isButtonJustPressed(Input.Buttons.LEFT) && heldEdible != null) {
                if (mouseX >= juicerX - juicerWidth / 2f && mouseX <= juicerX + juicerWidth / 2f &&
                    mouseY >= juicerY && mouseY <= juicerY + juicerHeight) {
                    // If holding an EmptyGlass, replace with FilledGlass
                    if (heldEdible instanceof EmptyGlass) {
                        heldEdible.dispose();
                        heldEdible = new FilledGlass();
                        if (heldEdible.getSprite() != null) {
                            heldEdible.setInHand(true);
                            heldEdible.setPosition(mouseX - heldEdible.getSprite().getWidth() / 2f, mouseY - heldEdible.getSprite().getHeight() / 2f);
                        }
                    }
                }
            }
            // Check clicking edibles to pick up
            if (Gdx.input.isButtonJustPressed(Input.Buttons.LEFT) && heldEdible == null) {
                int mx = mouseX; int my = mouseY;
                Edible[] items = new Edible[] { upperBun, lowerBun, steak, cheese };
                for (Edible it : items) {
                    if (it != null && it.getSprite() != null) {
                        float lx = it.getSprite().getX();
                        float rx = lx + it.getSprite().getWidth();
                        float by = it.getSprite().getY();
                        float ty = by + it.getSprite().getHeight();
                        if (mx >= lx && mx <= rx && my >= by && my <= ty) {
                            heldEdible = it;
                            heldEdible.setInHand(true);
                            break;
                        }
                    }
                }
            }
            
            // Check cheese stack click (left click) to spawn a cheese
            if (Gdx.input.isButtonJustPressed(Input.Buttons.LEFT) && heldEdible == null) {
                if (cheeseStackSprite != null) {
                    float cx = cheeseStackSprite.getX();
                    float cy = cheeseStackSprite.getY();
                    float cw = cheeseStackSprite.getWidth();
                    float ch = cheeseStackSprite.getHeight();
                    if (mouseX >= cx && mouseX <= cx + cw && mouseY >= cy && mouseY <= cy + ch) {
                        heldEdible = new Cheese();
                        if (heldEdible.getSprite() != null) {
                            heldEdible.setInHand(true);
                            heldEdible.setPosition(mouseX - heldEdible.getSprite().getWidth() / 2f, mouseY - heldEdible.getSprite().getHeight() / 2f);
                        }
                    }
                }
            }
            
            // Check bun stack clicks
            if (heldEdible == null && bunStackSprite != null) {
                float bx = bunStackSprite.getX();
                float by = bunStackSprite.getY();
                float bw = bunStackSprite.getWidth();
                float bh = bunStackSprite.getHeight();
                if (mouseX >= bx && mouseX <= bx + bw && mouseY >= by && mouseY <= by + bh) {
                    // Left click: spawn lowerBun
                    if (Gdx.input.isButtonJustPressed(Input.Buttons.LEFT)) {
                        heldEdible = new LowerBun();
                        if (heldEdible.getSprite() != null) {
                            heldEdible.setInHand(true);
                            heldEdible.setPosition(mouseX - heldEdible.getSprite().getWidth() / 2f, mouseY - heldEdible.getSprite().getHeight() / 2f);
                        }
                    }
                    // Right click: spawn upperBun
                    if (Gdx.input.isButtonJustPressed(Input.Buttons.RIGHT)) {
                        heldEdible = new UpperBun();
                        if (heldEdible.getSprite() != null) {
                            heldEdible.setInHand(true);
                            heldEdible.setPosition(mouseX - heldEdible.getSprite().getWidth() / 2f, mouseY - heldEdible.getSprite().getHeight() / 2f);
                        }
                    }
                }
            }
        }

        // Update held edible position to follow cursor
        if (heldEdible != null && heldEdible.getSprite() != null) {
            float ex = mouseX - heldEdible.getSprite().getWidth() / 2f;
            float ey = mouseY - heldEdible.getSprite().getHeight() / 2f;
            heldEdible.setPosition(ex, ey);
        }

        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            paused = !paused;
        }
        if (Gdx.input.isButtonJustPressed(Input.Buttons.LEFT) && menuButton.isClicked(mouseX, mouseY)) {
            paused = !paused;
        }

        // Check recycle bin click (delete held item)
        if (Gdx.input.isButtonJustPressed(Input.Buttons.LEFT)) {
            if (mouseX >= binX && mouseX <= binX + binW && mouseY >= binY && mouseY <= binY + binH) {
                if (heldEdible != null) {
                    heldEdible.dispose();
                    heldEdible = null;
                }
            }
        }
    }
    
    @Override
    public void render(SpriteBatch batch, ShapeRenderer shapeRenderer) {
        layoutUi();

        // Draw background
        batch.begin();
        if (backgroundSprite != null) {
            backgroundSprite.draw(batch);
        }
        if (glassesSprite != null) {
            glassesSprite.draw(batch);
        }
        // draw stacks
        if (cheeseStackSprite != null) {
            cheeseStackSprite.draw(batch);
        }
        if (bunStackSprite != null) {
            bunStackSprite.draw(batch);
        }
        // draw edibles placed on bench
        if (upperBun != null && upperBun.getSprite() != null && !upperBun.isInHand()) upperBun.getSprite().draw(batch);
        if (lowerBun != null && lowerBun.getSprite() != null && !lowerBun.isInHand()) lowerBun.getSprite().draw(batch);
        if (steak != null && steak.getSprite() != null && !steak.isInHand()) steak.getSprite().draw(batch);
        if (cheese != null && cheese.getSprite() != null && !cheese.isInHand()) cheese.getSprite().draw(batch);
        // (held edible rendered below)
        // draw held edible on top
        if (heldEdible != null && heldEdible.getSprite() != null) heldEdible.getSprite().draw(batch);
        batch.end();

        // If no background image, fill with a dark color
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        if (backgroundSprite == null) {
            shapeRenderer.setColor(0.02f, 0.02f, 0.1f, 1f);
            shapeRenderer.rect(0, 0, CosmicCuisineGame.SCREEN_WIDTH, CosmicCuisineGame.SCREEN_HEIGHT);
        }
        shapeRenderer.end();

        // Debug: draw juicer rectangle
        shapeRenderer.begin(ShapeRenderer.ShapeType.Line);
        shapeRenderer.setColor(Color.YELLOW);
        shapeRenderer.rect(juicerX - juicerWidth / 2f, juicerY, juicerWidth, juicerHeight);
        // draw recycle bin debug rect
        shapeRenderer.setColor(Color.FIREBRICK);
        shapeRenderer.rect(binX, binY, binW, binH);
        // draw stacks debug rects
        if (cheeseStackSprite != null) {
            shapeRenderer.setColor(Color.ORANGE);
            shapeRenderer.rect(cheeseStackSprite.getX(), cheeseStackSprite.getY(), cheeseStackSprite.getWidth(), cheeseStackSprite.getHeight());
        }
        if (bunStackSprite != null) {
            shapeRenderer.setColor(Color.LIME);
            shapeRenderer.rect(bunStackSprite.getX(), bunStackSprite.getY(), bunStackSprite.getWidth(), bunStackSprite.getHeight());
        }
        shapeRenderer.end();

        // render menu button at bottom center
        menuButton.render(shapeRenderer, batch, smallFont);

        // render circular clock beside the menu button
        float progress = MathUtils.clamp(elapsedTime / levelDuration, 0f, 1f);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        shapeRenderer.setColor(0.06f, 0.06f, 0.08f, 0.88f);
        shapeRenderer.circle(clockX, clockY, clockRadius);
        shapeRenderer.end();

        shapeRenderer.begin(ShapeRenderer.ShapeType.Line);
        shapeRenderer.setColor(Color.WHITE);
        shapeRenderer.circle(clockX, clockY, clockRadius);
        if (progress > 0f) {
            shapeRenderer.setColor(Color.GREEN);
            shapeRenderer.arc(clockX, clockY, clockRadius * 0.88f, 90f, -360f * progress);
        }
        shapeRenderer.end();

        batch.begin();
        font.getData().setScale(0.70f);
        font.setColor(progress >= 1f ? Color.RED : Color.WHITE);
        // String timeText = String.format("%03ds", Math.max(0, Math.round(levelDuration - elapsedTime)));
        // layout.setText(font, timeText);
        // font.draw(batch, timeText, clockX - layout.width / 2f, clockY + layout.height / 2f);
        batch.end();

        // Menu overlay when paused/menuOpen
        if (paused) {
            menuOpen = true;
        }

        if (menuOpen) {
            // dim background with brownish hue except center panel
            float panelW = CosmicCuisineGame.SCREEN_WIDTH * 0.30f;
            float panelH = CosmicCuisineGame.SCREEN_HEIGHT * 0.5f;
            float panelX = (CosmicCuisineGame.SCREEN_WIDTH - panelW) / 2f;
            float panelY = (CosmicCuisineGame.SCREEN_HEIGHT - panelH) / 2f;

            Gdx.gl.glEnable(GL20.GL_BLEND);
            Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
            shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
            shapeRenderer.setColor(0.25f, 0.12f, 0.05f, 0.50f);
            shapeRenderer.rect(0, 0, CosmicCuisineGame.SCREEN_WIDTH, CosmicCuisineGame.SCREEN_HEIGHT);
            shapeRenderer.setColor(0.18f, 0.12f, 0.08f, 0.25f);
            shapeRenderer.rect(panelX, panelY, panelW, panelH);
            shapeRenderer.end();

            // position rounded-rect menu buttons inside panel
            float btnW = panelW * 0.66f;
            float btnH = panelH * 0.12f;
            float cx = panelX + (panelW - btnW) / 2f;
            float y1 = panelY + panelH * 0.65f;
            float y2 = y1 - btnH - panelH * 0.06f;
            float y3 = y2 - btnH - panelH * 0.06f;
            menuOptionsBtn.setBounds(cx, y1, btnW, btnH);
            menuResumeBtn.setBounds(cx, y2, btnW, btnH);
            menuQuitBtn.setBounds(cx, y3, btnW, btnH);

            // Draw rounded-rect buttons
            menuResumeBtn.render(shapeRenderer, batch, smallFont);
            menuOptionsBtn.render(shapeRenderer, batch, smallFont);
            menuQuitBtn.render(shapeRenderer, batch, smallFont);

            // Handle clicks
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

            // Draw options overlay inside panel
            if (menuOptionsOpen) {
                // simple slider in panel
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

                // drag
                boolean mouseOn = Gdx.input.getX() >= sliderX - 24f && Gdx.input.getX() <= sliderX + sliderW + 24f && Gdx.graphics.getHeight() - Gdx.input.getY() >= sliderY - 24f && Gdx.graphics.getHeight() - Gdx.input.getY() <= sliderY + sliderH + 24f;
                if (mouseOn && Gdx.input.isButtonPressed(Input.Buttons.LEFT)) {
                    float vol = (Gdx.input.getX() - sliderX) / sliderW;
                    game.setMasterVolume(MathUtils.clamp(vol,0f,1f));
                }

                // draw volume text
                batch.begin();
                smallFont.setColor(Color.WHITE);
                smallFont.draw(batch, "Volume: " + Math.round(game.getMasterVolume()*100f) + "%", panelX + panelW*0.12f, panelY + panelH*0.78f + 100f);
                batch.end();
                
                // ESC closes options overlay
                if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
                    menuOptionsOpen = false;
                }
            }
            // ESC closes menu
            if (!menuOptionsOpen && Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
                menuOpen = false;
                paused = false;
            }
        }

        if (timeUp) {
            shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
            shapeRenderer.setColor(0f, 0f, 0f, 0.8f);
            shapeRenderer.rect(0, 0, CosmicCuisineGame.SCREEN_WIDTH, CosmicCuisineGame.SCREEN_HEIGHT);
            shapeRenderer.end();

            batch.begin();
            font.getData().setScale(2.0f);
            font.setColor(Color.WHITE);
            layout.setText(font, "TIME'S UP");
            font.draw(batch, "TIME'S UP", (CosmicCuisineGame.SCREEN_WIDTH - layout.width) / 2f, CosmicCuisineGame.SCREEN_HEIGHT * 0.58f);
            smallFont.getData().setScale(0.95f);
            layout.setText(smallFont, "Returning to level selector...");
            smallFont.draw(batch, "Returning to level selector...", (CosmicCuisineGame.SCREEN_WIDTH - layout.width) / 2f, CosmicCuisineGame.SCREEN_HEIGHT * 0.44f);
            batch.end();
        }
    }
    
    @Override
    public void dispose() {
        font.dispose();
        smallFont.dispose();
        if (backgroundTexture != null) {
            backgroundTexture.dispose();
        }
        if (glassesTexture != null) {
            glassesTexture.dispose();
        }
        if (cheeseStackTexture != null) {
            cheeseStackTexture.dispose();
        }
        if (bunStackTexture != null) {
            bunStackTexture.dispose();
        }
        if (upperBun != null) upperBun.dispose();
        if (lowerBun != null) lowerBun.dispose();
        if (steak != null) steak.dispose();
        if (cheese != null) cheese.dispose();
        if (heldEdible != null) heldEdible.dispose();
    }
}
