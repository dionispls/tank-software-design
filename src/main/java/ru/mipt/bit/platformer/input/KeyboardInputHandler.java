package ru.mipt.bit.platformer.input;

import org.springframework.stereotype.Component;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import ru.mipt.bit.platformer.commands.MoveCommand;
import ru.mipt.bit.platformer.commands.ShootCommand;
import ru.mipt.bit.platformer.commands.ToggleHealthDisplayCommand;
import ru.mipt.bit.platformer.objects.Movable;
import ru.mipt.bit.platformer.objects.Shooter;
import ru.mipt.bit.platformer.util.Direction;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import com.badlogic.gdx.math.GridPoint2;
import ru.mipt.bit.platformer.objects.Positionable;

@Component
public class KeyboardInputHandler implements InputHandler {
    private Movable player;
    private List<? extends Positionable> obstacles;
    private int levelWidth;
    private int levelHeight;
    private Set<GridPoint2> occupiedCells;
    private ToggleHealthDisplayCommand toggleHealthCommand;
    private boolean lastLKeyState = false;
    private boolean lastSpaceKeyState = false;
    private List<ru.mipt.bit.platformer.commands.Command> commands = new ArrayList<>();

    public KeyboardInputHandler() {
        this.toggleHealthCommand = new ToggleHealthDisplayCommand();
    }

    public void initialize(Movable player, List<? extends Positionable> obstacles,
                           int levelWidth, int levelHeight) {
        this.player = player;
        this.obstacles = obstacles;
        this.levelWidth = levelWidth;
        this.levelHeight = levelHeight;
    }

    public void setOccupiedCells(Set<GridPoint2> occupiedCells) {
        this.occupiedCells = occupiedCells;
    }
    
    public ToggleHealthDisplayCommand getToggleHealthCommand() {
        return toggleHealthCommand;
    }

    public List<ru.mipt.bit.platformer.commands.Command> getCommands() {
        List<ru.mipt.bit.platformer.commands.Command> result = new ArrayList<>(commands);
        commands.clear();
        return result;
    }

    @Override
    public void handleInput() {
        boolean currentLKeyState = Gdx.input.isKeyPressed(Input.Keys.L);
        if (currentLKeyState && !lastLKeyState) {
            toggleHealthCommand.execute();
        }
        lastLKeyState = currentLKeyState;
        
        if (Gdx.input.isKeyPressed(Input.Keys.UP) || Gdx.input.isKeyPressed(Input.Keys.W))
            commands.add(new MoveCommand(player, Direction.UP, obstacles, levelWidth, levelHeight, occupiedCells));
        else if (Gdx.input.isKeyPressed(Input.Keys.DOWN) || Gdx.input.isKeyPressed(Input.Keys.S))
            commands.add(new MoveCommand(player, Direction.DOWN, obstacles, levelWidth, levelHeight, occupiedCells));
        else if (Gdx.input.isKeyPressed(Input.Keys.LEFT) || Gdx.input.isKeyPressed(Input.Keys.A))
            commands.add(new MoveCommand(player, Direction.LEFT, obstacles, levelWidth, levelHeight, occupiedCells));
        else if (Gdx.input.isKeyPressed(Input.Keys.RIGHT) || Gdx.input.isKeyPressed(Input.Keys.D))
            commands.add(new MoveCommand(player, Direction.RIGHT, obstacles, levelWidth, levelHeight, occupiedCells));
        
        boolean currentSpaceKeyState = Gdx.input.isKeyPressed(Input.Keys.SPACE);
        if (currentSpaceKeyState && !lastSpaceKeyState && player instanceof Shooter) {
            commands.add(new ShootCommand((Shooter) player));
        }
        lastSpaceKeyState = currentSpaceKeyState;
    }
}
