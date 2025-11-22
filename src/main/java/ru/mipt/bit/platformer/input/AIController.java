package ru.mipt.bit.platformer.input;

import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;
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

@Component
@Scope("prototype")
public class AIController {
    private TankObject tank;
    private List<? extends Positionable> obstacles;
    private int levelWidth;
    private int levelHeight;
    private final Random random = new Random();
    private static final Direction[] DIRECTIONS = Direction.values();
    private static final double SHOOT_PROBABILITY = 0.3;

    public AIController() {
    }

    public void initialize(Movable tank, List<? extends Positionable> obstacles,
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

