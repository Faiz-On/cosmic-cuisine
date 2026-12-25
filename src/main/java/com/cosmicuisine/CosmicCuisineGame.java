package com.cosmicuisine;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.cosmicuisine.screen.Screen;
import com.cosmicuisine.screen.TitleScreen;

public class CosmicCuisineGame extends ApplicationAdapter {
    public static final int SCREEN_WIDTH = 1920;
    public static final int SCREEN_HEIGHT = 1080;
    public static final int MAX_LEVELS = 5;
    
    private SpriteBatch batch;
    private ShapeRenderer shapeRenderer;
    private OrthographicCamera camera;
    private Screen currentScreen;
    private boolean isFullscreen = false;
    private boolean f11PressedLastFrame = false;
    private int highestUnlockedLevel = 1;
    private float masterVolume = 1f;
    private float musicVolume = 1f;
    private float sfxVolume = 1f;
    private Music menuMusic;
    private final StringBuilder cheatBuffer = new StringBuilder();
    
    @Override
    public void create() {
        batch = new SpriteBatch();
        shapeRenderer = new ShapeRenderer();
        camera = new OrthographicCamera();
        camera.setToOrtho(false, SCREEN_WIDTH, SCREEN_HEIGHT);
        isFullscreen = true;
        
        // Start with title screen
        currentScreen = new TitleScreen(this);
    }
    
    @Override
    public void render() {
        // Handle fullscreen toggle (F11)
        if (Gdx.input.isKeyPressed(Input.Keys.F11)) {
            if (!f11PressedLastFrame) {
                isFullscreen = !isFullscreen;
                if (isFullscreen) {
                    Gdx.graphics.setFullscreenMode(Gdx.graphics.getDisplayMode());
                } else {
                    Gdx.graphics.setWindowedMode(SCREEN_WIDTH, SCREEN_HEIGHT);
                }
            }
            f11PressedLastFrame = true;
        } else {
            f11PressedLastFrame = false;
        }
        
        Gdx.gl.glClearColor(0.05f, 0.05f, 0.15f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        
        camera.update();
        batch.setProjectionMatrix(camera.combined);
        shapeRenderer.setProjectionMatrix(camera.combined);
        
        currentScreen.update(Gdx.graphics.getDeltaTime());
        currentScreen.render(batch, shapeRenderer);
    }

    @Override
    public void resize(int width, int height) {
        Gdx.gl.glViewport(0, 0, width, height);
        camera.setToOrtho(false, SCREEN_WIDTH, SCREEN_HEIGHT);
        camera.update();
        batch.setProjectionMatrix(camera.combined);
        shapeRenderer.setProjectionMatrix(camera.combined);
    }
    
    @Override
    public void dispose() {
        if (menuMusic != null) {
            menuMusic.stop();
            menuMusic.dispose();
            menuMusic = null;
        }
        if (currentScreen != null) {
            currentScreen.dispose();
        }
        batch.dispose();
        shapeRenderer.dispose();
    }
    
    public void setScreen(Screen screen) {
        if (currentScreen != null) {
            currentScreen.dispose();
        }
        currentScreen = screen;
    }

    public int getHighestUnlockedLevel() {
        return highestUnlockedLevel;
    }

    public void unlockLevel(int level) {
        if (level > highestUnlockedLevel) {
            highestUnlockedLevel = Math.min(level, MAX_LEVELS);
        }
    }

    public float getMasterVolume() {
        return masterVolume;
    }

    public void setMasterVolume(float masterVolume) {
        this.masterVolume = Math.max(0f, Math.min(1f, masterVolume));
        updateMenuMusicVolume();
    }

    public float getMusicVolume() {
        return musicVolume;
    }

    public void setMusicVolume(float musicVolume) {
        this.musicVolume = Math.max(0f, Math.min(1f, musicVolume));
        updateMenuMusicVolume();
    }

    public float getSfxVolume() {
        return sfxVolume;
    }

    public void setSfxVolume(float sfxVolume) {
        this.sfxVolume = Math.max(0f, Math.min(1f, sfxVolume));
    }

    public void checkCheatActivated(){
        char c = 0;
        if (Gdx.input.isKeyJustPressed(Input.Keys.A)) c = 'a';
        else if (Gdx.input.isKeyJustPressed(Input.Keys.B)) c = 'b';
        else if (Gdx.input.isKeyJustPressed(Input.Keys.C)) c = 'c';
        else if (Gdx.input.isKeyJustPressed(Input.Keys.D)) c = 'd';
        else if (Gdx.input.isKeyJustPressed(Input.Keys.E)) c = 'e';
        else if (Gdx.input.isKeyJustPressed(Input.Keys.F)) c = 'f';
        else if (Gdx.input.isKeyJustPressed(Input.Keys.G)) c = 'g';
        else if (Gdx.input.isKeyJustPressed(Input.Keys.H)) c = 'h';
        else if (Gdx.input.isKeyJustPressed(Input.Keys.I)) c = 'i';
        else if (Gdx.input.isKeyJustPressed(Input.Keys.J)) c = 'j';
        else if (Gdx.input.isKeyJustPressed(Input.Keys.K)) c = 'k';
        else if (Gdx.input.isKeyJustPressed(Input.Keys.L)) c = 'l';
        else if (Gdx.input.isKeyJustPressed(Input.Keys.M)) c = 'm';
        else if (Gdx.input.isKeyJustPressed(Input.Keys.N)) c = 'n';
        else if (Gdx.input.isKeyJustPressed(Input.Keys.O)) c = 'o';
        else if (Gdx.input.isKeyJustPressed(Input.Keys.P)) c = 'p';
        else if (Gdx.input.isKeyJustPressed(Input.Keys.Q)) c = 'q';
        else if (Gdx.input.isKeyJustPressed(Input.Keys.R)) c = 'r';
        else if (Gdx.input.isKeyJustPressed(Input.Keys.S)) c = 's';
        else if (Gdx.input.isKeyJustPressed(Input.Keys.T)) c = 't';
        else if (Gdx.input.isKeyJustPressed(Input.Keys.U)) c = 'u';
        else if (Gdx.input.isKeyJustPressed(Input.Keys.V)) c = 'v';
        else if (Gdx.input.isKeyJustPressed(Input.Keys.W)) c = 'w';
        else if (Gdx.input.isKeyJustPressed(Input.Keys.X)) c = 'x';
        else if (Gdx.input.isKeyJustPressed(Input.Keys.Y)) c = 'y';
        else if (Gdx.input.isKeyJustPressed(Input.Keys.Z)) c = 'z';

        if (c != 0) {
            cheatBuffer.append(c);
            if (cheatBuffer.length() > 32) cheatBuffer.delete(0, cheatBuffer.length() - 32);
            if (cheatBuffer.toString().toLowerCase().endsWith("opensesame")) {
                unlockLevel(CosmicCuisineGame.MAX_LEVELS);
                cheatBuffer.setLength(0);
            }
        }
    }

    public void playMenuMusic() {
        if (menuMusic == null) {
            try {
                menuMusic = Gdx.audio.newMusic(Gdx.files.internal("assets/music/Intersteller.mp3"));
                menuMusic.setLooping(true);
            } catch (Exception ignored) {
                menuMusic = null;
                return;
            }
        }

        updateMenuMusicVolume();
        if (!menuMusic.isPlaying()) {
            menuMusic.play();
        }
    }

    public void stopMenuMusic() {
        if (menuMusic != null && menuMusic.isPlaying()) {
            menuMusic.stop();
        }
    }

    private void updateMenuMusicVolume() {
        if (menuMusic != null) {
            menuMusic.setVolume(masterVolume * musicVolume);
        }
    }
    
    public SpriteBatch getBatch() {
        return batch;
    }
    
    public ShapeRenderer getShapeRenderer() {
        return shapeRenderer;
    }
}
