package com.cosmicuisine.desktop;

import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Application;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3ApplicationConfiguration;
import com.cosmicuisine.CosmicCuisineGame;

public class DesktopLauncher {
    public static void main(String[] args) {
        Lwjgl3ApplicationConfiguration config = new Lwjgl3ApplicationConfiguration();
        config.setTitle("Cosmic Cuisine");
        config.setWindowIcon("assets/images/icon.png");
        config.setFullscreenMode(Lwjgl3ApplicationConfiguration.getDisplayMode());
        config.setResizable(false);
        config.setForegroundFPS(60);
        
        new Lwjgl3Application(new CosmicCuisineGame(), config);
    }
}
