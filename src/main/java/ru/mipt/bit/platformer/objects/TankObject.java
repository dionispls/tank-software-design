package ru.mipt.bit.platformer.objects;

import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.maps.tiled.TiledMapTileLayer;
import com.badlogic.gdx.math.GridPoint2;
import com.badlogic.gdx.math.Interpolation;
import ru.mipt.bit.platformer.util.Direction;
import ru.mipt.bit.platformer.util.TileMovement;

import static com.badlogic.gdx.math.MathUtils.isEqual;
import static ru.mipt.bit.platformer.util.GdxGameUtils.continueProgress;
import static ru.mipt.bit.platformer.util.GdxGameUtils.drawTextureRegionUnscaled;

public class TankObject extends GameObject {
    private final TileMovement tileMovement;
    private final float speed;

    private final GridPoint2 destinationCoordinates;
    private float movementProgress = 1f;
    private float rotation = 0f;

    public TankObject(TextureRegion graphics, GridPoint2 initialCoordinates,
                      TiledMapTileLayer layer, float speed) {
        super(graphics, initialCoordinates, layer);
        this.tileMovement = new TileMovement(layer, Interpolation.smooth);
        this.speed = speed;
        this.destinationCoordinates = new GridPoint2(initialCoordinates);
    }

    public void tryMove(Direction direction, GameObject obstacle) {
        if (!isEqual(movementProgress, 1f)) return;

        GridPoint2 newCoords = direction.move(coordinates);
        if (!newCoords.equals(obstacle.getCoordinates())) {
            destinationCoordinates.set(newCoords);
            movementProgress = 0f;
            rotation = direction.getRotation();
        }
    }

    public void update(float deltaTime) {
        tileMovement.moveRectangleBetweenTileCenters(rectangle, coordinates, destinationCoordinates, movementProgress);

        movementProgress = continueProgress(movementProgress, deltaTime, speed);
        if (isEqual(movementProgress, 1f)) {
            coordinates.set(destinationCoordinates);
        }
    }

    @Override
    public void render(Batch batch) {
        drawTextureRegionUnscaled(batch, graphics, rectangle, rotation);
    }
}
