package ru.mipt.bit.platformer.objects;

import com.badlogic.gdx.math.GridPoint2;
import ru.mipt.bit.platformer.util.Direction;

import static com.badlogic.gdx.math.MathUtils.isEqual;


public class TankObject extends GameObject {
    private final float speed;
    private final GridPoint2 destinationCoordinates;
    private float movementProgress = 1f;
    private float rotation = 0f;

    public TankObject(GridPoint2 initialCoordinates, float speed) {
        super(initialCoordinates);
        this.speed = speed;
        this.destinationCoordinates = new GridPoint2(initialCoordinates);
    }

    public void tryMove(Direction direction, GameObject obstacle) {
        if (!isEqual(movementProgress, 1f)) return;

        GridPoint2 newCoords = direction.move(coordinates);
        if (!newCoords.equals(obstacle.getCoordinates())) {
            destinationCoordinates.set(newCoords);
            movementProgress = 0f;
            rotation = direction.getRotation();
        }
    }

    public void update(float deltaTime) {
        if (movementProgress >= 1f) return;

        movementProgress += deltaTime / speed;
        if (movementProgress >= 1f) {
            movementProgress = 1f;
            coordinates.set(destinationCoordinates);
        }

    }

    public GridPoint2 getDestinationCoordinates() { return destinationCoordinates; }
    public float getMovementProgress() { return movementProgress; }
    public float getRotation() { return rotation; }
}
