package com.cakeshop.game;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Rectangle;

public class BakingStation {
    public enum State { EMPTY, BAKING, DONE, BURNED }

    private float x, y;
    private State state;
    private CakeType cakeType;
    private float bakeTimer;
    private float maxBakeTime;
    private float burnTime; // time after done before burning
    private float burnTimer;
    private int index;
    private float animTimer;
    private boolean isSelected;

    private static final float BURN_GRACE = 15f; // seconds before burning

    public BakingStation(int index) {
        this.index = index;
        this.x = Constants.STATION_START_X + index * Constants.STATION_SPACING;
        this.y = Constants.STATION_Y;
        this.state = State.EMPTY;
        this.isSelected = false;
    }

    public void update(float delta) {
        animTimer += delta;

        switch (state) {
            case BAKING:
                bakeTimer += delta;
                if (bakeTimer >= maxBakeTime) {
                    state = State.DONE;
                    burnTimer = 0f;
                }
                break;
            case DONE:
                burnTimer += delta;
                if (burnTimer >= BURN_GRACE) {
                    state = State.BURNED;
                }
                break;
            case BURNED:
            case EMPTY:
                break;
        }
    }

    public boolean startBaking(CakeType type) {
        if (state != State.EMPTY) return false;
        this.cakeType = type;
        this.state = State.BAKING;
        this.bakeTimer = 0f;
        this.maxBakeTime = type.bakeTime;
        this.burnTimer = 0f;
        return true;
    }

    public CakeType takeCake() {
        if (state == State.DONE || state == State.BURNED) {
            CakeType taken = (state == State.DONE) ? cakeType : null; // null = burned
            boolean wasBurned = (state == State.BURNED);
            state = State.EMPTY;
            cakeType = null;
            bakeTimer = 0f;
            burnTimer = 0f;
            return wasBurned ? null : taken;
        }
        return null;
    }

    public void clearBurned() {
        if (state == State.BURNED) {
            state = State.EMPTY;
            cakeType = null;
        }
    }

    public void draw(ShapeRenderer sr) {
        // Station base - oven
        // Outer shell
        sr.setColor(0.7f, 0.7f, 0.75f, 1f);
        sr.rect(x, y, Constants.STATION_WIDTH, Constants.STATION_HEIGHT);

        // Oven door
        sr.setColor(0.3f, 0.3f, 0.35f, 1f);
        sr.rect(x + 10f, y + 10f, Constants.STATION_WIDTH - 20f, Constants.STATION_HEIGHT - 25f);

        // Window on door
        float windowX = x + 20f;
        float windowY = y + 20f;
        float windowW = Constants.STATION_WIDTH - 40f;
        float windowH = Constants.STATION_HEIGHT - 45f;

        switch (state) {
            case EMPTY:
                sr.setColor(0.15f, 0.15f, 0.15f, 1f);
                sr.rect(windowX, windowY, windowW, windowH);
                break;
            case BAKING:
                // Glowing orange/red inside
                float prog = bakeTimer / maxBakeTime;
                float glow = 0.5f + 0.5f * (float) Math.sin(animTimer * 4f);
                sr.setColor(0.8f * glow, 0.4f * glow, 0.1f, 1f);
                sr.rect(windowX, windowY, windowW, windowH);

                // Mini cake being baked
                if (cakeType != null) {
                    Color cc = cakeType.bodyColor;
                    sr.setColor(cc.r * 0.7f, cc.g * 0.7f, cc.b * 0.7f, 1f);
                    float cakeW = windowW * 0.6f * prog;
                    sr.rect(windowX + (windowW - cakeW) / 2f, windowY + 2f, cakeW, windowH - 4f);
                }
                break;
            case DONE:
                sr.setColor(0.15f, 0.15f, 0.15f, 1f);
                sr.rect(windowX, windowY, windowW, windowH);
                // Show completed cake
                if (cakeType != null) {
                    sr.setColor(cakeType.bodyColor);
                    sr.rect(windowX + 5f, windowY + 2f, windowW - 10f, windowH - 8f);
                    sr.setColor(cakeType.frostingColor);
                    sr.ellipse(windowX + 5f, windowY + windowH - 12f, windowW - 10f, 12f);
                }
                // Pulse "done" glow
                float pulse = (float) Math.sin(animTimer * 6f) * 0.5f + 0.5f;
                sr.setColor(0.2f, 0.9f, 0.2f, pulse * 0.6f);
                sr.rect(windowX, windowY, windowW, windowH);
                break;
            case BURNED:
                // Dark smoke effect
                sr.setColor(0.1f, 0.1f, 0.1f, 1f);
                sr.rect(windowX, windowY, windowW, windowH);
                // Smoke puffs
                float smokeY = y + Constants.STATION_HEIGHT;
                sr.setColor(0.4f, 0.4f, 0.4f, 0.7f);
                float offset = (float) Math.sin(animTimer * 3f) * 5f;
                sr.circle(x + 40f + offset, smokeY + 15f, 12f);
                sr.circle(x + 55f - offset, smokeY + 25f, 9f);
                sr.circle(x + 45f, smokeY + 35f, 7f);
                break;
        }

        // Station knobs
        sr.setColor(0.2f, 0.2f, 0.2f, 1f);
        sr.circle(x + 20f, y + Constants.STATION_HEIGHT - 10f, 6f);
        sr.circle(x + 40f, y + Constants.STATION_HEIGHT - 10f, 6f);
        sr.circle(x + 60f, y + Constants.STATION_HEIGHT - 10f, 6f);

        // Highlight if selected
        if (isSelected) {
            sr.setColor(1f, 0.9f, 0f, 0.4f);
            sr.rect(x - 4f, y - 4f, Constants.STATION_WIDTH + 8f, Constants.STATION_HEIGHT + 8f);
        }

        // Progress bar for baking
        if (state == State.BAKING) {
            float barW = Constants.STATION_WIDTH;
            float progress = bakeTimer / maxBakeTime;
            sr.setColor(0.3f, 0.3f, 0.3f, 0.8f);
            sr.rect(x, y - 14f, barW, 10f);
            sr.setColor(0.9f, 0.6f, 0.1f, 1f);
            sr.rect(x, y - 14f, barW * progress, 10f);
        }

        // Burn timer warning
        if (state == State.DONE) {
            float warningPct = burnTimer / BURN_GRACE;
            if (warningPct > 0.5f) {
                float flash = (float) Math.sin(animTimer * (4f + warningPct * 8f)) * 0.5f + 0.5f;
                sr.setColor(1f, 0.3f, 0f, flash * 0.8f);
                sr.rect(x - 4f, y - 4f, Constants.STATION_WIDTH + 8f, Constants.STATION_HEIGHT + 8f);
            }
        }

        // Label
        // (Rendered via SpriteBatch in screen class)
    }

    public Rectangle getBounds() {
        return new Rectangle(x, y, Constants.STATION_WIDTH, Constants.STATION_HEIGHT);
    }

    // Getters
    public float getX() { return x; }
    public float getY() { return y; }
    public State getState() { return state; }
    public CakeType getCakeType() { return cakeType; }
    public float getProgress() { return state == State.BAKING ? bakeTimer / maxBakeTime : 0f; }
    public int getIndex() { return index; }
    public void setSelected(boolean selected) { this.isSelected = selected; }
    public boolean isSelected() { return isSelected; }
    public boolean isDone() { return state == State.DONE; }
    public boolean isEmpty() { return state == State.EMPTY; }
    public boolean isBurned() { return state == State.BURNED; }

    private static final float PATIENCE_HIGH = 0.65f;
    private static final float PATIENCE_MED = 0.35f;
}
