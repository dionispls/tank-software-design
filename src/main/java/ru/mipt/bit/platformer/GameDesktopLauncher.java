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
import ru.mipt.bit.platformer.commands.ToggleHealthDisplayCommand;
import ru.mipt.bit.platformer.graphics.GameObjectRenderer;
import ru.mipt.bit.platformer.graphics.HealthBarRendererDecorator;
import ru.mipt.bit.platformer.graphics.Renderer;
import ru.mipt.bit.platformer.input.AIController;
import ru.mipt.bit.platformer.input.InputHandler;
import ru.mipt.bit.platformer.input.KeyboardInputHandler;
import ru.mipt.bit.platformer.level.LevelLoader;
import ru.mipt.bit.platformer.objects.Positionable;
import ru.mipt.bit.platformer.objects.TankObject;
import ru.mipt.bit.platformer.objects.TreeObject;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static com.badlogic.gdx.graphics.GL20.GL_COLOR_BUFFER_BIT;
import static com.badlogic.gdx.math.MathUtils.isEqual;
import static ru.mipt.bit.platformer.util.GdxGameUtils.createSingleLayerMapRenderer;
import static ru.mipt.bit.platformer.util.GdxGameUtils.getSingleLayer;

public class GameDesktopLauncher implements ApplicationListener {

    private static final float MOVEMENT_SPEED = 0.4f;
    private static final int AI_TANK_COUNT = 2;

    private Batch batch;
    private TiledMap level;
    private MapRenderer levelRenderer;

    private TankObject playerTank;
    private List<TankObject> aiTanks = new ArrayList<>();
    private List<TreeObject> trees = new ArrayList<>();
    private Renderer playerTankRenderer;
    private List<Renderer> aiTankRenderers = new ArrayList<>();
    private List<Renderer> treeRenderers = new ArrayList<>();
    private List<HealthBarRendererDecorator> healthBarDecorators = new ArrayList<>();
    private InputHandler inputHandler;
    private List<AIController> aiControllers = new ArrayList<>();
    private ShapeRenderer shapeRenderer;

    private Texture tankTexture;
    private Texture treeTexture;

    private TiledMapTileLayer groundLayer;
    private int levelWidth;
    private int levelHeight;

    private static final boolean LOAD_FROM_FILE = true;

    @Override
    public void create() {
        batch = new SpriteBatch();

        level = new TmxMapLoader().load("level.tmx");
        levelRenderer = createSingleLayerMapRenderer(level, batch);
        groundLayer = getSingleLayer(level);

        LevelLoader.LevelData levelData;
        if (LOAD_FROM_FILE) {
            levelData = LevelLoader.loadFromTextFile("levels/level1.txt", MOVEMENT_SPEED, AI_TANK_COUNT);
            levelWidth = levelData.width;
            levelHeight = levelData.height;
        } else {
            levelData = LevelLoader.generateRandom(10, 8, 10, MOVEMENT_SPEED, AI_TANK_COUNT);
            levelWidth = levelData.width;
            levelHeight = levelData.height;
        }

        playerTank = levelData.player;
        aiTanks = levelData.aiTanks;
        trees = levelData.trees;

        tankTexture = new Texture("images/tank_blue.png");
        treeTexture = new Texture("images/greenTree.png");

        GameObjectRenderer basePlayerRenderer = new GameObjectRenderer(new TextureRegion(tankTexture), playerTank, groundLayer);
        playerTankRenderer = basePlayerRenderer;
        HealthBarRendererDecorator playerHealthDecorator = new HealthBarRendererDecorator(basePlayerRenderer, playerTank, playerTank, groundLayer);
        healthBarDecorators.add(playerHealthDecorator);
        
        for (TankObject aiTank : aiTanks) {
            GameObjectRenderer baseAiRenderer = new GameObjectRenderer(new TextureRegion(tankTexture), aiTank, groundLayer);
            aiTankRenderers.add(baseAiRenderer);
            HealthBarRendererDecorator aiHealthDecorator = new HealthBarRendererDecorator(baseAiRenderer, aiTank, aiTank, groundLayer);
            healthBarDecorators.add(aiHealthDecorator);
        }
        for (TreeObject t : trees) {
            treeRenderers.add(new GameObjectRenderer(new TextureRegion(treeTexture), t, groundLayer));
        }

        inputHandler = new KeyboardInputHandler(playerTank, trees, levelWidth, levelHeight);
        shapeRenderer = new ShapeRenderer();

        for (TankObject aiTank : aiTanks) {
            aiControllers.add(new AIController(aiTank, trees, levelWidth, levelHeight));
        }
    }

    @Override
    public void render() {
        Gdx.gl.glClearColor(0f, 0f, 0f, 1f);
        Gdx.gl.glClear(GL_COLOR_BUFFER_BIT);

        float delta = Gdx.graphics.getDeltaTime();

        Set<GridPoint2> occupiedCells = calculateOccupiedCells();

        ((KeyboardInputHandler) inputHandler).setOccupiedCells(occupiedCells);

        inputHandler.handleInput();
        
        occupiedCells = calculateOccupiedCells();

        List<Positionable> allTanks = new ArrayList<>();
        allTanks.add(playerTank);
        allTanks.addAll(aiTanks);
        
        for (int i = 0; i < aiControllers.size(); i++) {
            TankObject aiTank = aiTanks.get(i);
            if (isEqual(aiTank.getMovementProgress(), 1f)) {
                aiControllers.get(i).update(allTanks, occupiedCells);
            }
        }

        playerTank.update(delta);
        for (TankObject aiTank : aiTanks) {
            aiTank.update(delta);
        }

        levelRenderer.render();

        batch.begin();
        playerTankRenderer.render(batch);
        for (Renderer r : aiTankRenderers) {
            r.render(batch);
        }
        for (Renderer r : treeRenderers) {
            r.render(batch);
        }
        batch.end();
        
        ToggleHealthDisplayCommand toggleCommand = ((KeyboardInputHandler) inputHandler).getToggleHealthCommand();
        if (toggleCommand.isHealthDisplayEnabled()) {
            com.badlogic.gdx.math.Matrix4 projectionMatrix = batch.getProjectionMatrix();
            shapeRenderer.setProjectionMatrix(projectionMatrix);
            shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
            for (HealthBarRendererDecorator decorator : healthBarDecorators) {
                decorator.renderHealthBar(shapeRenderer);
            }
            shapeRenderer.end();
        }
    }

    private Set<GridPoint2> calculateOccupiedCells() {
        Set<GridPoint2> occupied = new HashSet<>();
        
        occupied.add(new GridPoint2(playerTank.getCoordinates()));
        for (TankObject aiTank : aiTanks) {
            occupied.add(new GridPoint2(aiTank.getCoordinates()));
        }
        
        if (!isEqual(playerTank.getMovementProgress(), 1f)) {
            occupied.add(new GridPoint2(playerTank.getDestinationCoordinates()));
        }
        for (TankObject aiTank : aiTanks) {
            if (!isEqual(aiTank.getMovementProgress(), 1f)) {
                occupied.add(new GridPoint2(aiTank.getDestinationCoordinates()));
            }
        }
        
        return occupied;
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
        if (shapeRenderer != null) shapeRenderer.dispose();
    }

    public static void main(String[] args) {
        Lwjgl3ApplicationConfiguration config = new Lwjgl3ApplicationConfiguration();
        config.setWindowedMode(1280, 1024);
        new Lwjgl3Application(new GameDesktopLauncher(), config);
    }
}
