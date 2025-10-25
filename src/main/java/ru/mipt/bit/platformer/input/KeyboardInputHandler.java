package ru.mipt.bit.platformer.input;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import ru.mipt.bit.platformer.objects.Movable;
import ru.mipt.bit.platformer.util.Direction;
import java.util.List;
import ru.mipt.bit.platformer.objects.Positionable;


public class KeyboardInputHandler implements InputHandler {
    private final Movable player;
    private final List<? extends Positionable> obstacles;

    public KeyboardInputHandler(Movable player, List<? extends Positionable> obstacles) {
        this.player = player;
        this.obstacles = obstacles;
    }

    @Override
    public void handleInput() {
        if (Gdx.input.isKeyPressed(Input.Keys.UP) || Gdx.input.isKeyPressed(Input.Keys.W))
            player.tryMove(Direction.UP, obstacles);
        if (Gdx.input.isKeyPressed(Input.Keys.DOWN) || Gdx.input.isKeyPressed(Input.Keys.S))
            player.tryMove(Direction.DOWN, obstacles);
        if (Gdx.input.isKeyPressed(Input.Keys.LEFT) || Gdx.input.isKeyPressed(Input.Keys.A))
            player.tryMove(Direction.LEFT, obstacles);
        if (Gdx.input.isKeyPressed(Input.Keys.RIGHT) || Gdx.input.isKeyPressed(Input.Keys.D))
            player.tryMove(Direction.RIGHT, obstacles);
    }
}
