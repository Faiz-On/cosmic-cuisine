package com.cosmicuisine.manager;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.MathUtils;
import com.cosmicuisine.CosmicCuisineGame;
import com.cosmicuisine.entity.Customer;
import com.cosmicuisine.item.Edible;
import com.cosmicuisine.item.IngredientStack;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CustomerManager {
    private final List<Customer> customers = new ArrayList<>();
    private final Map<Integer, Texture> customerTextures = new HashMap<>();
    private final Texture whitePixel;
    private final int maxCustomer;
    private final Sound spawnSound;
    private final Sound disappointedSound;
    private float lastCustomerTimer = 0f;
    private float secondTimer = 0f;
    private int totalCustomersSpawned = 0;

    public CustomerManager(int maxCustomer) {
        this.maxCustomer = maxCustomer;
        loadCustomerTextures();
        whitePixel = createWhitePixel();
        Sound s1 = null;
        Sound s2 = null;
        try {
            s1 = Gdx.audio.newSound(Gdx.files.internal("assets/music/spawns.mp3"));
        } catch (Exception ignored) {
        }
        try {
            s2 = Gdx.audio.newSound(Gdx.files.internal("assets/music/disappointed.mp3"));
        } catch (Exception ignored) {
        }
        spawnSound = s1;
        disappointedSound = s2;
    }

    public void update(float deltaTime, OrderManager orderManager, int maxCustomersPerLevel, float sfxVolume) {
        if(customers.size() < maxCustomer)
            lastCustomerTimer += deltaTime;

        secondTimer += deltaTime;

        for (int i = customers.size() - 1; i >= 0; i--) {
            Customer customer = customers.get(i);
            customer.update(deltaTime);
            if (customer.isTimedOut()) {
                customers.remove(i);
                lastCustomerTimer = 0f;
                if (disappointedSound != null) {
                    disappointedSound.play(sfxVolume);
                }
            }
        }

        if (orderManager == null || customers.size() >= maxCustomer || totalCustomersSpawned >= maxCustomersPerLevel) {
            return;
        }

        while (secondTimer >= 1f && customers.size() < maxCustomer && totalCustomersSpawned < maxCustomersPerLevel) {
            secondTimer -= 1f;
            if (lastCustomerTimer >= 5f || MathUtils.random() < 0.2f) {
                spawnCustomer(orderManager, sfxVolume);
                break;
            }
        }
    }

    public void render(SpriteBatch batch, BitmapFont font, OrderManager orderManager) {
        for (Customer customer : customers) {
            Sprite sprite = customer.getSprite();
            if (sprite != null) {
                sprite.draw(batch);
            }

            renderOrderBubble(batch, font, customer, orderManager);
        }
        batch.setColor(Color.WHITE);
    }

    public boolean hasCustomerAt(float x, float y) {
        return getCustomerAt(x, y) != null;
    }

    public Customer getCustomerAt(float x, float y) {
        for (int i = customers.size() - 1; i >= 0; i--) {
            Customer customer = customers.get(i);
            if (customer.contains(x, y)) {
                return customer;
            }
        }
        return null;
    }

    public boolean tryServeCustomer(float x, float y, IngredientStack heldEntity, OrderManager orderManager) {
        Customer customer = getCustomerAt(x, y);
        if (customer == null || heldEntity == null || orderManager == null) {
            return false;
        }

        Integer matchingMenuId = orderManager.findMatchingMenuId(heldEntity, customer.getOrderIds());
        if (matchingMenuId == null) {
            return false;
        }

        boolean customerHasMoreOrders = customer.removeServedOrder(matchingMenuId);
        if (!customerHasMoreOrders) {
            customer.setOrderFulfilled();
            customers.remove(customer);
            lastCustomerTimer = 0f;
        } else {
            List<Class<? extends Edible>> newIngredients = orderManager.buildRequiredIngredients(customer.getOrderIds());
            customer.rebuildRequiredIngredients(newIngredients);
            lastCustomerTimer = 0f;
        }
        return true;
    }

    public int getCustomerCount() {
        return customers.size();
    }

    public List<Customer> getCustomers() {
        return new ArrayList<>(customers);
    }

    public void addCustomer(Customer customer) {
        customers.add(customer);
    }

    public int getTotalCustomersSpawned() {
        return totalCustomersSpawned;
    }

    public int getMaxCustomers() {
        return maxCustomer;
    }

    public void dispose() {
        if (whitePixel != null) {
            whitePixel.dispose();
        }
        for (Texture texture : customerTextures.values()) {
            if (texture != null) {
                texture.dispose();
            }
        }
        customerTextures.clear();
        if (spawnSound != null) {
            spawnSound.dispose();
        }
        if (disappointedSound != null) {
            disappointedSound.dispose();
        }
    }

    private void spawnCustomer(OrderManager orderManager, float sfxVolume) {
        int roll = MathUtils.random(100);
        int customerType = roll < 50 ? 1 : roll < 90 ? 2 : 0; // glorp, ylorp, plorp
        
        List<Integer> orderIds = orderManager.createRandomOrderIds();
        List<Class<? extends Edible>> requiredIngredients = orderManager.buildRequiredIngredients(orderIds);

        Texture customerTexture = customerTextures.get(customerType);
        Sprite sprite = customerTexture == null ? null : new Sprite(customerTexture);
        float spriteWidth = CosmicCuisineGame.SCREEN_WIDTH * 0.06f;
        float spriteHeight = CosmicCuisineGame.SCREEN_HEIGHT * 0.13f;
        if (sprite != null) {
            sprite.setSize(spriteWidth, spriteHeight);
        }

        float x = 200f;
        float y = CosmicCuisineGame.SCREEN_HEIGHT * 0.6f;
        for (int i = 0; i < 25; i++) {
            float candidateX = MathUtils.random(200f, CosmicCuisineGame.SCREEN_WIDTH - 200f - spriteWidth);
            float candidateY = MathUtils.random(CosmicCuisineGame.SCREEN_HEIGHT * 0.6f, CosmicCuisineGame.SCREEN_HEIGHT - 50f - spriteHeight);
            if (!isSpawnOccupied(candidateX, candidateY)) {
                x = candidateX;
                y = candidateY;
                break;
            }
        }

        float maxWaitTime = getMaxWaitTimeForCustomerType(customerType, orderIds.size());
        Customer customer = new Customer(x, y, customerType, sprite, orderIds, requiredIngredients, maxWaitTime);
        customers.add(customer);
        totalCustomersSpawned++;
        if (spawnSound != null) {
            spawnSound.play(sfxVolume);
        }
        secondTimer = 0f;
    }

    private boolean isSpawnOccupied(float x, float y) {
        for (Customer customer : customers) {
            float dx = customer.getX() - x;
            float dy = customer.getY() - y;
            float distance = (float) Math.sqrt(dx * dx + dy * dy);
            if (distance < 100f) {
                return true;
            }

            Sprite sprite = customer.getSprite();
            if (sprite != null) {
                List<Integer> orderIds = customer.getOrderIds();
                float iconWidth = 100f;
                float iconHeight = 80f;
                float padding = 8f;
                float bubbleWidth = orderIds.size() * iconWidth + (orderIds.size() + 1) * padding;
                float bubbleHeight = iconHeight + padding * 2f;
                float bubbleX = Math.min(CosmicCuisineGame.SCREEN_WIDTH - bubbleWidth - 20f, sprite.getX() + sprite.getWidth() + 18f);
                float bubbleY = Math.min(CosmicCuisineGame.SCREEN_HEIGHT - bubbleHeight - 20f, sprite.getY() + sprite.getHeight() - bubbleHeight * 0.2f);
                if (x >= bubbleX && x <= bubbleX + bubbleWidth && y >= bubbleY && y <= bubbleY + bubbleHeight) {
                    return true;
                }
            }
        }
        return false;
    }

    private void loadCustomerTextures() {
        customerTextures.put(0, new Texture(Gdx.files.internal("assets/images/plorp.png")));
        customerTextures.put(1, new Texture(Gdx.files.internal("assets/images/glorp.png")));
        customerTextures.put(2, new Texture(Gdx.files.internal("assets/images/ylorp.png")));
    }

    private Texture createWhitePixel() {
        Pixmap pixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pixmap.setColor(Color.WHITE);
        pixmap.fill();
        Texture texture = new Texture(pixmap);
        pixmap.dispose();
        return texture;
    }

    private void renderOrderBubble(SpriteBatch batch, BitmapFont font, Customer customer, OrderManager orderManager) {
        if (whitePixel == null || orderManager == null) {
            return;
        }

        Sprite sprite = customer.getSprite();
        if (sprite == null) {
            return;
        }

        List<Integer> orderIds = customer.getOrderIds();
        if (orderIds.isEmpty()) {
            return;
        }

        float iconWidth = 100f;
        float iconHeight = 80f;
        float padding = 8f;
        float bubbleWidth = orderIds.size() * iconWidth + (orderIds.size() + 1) * padding;
        float bubbleHeight = iconHeight + padding * 2f;
        float bubbleX = Math.min(CosmicCuisineGame.SCREEN_WIDTH - bubbleWidth - 20f, sprite.getX() + sprite.getWidth() + 18f);
        float bubbleY = Math.min(CosmicCuisineGame.SCREEN_HEIGHT - bubbleHeight - 20f, sprite.getY() + sprite.getHeight() - bubbleHeight * 0.2f);
        float progress = 1f - MathUtils.clamp(customer.getWaitTime() / customer.getMaxWaitTime(), 0f, 1f);

        // Draw lower rectangle (white background, full width)
        batch.setColor(Color.WHITE);
        batch.draw(whitePixel, bubbleX, bubbleY, bubbleWidth, bubbleHeight);

        // Draw upper rectangle (green progress bar, dynamic width)
        float greenWidth = bubbleWidth * progress;
        batch.setColor(0f, 1f, 0f, 0.88f);
        batch.draw(whitePixel, bubbleX, bubbleY, greenWidth, bubbleHeight);

        // Draw menu icons
        batch.setColor(Color.WHITE);
        for (int i = 0; i < orderIds.size(); i++) {
            Texture texture = orderManager.getMenuTexture(orderIds.get(i));
            if (texture == null) {
                continue;
            }
            float iconX = bubbleX + padding + i * (iconWidth + padding);
            float iconY = bubbleY + padding;
            batch.draw(texture, iconX, iconY, iconWidth, iconHeight);
        }

        batch.setColor(Color.WHITE);
    }

    private float getMaxWaitTimeForCustomerType(int customerType, int orderCount) {
        float baseWaitTime;
        switch (customerType) {
            case 0:
                baseWaitTime = 15f;
                break;
            case 1:
                baseWaitTime = 25f;
                break;
            default:
                baseWaitTime = 35f;
                break;
        }
        return baseWaitTime * Math.max(1, orderCount);
    }
}
