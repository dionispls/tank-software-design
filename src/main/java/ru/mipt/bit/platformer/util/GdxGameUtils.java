package ru.mipt.bit.platformer.util;

import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.maps.MapRenderer;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.maps.tiled.TiledMapTileLayer;
import com.badlogic.gdx.maps.tiled.renderers.OrthogonalTiledMapRenderer;
import com.badlogic.gdx.math.GridPoint2;
import com.badlogic.gdx.math.Rectangle;

public final class GdxGameUtils {

    public static void moveRectangleAtTileCenter(TiledMapTileLayer layer, Rectangle rect, GridPoint2 tileCoordinates) {
        float tileWidth = layer.getTileWidth();
        float tileHeight = layer.getTileHeight();
        float x = tileCoordinates.x * tileWidth + tileWidth / 2f;
        float y = tileCoordinates.y * tileHeight + tileHeight / 2f;
        rect.setCenter(x, y);
    }

    public static void drawTextureRegionUnscaled(Batch batch, TextureRegion region,
                                                 Rectangle rectangle, float rotation) {
        int regionWidth = region.getRegionWidth();
        int regionHeight = region.getRegionHeight();
        float regionOriginX = regionWidth / 2f;
        float regionOriginY = regionHeight / 2f;
        batch.draw(region, rectangle.x, rectangle.y, regionOriginX, regionOriginY, regionWidth, regionHeight, 1f, 1f, rotation);
    }

    public static MapRenderer createSingleLayerMapRenderer(TiledMap map, Batch batch) {
        TiledMapTileLayer tileLayer = getSingleLayer(map);
        float viewWidth = tileLayer.getWidth() * tileLayer.getTileWidth();
        float viewHeight = tileLayer.getHeight() * tileLayer.getTileHeight();

        OrthogonalTiledMapRenderer mapRenderer = new OrthogonalTiledMapRenderer(map, batch);
        mapRenderer.getViewBounds().set(0f, 0f, viewWidth, viewHeight);

        return mapRenderer;
    }

    public static TiledMapTileLayer getSingleLayer(TiledMap map) {
        return (TiledMapTileLayer) map.getLayers().get(0);
    }
}
