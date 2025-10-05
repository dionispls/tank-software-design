package ru.mipt.bit.platformer.objects;

import com.badlogic.gdx.math.GridPoint2;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;

import static org.junit.jupiter.api.Assertions.*;

class GameObjectTest {

    private TestGameObject gameObject;

    private static class TestGameObject extends GameObject {
        public TestGameObject(GridPoint2 initialCoordinates) {
            super(initialCoordinates);
        }
    }

    @BeforeEach
    void setUp() {
        gameObject = new TestGameObject(new GridPoint2(1, 2));
    }

    @Test
    void testInitialCoordinates() {
        GridPoint2 coordinates = gameObject.getCoordinates();
        assertEquals(1, coordinates.x);
        assertEquals(2, coordinates.y);
    }

    @Test
    void testConstructorWithZeroCoordinates() {
        TestGameObject obj = new TestGameObject(new GridPoint2(0, 0));
        GridPoint2 coords = obj.getCoordinates();
        assertEquals(0, coords.x);
        assertEquals(0, coords.y);
    }

    @Test
    void testConstructorWithNegativeCoordinates() {
        TestGameObject obj = new TestGameObject(new GridPoint2(-5, -10));
        GridPoint2 coords = obj.getCoordinates();
        assertEquals(-5, coords.x);
        assertEquals(-10, coords.y);
    }

    @Test
    void testCoordinatesAreCopiedOnConstruction() {
        GridPoint2 initialCoords = new GridPoint2(1, 2);
        TestGameObject obj = new TestGameObject(initialCoords);
        initialCoords.x = 3;
        initialCoords.y = 4;
        GridPoint2 objCoords = obj.getCoordinates();
        assertEquals(1, objCoords.x);
        assertEquals(2, objCoords.y);
    }

}
