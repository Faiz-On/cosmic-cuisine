package com.cosmicuisine.manager;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.cosmicuisine.item.Cheese;
import com.cosmicuisine.item.CookedSteak;
import com.cosmicuisine.item.OvercookedSteak;
import com.cosmicuisine.item.Edible;
import com.cosmicuisine.item.IngredientStack;
import com.cosmicuisine.item.LowerBun;
import com.cosmicuisine.item.Steak;
import com.cosmicuisine.item.UpperBun;
import com.cosmicuisine.item.FilledGlass;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;

public class OrderManager {
    private static final float FREQUENT_MENU_WEIGHT = 0.75f;

    private final Map<Integer, MenuDefinition> menus = new LinkedHashMap<>();
    private final Random random = new Random();

    public OrderManager() {
        registerMenus();
    }

    public List<Integer> createRandomOrderIds() {
        int roll = random.nextInt(100);
        int orderCount = roll < 50 ? 1 : roll < 90 ? 2 : 3;
        List<Integer> orderIds = new ArrayList<>();
        Set<Integer> usedIds = new HashSet<>();

        for (int i = 0; i < orderCount; i++) {
            int menuId = pickRandomMenuId(usedIds);
            if (menuId == -1) {
                break;
            }
            usedIds.add(menuId);
            orderIds.add(menuId);
        }

        return orderIds;
    }

    public List<Class<? extends Edible>> buildRequiredIngredients(List<Integer> orderIds) {
        List<Class<? extends Edible>> requiredIngredients = new ArrayList<>();
        if (orderIds == null) {
            return requiredIngredients;
        }

        for (Integer menuId : orderIds) {
            MenuDefinition menu = menus.get(menuId);
            if (menu != null) {
                requiredIngredients.addAll(menu.recipe);
            }
        }

        return requiredIngredients;
    }

    public boolean matchesOrder(IngredientStack stack, List<Class<? extends Edible>> requiredIngredients) {
        if (stack == null || requiredIngredients == null) {
            return false;
        }
        if (stack.size() != requiredIngredients.size()) {
            return false;
        }

        List<Edible> ingredients = stack.getIngredients();
        for (int i = 0; i < ingredients.size(); i++) {
            Edible ingredient = ingredients.get(i);
            Class<? extends Edible> requiredType = requiredIngredients.get(i);
            if (ingredient == null || requiredType == null || !requiredType.isInstance(ingredient)) {
                return false;
            }
        }

        return true;
    }

    public Integer findMatchingMenuId(IngredientStack stack, List<Integer> possibleMenuIds) {
        if (stack == null || possibleMenuIds == null || possibleMenuIds.isEmpty()) {
            return null;
        }
        
        for (Integer menuId : possibleMenuIds) {
            MenuDefinition menu = menus.get(menuId);
            if (menu != null && matchesOrder(stack, menu.recipe)) {
                return menuId;
            }
        }
        
        return null;
    }

    public Texture getMenuTexture(int menuId) {
        MenuDefinition menu = menus.get(menuId);
        return menu == null ? null : menu.texture;
    }

    public String getMenuLabel(int menuId) {
        return "Menu " + menuId;
    }

    public boolean isFrequentMenu(int menuId) {
        MenuDefinition menu = menus.get(menuId);
        return menu != null && menu.frequent;
    }

    public int getMenuCount() {
        return menus.size();
    }

    public void dispose() {
        for (MenuDefinition menu : menus.values()) {
            if (menu.texture != null) {
                menu.texture.dispose();
            }
        }
    }

    private void registerMenus() {
        registerMenu(1, "assets/images/menu1.png", true, recipe(FilledGlass.class));
        registerMenu(2, "assets/images/menu2.png", true, recipe(LowerBun.class, Steak.class, UpperBun.class));
        registerMenu(3, "assets/images/menu3.png", true, recipe(LowerBun.class, CookedSteak.class, Cheese.class, UpperBun.class));
        registerMenu(4, "assets/images/menu4.png", true, recipe(LowerBun.class, OvercookedSteak.class, Cheese.class, UpperBun.class));
        registerMenu(5, "assets/images/menu5.png", true, recipe(LowerBun.class, OvercookedSteak.class, UpperBun.class));
        registerMenu(6, "assets/images/menu6.png", true, recipe(LowerBun.class, CookedSteak.class, UpperBun.class));
        registerMenu(7, "assets/images/menu7.png", true, recipe(LowerBun.class, Steak.class, OvercookedSteak.class, UpperBun.class));
        registerMenu(8, "assets/images/menu8.png", true, recipe(LowerBun.class, Steak.class, Cheese.class, UpperBun.class));
        registerMenu(9, "assets/images/menu9.png", false, recipe(LowerBun.class, Steak.class, OvercookedSteak.class, Steak.class, UpperBun.class));
        registerMenu(10, "assets/images/menu10.png", false, recipe(LowerBun.class, OvercookedSteak.class, Steak.class, OvercookedSteak.class, Cheese.class, UpperBun.class));
        registerMenu(11, "assets/images/menu11.png", false, recipe(LowerBun.class, OvercookedSteak.class, CookedSteak.class, OvercookedSteak.class, Cheese.class, UpperBun.class));
        registerMenu(12, "assets/images/menu12.png", false, recipe(LowerBun.class, CookedSteak.class, OvercookedSteak.class, UpperBun.class));
        registerMenu(13, "assets/images/menu13.png", false, recipe(LowerBun.class, OvercookedSteak.class, CookedSteak.class, Steak.class, UpperBun.class));
        registerMenu(14, "assets/images/menu14.png", false, recipe(LowerBun.class, Steak.class, CookedSteak.class, Steak.class, Cheese.class, UpperBun.class));
        registerMenu(15, "assets/images/menu15.png", false, recipe(LowerBun.class, CookedSteak.class, Steak.class, CookedSteak.class, UpperBun.class));
        registerMenu(16, "assets/images/menu16.png", false, recipe(LowerBun.class, CookedSteak.class, Steak.class, CookedSteak.class, Cheese.class, UpperBun.class));
    }

    private void registerMenu(int menuId, String texturePath, boolean frequent, List<Class<? extends Edible>> recipe) {
        menus.put(menuId, new MenuDefinition(menuId, new Texture(Gdx.files.internal(texturePath)), frequent, recipe));
    }

    @SafeVarargs
    private final List<Class<? extends Edible>> recipe(Class<? extends Edible>... ingredientTypes) {
        return new ArrayList<>(Arrays.asList(ingredientTypes));
    }

    private int pickRandomMenuId(Set<Integer> excludedIds) {
        boolean pickFrequent = random.nextFloat() < FREQUENT_MENU_WEIGHT;
        int menuId = pickRandomMenuIdFromPool(pickFrequent ? 1 : 9, pickFrequent ? 8 : 16, excludedIds);
        if (menuId != -1) {
            return menuId;
        }

        return pickRandomMenuIdFromPool(pickFrequent ? 9 : 1, pickFrequent ? 16 : 8, excludedIds);
    }

    private int pickRandomMenuIdFromPool(int startInclusive, int endInclusive, Set<Integer> excludedIds) {
        List<Integer> availableIds = new ArrayList<>();
        for (int menuId = startInclusive; menuId <= endInclusive; menuId++) {
            if (!excludedIds.contains(menuId) && menus.containsKey(menuId)) {
                availableIds.add(menuId);
            }
        }

        if (availableIds.isEmpty()) {
            return -1;
        }

        return availableIds.get(random.nextInt(availableIds.size()));
    }

    private static final class MenuDefinition {
        private final int id;
        private final Texture texture;
        private final boolean frequent;
        private final List<Class<? extends Edible>> recipe;

        private MenuDefinition(int id, Texture texture, boolean frequent, List<Class<? extends Edible>> recipe) {
            this.id = id;
            this.texture = texture;
            this.frequent = frequent;
            this.recipe = recipe;
        }
    }
}
