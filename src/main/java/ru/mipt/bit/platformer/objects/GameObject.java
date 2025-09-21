package ru.mipt.bit.platformer.objects;

import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.maps.tiled.TiledMapTileLayer;
import com.badlogic.gdx.math.GridPoint2;
import com.badlogic.gdx.math.Rectangle;

import static ru.mipt.bit.platformer.util.GdxGameUtils.*;

public abstract class GameObject {
    protected final TextureRegion graphics;
    protected final Rectangle rectangle;
    protected final GridPoint2 coordinates;

    public GameObject(TextureRegion graphics, GridPoint2 initialCoordinates, TiledMapTileLayer layer) {
        this.graphics = graphics;
        this.rectangle = createBoundingRectangle(graphics);
        this.coordinates = new GridPoint2(initialCoordinates);
        moveRectangleAtTileCenter(layer, rectangle, coordinates);
    }

    public GridPoint2 getCoordinates() {
        return coordinates;
    }

    public void render(Batch batch) {
        drawTextureRegionUnscaled(batch, graphics, rectangle, 0f);
    }
}
