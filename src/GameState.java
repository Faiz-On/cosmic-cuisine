package com.cakeshop.game;

import com.badlogic.gdx.math.MathUtils;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class GameState {
    // Core state
    private int money;
    private int level;
    private float timeRemaining;
    private boolean gameOver;
    private boolean levelComplete;
    private int totalCustomersServed;
    private int totalCustomersLost;
    private int levelGoal;
    private int combo;
    private int maxCombo;
    private float comboTimer;
    private static final float COMBO_DECAY = 4f;

    // Entities
    private List<Customer> customers;
    private BakingStation[] stations;
    private List<FloatingText> floatingTexts;

    // Spawning
    private float customerSpawnTimer;
    private float spawnInterval;
    private boolean[] slotOccupied;

    // Selected cake in hand
    private CakeType heldCake;
    private int heldCakeSourceStation = -1;

    // Upgrade flags
    private boolean fastOven;
    private boolean extraPatience;
    private boolean autoServe;

    // Popup messages
    public record FloatingText(String text, float x, float y, float life, float maxLife, float r, float g, float b) {}

    public GameState(int level) {
        this.level = level;
        this.money = 0;
        this.timeRemaining = Constants.LEVEL_DURATION + (level - 1) * 10f;
        this.gameOver = false;
        this.levelComplete = false;
        this.totalCustomersServed = 0;
        this.totalCustomersLost = 0;
        this.combo = 0;
        this.maxCombo = 0;
        this.comboTimer = 0f;

        // Level goals (earn this much money to pass)
        this.levelGoal = 50 + (level - 1) * 40;

        this.customers = new ArrayList<>();
        this.floatingTexts = new ArrayList<>();
        this.slotOccupied = new boolean[Constants.MAX_CUSTOMERS];

        // Initialize baking stations (more stations at higher levels)
        int numStations = Math.min(Constants.MAX_BAKE_STATIONS, 1 + (level - 1) / 2);
        this.stations = new BakingStation[numStations];
        for (int i = 0; i < numStations; i++) {
            stations[i] = new BakingStation(i);
        }

        // Spawn timing - gets tougher with levels
        this.spawnInterval = Math.max(4f, Constants.CUSTOMER_ARRIVAL_INTERVAL - level * 0.5f);
        this.customerSpawnTimer = 2f; // first customer arrives after 2s

        this.heldCake = null;
        this.heldCakeSourceStation = -1;

        this.fastOven = false;
        this.extraPatience = false;
    }

    public void update(float delta) {
        if (gameOver || levelComplete) return;

        timeRemaining -= delta;
        if (timeRemaining <= 0) {
            timeRemaining = 0;
            levelComplete = true;
            return;
        }

        // Update combo timer
        if (combo > 0) {
            comboTimer -= delta;
            if (comboTimer <= 0) {
                combo = 0;
            }
        }

        // Spawn customers
        customerSpawnTimer -= delta;
        if (customerSpawnTimer <= 0) {
            spawnCustomer();
            customerSpawnTimer = spawnInterval + MathUtils.random(-1f, 1f);
        }

        // Update customers
        Iterator<Customer> custIt = customers.iterator();
        while (custIt.hasNext()) {
            Customer c = custIt.next();
            c.update(delta);
            if (c.isOffScreen()) {
                slotOccupied[c.getSlotIndex()] = false;
                if (c.getState() == Customer.State.LEAVING_SAD) {
                    totalCustomersLost++;
                }
                custIt.remove();
            }
        }

        // Update stations
        for (BakingStation station : stations) {
            station.update(delta);
        }

        // Update floating texts
        Iterator<FloatingText> textIt = floatingTexts.iterator();
        while (textIt.hasNext()) {
            FloatingText ft = textIt.next();
            // FloatingText is a record (immutable), we track externally
            // Actually we need mutable - see field update approach
            textIt.remove(); // Re-add with updated life below
        }
        // Update floating texts life separately
        updateFloatingTexts(delta);

        // Check game over (all time gone)
        if (timeRemaining <= 0) {
            levelComplete = true;
        }
    }

    private List<FloatingTextMutable> mutableTexts = new ArrayList<>();

    public static class FloatingTextMutable {
        public String text;
        public float x, y;
        public float life, maxLife;
        public float r, g, b;

        FloatingTextMutable(String text, float x, float y, float maxLife, float r, float g, float b) {
            this.text = text; this.x = x; this.y = y;
            this.life = maxLife; this.maxLife = maxLife;
            this.r = r; this.g = g; this.b = b;
        }
    }

    private void updateFloatingTexts(float delta) {
        mutableTexts.removeIf(ft -> {
            ft.life -= delta;
            ft.y += delta * 40f;
            return ft.life <= 0;
        });
    }

    public void addFloatingText(String text, float x, float y, float r, float g, float b) {
        mutableTexts.add(new FloatingTextMutable(text, x, y, 2f, r, g, b));
    }

    private void spawnCustomer() {
        // Find free slot
        int freeSlot = -1;
        int[] shuffled = shuffleSlots();
        for (int s : shuffled) {
            if (!slotOccupied[s]) {
                freeSlot = s;
                break;
            }
        }
        if (freeSlot == -1) return; // No free slots

        float maxPat = Constants.CUSTOMER_PATIENCE_MAX + (extraPatience ? 8f : 0f) - (level - 1) * 1.5f;
        maxPat = Math.max(10f, maxPat);

        Customer c = new Customer(freeSlot, maxPat);
        customers.add(c);
        slotOccupied[freeSlot] = true;
    }

    private int[] shuffleSlots() {
        int[] slots = new int[Constants.MAX_CUSTOMERS];
        for (int i = 0; i < slots.length; i++) slots[i] = i;
        for (int i = slots.length - 1; i > 0; i--) {
            int j = MathUtils.random(i);
            int tmp = slots[i]; slots[i] = slots[j]; slots[j] = tmp;
        }
        return slots;
    }

    // Player actions
    public boolean pickUpCake(int stationIndex) {
        if (stationIndex < 0 || stationIndex >= stations.length) return false;
        BakingStation station = stations[stationIndex];
        if (station.isDone()) {
            heldCake = station.getCakeType();
            heldCakeSourceStation = stationIndex;
            station.takeCake();
            return true;
        }
        return false;
    }

    public boolean serveCake(int customerIndex) {
        if (heldCake == null) return false;
        Customer target = getCustomerAtSlot(customerIndex);
        if (target == null || !target.isWaiting()) return false;

        CakeType ordered = target.getOrder();
        boolean correct = ordered == heldCake;

        int earned = heldCake.price;
        int tip = target.calculateTip();

        if (!correct) {
            tip = 0;
            earned = (int)(earned * 0.5f); // Half price for wrong cake
            addFloatingText("Wrong cake! -tip", target.getX(), target.getY() + 150f, 0.9f, 0.2f, 0.1f);
        } else {
            // Combo
            combo++;
            maxCombo = Math.max(maxCombo, combo);
            comboTimer = COMBO_DECAY;
            if (combo > 1) {
                addFloatingText("COMBO x" + combo + "!", target.getX(), target.getY() + 160f, 1f, 0.8f, 0f);
                tip += combo;
            }
            if (tip == Constants.BASE_TIP_PERFECT) {
                addFloatingText("Perfect! +" + tip, target.getX(), target.getY() + 145f, 0.2f, 0.9f, 0.2f);
            }
        }

        int total = earned + tip;
        money += total;
        totalCustomersServed++;
        target.serve();
        heldCake = null;
        heldCakeSourceStation = -1;

        addFloatingText("$" + total, target.getX() + 30f, target.getY() + 130f, 0.2f, 0.85f, 0.2f);
        return true;
    }

    public boolean startBaking(int stationIndex, CakeType type) {
        if (stationIndex < 0 || stationIndex >= stations.length) return false;
        BakingStation station = stations[stationIndex];
        if (!station.isEmpty()) return false;
        station.startBaking(type);
        return true;
    }

    public boolean clearBurned(int stationIndex) {
        if (stationIndex < 0 || stationIndex >= stations.length) return false;
        BakingStation station = stations[stationIndex];
        if (!station.isBurned()) return false;
        station.clearBurned();
        addFloatingText("Cleared!", station.getX() + 30f, station.getY() + 100f, 0.8f, 0.5f, 0.2f);
        return true;
    }

    public void dropHeldCake() {
        heldCake = null;
        heldCakeSourceStation = -1;
    }

    // Helpers
    public Customer getCustomerAtSlot(int slot) {
        for (Customer c : customers) {
            if (c.getSlotIndex() == slot && c.isWaiting()) return c;
        }
        return null;
    }

    // Getters
    public int getMoney() { return money; }
    public int getLevel() { return level; }
    public float getTimeRemaining() { return timeRemaining; }
    public boolean isGameOver() { return gameOver; }
    public boolean isLevelComplete() { return levelComplete; }
    public int getLevelGoal() { return levelGoal; }
    public List<Customer> getCustomers() { return customers; }
    public BakingStation[] getStations() { return stations; }
    public List<FloatingTextMutable> getFloatingTexts() { return mutableTexts; }
    public CakeType getHeldCake() { return heldCake; }
    public int getHeldCakeSourceStation() { return heldCakeSourceStation; }
    public int getTotalCustomersServed() { return totalCustomersServed; }
    public int getTotalCustomersLost() { return totalCustomersLost; }
    public int getCombo() { return combo; }
    public int getMaxCombo() { return maxCombo; }
    public boolean hasHeldCake() { return heldCake != null; }
    public boolean isLevelPassed() { return money >= levelGoal; }
}
