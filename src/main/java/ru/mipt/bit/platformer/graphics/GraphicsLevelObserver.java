package ru.mipt.bit.platformer.graphics;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import com.badlogic.gdx.maps.tiled.TiledMapTileLayer;
import ru.mipt.bit.platformer.level.LevelObserver;
import ru.mipt.bit.platformer.objects.Bullet;
import ru.mipt.bit.platformer.objects.Positionable;
import java.util.ArrayList;
import java.util.List;

@Component
public class GraphicsLevelObserver implements LevelObserver {
    private final List<Renderer> renderers = new ArrayList<>();
    private TiledMapTileLayer layer;
    private final List<Renderer> bulletRenderers = new ArrayList<>();

    public GraphicsLevelObserver() {
    }

    public void setLayer(TiledMapTileLayer layer) {
        this.layer = layer;
    }

    public List<Renderer> getRenderers() {
        return renderers;
    }

    public List<Renderer> getBulletRenderers() {
        return bulletRenderers;
    }

    @Override
    public void onObjectAdded(Positionable object) {
        if (object instanceof Bullet) {
            Bullet bullet = (Bullet) object;
            BulletRenderer bulletRenderer = new BulletRenderer(bullet, layer);
            bulletRenderers.add(bulletRenderer);
        }
    }

    @Override
    public void onObjectRemoved(Positionable object) {
        if (object instanceof Bullet) {
            List<Renderer> toRemove = new ArrayList<>();
            for (Renderer renderer : bulletRenderers) {
                if (renderer instanceof BulletRenderer) {
                    BulletRenderer br = (BulletRenderer) renderer;
                    if (br.getBullet() == object) {
                        toRemove.add(renderer);
                    }
                }
            }
            bulletRenderers.removeAll(toRemove);
        }
    }
}

