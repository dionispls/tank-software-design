package ru.mipt.bit.platformer.objects;

import com.badlogic.gdx.math.GridPoint2;
import ru.mipt.bit.platformer.level.LevelManager;
import ru.mipt.bit.platformer.util.Direction;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;

import static com.badlogic.gdx.math.MathUtils.isEqual;

public class TankObject extends GameObject implements Movable, Healthable, Shooter {
    private final float speed;
    private final GridPoint2 destinationCoordinates;
    private float movementProgress = 1f;
    private float rotation = 0f;
    private int health;
    private final int maxHealth;
    private LevelManager levelManager;
    private Consumer<Bullet> bulletCreator;
    private int levelWidth;
    private int levelHeight;
    private static final float BULLET_SPEED = 0.1f;
    private static final int BULLET_DAMAGE = 20;

    public TankObject(GridPoint2 initialCoordinates, float speed) {
        super(initialCoordinates);
        this.speed = speed;
        this.destinationCoordinates = new GridPoint2(initialCoordinates);
        this.maxHealth = 80 + (int)(Math.random() * 20);
        this.health = maxHealth;
    }

    public void setLevelManager(LevelManager levelManager) {
        this.levelManager = levelManager;
    }

    public void setBulletCreator(Consumer<Bullet> bulletCreator) {
        this.bulletCreator = bulletCreator;
    }

    public void setLevelBounds(int levelWidth, int levelHeight) {
        this.levelWidth = levelWidth;
        this.levelHeight = levelHeight;
    }

    public int getHealth() {
        return health;
    }

    public int getMaxHealth() {
        return maxHealth;
    }

    public void takeDamage(int damage) {
        health -= damage;
        if (health < 0) {
            health = 0;
        }
    }

    public boolean isAlive() {
        return health > 0;
    }

    private Direction getDirectionFromRotation() {
        if (isEqual(rotation, 90f)) return Direction.UP;
        if (isEqual(rotation, -90f)) return Direction.DOWN;
        if (isEqual(rotation, -180f) || isEqual(rotation, 180f)) return Direction.LEFT;
        return Direction.RIGHT;
    }

    @Override
    public void shoot() {
        if (levelManager == null || bulletCreator == null) return;
        if (!isEqual(movementProgress, 1f)) return;
        if (!isAlive()) return;

        Direction direction = getDirectionFromRotation();
        GridPoint2 bulletStart = direction.move(coordinates);
        
        if (levelWidth > 0 && levelHeight > 0) {
            if (bulletStart.x < 0 || bulletStart.x >= levelWidth || 
                bulletStart.y < 0 || bulletStart.y >= levelHeight) {
                return;
            }
        }
        
        Bullet bullet = new Bullet(bulletStart, direction, BULLET_SPEED, BULLET_DAMAGE);
        levelManager.addObject(bullet);
        if (bulletCreator != null) {
            bulletCreator.accept(bullet);
        }
    }

    @Override
    public void tryMove(Direction direction, List<? extends Positionable> obstacles,
                       int levelWidth, int levelHeight) {
        tryMove(direction, obstacles, levelWidth, levelHeight, null);
    }

    @Override
    public void tryMove(Direction direction, List<? extends Positionable> obstacles,
                       int levelWidth, int levelHeight, Set<GridPoint2> occupiedCells) {
        if (!isEqual(movementProgress, 1f)) return;

        GridPoint2 newCoords = direction.move(coordinates);
        
        if (newCoords.x < 0 || newCoords.x >= levelWidth) {
            return;
        }
        if (newCoords.y < 0 || newCoords.y >= levelHeight) {
            return;
        }

        for (Positionable o : obstacles) {
            if (newCoords.equals(o.getCoordinates())) {
                return;
            }
        }

        if (occupiedCells != null) {
            for (GridPoint2 occupied : occupiedCells) {
                if (occupied.x == newCoords.x && occupied.y == newCoords.y) {
                    return;
                }
            }
        }

        destinationCoordinates.set(newCoords);
        movementProgress = 0f;
        rotation = direction.getRotation();
    }

    @Override
    public void update(float deltaTime) {
        if (movementProgress >= 1f) return;

        movementProgress += deltaTime / speed;
        if (movementProgress >= 1f) {
            movementProgress = 1f;
            GridPoint2 dest = destinationCoordinates;
            coordinates.set(dest.x, dest.y);
        }
    }

    @Override
    public GridPoint2 getDestinationCoordinates() { return destinationCoordinates; }

    @Override
    public float getMovementProgress() { return movementProgress; }

    @Override
    public float getRotation() { return rotation; }
}
