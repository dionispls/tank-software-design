package ru.mipt.bit.platformer.objects;

import com.badlogic.gdx.math.GridPoint2;
import java.util.List;
import java.util.Set;

public interface Movable extends Positionable {
    void tryMove(ru.mipt.bit.platformer.util.Direction direction, 
                 List<? extends Positionable> obstacles,
                 int levelWidth, int levelHeight);
    void tryMove(ru.mipt.bit.platformer.util.Direction direction, 
                 List<? extends Positionable> obstacles,
                 int levelWidth, int levelHeight,
                 Set<GridPoint2> occupiedCells);
    void update(float deltaTime);
    float getRotation();
    GridPoint2 getDestinationCoordinates();
    float getMovementProgress();
}
