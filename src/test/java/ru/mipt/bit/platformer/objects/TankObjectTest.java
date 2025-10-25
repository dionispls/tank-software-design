package ru.mipt.bit.platformer.objects;

import com.badlogic.gdx.math.GridPoint2;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ru.mipt.bit.platformer.util.Direction;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TankObjectTest {

    private TankObject tank;
    private List<TreeObject> obstacles;

    @BeforeEach
    void setUp() {
        tank = new TankObject(new GridPoint2(1, 1), 1.0f);
        obstacles = Collections.singletonList(new TreeObject(new GridPoint2(2, 2)));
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
        tank.tryMove(Direction.UP, obstacles);

        assertEquals(1, tank.getCoordinates().x);
        assertEquals(1, tank.getCoordinates().y);
        assertEquals(1, tank.getDestinationCoordinates().x);
        assertEquals(2, tank.getDestinationCoordinates().y);
        assertEquals(0.0f, tank.getMovementProgress());
        assertEquals(90.0f, tank.getRotation());
    }

    @Test
    void testTryMoveDownWhenNoObstacle() {
        tank.tryMove(Direction.DOWN, obstacles);

        assertEquals(1, tank.getCoordinates().x);
        assertEquals(1, tank.getCoordinates().y);
        assertEquals(1, tank.getDestinationCoordinates().x);
        assertEquals(0, tank.getDestinationCoordinates().y);
        assertEquals(0.0f, tank.getMovementProgress());
        assertEquals(-90.0f, tank.getRotation());
    }

    @Test
    void testTryMoveLeftWhenNoObstacle() {
        tank.tryMove(Direction.LEFT, obstacles);

        assertEquals(1, tank.getCoordinates().x);
        assertEquals(1, tank.getCoordinates().y);
        assertEquals(0, tank.getDestinationCoordinates().x);
        assertEquals(1, tank.getDestinationCoordinates().y);
        assertEquals(0.0f, tank.getMovementProgress());
        assertEquals(-180.0f, tank.getRotation());
    }

    @Test
    void testTryMoveRightWhenNoObstacle() {
        tank.tryMove(Direction.RIGHT, obstacles);

        assertEquals(1, tank.getCoordinates().x);
        assertEquals(1, tank.getCoordinates().y);
        assertEquals(2, tank.getDestinationCoordinates().x);
        assertEquals(1, tank.getDestinationCoordinates().y);
        assertEquals(0.0f, tank.getMovementProgress());
        assertEquals(0.0f, tank.getRotation());
    }

    @Test
    void testTryMoveWhenObstacleInTheWay() {
        TreeObject blocking = new TreeObject(new GridPoint2(2, 1));
        List<TreeObject> multipleObstacles = List.of(obstacles.get(0), blocking);

        tank.tryMove(Direction.RIGHT, multipleObstacles);

        assertEquals(1, tank.getCoordinates().x);
        assertEquals(1, tank.getCoordinates().y);
        assertEquals(1, tank.getDestinationCoordinates().x);
        assertEquals(1, tank.getDestinationCoordinates().y);
        assertEquals(1.0f, tank.getMovementProgress());
    }

    @Test
    void testTryMoveWhenAlreadyMoving() {
        tank.tryMove(Direction.UP, obstacles);
        assertEquals(0.0f, tank.getMovementProgress());

        tank.tryMove(Direction.RIGHT, obstacles);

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
        tank.tryMove(Direction.UP, obstacles);
        tank.update(2.0f);
        assertEquals(1.0f, tank.getMovementProgress());
        assertEquals(1, tank.getCoordinates().x);
        assertEquals(2, tank.getCoordinates().y);
    }
}
