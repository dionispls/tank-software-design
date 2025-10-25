package ru.mipt.bit.platformer.objects;

import com.badlogic.gdx.math.GridPoint2;
import ru.mipt.bit.platformer.util.Direction;
import java.util.List;

import static com.badlogic.gdx.math.MathUtils.isEqual;

public class TankObject extends GameObject implements Movable {
    private final float speed;
    private final GridPoint2 destinationCoordinates;
    private float movementProgress = 1f;
    private float rotation = 0f;

    public TankObject(GridPoint2 initialCoordinates, float speed) {
        super(initialCoordinates);
        this.speed = speed;
        this.destinationCoordinates = new GridPoint2(initialCoordinates);
    }

    @Override
    public void tryMove(Direction direction, List<? extends Positionable> obstacles) {
        if (!isEqual(movementProgress, 1f)) return;

        GridPoint2 newCoords = direction.move(coordinates);
        for (Positionable o : obstacles) {
            if (newCoords.equals(o.getCoordinates())) {
                return;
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
            coordinates.set(destinationCoordinates);
        }
    }

    @Override
    public GridPoint2 getDestinationCoordinates() { return destinationCoordinates; }

    @Override
    public float getMovementProgress() { return movementProgress; }

    @Override
    public float getRotation() { return rotation; }
}
