package ru.mipt.bit.platformer;

import com.badlogic.gdx.ApplicationListener;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Application;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3ApplicationConfiguration;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.maps.MapRenderer;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.maps.tiled.TiledMapTileLayer;
import com.badlogic.gdx.maps.tiled.TmxMapLoader;
import com.badlogic.gdx.math.GridPoint2;
import ru.mipt.bit.platformer.graphics.GameObjectRenderer;
import ru.mipt.bit.platformer.graphics.Renderer;
import ru.mipt.bit.platformer.input.InputHandler;
import ru.mipt.bit.platformer.input.KeyboardInputHandler;
import ru.mipt.bit.platformer.level.LevelLoader;
import ru.mipt.bit.platformer.objects.TankObject;
import ru.mipt.bit.platformer.objects.TreeObject;

import java.util.ArrayList;
import java.util.List;

import static com.badlogic.gdx.graphics.GL20.GL_COLOR_BUFFER_BIT;
import static ru.mipt.bit.platformer.util.GdxGameUtils.createSingleLayerMapRenderer;
import static ru.mipt.bit.platformer.util.GdxGameUtils.getSingleLayer;

public class GameDesktopLauncher implements ApplicationListener {

    private static final float MOVEMENT_SPEED = 0.4f;

    private Batch batch;
    private TiledMap level;
    private MapRenderer levelRenderer;

    private TankObject tank;
    private List<TreeObject> trees = new ArrayList<>();
    private Renderer tankRenderer;
    private List<Renderer> treeRenderers = new ArrayList<>();
    private InputHandler inputHandler;

    private Texture tankTexture;
    private Texture treeTexture;

    private TiledMapTileLayer groundLayer;

    private static final boolean LOAD_FROM_FILE = true;

    @Override
    public void create() {
        batch = new SpriteBatch();

        level = new TmxMapLoader().load("level.tmx");
        levelRenderer = createSingleLayerMapRenderer(level, batch);
        groundLayer = getSingleLayer(level);

        LevelLoader.LevelData levelData;
        if (LOAD_FROM_FILE) {
            levelData = LevelLoader.loadFromTextFile("levels/level1.txt", MOVEMENT_SPEED);
        } else {
            levelData = LevelLoader.generateRandom(10, 8, 10, MOVEMENT_SPEED);
        }

        tank = levelData.player;
        trees = levelData.trees;

        tankTexture = new Texture("images/tank_blue.png");
        treeTexture = new Texture("images/greenTree.png");

        tankRenderer = new GameObjectRenderer(new TextureRegion(tankTexture), tank, groundLayer);
        for (TreeObject t : trees) {
            treeRenderers.add(new GameObjectRenderer(new TextureRegion(treeTexture), t, groundLayer));
        }

        inputHandler = new KeyboardInputHandler(tank, trees);
    }

    @Override
    public void render() {
        Gdx.gl.glClearColor(0f, 0f, 0f, 1f);
        Gdx.gl.glClear(GL_COLOR_BUFFER_BIT);

        float delta = Gdx.graphics.getDeltaTime();

        inputHandler.handleInput();
        tank.update(delta);

        levelRenderer.render();

        batch.begin();
        tankRenderer.render(batch);
        for (Renderer r : treeRenderers) {
            r.render(batch);
        }
        batch.end();
    }

    @Override
    public void resize(int width, int height) {
    }

    @Override
    public void pause() {}

    @Override
    public void resume() {}

    @Override
    public void dispose() {
        if (tankTexture != null) tankTexture.dispose();
        if (treeTexture != null) treeTexture.dispose();
        if (batch != null) batch.dispose();
        if (level != null) level.dispose();
    }

    public static void main(String[] args) {
        Lwjgl3ApplicationConfiguration config = new Lwjgl3ApplicationConfiguration();
        config.setWindowedMode(1280, 1024);
        new Lwjgl3Application(new GameDesktopLauncher(), config);
    }
}
