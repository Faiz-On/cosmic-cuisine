package com.cosmicuisine.screen;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;
import com.cosmicuisine.CosmicCuisineGame;
import com.cosmicuisine.manager.CustomerManager;
import com.cosmicuisine.manager.OrderManager;
import com.cosmicuisine.item.CookedSteak;
import com.cosmicuisine.item.OvercookedSteak;
import com.cosmicuisine.item.Cheese;
import com.cosmicuisine.item.Edible;
import com.cosmicuisine.item.IngredientStack;
import com.cosmicuisine.item.EmptyGlass;
import com.cosmicuisine.item.FilledGlass;
import com.cosmicuisine.item.LowerBun;
import com.cosmicuisine.item.UpperBun;
import com.cosmicuisine.ui.RoundButton;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.audio.Sound;

import java.util.ArrayList;
import java.util.List;

public class GameScreen implements Screen {
    private CosmicCuisineGame game;
    private BitmapFont font;
    private BitmapFont smallFont;
    private RoundButton menuButton;
    private boolean paused = false;
    private float levelDuration = 300f;
    private float elapsedTime = 0f;
    private boolean timeUp = false;
    private int levelNumber;
    private final int maxCustomersPerLevel;
    private final int maxCustomer;
    private int totalCustomersSpawned = 0;
    private int customersSatisfied = 0;
    private int previousCustomerCount = 0;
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
    private Texture steakStackTexture;
    private Sprite steakStackSprite;
    // Edible items
    private Edible upperBun;
    private Edible lowerBun;
    private Edible steak;
    private Edible cheese;
    private IngredientStack heldEntity = null;
    private final List<CounterSlot> counterSlots = new ArrayList<>();
    private float counterWidth;
    private float counterHeight;
    private float counterGap;
    private float counterStartX;
    private float counterStartY;
    private float stoveX;
    private float stoveY;
    private float stoveWidth;
    private float stoveHeight;
    private final CustomerManager customerManager;
    private final OrderManager orderManager;
    private Music bgmA2;
    private Sound satisfiedSound;
    private static final float BGM_A2_VOLUME = 0.1f;
    private final List<Edible> stoveItems = new ArrayList<>();
    private final java.util.Map<Edible, Float> stoveCookTimers = new java.util.HashMap<>();
    private static final float STOVE_COOK_TIME = 4f;
    private static final float OVERCOOKED_TIME = 8f;
    private static final int MAX_STOVE_ITEMS = 4;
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
    private boolean DebugLines = false;
    
    public GameScreen(CosmicCuisineGame game, int levelNumber) {
        this.game = game;
        this.levelNumber = levelNumber;
        this.maxCustomersPerLevel = calculateMaxCustomersPerLevel(levelNumber);
        this.maxCustomer = calculateMaxCustomer(levelNumber);
        this.orderManager = new OrderManager();
        this.customerManager = new CustomerManager(maxCustomer);
        game.stopMenuMusic();
        // load audio for game screen
        try {
            bgmA2 = Gdx.audio.newMusic(Gdx.files.internal("assets/music/A2.mp3"));
            bgmA2.setLooping(true);
            if (bgmA2 != null) {
                bgmA2.setVolume(game.getMasterVolume() * game.getMusicVolume() * BGM_A2_VOLUME);
                bgmA2.play();
            }
        } catch (Exception ignored) {
            bgmA2 = null;
        }
        try {
            satisfiedSound = Gdx.audio.newSound(Gdx.files.internal("assets/music/satisfied.mp3"));
        } catch (Exception ignored) {
            satisfiedSound = null;
        }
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
            glassesSprite.setSize(CosmicCuisineGame.SCREEN_WIDTH * 0.12f, CosmicCuisineGame.SCREEN_HEIGHT * 0.21f);
            glassesSprite.setPosition(CosmicCuisineGame.SCREEN_WIDTH - 550f , 220f);
            
            // glasses are never stackable
            
            
            // load stacks
            cheeseStackTexture = new Texture(Gdx.files.internal("assets/images/cheeseStack.png"));
            cheeseStackSprite = new Sprite(cheeseStackTexture);
            cheeseStackSprite.setSize(CosmicCuisineGame.SCREEN_WIDTH * 0.06f, CosmicCuisineGame.SCREEN_HEIGHT * 0.1f);
            cheeseStackSprite.setPosition(0, 200f);
            
            bunStackTexture = new Texture(Gdx.files.internal("assets/images/bunStack.png"));
            bunStackSprite = new Sprite(bunStackTexture);
            bunStackSprite.setSize(CosmicCuisineGame.SCREEN_WIDTH * 0.08f, CosmicCuisineGame.SCREEN_HEIGHT * 0.11f);
            bunStackSprite.setPosition(110f, 300f);

            steakStackTexture = new Texture(Gdx.files.internal("assets/images/steakStack.png"));
            steakStackSprite = new Sprite(steakStackTexture);
            steakStackSprite.setSize(CosmicCuisineGame.SCREEN_WIDTH * 0.08f, CosmicCuisineGame.SCREEN_HEIGHT * 0.11f);
            steakStackSprite.setPosition(CosmicCuisineGame.SCREEN_WIDTH - 210f, 320f);
            
          
        } catch (Exception e) {
            backgroundTexture = null;
            backgroundSprite = null;
            glassesTexture = null;
            glassesSprite = null;
            cheeseStackTexture = null;
            cheeseStackSprite = null;
            bunStackTexture = null;
            bunStackSprite = null;
            steakStackTexture = null;
            steakStackSprite = null;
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

        counterWidth = screenWidth * 0.12f;
        counterHeight = screenHeight * 0.14f;
        counterGap = screenWidth * 0.015f;
        
        float blockWidth = counterWidth * 2f + counterGap;
        float blockHeight = counterHeight * 2f + counterGap;
        counterStartX = (screenWidth - blockWidth) / 2f + 50f;
        counterStartY = (screenHeight - blockHeight) / 2f - 80f;

        stoveWidth = counterWidth * 1.3f;
        stoveHeight = counterHeight * 1.67f;
        stoveX = screenWidth * 0.215f;
        stoveY = screenHeight * 0.28f;

        ensureCounterSlots();
    }

    private void ensureCounterSlots() {
        float upperCounterfix = 25f;
        if (counterSlots.isEmpty()) {
            counterSlots.add(new CounterSlot(0f, 0f, counterWidth, counterHeight));
            counterSlots.add(new CounterSlot(0f, 0f, counterWidth, counterHeight));
            counterSlots.add(new CounterSlot(0f, 0f, counterWidth, counterHeight));
            counterSlots.add(new CounterSlot(0f, 0f, counterWidth, counterHeight));
        }

        counterSlots.get(0).setBounds(counterStartX + upperCounterfix, counterStartY + counterHeight + counterGap, counterWidth, counterHeight);
        counterSlots.get(1).setBounds(counterStartX + counterWidth + counterGap + upperCounterfix, counterStartY + counterHeight + counterGap, counterWidth, counterHeight);
        counterSlots.get(2).setBounds(counterStartX, counterStartY, counterWidth, counterHeight);
        counterSlots.get(3).setBounds(counterStartX + counterWidth + counterGap, counterStartY, counterWidth, counterHeight);
    }

    private void layoutCounterEntity(CounterSlot slot) {
        if (slot.getEntity() != null) {
            float entityW = slot.getEntity().getRenderWidth();
            float entityH = slot.getEntity().getRenderHeight();
            float centerX = slot.x + (slot.width - entityW) / 2f;
            float centerY = slot.y + (slot.height - entityH) / 2f;
            slot.getEntity().setPosition(centerX, centerY);
        }
    }

    private CounterSlot getCounterSlotAt(float x, float y) {
        for (CounterSlot slot : counterSlots) {
            if (slot.contains(x, y)) {
                return slot;
            }
        }
        return null;
    }

    private CounterSlot getCounterSlotByEntityHit(float x, float y) {
        for (CounterSlot slot : counterSlots) {
            if (slot.getEntity() == null) {
                continue;
            }
            for (Edible edible : slot.getEntity().getIngredients()) {
                if (edible == null || edible.getSprite() == null) {
                    continue;
                }
                Sprite sprite = edible.getSprite();
                if (x >= sprite.getX() && x <= sprite.getX() + sprite.getWidth() && y >= sprite.getY() && y <= sprite.getY() + sprite.getHeight()) {
                    return slot;
                }
            }
        }
        return null;
    }

    private IngredientStack wrap(Edible edible) {
        if (edible == null) {
            return null;
        }
        IngredientStack stack = new IngredientStack();
        stack.add(edible);
        return stack;
    }

    private void setHeldEntityPosition(float mouseX, float mouseY) {
        if (heldEntity == null || heldEntity.isEmpty()) {
            return;
        }
        Edible top = heldEntity.peekTop();
        if (top != null && top.getSprite() != null) {
            heldEntity.setPosition(mouseX - top.getSprite().getWidth() / 2f, mouseY - top.getSprite().getHeight() / 2f);
        }
    }

    private boolean placeHeldEntityOnSlot(CounterSlot slot) {
        if (slot == null || heldEntity == null || heldEntity.isEmpty()) {
            return false;
        }
        if (slot.isEmpty()) {
            slot.setEntity(heldEntity);
            layoutCounterEntity(slot);
            heldEntity = null;
            return true;
        }
        IngredientStack entity = slot.getEntity();
        if (entity != null && entity.canStack() && heldEntity.canStack()) {
            entity.addAll(heldEntity);
            layoutCounterEntity(slot);
            heldEntity = null;
            return true;
        }
        return false;
    }

    private boolean pickupFromSlot(CounterSlot slot, boolean splitTop) {
        if (slot == null || slot.isEmpty()) {
            return false;
        }

        IngredientStack entity = slot.getEntity();
        if (!splitTop || entity.size() <= 1) {
            heldEntity = slot.takeEntity();
            return true;
        }

        Edible top = entity.removeTop();
        heldEntity = new IngredientStack();
        heldEntity.add(top);
        layoutCounterEntity(slot);
        return true;
    }

    private void startStoveCooking() {
        if (heldEntity == null || heldEntity.isEmpty()) {
            return;
        }
        
        // Only steaks and cooked steaks are allowed
        for (Edible edible : heldEntity.getIngredients()) {
            if (!(edible instanceof com.cosmicuisine.item.Steak) && !(edible instanceof CookedSteak)) {
                return;
            }
        }
        
        // Check if adding would exceed max steaks
        if (stoveItems.size() + heldEntity.size() > MAX_STOVE_ITEMS) {
            return;
        }
        
        // Add each steak to the stove with independent timer
        for (Edible edible : heldEntity.getIngredients()) {
            stoveItems.add(edible);
            stoveCookTimers.put(edible, 0f);
        }
        heldEntity.getIngredients().clear();
        heldEntity = null;
        layoutStoveItems();
    }
    
    private void layoutStoveItems() {
        // Position stove items vertically
        float baseX = stoveX + 12f;
        float baseY = stoveY + 12f;
        float verticalGap = 50f;
        
        for (int i = 0; i < stoveItems.size(); i++) {
            Edible edible = stoveItems.get(i);
            float yOffset = i * verticalGap;
            edible.setPosition(baseX, baseY + yOffset);
        }
    }

    private Edible getStoveItemAt(float mouseX, float mouseY) {
        for (int i = stoveItems.size() - 1; i >= 0; i--) {
            Edible edible = stoveItems.get(i);
            if (edible == null || edible.getSprite() == null) {
                continue;
            }
            float itemX = edible.getSprite().getX();
            float itemY = edible.getSprite().getY();
            float itemRight = itemX + edible.getSprite().getWidth();
            float itemTop = itemY + edible.getSprite().getHeight();
            if (mouseX >= itemX && mouseX <= itemRight && mouseY >= itemY && mouseY <= itemTop) {
                return edible;
            }
        }
        return null;
    }

    private void updateStoveCooking(float deltaTime) {
        // Update cooking timers for all items on stove
        List<Edible> itemsToUpdate = new ArrayList<>(stoveItems);
        boolean itemChanged = false;
        
        for (Edible edible : itemsToUpdate) {
            Float cookTime = stoveCookTimers.get(edible);
            if (cookTime == null) cookTime = 0f;
            
            cookTime += deltaTime;
            stoveCookTimers.put(edible, cookTime);
            
            // Transition through cooking stages
            if (cookTime >= OVERCOOKED_TIME) {
                // Steak/Cooked → Overcooked
                if (edible instanceof com.cosmicuisine.item.Steak || edible instanceof CookedSteak) {
                    float x = edible.getX();
                    float y = edible.getY();
                    edible.dispose();
                    OvercookedSteak overcooked = new OvercookedSteak();
                    overcooked.setPosition(x, y);
                    int idx = stoveItems.indexOf(edible);
                    if (idx >= 0) {
                        stoveItems.set(idx, overcooked);
                        stoveCookTimers.remove(edible);
                        stoveCookTimers.put(overcooked, cookTime);
                        itemChanged = true;
                    }
                }
            } else if (cookTime >= STOVE_COOK_TIME) {
                // Steak → Cooked
                if (edible instanceof com.cosmicuisine.item.Steak) {
                    float x = edible.getX();
                    float y = edible.getY();
                    edible.dispose();
                    CookedSteak cooked = new CookedSteak();
                    cooked.setPosition(x, y);
                    int idx = stoveItems.indexOf(edible);
                    if (idx >= 0) {
                        stoveItems.set(idx, cooked);
                        stoveCookTimers.remove(edible);
                        stoveCookTimers.put(cooked, cookTime);
                        itemChanged = true;
                    }
                }
            }
        }
        
        if (itemChanged) {
            layoutStoveItems();
        }
    }
    
    @Override
    public void update(float deltaTime) {
        // Minimal update: layout and handle menu button / pause toggle only
        layoutUi();

        if (timeUp) {
            return;
        }

        if (!paused) {
            elapsedTime += deltaTime;
            if (elapsedTime >= levelDuration) {
                elapsedTime = levelDuration;
                finishLevel(false);
                return;
            }

            float sfxVolume = game.getMasterVolume() * game.getSfxVolume();
            customerManager.update(deltaTime, orderManager, maxCustomersPerLevel, totalCustomersSpawned, sfxVolume);
            
            // Track spawned customers
            int currentCustomerCount = customerManager.getCustomerCount();
            if (currentCustomerCount > previousCustomerCount) {
                totalCustomersSpawned += (currentCustomerCount - previousCustomerCount);
            }
            previousCustomerCount = currentCustomerCount;

            if (totalCustomersSpawned >= maxCustomersPerLevel) {

                finishLevel(true);
                return;
            }
        }

        int mouseX = Gdx.input.getX();
        int mouseY = Gdx.graphics.getHeight() - Gdx.input.getY();
        menuButton.updateHover(mouseX, mouseY);
        boolean leftClicked = Gdx.input.isButtonJustPressed(Input.Buttons.LEFT);
        boolean rightClicked = Gdx.input.isButtonJustPressed(Input.Buttons.RIGHT);
        boolean leftClickHandled = false;


        // Handle glass, counter, and stack interactions if menu is not open
        if (!menuOpen) {
            updateStoveCooking(deltaTime);
            if (leftClicked && heldEntity == null) {
                if (glassesSprite != null) {
                    float glassesLeft = glassesSprite.getX();
                    float glassesRight = glassesSprite.getX() + glassesSprite.getWidth();
                    float glassesBottom = glassesSprite.getY();
                    float glassesTop = glassesSprite.getY() + glassesSprite.getHeight();
                    if (mouseX >= glassesLeft && mouseX <= glassesRight && mouseY >= glassesBottom && mouseY <= glassesTop) {
                        heldEntity = wrap(new EmptyGlass());
                        leftClickHandled = true;
                    }
                }
            }

            if (leftClicked && heldEntity != null) {
                if (mouseX >= juicerX - juicerWidth / 2f && mouseX <= juicerX + juicerWidth / 2f &&
                    mouseY >= juicerY && mouseY <= juicerY + juicerHeight) {
                    Edible top = heldEntity.peekTop();
                    if (top instanceof EmptyGlass) {
                        top.dispose();
                        heldEntity.getIngredients().clear();
                        heldEntity.add(new FilledGlass());
                    }
                }
            }

            if (leftClicked && heldEntity == null) {
                CounterSlot slot = getCounterSlotByEntityHit(mouseX, mouseY);
                if (slot == null) {
                    slot = getCounterSlotAt(mouseX, mouseY);
                }
                if (slot != null) {
                    if (pickupFromSlot(slot, false)) {
                        leftClickHandled = true;
                    }
                } else if (mouseX >= stoveX && mouseX <= stoveX + stoveWidth && mouseY >= stoveY && mouseY <= stoveY + stoveHeight) {
                    Edible pickedStoveItem = getStoveItemAt(mouseX, mouseY);
                    if (pickedStoveItem != null) {
                        stoveItems.remove(pickedStoveItem);
                        stoveCookTimers.remove(pickedStoveItem);
                        heldEntity = wrap(pickedStoveItem);
                        layoutStoveItems();
                        leftClickHandled = true;
                    }
                } else if (steakStackSprite != null && mouseX >= steakStackSprite.getX() && mouseX <= steakStackSprite.getX() + steakStackSprite.getWidth() && mouseY >= steakStackSprite.getY() && mouseY <= steakStackSprite.getY() + steakStackSprite.getHeight()) {
                    heldEntity = wrap(new com.cosmicuisine.item.Steak());
                    leftClickHandled = true;
                } else if (cheeseStackSprite != null && mouseX >= cheeseStackSprite.getX() && mouseX <= cheeseStackSprite.getX() + cheeseStackSprite.getWidth() && mouseY >= cheeseStackSprite.getY() && mouseY <= cheeseStackSprite.getY() + cheeseStackSprite.getHeight()) {
                    heldEntity = wrap(new Cheese());
                    leftClickHandled = true;
                } else if (bunStackSprite != null && mouseX >= bunStackSprite.getX() && mouseX <= bunStackSprite.getX() + bunStackSprite.getWidth() && mouseY >= bunStackSprite.getY() && mouseY <= bunStackSprite.getY() + bunStackSprite.getHeight()) {
                    heldEntity = wrap(new LowerBun());
                    leftClickHandled = true;
                }
            }

            if (rightClicked && heldEntity == null) {
                CounterSlot slot = getCounterSlotAt(mouseX, mouseY);
                if (slot != null) {
                    pickupFromSlot(slot, true);
                } else if (bunStackSprite != null && mouseX >= bunStackSprite.getX() && mouseX <= bunStackSprite.getX() + bunStackSprite.getWidth() && mouseY >= bunStackSprite.getY() && mouseY <= bunStackSprite.getY() + bunStackSprite.getHeight()) {
                    heldEntity = wrap(new UpperBun());
                }
            }

            if (leftClicked && heldEntity != null && !leftClickHandled) {
                if (customerManager.getCustomerAt(mouseX, mouseY) != null) {
                    int customerCountBefore = customerManager.getCustomerCount();
                    if (customerManager.tryServeCustomer(mouseX, mouseY, heldEntity, orderManager)) {
                        int customerCountAfter = customerManager.getCustomerCount();
                        if (customerCountAfter < customerCountBefore) {
                            customersSatisfied++;
                            if (satisfiedSound != null) {
                                float vol = game.getMasterVolume() * game.getSfxVolume();
                                satisfiedSound.play(vol);
                            }
                        }
                        heldEntity.dispose();
                        heldEntity = null;
                    }
                    leftClickHandled = true;
                } else if (mouseX >= stoveX && mouseX <= stoveX + stoveWidth && mouseY >= stoveY && mouseY <= stoveY + stoveHeight) {
                    startStoveCooking();
                } else {
                    CounterSlot slot = getCounterSlotAt(mouseX, mouseY);
                    if (slot != null) {
                        placeHeldEntityOnSlot(slot);
                    }
                }
            }
        }

        // Update held stack position to follow cursor
        if (heldEntity != null && !heldEntity.isEmpty()) {
            setHeldEntityPosition(mouseX, mouseY);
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
        }
        // Toggle debug lines with Ctrl + D
        if ((Gdx.input.isKeyPressed(Input.Keys.CONTROL_LEFT) || Gdx.input.isKeyPressed(Input.Keys.CONTROL_RIGHT))
                && Gdx.input.isKeyJustPressed(Input.Keys.D)) {
            DebugLines = !DebugLines;
        }
        if (leftClicked && menuButton.isClicked(mouseX, mouseY)) {
            menuOpen = !menuOpen;
            paused = menuOpen;
            if (!menuOpen) {
                menuOptionsOpen = false;
            }
        }

        // Check recycle bin click (delete held item)
        if (leftClicked) {
            if (mouseX >= binX && mouseX <= binX + binW && mouseY >= binY && mouseY <= binY + binH) {
                if (heldEntity != null) {
                    heldEntity.dispose();
                    heldEntity = null;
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
        if (steakStackSprite != null) {
            steakStackSprite.draw(batch);
        }
        // draw counter stacks and stove contents
        for (CounterSlot slot : counterSlots) {
            if (slot.getEntity() != null) {
                for (Edible edible : slot.getEntity().getIngredients()) {
                    if (edible != null && edible.getSprite() != null) {
                        edible.getSprite().draw(batch);
                    }
                }
            }
        }
        // Draw stove items
        for (Edible edible : stoveItems) {
            if (edible != null && edible.getSprite() != null) {
                edible.getSprite().draw(batch);
            }
        }
        customerManager.render(batch, font, orderManager);
        // draw held stack on top
        if (heldEntity != null) {
            for (Edible edible : heldEntity.getIngredients()) {
                if (edible != null && edible.getSprite() != null) {
                    edible.getSprite().draw(batch);
                }
            }
        }
        batch.end();

        // Update bgm volume dynamically
        if (bgmA2 != null) {
            bgmA2.setVolume(game.getMasterVolume() * game.getMusicVolume() * BGM_A2_VOLUME);
        }

        // If no background image, fill with a dark color
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        if (backgroundSprite == null) {
            shapeRenderer.setColor(0.02f, 0.02f, 0.1f, 1f);
            shapeRenderer.rect(0, 0, CosmicCuisineGame.SCREEN_WIDTH, CosmicCuisineGame.SCREEN_HEIGHT);
        }
        shapeRenderer.end();

        if (DebugLines) {
            renderDebugLines(shapeRenderer);
        }

        menuButton.render(shapeRenderer, batch, smallFont);

        // render circular clock beside the menu button
        float progress = MathUtils.clamp(elapsedTime / levelDuration, 0f, 1f);
        float timeRemaining = levelDuration - elapsedTime;
        boolean isLastTenSeconds = timeRemaining <= 10f && timeRemaining > 0f;
        
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        shapeRenderer.setColor(0.06f, 0.06f, 0.08f, 0.88f);
        shapeRenderer.circle(clockX, clockY, clockRadius);
        shapeRenderer.end();

        // Draw filled arc for progress
        if (progress > 0f) {
            shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
            Color arcColor = isLastTenSeconds ? Color.RED : Color.GREEN;
            shapeRenderer.setColor(arcColor);
            
            // Draw filled arc as triangular segments from center
            float segments = Math.max(30, (int)(progress * 360f / 4f));
            float angleStep = (progress * 360f) / segments;
            
            for (int i = 0; i < segments; i++) {
                float angle1 = 90f - i * angleStep;
                float angle2 = 90f - (i + 1) * angleStep;
                float rad1 = (float) Math.toRadians(angle1);
                float rad2 = (float) Math.toRadians(angle2);
                
                float x1 = clockX + clockRadius * (float) Math.cos(rad1);
                float y1 = clockY + clockRadius * (float) Math.sin(rad1);
                float x2 = clockX + clockRadius * (float) Math.cos(rad2);
                float y2 = clockY + clockRadius * (float) Math.sin(rad2);
                
                shapeRenderer.triangle(clockX, clockY, x1, y1, x2, y2);
            }
            shapeRenderer.end();
        }

        shapeRenderer.begin(ShapeRenderer.ShapeType.Line);
        shapeRenderer.setColor(Color.WHITE);
        shapeRenderer.circle(clockX, clockY, clockRadius);
        shapeRenderer.end();

        batch.begin();
        font.getData().setScale(0.70f);
        font.setColor(progress >= 1f ? Color.RED : Color.WHITE);
        // String timeText = String.format("%03ds", Math.max(0, Math.round(levelDuration - elapsedTime)));
        // layout.setText(font, timeText);
        // font.draw(batch, timeText, clockX - layout.width / 2f, clockY + layout.height / 2f);
        batch.end();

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
                
            }
        }
    }

    private void finishLevel(boolean levelCompleted) {
        if (bgmA2 != null) {
            bgmA2.stop();
        }
        if (levelCompleted) {
            game.unlockLevel(levelNumber + 1);
        }
        game.setScreen(new LevelCompleteScreen(game, elapsedTime, totalCustomersSpawned, customersSatisfied, levelCompleted));
    }

    private void renderDebugLines(ShapeRenderer shapeRenderer) {
        shapeRenderer.begin(ShapeRenderer.ShapeType.Line);
        shapeRenderer.setColor(Color.YELLOW);
        shapeRenderer.rect(juicerX - juicerWidth / 2f, juicerY, juicerWidth, juicerHeight);

        shapeRenderer.setColor(Color.ORANGE);
        shapeRenderer.rect(stoveX, stoveY, stoveWidth, stoveHeight);

        shapeRenderer.setColor(Color.SKY);
        for (CounterSlot slot : counterSlots) {
            shapeRenderer.rect(slot.x, slot.y, slot.width, slot.height);
        }

        shapeRenderer.setColor(Color.FIREBRICK);
        shapeRenderer.rect(binX, binY, binW, binH);

        if (cheeseStackSprite != null) {
            shapeRenderer.setColor(Color.ORANGE);
            shapeRenderer.rect(cheeseStackSprite.getX(), cheeseStackSprite.getY(), cheeseStackSprite.getWidth(), cheeseStackSprite.getHeight());
        }
        if (bunStackSprite != null) {
            shapeRenderer.setColor(Color.LIME);
            shapeRenderer.rect(bunStackSprite.getX(), bunStackSprite.getY(), bunStackSprite.getWidth(), bunStackSprite.getHeight());
        }
        if (steakStackSprite != null) {
            shapeRenderer.setColor(Color.PURPLE);
            shapeRenderer.rect(steakStackSprite.getX(), steakStackSprite.getY(), steakStackSprite.getWidth(), steakStackSprite.getHeight());
        }
        shapeRenderer.end();
    }

    private int calculateMaxCustomersPerLevel(int level) {
        level = Math.max(1, Math.min(level, 10));
        return Math.round(MathUtils.lerp(6f, 10f, (level - 1) / 9f));
    }

    private int calculateMaxCustomer(int level) {
        level = Math.max(1, Math.min(level, 10));
        return Math.round(MathUtils.lerp(2f, 6f, (level - 1) / 9f));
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
        if (steakStackTexture != null) {
            steakStackTexture.dispose();
        }
        // Dispose all stove items
        for (Edible edible : stoveItems) {
            if (edible != null) {
                edible.dispose();
            }
        }
        stoveItems.clear();
        for (CounterSlot slot : counterSlots) {
            if (slot.getEntity() != null) {
                slot.getEntity().dispose();
            }
        }
        if (upperBun != null) upperBun.dispose();
        if (lowerBun != null) lowerBun.dispose();
        if (steak != null) steak.dispose();
        if (cheese != null) cheese.dispose();
        if (heldEntity != null) heldEntity.dispose();
        customerManager.dispose();
        orderManager.dispose();
        if (bgmA2 != null) {
            bgmA2.stop();
            bgmA2.dispose();
        }
        if (satisfiedSound != null) {
            satisfiedSound.dispose();
        }
    }
}
