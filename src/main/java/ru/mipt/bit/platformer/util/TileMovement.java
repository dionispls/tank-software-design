package ru.mipt.bit.platformer.util;

import com.badlogic.gdx.maps.tiled.TiledMapTileLayer;
import com.badlogic.gdx.math.GridPoint2;
import com.badlogic.gdx.math.Interpolation;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;

public class TileMovement {

    private final TiledMapTileLayer tileLayer;
    private final Interpolation interpolation;

    public TileMovement(TiledMapTileLayer tileLayer, Interpolation interpolation) {
        this.tileLayer = tileLayer;
        this.interpolation = interpolation;
    }

    private Vector2 getTileCenter(GridPoint2 coords) {
        float tileWidth = tileLayer.getTileWidth();
        float tileHeight = tileLayer.getTileHeight();
        float x = coords.x * tileWidth + tileWidth / 2f;
        float y = coords.y * tileHeight + tileHeight / 2f;
        return new Vector2(x, y);
    }

    public Vector2 getInterpolatedPosition(GridPoint2 fromTile, GridPoint2 toTile, float progress) {
        Vector2 from = getTileCenter(fromTile);
        Vector2 to = getTileCenter(toTile);
        float x = interpolation.apply(from.x, to.x, progress);
        float y = interpolation.apply(from.y, to.y, progress);
        return new Vector2(x, y);
    }

    public void moveRectangleBetweenTileCenters(Rectangle rectangle, GridPoint2 fromTile, GridPoint2 toTile, float progress) {
        Vector2 pos = getInterpolatedPosition(fromTile, toTile, progress);
        rectangle.set(pos.x - rectangle.getWidth() / 2f, pos.y - rectangle.getHeight() / 2f,
                rectangle.getWidth(), rectangle.getHeight());
    }
}
