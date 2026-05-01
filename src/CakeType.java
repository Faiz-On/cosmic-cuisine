package com.cakeshop.game;

import com.badlogic.gdx.graphics.Color;

public enum CakeType {
    CHOCOLATE("Chocolate Cake", 8, 5.0f, new Color(0.35f, 0.18f, 0.05f, 1f), new Color(0.20f, 0.10f, 0.02f, 1f)),
    STRAWBERRY("Strawberry Cake", 12, 6.0f, new Color(1f, 0.5f, 0.6f, 1f), new Color(0.9f, 0.2f, 0.3f, 1f)),
    VANILLA("Vanilla Cake", 10, 4.5f, new Color(1f, 0.97f, 0.87f, 1f), new Color(0.95f, 0.85f, 0.60f, 1f)),
    BLUEBERRY("Blueberry Cake", 14, 6.5f, new Color(0.4f, 0.4f, 0.9f, 1f), new Color(0.2f, 0.2f, 0.7f, 1f)),
    CARROT("Carrot Cake", 11, 5.5f, new Color(0.9f, 0.55f, 0.2f, 1f), new Color(0.7f, 0.35f, 0.1f, 1f)),
    LEMON("Lemon Cake", 13, 5.0f, new Color(1f, 0.97f, 0.4f, 1f), new Color(0.95f, 0.85f, 0.15f, 1f)),
    RAINBOW("Rainbow Cake", 20, 8.0f, new Color(1f, 0.5f, 0.5f, 1f), new Color(0.6f, 0.3f, 0.9f, 1f)),
    WEDDING("Wedding Cake", 25, 10.0f, new Color(1f, 1f, 1f, 1f), new Color(0.9f, 0.85f, 0.85f, 1f));

    public final String displayName;
    public final int price;
    public final float bakeTime;
    public final Color bodyColor;
    public final Color frostingColor;

    CakeType(String displayName, int price, float bakeTime, Color bodyColor, Color frostingColor) {
        this.displayName = displayName;
        this.price = price;
        this.bakeTime = bakeTime;
        this.bodyColor = bodyColor;
        this.frostingColor = frostingColor;
    }
}
