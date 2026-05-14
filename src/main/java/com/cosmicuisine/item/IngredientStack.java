package com.cosmicuisine.item;

import java.util.ArrayList;
import java.util.List;

public class IngredientStack {
    private final List<Edible> ingredients = new ArrayList<>();
    private static final float VERTICAL_GAP_COMPENSATION = 35f;
    private static final float MIN_VERTICAL_STEP = 4f;
    private float x;
    private float y;
    private boolean canStack = true;

    public boolean isEmpty() {
        return ingredients.isEmpty();
    }

    public int size() {
        return ingredients.size();
    }

    public boolean canStack() {
        return canStack && !ingredients.isEmpty() && ingredients.get(ingredients.size() - 1).canStack();
    }

    public void setCanStack(boolean canStack) {
        this.canStack = canStack;
    }

    public Edible peekTop() {
        return ingredients.isEmpty() ? null : ingredients.get(ingredients.size() - 1);
    }

    public List<Edible> getIngredients() {
        return ingredients;
    }

    public void add(Edible edible) {
        if (edible == null) {
            return;
        }
        ingredients.add(edible);
        relayout();
    }

    public void addAll(IngredientStack other) {
        if (other == null) {
            return;
        }
        ingredients.addAll(other.ingredients);
        relayout();
    }

    public Edible removeTop() {
        if (ingredients.isEmpty()) {
            return null;
        }
        Edible removed = ingredients.remove(ingredients.size() - 1);
        relayout();
        return removed;
    }

    public void setPosition(float x, float y) {
        this.x = x;
        this.y = y;
        relayout();
    }

    private void relayout() {
        float currentY = y;
        for (Edible edible : ingredients) {
            if (edible == null || edible.getSprite() == null) {
                continue;
            }
            edible.setPosition(x, currentY);
            edible.setInHand(false);
            float step = edible.getSprite().getHeight() - VERTICAL_GAP_COMPENSATION;
            currentY += Math.max(MIN_VERTICAL_STEP, step);
        }
    }

    public float getRenderWidth() {
        float maxWidth = 0f;
        for (Edible edible : ingredients) {
            if (edible != null && edible.getSprite() != null) {
                maxWidth = Math.max(maxWidth, edible.getSprite().getWidth());
            }
        }
        return maxWidth;
    }

    public float getRenderHeight() {
        float totalHeight = 0f;
        boolean first = true;
        for (Edible edible : ingredients) {
            if (edible == null || edible.getSprite() == null) {
                continue;
            }
            if (first) {
                totalHeight = edible.getSprite().getHeight();
                first = false;
            } else {
                float step = edible.getSprite().getHeight() - VERTICAL_GAP_COMPENSATION;
                totalHeight += Math.max(MIN_VERTICAL_STEP, step);
            }
        }
        return totalHeight;
    }

    public void dispose() {
        for (Edible edible : ingredients) {
            if (edible != null) {
                edible.dispose();
            }
        }
        ingredients.clear();
    }
}
