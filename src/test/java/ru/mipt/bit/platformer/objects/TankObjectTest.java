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
    private static final int LEVEL_WIDTH = 10;
    private static final int LEVEL_HEIGHT = 10;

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
        tank.tryMove(Direction.UP, obstacles, LEVEL_WIDTH, LEVEL_HEIGHT);

        assertEquals(1, tank.getCoordinates().x);
        assertEquals(1, tank.getCoordinates().y);
        assertEquals(1, tank.getDestinationCoordinates().x);
        assertEquals(2, tank.getDestinationCoordinates().y);
        assertEquals(0.0f, tank.getMovementProgress());
        assertEquals(90.0f, tank.getRotation());
    }

    @Test
    void testTryMoveDownWhenNoObstacle() {
        tank.tryMove(Direction.DOWN, obstacles, LEVEL_WIDTH, LEVEL_HEIGHT);

        assertEquals(1, tank.getCoordinates().x);
        assertEquals(1, tank.getCoordinates().y);
        assertEquals(1, tank.getDestinationCoordinates().x);
        assertEquals(0, tank.getDestinationCoordinates().y);
        assertEquals(0.0f, tank.getMovementProgress());
        assertEquals(-90.0f, tank.getRotation());
    }

    @Test
    void testTryMoveLeftWhenNoObstacle() {
        tank.tryMove(Direction.LEFT, obstacles, LEVEL_WIDTH, LEVEL_HEIGHT);

        assertEquals(1, tank.getCoordinates().x);
        assertEquals(1, tank.getCoordinates().y);
        assertEquals(0, tank.getDestinationCoordinates().x);
        assertEquals(1, tank.getDestinationCoordinates().y);
        assertEquals(0.0f, tank.getMovementProgress());
        assertEquals(-180.0f, tank.getRotation());
    }

    @Test
    void testTryMoveRightWhenNoObstacle() {
        tank.tryMove(Direction.RIGHT, obstacles, LEVEL_WIDTH, LEVEL_HEIGHT);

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

        tank.tryMove(Direction.RIGHT, multipleObstacles, LEVEL_WIDTH, LEVEL_HEIGHT);

        assertEquals(1, tank.getCoordinates().x);
        assertEquals(1, tank.getCoordinates().y);
        assertEquals(1, tank.getDestinationCoordinates().x);
        assertEquals(1, tank.getDestinationCoordinates().y);
        assertEquals(1.0f, tank.getMovementProgress());
    }

    @Test
    void testTryMoveWhenAlreadyMoving() {
        tank.tryMove(Direction.UP, obstacles, LEVEL_WIDTH, LEVEL_HEIGHT);
        assertEquals(0.0f, tank.getMovementProgress());

        tank.tryMove(Direction.RIGHT, obstacles, LEVEL_WIDTH, LEVEL_HEIGHT);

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
        tank.tryMove(Direction.UP, obstacles, LEVEL_WIDTH, LEVEL_HEIGHT);
        tank.update(2.0f);
        assertEquals(1.0f, tank.getMovementProgress());
        assertEquals(1, tank.getCoordinates().x);
        assertEquals(2, tank.getCoordinates().y);
    }

    @Test
    void testTryMoveAtLeftBoundary() {
        TankObject tank = new TankObject(new GridPoint2(0, 0), 1.0f);
        tank.tryMove(Direction.LEFT, Collections.emptyList(), LEVEL_WIDTH, LEVEL_HEIGHT);
        assertEquals(0, tank.getCoordinates().x);
        assertEquals(0, tank.getCoordinates().y);
        assertEquals(1.0f, tank.getMovementProgress());
    }

    @Test
    void testTryMoveAtDownBoundary() {
        TankObject tank = new TankObject(new GridPoint2(0, 0), 1.0f);
        tank.tryMove(Direction.DOWN, Collections.emptyList(), LEVEL_WIDTH, LEVEL_HEIGHT);
        assertEquals(0, tank.getCoordinates().x);
        assertEquals(0, tank.getCoordinates().y);
        assertEquals(1.0f, tank.getMovementProgress());
    }

    @Test
    void testTryMoveAtRightBoundary() {
        TankObject tank = new TankObject(new GridPoint2(0, 0), 1.0f);
        tank.tryMove(Direction.RIGHT, Collections.emptyList(), LEVEL_WIDTH, LEVEL_HEIGHT);
        assertEquals(0, tank.getCoordinates().x);
        assertEquals(0, tank.getCoordinates().y);
        assertEquals(1, tank.getDestinationCoordinates().x);
        assertEquals(0.0f, tank.getMovementProgress());
    }

    @Test
    void testTryMoveAtUpBoundary() {
        TankObject tank = new TankObject(new GridPoint2(0, 0), 1.0f);
        tank.tryMove(Direction.UP, Collections.emptyList(), LEVEL_WIDTH, LEVEL_HEIGHT);
        assertEquals(0, tank.getCoordinates().x);
        assertEquals(0, tank.getCoordinates().y);
        assertEquals(1, tank.getDestinationCoordinates().y);
        assertEquals(0.0f, tank.getMovementProgress());
    }

    @Test
    void testTryMoveAtRighterBoundary() {
        TankObject tank = new TankObject(new GridPoint2(LEVEL_WIDTH - 1, LEVEL_HEIGHT - 1), 1.0f);

        tank.tryMove(Direction.RIGHT, Collections.emptyList(), LEVEL_WIDTH, LEVEL_HEIGHT);
        assertEquals(LEVEL_WIDTH - 1, tank.getCoordinates().x);
        assertEquals(LEVEL_HEIGHT - 1, tank.getCoordinates().y);
        assertEquals(1.0f, tank.getMovementProgress());
    }

    @Test
    void testTryMoveAtUpperBoundary() {
        TankObject tank = new TankObject(new GridPoint2(LEVEL_WIDTH - 1, LEVEL_HEIGHT - 1), 1.0f);
        tank.tryMove(Direction.UP, Collections.emptyList(), LEVEL_WIDTH, LEVEL_HEIGHT);
        assertEquals(LEVEL_WIDTH - 1, tank.getCoordinates().x);
        assertEquals(LEVEL_HEIGHT - 1, tank.getCoordinates().y);
        assertEquals(1.0f, tank.getMovementProgress());
    }
}
