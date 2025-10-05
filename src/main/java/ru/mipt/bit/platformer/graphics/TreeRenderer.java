package ru.mipt.bit.platformer.graphics;

import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;
import ru.mipt.bit.platformer.objects.TreeObject;

import static ru.mipt.bit.platformer.util.GdxGameUtils.drawTextureRegionUnscaled;
import static ru.mipt.bit.platformer.util.GdxGameUtils.moveRectangleAtTileCenter;

public class TreeRenderer {
    private final TreeObject model;
    private final Rectangle rectangle;
    private final TextureRegion texture;
    private final com.badlogic.gdx.maps.tiled.TiledMapTileLayer layer;

    public TreeRenderer(TextureRegion texture, TreeObject model, com.badlogic.gdx.maps.tiled.TiledMapTileLayer layer) {
        this.texture = texture;
        this.model = model;
        this.layer = layer;
        this.rectangle = new Rectangle(0, 0, texture.getRegionWidth(), texture.getRegionHeight());
    }

    private void updateRectanglePosition() {
        moveRectangleAtTileCenter(layer, rectangle, model.getCoordinates());
    }

    public void render(Batch batch) {
        updateRectanglePosition();
        drawTextureRegionUnscaled(batch, texture, rectangle, 0f);
    }
}
