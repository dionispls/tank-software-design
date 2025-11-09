package ru.mipt.bit.platformer.objects;

import com.badlogic.gdx.math.GridPoint2;
import ru.mipt.bit.platformer.util.Direction;
import java.util.List;
import java.util.Set;

import static com.badlogic.gdx.math.MathUtils.isEqual;

public class TankObject extends GameObject implements Movable, Healthable {
    private final float speed;
    private final GridPoint2 destinationCoordinates;
    private float movementProgress = 1f;
    private float rotation = 0f;
    private int health;
    private final int maxHealth;

    public TankObject(GridPoint2 initialCoordinates, float speed) {
        super(initialCoordinates);
        this.speed = speed;
        this.destinationCoordinates = new GridPoint2(initialCoordinates);
        this.maxHealth = 80 + (int)(Math.random() * 20);
        this.health = maxHealth;
    }

    public int getHealth() {
        return health;
    }

    public int getMaxHealth() {
        return maxHealth;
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
