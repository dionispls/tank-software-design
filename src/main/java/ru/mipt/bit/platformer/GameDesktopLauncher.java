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
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import ru.mipt.bit.platformer.commands.Command;
import ru.mipt.bit.platformer.commands.ToggleHealthDisplayCommand;
import ru.mipt.bit.platformer.config.SpringContext;
import ru.mipt.bit.platformer.graphics.GameObjectRenderer;
import ru.mipt.bit.platformer.graphics.GraphicsLevelObserver;
import ru.mipt.bit.platformer.graphics.HealthBarRendererDecorator;
import ru.mipt.bit.platformer.graphics.Renderer;
import ru.mipt.bit.platformer.input.AIController;
import ru.mipt.bit.platformer.input.InputHandler;
import ru.mipt.bit.platformer.input.KeyboardInputHandler;
import ru.mipt.bit.platformer.level.LevelLoader;
import ru.mipt.bit.platformer.level.LevelManager;
import ru.mipt.bit.platformer.objects.Bullet;
import ru.mipt.bit.platformer.objects.Movable;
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

@Component
public class GameDesktopLauncher implements ApplicationListener {

    @Autowired
    private float movementSpeed;

    @Autowired
    private int aiTankCount;

    @Autowired
    private boolean loadFromFile;

    @Autowired
    private LevelManager levelManager;

    private Batch batch;
    private ShapeRenderer shapeRenderer;
    private Texture tankTexture;
    private Texture treeTexture;

    private TiledMap level;
    private MapRenderer levelRenderer;
    private GraphicsLevelObserver graphicsObserver;
    
    private TankObject playerTank;
    private List<TankObject> aiTanks = new ArrayList<>();
    private List<TankObject> allTanks = new ArrayList<>();
    private List<TreeObject> trees = new ArrayList<>();
    private List<Bullet> bullets = new ArrayList<>();
    
    private Renderer playerTankRenderer;
    private List<Renderer> aiTankRenderers = new ArrayList<>();
    private List<Renderer> treeRenderers = new ArrayList<>();
    private List<HealthBarRendererDecorator> healthBarDecorators = new ArrayList<>();
    private InputHandler inputHandler;
    private List<AIController> aiControllers = new ArrayList<>();

    private TiledMapTileLayer groundLayer;
    private int levelWidth;
    private int levelHeight;

    @Override
    public void create() {
        ApplicationContext context = SpringContext.getContext();
        
        batch = new SpriteBatch();
        shapeRenderer = new ShapeRenderer();
        tankTexture = new Texture("images/tank_blue.png");
        treeTexture = new Texture("images/greenTree.png");
        
        level = new TmxMapLoader().load("level.tmx");
        levelRenderer = createSingleLayerMapRenderer(level, batch);
        groundLayer = getSingleLayer(level);

        graphicsObserver = context.getBean(GraphicsLevelObserver.class);
        graphicsObserver.setLayer(groundLayer);
        levelManager.addObserver(graphicsObserver);

        LevelLoader.LevelData levelData;
        if (loadFromFile) {
            levelData = LevelLoader.loadFromTextFile("levels/level1.txt", movementSpeed, aiTankCount);
            levelWidth = levelData.width;
            levelHeight = levelData.height;
        } else {
            levelData = LevelLoader.generateRandom(10, 8, 10, movementSpeed, aiTankCount);
            levelWidth = levelData.width;
            levelHeight = levelData.height;
        }

        playerTank = levelData.player;
        aiTanks = levelData.aiTanks;
        trees = levelData.trees;
        
        allTanks.add(playerTank);
        allTanks.addAll(aiTanks);

        for (TreeObject tree : trees) {
            levelManager.addObject(tree);
            treeRenderers.add(new GameObjectRenderer(new TextureRegion(treeTexture), tree, groundLayer));
        }

        levelManager.addObject(playerTank);
        GameObjectRenderer basePlayerRenderer = new GameObjectRenderer(new TextureRegion(tankTexture), playerTank, groundLayer);
        playerTankRenderer = basePlayerRenderer;
        HealthBarRendererDecorator playerHealthDecorator = new HealthBarRendererDecorator(basePlayerRenderer, playerTank, playerTank, groundLayer);
        healthBarDecorators.add(playerHealthDecorator);
        
        for (TankObject aiTank : aiTanks) {
            levelManager.addObject(aiTank);
            GameObjectRenderer baseAiRenderer = new GameObjectRenderer(new TextureRegion(tankTexture), aiTank, groundLayer);
            aiTankRenderers.add(baseAiRenderer);
            HealthBarRendererDecorator aiHealthDecorator = new HealthBarRendererDecorator(baseAiRenderer, aiTank, aiTank, groundLayer);
            healthBarDecorators.add(aiHealthDecorator);
        }

        inputHandler = context.getBean(KeyboardInputHandler.class);
        ((KeyboardInputHandler) inputHandler).initialize(playerTank, trees, levelWidth, levelHeight);

        for (TankObject aiTank : aiTanks) {
            AIController aiController = context.getBean(AIController.class);
            aiController.initialize(aiTank, trees, levelWidth, levelHeight);
            aiControllers.add(aiController);
        }

        for (TankObject tank : allTanks) {
            tank.setLevelManager(levelManager);
            tank.setLevelBounds(levelWidth, levelHeight);
            tank.setBulletCreator(bullet -> {
                bullets.add(bullet);
                bullet.setLevelBounds(levelWidth, levelHeight);
                bullet.setOnDestroy(b -> {
                    bullets.remove(b);
                    levelManager.removeObject(b);
                });
            });
        }
    }

    @Override
    public void render() {
        clearScreen();
        float delta = Gdx.graphics.getDeltaTime();

        List<Command> commands = collectCommands();
        executeCommands(commands);
        updateGameObjects(delta);
        removeDeadObjects();
        renderGame();
    }

    private void clearScreen() {
        Gdx.gl.glClearColor(0f, 0f, 0f, 1f);
        Gdx.gl.glClear(GL_COLOR_BUFFER_BIT);
    }

    private List<Command> collectCommands() {
        List<Command> commands = new ArrayList<>();
        Set<GridPoint2> occupiedCells = calculateOccupiedCells();
        
        KeyboardInputHandler keyboardHandler = (KeyboardInputHandler) inputHandler;
        keyboardHandler.setOccupiedCells(occupiedCells);
        keyboardHandler.handleInput();
        commands.addAll(keyboardHandler.getCommands());

        occupiedCells = calculateOccupiedCells();
        for (int i = 0; i < aiControllers.size() && i < aiTanks.size(); i++) {
            TankObject aiTank = aiTanks.get(i);
            if (aiTank != null && isEqual(aiTank.getMovementProgress(), 1f) && aiTank.isAlive()) {
                commands.addAll(aiControllers.get(i).update(allTanks, occupiedCells));
            }
        }
        
        return commands;
    }

    private void executeCommands(List<Command> commands) {
        for (Command command : commands) {
            command.execute();
        }
    }

    private void updateGameObjects(float delta) {
        if (playerTank != null && playerTank.isAlive()) {
            playerTank.update(delta);
        }
        
        for (TankObject aiTank : aiTanks) {
            if (aiTank.isAlive()) {
                aiTank.update(delta);
            }
        }

        for (Bullet bullet : new ArrayList<>(bullets)) {
            if (!bullet.isDestroyed()) {
                bullet.update(delta);
                bullet.checkCollision(trees, allTanks, bullets);
            }
        }
    }

    private void removeDeadObjects() {
        List<TankObject> deadAiTanks = new ArrayList<>();
        for (TankObject aiTank : aiTanks) {
            if (!aiTank.isAlive()) {
                deadAiTanks.add(aiTank);
            }
        }
        
        for (TankObject deadTank : deadAiTanks) {
            removeDeadAiTank(deadTank);
        }
        
        if (playerTank != null && !playerTank.isAlive()) {
            levelManager.removeObject(playerTank);
            allTanks.remove(playerTank);
            playerTank = null;
        }

        for (Bullet bullet : new ArrayList<>(bullets)) {
            if (bullet.isDestroyed()) {
                bullets.remove(bullet);
                levelManager.removeObject(bullet);
            }
        }
    }

    private void removeDeadAiTank(TankObject deadTank) {
        levelManager.removeObject(deadTank);
        allTanks.remove(deadTank);
        int index = aiTanks.indexOf(deadTank);
        if (index >= 0) {
            aiTanks.remove(index);
            if (index < aiControllers.size()) {
                aiControllers.remove(index);
            }
            if (index < aiTankRenderers.size()) {
                aiTankRenderers.remove(index);
            }
            int decoratorIndex = index + 1;
            if (decoratorIndex < healthBarDecorators.size()) {
                healthBarDecorators.remove(decoratorIndex);
            }
        }
    }

    private void renderGame() {
        levelRenderer.render();

        batch.begin();
        renderTanks();
        renderTrees();
        batch.end();
        
        renderBulletsAndHealthBars();
    }

    private void renderTanks() {
        if (playerTank != null && playerTank.isAlive()) {
            playerTankRenderer.render(batch);
        }
        for (int i = 0; i < aiTanks.size() && i < aiTankRenderers.size(); i++) {
            if (aiTanks.get(i).isAlive()) {
                aiTankRenderers.get(i).render(batch);
            }
        }
    }

    private void renderTrees() {
        for (Renderer renderer : treeRenderers) {
            renderer.render(batch);
        }
    }

    private void renderBulletsAndHealthBars() {
        shapeRenderer.setProjectionMatrix(batch.getProjectionMatrix());
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        
        renderBullets();
        renderHealthBars();
        
        shapeRenderer.end();
    }

    private void renderBullets() {
        for (Renderer renderer : graphicsObserver.getBulletRenderers()) {
            if (renderer instanceof ru.mipt.bit.platformer.graphics.BulletRenderer) {
                ((ru.mipt.bit.platformer.graphics.BulletRenderer) renderer).renderBullet(shapeRenderer);
            }
        }
    }

    private void renderHealthBars() {
        ToggleHealthDisplayCommand toggleCommand = ((KeyboardInputHandler) inputHandler).getToggleHealthCommand();
        if (!toggleCommand.isHealthDisplayEnabled()) {
            return;
        }
        
        if (playerTank != null && playerTank.isAlive() && healthBarDecorators.size() > 0) {
            healthBarDecorators.get(0).renderHealthBar(shapeRenderer);
        }
        
        for (int i = 0; i < aiTanks.size() && i + 1 < healthBarDecorators.size(); i++) {
            if (aiTanks.get(i).isAlive()) {
                healthBarDecorators.get(i + 1).renderHealthBar(shapeRenderer);
            }
        }
    }

    private Set<GridPoint2> calculateOccupiedCells() {
        Set<GridPoint2> occupied = new HashSet<>();
        
        if (playerTank != null && playerTank.isAlive()) {
            occupied.add(new GridPoint2(playerTank.getCoordinates()));
            if (!isEqual(playerTank.getMovementProgress(), 1f)) {
                occupied.add(new GridPoint2(playerTank.getDestinationCoordinates()));
            }
        }
        for (TankObject aiTank : aiTanks) {
            if (aiTank.isAlive()) {
                occupied.add(new GridPoint2(aiTank.getCoordinates()));
                if (!isEqual(aiTank.getMovementProgress(), 1f)) {
                    occupied.add(new GridPoint2(aiTank.getDestinationCoordinates()));
                }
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
        SpringContext.getContext();
        Lwjgl3ApplicationConfiguration config = new Lwjgl3ApplicationConfiguration();
        config.setWindowedMode(1280, 1024);
        ApplicationContext context = SpringContext.getContext();
        GameDesktopLauncher launcher = context.getBean(GameDesktopLauncher.class);
        new Lwjgl3Application(launcher, config);
    }
}

