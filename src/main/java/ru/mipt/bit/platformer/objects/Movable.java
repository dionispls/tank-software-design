package ru.mipt.bit.platformer.objects;

import com.badlogic.gdx.math.GridPoint2;

public interface Movable extends Positionable {
    void tryMove(ru.mipt.bit.platformer.util.Direction direction, Positionable obstacle);
    void update(float deltaTime);
    float getRotation();
    GridPoint2 getDestinationCoordinates();
    float getMovementProgress();
}
