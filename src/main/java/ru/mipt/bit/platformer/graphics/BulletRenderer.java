package ru.mipt.bit.platformer.graphics;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.maps.tiled.TiledMapTileLayer;
import ru.mipt.bit.platformer.objects.Bullet;
import ru.mipt.bit.platformer.objects.Movable;
import ru.mipt.bit.platformer.util.GdxGameUtils;
import ru.mipt.bit.platformer.util.TileMovement;

public class BulletRenderer implements Renderer {
    private final Bullet bullet;
    private final TiledMapTileLayer layer;
    private final TileMovement tileMovement;
    private static final float BULLET_SIZE = 16f;

    public BulletRenderer(Bullet bullet, TiledMapTileLayer layer) {
        this.bullet = bullet;
        this.layer = layer;
        this.tileMovement = new TileMovement(layer, com.badlogic.gdx.math.Interpolation.smooth);
    }

    public Bullet getBullet() {
        return bullet;
    }

    public void renderBullet(ShapeRenderer shapeRenderer) {
        float x, y;
        float progress = bullet.getMovementProgress();
        com.badlogic.gdx.math.GridPoint2 from = bullet.getCoordinates();
        com.badlogic.gdx.math.GridPoint2 to = bullet.getDestinationCoordinates();
        
        com.badlogic.gdx.math.Vector2 pos = tileMovement.getInterpolatedPosition(from, to, progress);
        x = pos.x;
        y = pos.y;
        
        shapeRenderer.setColor(Color.BLACK);
        shapeRenderer.circle(x, y, BULLET_SIZE / 2f);
    }

    @Override
    public void render(Batch batch) {
    }
}

