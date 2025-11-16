package ru.mipt.bit.platformer.commands;

import ru.mipt.bit.platformer.objects.Movable;
import ru.mipt.bit.platformer.util.Direction;
import java.util.List;
import java.util.Set;
import com.badlogic.gdx.math.GridPoint2;
import ru.mipt.bit.platformer.objects.Positionable;

public class MoveCommand implements Command {
    private final Movable tank;
    private final Direction direction;
    private final List<? extends Positionable> obstacles;
    private final int levelWidth;
    private final int levelHeight;
    private final Set<GridPoint2> occupiedCells;

    public MoveCommand(Movable tank, Direction direction, 
                      List<? extends Positionable> obstacles,
                      int levelWidth, int levelHeight,
                      Set<GridPoint2> occupiedCells) {
        this.tank = tank;
        this.direction = direction;
        this.obstacles = obstacles;
        this.levelWidth = levelWidth;
        this.levelHeight = levelHeight;
        this.occupiedCells = occupiedCells;
    }

    public void execute() {
        tank.tryMove(direction, obstacles, levelWidth, levelHeight, occupiedCells);
    }
}

