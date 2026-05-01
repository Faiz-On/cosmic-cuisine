package com.cakeshop.game;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;

public class Customer {
    public enum State { ARRIVING, WAITING, BEING_SERVED, LEAVING_HAPPY, LEAVING_SAD }
    public enum CustomerType { WOMAN, MAN, CHILD, ELDER }

    private float x, y;
    private float targetX, targetY;
    private float patience;
    private float maxPatience;
    private CakeType order;
    private State state;
    private CustomerType type;
    private float animTimer;
    private float moveSpeed = 200f;
    private int slotIndex;
    private boolean hasBeenServed;
    private Color skinColor;
    private Color shirtColor;
    private Color hairColor;

    // Patience level thresholds
    private static final float PATIENCE_HIGH = 0.65f;
    private static final float PATIENCE_MED = 0.35f;

    public Customer(int slotIndex, float maxPatience) {
        this.slotIndex = slotIndex;
        this.maxPatience = maxPatience;
        this.patience = maxPatience;
        this.state = State.ARRIVING;
        this.animTimer = 0f;
        this.hasBeenServed = false;

        // Randomize appearance
        CustomerType[] types = CustomerType.values();
        this.type = types[MathUtils.random(types.length - 1)];

        // Random colors
        float[] skins = {0.95f, 0.80f, 0.65f, 0.50f, 0.35f};
        float s = skins[MathUtils.random(skins.length - 1)];
        this.skinColor = new Color(s, s * 0.85f, s * 0.75f, 1f);

        this.shirtColor = new Color(MathUtils.random(0.3f, 1f), MathUtils.random(0.3f, 1f), MathUtils.random(0.3f, 1f), 1f);
        this.hairColor = new Color(MathUtils.random(0.1f, 0.7f), MathUtils.random(0.05f, 0.4f), MathUtils.random(0.0f, 0.2f), 1f);

        // Random cake order (limited by level)
        CakeType[] cakes = CakeType.values();
        int maxCakeIndex = Math.min(cakes.length, 4); // unlock more with levels
        this.order = cakes[MathUtils.random(maxCakeIndex - 1)];

        // Start position (off screen right or left)
        this.x = Constants.WORLD_WIDTH + 100f;
        this.y = Constants.COUNTER_Y;
        this.targetX = Constants.COUNTER_START_X + slotIndex * Constants.COUNTER_SPACING;
        this.targetY = Constants.COUNTER_Y;
    }

    public void update(float delta) {
        animTimer += delta;

        switch (state) {
            case ARRIVING:
                moveToTarget(delta);
                if (Math.abs(x - targetX) < 5f && Math.abs(y - targetY) < 5f) {
                    x = targetX;
                    y = targetY;
                    state = State.WAITING;
                }
                break;
            case WAITING:
                patience -= delta;
                if (patience <= 0) {
                    patience = 0;
                    startLeaving(false);
                }
                break;
            case LEAVING_HAPPY:
            case LEAVING_SAD:
                moveToTarget(delta);
                break;
            case BEING_SERVED:
                // Brief pause then leave happy
                patience -= delta * 5f; // timer for serving animation
                if (patience <= 0) {
                    startLeaving(true);
                }
                break;
        }
    }

    private void moveToTarget(float delta) {
        float dx = targetX - x;
        float dy = targetY - y;
        float dist = (float) Math.sqrt(dx * dx + dy * dy);
        if (dist > 5f) {
            x += (dx / dist) * moveSpeed * delta;
            y += (dy / dist) * moveSpeed * delta;
        }
    }

    public void serve() {
        state = State.BEING_SERVED;
        patience = 1.5f; // wait 1.5 sec then leave happy
        hasBeenServed = true;
    }

    public void startLeaving(boolean happy) {
        state = happy ? State.LEAVING_HAPPY : State.LEAVING_SAD;
        targetX = -200f;
        targetY = Constants.COUNTER_Y;
    }

    public boolean isOffScreen() {
        return (state == State.LEAVING_HAPPY || state == State.LEAVING_SAD) && x < -150f;
    }

    public void draw(ShapeRenderer sr) {
        float cx = x + Constants.CUSTOMER_WIDTH / 2f;
        float feet = y;

        // Shadow
        sr.setColor(0, 0, 0, 0.15f);
        sr.ellipse(cx - 25f, feet - 8f, 50f, 16f);

        // Body/torso
        sr.setColor(shirtColor);
        sr.rect(cx - 18f, feet + 30f, 36f, 40f);

        // Legs
        sr.setColor(0.2f, 0.2f, 0.4f, 1f); // pants
        float legAnim = (state == State.ARRIVING || state == State.LEAVING_HAPPY || state == State.LEAVING_SAD)
            ? (float) Math.sin(animTimer * 8f) * 6f : 0f;
        sr.rect(cx - 16f, feet, 14f, 32f + legAnim);
        sr.rect(cx + 2f, feet, 14f, 32f - legAnim);

        // Head
        sr.setColor(skinColor);
        sr.ellipse(cx - 18f, feet + 68f, 36f, 38f);

        // Hair
        sr.setColor(hairColor);
        if (type == CustomerType.WOMAN || type == CustomerType.CHILD) {
            // Long hair
            sr.ellipse(cx - 20f, feet + 80f, 40f, 32f);
            sr.rect(cx - 20f, feet + 68f, 8f, 24f);
            sr.rect(cx + 12f, feet + 68f, 8f, 24f);
        } else {
            // Short hair
            sr.ellipse(cx - 18f, feet + 82f, 36f, 20f);
        }

        // Eyes
        sr.setColor(0.1f, 0.1f, 0.1f, 1f);
        float eyeY = feet + 80f;
        if (state == State.LEAVING_SAD) {
            // Sad eyes - downward arc
            sr.circle(cx - 7f, eyeY, 3f);
            sr.circle(cx + 7f, eyeY, 3f);
            // Draw X eyes for really angry
            if (patience <= 0) {
                sr.setColor(0.8f, 0.1f, 0.1f, 1f);
            }
        } else if (state == State.LEAVING_HAPPY || state == State.BEING_SERVED) {
            sr.circle(cx - 7f, eyeY + 2f, 3f);
            sr.circle(cx + 7f, eyeY + 2f, 3f);
        } else {
            sr.circle(cx - 7f, eyeY, 3f);
            sr.circle(cx + 7f, eyeY, 3f);
        }

        // Mouth expression based on patience
        float pRatio = patience / maxPatience;
        sr.setColor(0.6f, 0.2f, 0.1f, 1f);
        if (state == State.LEAVING_HAPPY || state == State.BEING_SERVED) {
            // Happy smile
            sr.arc(cx - 8f, feet + 72f, 8f, 0f, 180f);
        } else if (pRatio < PATIENCE_MED) {
            // Frown
            sr.arc(cx - 8f, feet + 76f, 8f, 180f, 180f);
        } else if (pRatio > PATIENCE_HIGH) {
            // Happy
            sr.arc(cx - 8f, feet + 72f, 8f, 0f, 180f);
        }
        // else neutral - draw nothing

        // Draw order bubble above head
        drawOrderBubble(sr, cx, feet + 115f);

        // Patience bar
        float barW = 60f;
        float barH = 8f;
        float barX = cx - barW / 2f;
        float barY = feet + 110f;

        sr.setColor(0.3f, 0.3f, 0.3f, 0.8f);
        sr.rect(barX, barY, barW, barH);

        Color barColor;
        if (pRatio > PATIENCE_HIGH) barColor = new Color(0.2f, 0.8f, 0.2f, 1f);
        else if (pRatio > PATIENCE_MED) barColor = new Color(1f, 0.8f, 0f, 1f);
        else barColor = new Color(0.9f, 0.1f, 0.1f, 1f);

        sr.setColor(barColor);
        sr.rect(barX, barY, barW * pRatio, barH);
    }

    private void drawOrderBubble(ShapeRenderer sr, float cx, float bubbleY) {
        // Bubble background
        sr.setColor(1f, 1f, 1f, 0.9f);
        sr.ellipse(cx - 30f, bubbleY, 60f, 36f);

        // Mini cake inside bubble
        Color cakeColor = order.bodyColor;
        sr.setColor(cakeColor);
        sr.rect(cx - 14f, bubbleY + 6f, 28f, 18f);
        sr.setColor(order.frostingColor);
        sr.ellipse(cx - 14f, bubbleY + 18f, 28f, 10f);

        // Little pointer/tail of bubble
        sr.setColor(1f, 1f, 1f, 0.9f);
        sr.triangle(cx - 5f, bubbleY, cx + 5f, bubbleY, cx, bubbleY - 8f);
    }

    public Rectangle getBounds() {
        return new Rectangle(x, y, Constants.CUSTOMER_WIDTH, Constants.CUSTOMER_HEIGHT);
    }

    // Getters
    public float getX() { return x; }
    public float getY() { return y; }
    public float getPatience() { return patience; }
    public float getMaxPatience() { return maxPatience; }
    public CakeType getOrder() { return order; }
    public State getState() { return state; }
    public int getSlotIndex() { return slotIndex; }
    public boolean isWaiting() { return state == State.WAITING; }
    public boolean isBeingServed() { return state == State.BEING_SERVED; }

    public int calculateTip() {
        float pRatio = patience / maxPatience;
        if (pRatio > Constants.PATIENCE_HIGH) return Constants.BASE_TIP_PERFECT;
        if (pRatio > Constants.PATIENCE_MED) return Constants.BASE_TIP_GOOD;
        if (pRatio > 0) return Constants.BASE_TIP_POOR;
        return 0;
    }
}
