package ru.mipt.bit.platformer.objects;

import com.badlogic.gdx.math.GridPoint2;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;

import static org.junit.jupiter.api.Assertions.*;

class TreeObjectTest {

    private TreeObject treeObject;

    @BeforeEach
    void setUp() {
        treeObject = new TreeObject(new GridPoint2(1, 2));
    }

    @Test
    void testTreeObjectInheritsFromGameObject() {
        assertInstanceOf(GameObject.class, treeObject);
    }

    @Test
    void testInitialCoordinates() {
        GridPoint2 coordinates = treeObject.getCoordinates();
        assertEquals(1, coordinates.x);
        assertEquals(2, coordinates.y);
    }

    @Test
    void testConstructorWithDifferentCoordinates() {
        TreeObject tree = new TreeObject(new GridPoint2(0, 0));
        GridPoint2 coords = tree.getCoordinates();
        assertEquals(0, coords.x);
        assertEquals(0, coords.y);
    }

    @Test
    void testConstructorWithNegativeCoordinates() {
        TreeObject tree = new TreeObject(new GridPoint2(-3, -1));
        GridPoint2 coords = tree.getCoordinates();
        assertEquals(-3, coords.x);
        assertEquals(-1, coords.y);
    }

    @Test
    void testCoordinatesAreCopiedOnConstruction() {
        GridPoint2 initialCoords = new GridPoint2(1, 2);
        TreeObject tree = new TreeObject(initialCoords);
        initialCoords.x = 3;
        initialCoords.y = 4;
        GridPoint2 treeCoords = tree.getCoordinates();
        assertEquals(1, treeCoords.x);
        assertEquals(2, treeCoords.y);
    }
}