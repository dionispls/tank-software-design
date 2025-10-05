package ru.mipt.bit.platformer.graphics;

import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;
import ru.mipt.bit.platformer.objects.TankObject;
import ru.mipt.bit.platformer.util.TileMovement;

import static ru.mipt.bit.platformer.util.GdxGameUtils.drawTextureRegionUnscaled;

public class TankRenderer {
    private final TankObject model;
    private final TextureRegion texture;
    private final Rectangle rectangle;
    private final TileMovement tileMovement;

    public TankRenderer(TextureRegion texture, TankObject model, com.badlogic.gdx.maps.tiled.TiledMapTileLayer layer) {
        this.texture = texture;
        this.model = model;
        this.tileMovement = new TileMovement(layer, com.badlogic.gdx.math.Interpolation.smooth);
        this.rectangle = new Rectangle(0, 0, texture.getRegionWidth(), texture.getRegionHeight());
    }

    private void updateRectanglePosition(){
        tileMovement.moveRectangleBetweenTileCenters(
            rectangle,
            model.getCoordinates(),
            model.getDestinationCoordinates(),
            model.getMovementProgress()
    );
    }

    public void render(Batch batch) {
        updateRectanglePosition();
        drawTextureRegionUnscaled(batch, texture, rectangle, model.getRotation());
    }
}
