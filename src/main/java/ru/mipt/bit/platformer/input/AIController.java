package ru.mipt.bit.platformer.input;

import ru.mipt.bit.platformer.commands.Command;
import ru.mipt.bit.platformer.commands.MoveCommand;
import ru.mipt.bit.platformer.commands.ShootCommand;
import ru.mipt.bit.platformer.objects.Movable;
import ru.mipt.bit.platformer.objects.Shooter;
import ru.mipt.bit.platformer.util.Direction;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import ru.mipt.bit.platformer.objects.Positionable;
import ru.mipt.bit.platformer.objects.TankObject;
import static com.badlogic.gdx.math.MathUtils.isEqual;

public class AIController {
    private final TankObject tank;
    private final List<? extends Positionable> obstacles;
    private final int levelWidth;
    private final int levelHeight;
    private final Random random = new Random();
    private static final Direction[] DIRECTIONS = Direction.values();
    private static final double SHOOT_PROBABILITY = 0.3;

    public AIController(Movable tank, List<? extends Positionable> obstacles,
                       int levelWidth, int levelHeight) {
        this.tank = (TankObject) tank;
        this.obstacles = obstacles;
        this.levelWidth = levelWidth;
        this.levelHeight = levelHeight;
    }

    public List<Command> update(List<? extends Positionable> allTanks, 
                      java.util.Set<com.badlogic.gdx.math.GridPoint2> occupiedCells) {
        List<Command> commands = new ArrayList<>();
        
        if (!isEqual(tank.getMovementProgress(), 1f)) {
            return commands;
        }
        
        if (random.nextDouble() < SHOOT_PROBABILITY && tank instanceof Shooter) {
            commands.add(new ShootCommand((Shooter) tank));
        } else {
            Direction randomDirection = DIRECTIONS[random.nextInt(DIRECTIONS.length)];
            commands.add(new MoveCommand(tank, randomDirection, obstacles, levelWidth, levelHeight, occupiedCells));
        }
        
        return commands;
    }
}

