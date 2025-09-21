package ru.mipt.bit.platformer.objects;

import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.maps.tiled.TiledMapTileLayer;
import com.badlogic.gdx.math.GridPoint2;

public class TreeObject extends GameObject {
    public TreeObject(TextureRegion graphics, GridPoint2 coordinates, TiledMapTileLayer layer) {
        super(graphics, coordinates, layer);
    }
}
