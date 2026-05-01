package com.cakeshop.game;

public class Constants {
    public static final float WORLD_WIDTH = 1280f;
    public static final float WORLD_HEIGHT = 720f;

    // Timing
    public static final float CUSTOMER_PATIENCE_MAX = 30f;
    public static final float CUSTOMER_PATIENCE_FAST = 20f;
    public static final float BAKE_TIME_BASE = 5f;
    public static final float CUSTOMER_ARRIVAL_INTERVAL = 8f;
    public static final float LEVEL_DURATION = 120f; // 2 minutes per level

    // Customer slots
    public static final int MAX_CUSTOMERS = 4;
    public static final float COUNTER_Y = 80f;
    public static final float COUNTER_START_X = 200f;
    public static final float COUNTER_SPACING = 250f;

    // Baking stations
    public static final int MAX_BAKE_STATIONS = 3;
    public static final float STATION_Y = 350f;
    public static final float STATION_START_X = 200f;
    public static final float STATION_SPACING = 350f;

    // Scoring
    public static final int BASE_TIP_PERFECT = 5;
    public static final int BASE_TIP_GOOD = 3;
    public static final int BASE_TIP_POOR = 1;
    public static final int CAKE_PRICES[] = {8, 12, 15, 18, 22};

    // Visual
    public static final float CUSTOMER_WIDTH = 80f;
    public static final float CUSTOMER_HEIGHT = 110f;
    public static final float CAKE_SIZE = 70f;
    public static final float STATION_WIDTH = 120f;
    public static final float STATION_HEIGHT = 90f;

    // Colors (r,g,b,a)
    public static final float[] COLOR_CREAM = {1f, 0.96f, 0.88f, 1f};
    public static final float[] COLOR_PINK = {1f, 0.71f, 0.76f, 1f};
    public static final float[] COLOR_BROWN = {0.55f, 0.27f, 0.07f, 1f};
    public static final float[] COLOR_GOLD = {1f, 0.84f, 0.0f, 1f};
    public static final float[] COLOR_GREEN = {0.40f, 0.80f, 0.40f, 1f};
    public static final float[] COLOR_PURPLE = {0.60f, 0.20f, 0.80f, 1f};
    public static final float[] COLOR_BLUE = {0.20f, 0.60f, 1.0f, 1f};
    public static final float[] COLOR_RED = {0.90f, 0.20f, 0.20f, 1f};
}
