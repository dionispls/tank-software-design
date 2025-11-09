package ru.mipt.bit.platformer.graphics;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.maps.tiled.TiledMapTileLayer;
import com.badlogic.gdx.math.GridPoint2;
import ru.mipt.bit.platformer.objects.Healthable;
import ru.mipt.bit.platformer.objects.Movable;
import ru.mipt.bit.platformer.objects.Positionable;
import ru.mipt.bit.platformer.util.TileMovement;

public class HealthBarRendererDecorator implements Renderer {
    private final Renderer wrappedRenderer;
    private final Healthable healthable;
    private final Positionable positionable;
    private final TiledMapTileLayer layer;
    private final boolean isMovable;
    private static final float HEALTH_BAR_WIDTH = 64f;
    private static final float HEALTH_BAR_HEIGHT = 6f;
    private static final float HEALTH_BAR_OFFSET_Y = 40f;

    public HealthBarRendererDecorator(Renderer wrappedRenderer, Healthable healthable, 
                                     Positionable positionable, TiledMapTileLayer layer) {
        this.wrappedRenderer = wrappedRenderer;
        this.healthable = healthable;
        this.positionable = positionable;
        this.layer = layer;
        this.isMovable = positionable instanceof Movable;
    }

    @Override
    public void render(Batch batch) {
        wrappedRenderer.render(batch);
    }
    
    public void renderHealthBar(ShapeRenderer shapeRenderer) {
        float x, y;
        if (isMovable) {
            Movable movable = (Movable) positionable;
            float progress = movable.getMovementProgress();
            GridPoint2 from = positionable.getCoordinates();
            GridPoint2 to = movable.getDestinationCoordinates();
            
            TileMovement tileMovement = new TileMovement(layer, com.badlogic.gdx.math.Interpolation.smooth);
            com.badlogic.gdx.math.Vector2 pos = tileMovement.getInterpolatedPosition(from, to, progress);
            x = pos.x;
            y = pos.y;
        } else {
            GridPoint2 coords = positionable.getCoordinates();
            float tileWidth = layer.getTileWidth();
            float tileHeight = layer.getTileHeight();
            x = coords.x * tileWidth + tileWidth / 2f;
            y = coords.y * tileHeight + tileHeight / 2f;
        }
        
        float healthPercent = (float) healthable.getHealth() / healthable.getMaxHealth();
        
        shapeRenderer.setColor(Color.RED);
        shapeRenderer.rect(x - HEALTH_BAR_WIDTH / 2f, y + HEALTH_BAR_OFFSET_Y, HEALTH_BAR_WIDTH, HEALTH_BAR_HEIGHT);
        
        shapeRenderer.setColor(Color.GREEN);
        shapeRenderer.rect(x - HEALTH_BAR_WIDTH / 2f, y + HEALTH_BAR_OFFSET_Y, HEALTH_BAR_WIDTH * healthPercent, HEALTH_BAR_HEIGHT);
    }
}

