package ru.mipt.bit.platformer.util;

import com.badlogic.gdx.math.GridPoint2;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import static org.junit.jupiter.api.Assertions.*;

class DirectionTest {

    @Test
    void testUpDirection() {
        Direction up = Direction.UP;
        GridPoint2 start = new GridPoint2(1, 1);
        GridPoint2 result = up.move(start);

        assertEquals(1, result.x);
        assertEquals(2, result.y);
        assertEquals(90f, up.getRotation());
    }

    @Test
    void testDownDirection() {
        Direction down = Direction.DOWN;
        GridPoint2 start = new GridPoint2(1, 1);
        GridPoint2 result = down.move(start);

        assertEquals(1, result.x);
        assertEquals(0, result.y);
        assertEquals(-90f, down.getRotation());
    }

    @Test
    void testLeftDirection() {
        Direction left = Direction.LEFT;
        GridPoint2 start = new GridPoint2(1, 1);
        GridPoint2 result = left.move(start);

        assertEquals(0, result.x);
        assertEquals(1, result.y);
        assertEquals(-180f, left.getRotation());
    }

    @Test
    void testRightDirection() {
        Direction right = Direction.RIGHT;
        GridPoint2 start = new GridPoint2(1, 1);
        GridPoint2 result = right.move(start);

        assertEquals(2, result.x);
        assertEquals(1, result.y);
        assertEquals(0f, right.getRotation());
    }
}