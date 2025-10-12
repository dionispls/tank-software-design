package ru.mipt.bit.platformer.input;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import ru.mipt.bit.platformer.objects.Movable;
import ru.mipt.bit.platformer.objects.Positionable;
import ru.mipt.bit.platformer.util.Direction;

public class KeyboardInputHandler implements InputHandler {
    private final Movable player;
    private final Positionable obstacle;

    public KeyboardInputHandler(Movable player, Positionable obstacle) {
        this.player = player;
        this.obstacle = obstacle;
    }

    @Override
    public void handleInput() {
        if (Gdx.input.isKeyPressed(Input.Keys.UP) || Gdx.input.isKeyPressed(Input.Keys.W))
            player.tryMove(Direction.UP, obstacle);
        if (Gdx.input.isKeyPressed(Input.Keys.DOWN) || Gdx.input.isKeyPressed(Input.Keys.S))
            player.tryMove(Direction.DOWN, obstacle);
        if (Gdx.input.isKeyPressed(Input.Keys.LEFT) || Gdx.input.isKeyPressed(Input.Keys.A))
            player.tryMove(Direction.LEFT, obstacle);
        if (Gdx.input.isKeyPressed(Input.Keys.RIGHT) || Gdx.input.isKeyPressed(Input.Keys.D))
            player.tryMove(Direction.RIGHT, obstacle);
    }
}
