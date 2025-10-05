package ru.mipt.bit.platformer.objects;

import com.badlogic.gdx.math.GridPoint2;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import ru.mipt.bit.platformer.util.Direction;

import static org.junit.jupiter.api.Assertions.*;

class SimpleTankObjectTest {

    private TankObject tank;
    private TreeObject obstacle;

    @BeforeEach
    void setUp() {
        tank = new TankObject(new GridPoint2(1, 1), 1.0f);
        obstacle = new TreeObject(new GridPoint2(2, 2));
    }

    @Test
    void testTankInheritsFromGameObject() {
        assertInstanceOf(GameObject.class, tank);
    }

    @Test
    void testInitialState() {
        assertEquals(1, tank.getCoordinates().x);
        assertEquals(1, tank.getCoordinates().y);
        assertEquals(1, tank.getDestinationCoordinates().x);
        assertEquals(1, tank.getDestinationCoordinates().y);
        assertEquals(1.0f, tank.getMovementProgress());
        assertEquals(0.0f, tank.getRotation());
    }

    @Test
    void testTryMoveUpWhenNoObstacle() {
        tank.tryMove(Direction.UP, obstacle);

        assertEquals(1, tank.getCoordinates().x);
        assertEquals(1, tank.getCoordinates().y);
        assertEquals(1, tank.getDestinationCoordinates().x);
        assertEquals(2, tank.getDestinationCoordinates().y);
        assertEquals(0.0f, tank.getMovementProgress());
        assertEquals(90.0f, tank.getRotation());
    }

    @Test
    void testTryMoveDownWhenNoObstacle() {
        tank.tryMove(Direction.DOWN, obstacle);

        assertEquals(1, tank.getCoordinates().x);
        assertEquals(1, tank.getCoordinates().y);
        assertEquals(1, tank.getDestinationCoordinates().x);
        assertEquals(0, tank.getDestinationCoordinates().y);
        assertEquals(0.0f, tank.getMovementProgress());
        assertEquals(-90.0f, tank.getRotation());
    }

    @Test
    void testTryMoveLeftWhenNoObstacle() {
        tank.tryMove(Direction.LEFT, obstacle);

        assertEquals(1, tank.getCoordinates().x);
        assertEquals(1, tank.getCoordinates().y);
        assertEquals(0, tank.getDestinationCoordinates().x);
        assertEquals(1, tank.getDestinationCoordinates().y);
        assertEquals(0.0f, tank.getMovementProgress());
        assertEquals(-180.0f, tank.getRotation());
    }

    @Test
    void testTryMoveRightWhenNoObstacle() {
        tank.tryMove(Direction.RIGHT, obstacle);

        assertEquals(1, tank.getCoordinates().x);
        assertEquals(1, tank.getCoordinates().y);
        assertEquals(2, tank.getDestinationCoordinates().x);
        assertEquals(1, tank.getDestinationCoordinates().y);
        assertEquals(0.0f, tank.getMovementProgress());
        assertEquals(0.0f, tank.getRotation());
    }

    @Test
    void testTryMoveWhenObstacleInTheWay() {
        TreeObject blockingObstacle = new TreeObject(new GridPoint2(2, 1));
        tank.tryMove(Direction.RIGHT, blockingObstacle);

        assertEquals(1, tank.getCoordinates().x);
        assertEquals(1, tank.getCoordinates().y);
        assertEquals(1, tank.getDestinationCoordinates().x);
        assertEquals(1, tank.getDestinationCoordinates().y);
        assertEquals(1.0f, tank.getMovementProgress());
    }

    @Test
    void testTryMoveWhenAlreadyMoving() {
        tank.tryMove(Direction.UP, obstacle);
        assertEquals(0.0f, tank.getMovementProgress());
        tank.tryMove(Direction.RIGHT, obstacle);
        assertEquals(1, tank.getDestinationCoordinates().x);
        assertEquals(2, tank.getDestinationCoordinates().y);
        assertEquals(90.0f, tank.getRotation());
    }

    @Test
    void testUpdateWhenNotMoving() {
        tank.update(1.0f);
        assertEquals(1.0f, tank.getMovementProgress());
        assertEquals(1, tank.getCoordinates().x);
        assertEquals(1, tank.getCoordinates().y);
    }

    @Test
    void testUpdateWithOvertime() {
        tank.tryMove(Direction.UP, obstacle);
        tank.update(2.0f);
        assertEquals(1.0f, tank.getMovementProgress());
        assertEquals(1, tank.getCoordinates().x);
        assertEquals(2, tank.getCoordinates().y);
    }
}
