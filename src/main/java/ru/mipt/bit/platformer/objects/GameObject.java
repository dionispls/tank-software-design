package ru.mipt.bit.platformer.objects;

import com.badlogic.gdx.math.GridPoint2;

public abstract class GameObject implements Positionable {
    protected final GridPoint2 coordinates;

    public GameObject(GridPoint2 initialCoordinates) {
        this.coordinates = new GridPoint2(initialCoordinates);
    }

    @Override
    public GridPoint2 getCoordinates() {
        return coordinates;
    }
}
