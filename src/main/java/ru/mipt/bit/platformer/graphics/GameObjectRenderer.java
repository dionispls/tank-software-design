package ru.mipt.bit.platformer.graphics;

import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.maps.tiled.TiledMapTileLayer;
import com.badlogic.gdx.math.Rectangle;
import ru.mipt.bit.platformer.objects.Positionable;
import ru.mipt.bit.platformer.objects.Movable;
import ru.mipt.bit.platformer.util.GdxGameUtils;
import ru.mipt.bit.platformer.util.TileMovement;

public class GameObjectRenderer implements Renderer {
    private final Positionable model;
    private final TextureRegion texture;
    private final Rectangle rectangle;
    private final TiledMapTileLayer layer;
    private final TileMovement tileMovement;
    private final boolean isMovable;

    public GameObjectRenderer(TextureRegion texture, Positionable model, TiledMapTileLayer layer) {
        this.texture = texture;
        this.model = model;
        this.layer = layer;
        this.rectangle = new Rectangle(0, 0, texture.getRegionWidth(), texture.getRegionHeight());
        this.tileMovement = new TileMovement(layer, com.badlogic.gdx.math.Interpolation.smooth);
        this.isMovable = model instanceof Movable;
    }

    private void updateRectanglePosition() {
        if (isMovable) {
            Movable movable = (Movable) model;
            tileMovement.moveRectangleBetweenTileCenters(
                    rectangle,
                    model.getCoordinates(),
                    movable.getDestinationCoordinates(),
                    movable.getMovementProgress()
            );
        } else {
            GdxGameUtils.moveRectangleAtTileCenter(layer, rectangle, model.getCoordinates());
        }
    }

    public Positionable getModel() {
        return model;
    }

    @Override
    public void render(Batch batch) {
        updateRectanglePosition();
        float rotation = isMovable ? ((Movable) model).getRotation() : 0f;
        GdxGameUtils.drawTextureRegionUnscaled(batch, texture, rectangle, rotation);
    }
}
