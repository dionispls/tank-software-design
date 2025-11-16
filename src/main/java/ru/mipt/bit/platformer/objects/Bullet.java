package ru.mipt.bit.platformer.objects;

import com.badlogic.gdx.math.GridPoint2;
import ru.mipt.bit.platformer.util.Direction;
import java.util.List;

public class Bullet extends GameObject implements Movable {
    private final float speed;
    private final GridPoint2 destinationCoordinates;
    private float movementProgress = 1f;
    private final Direction direction;
    private final int damage;
    private boolean destroyed = false;
    private int levelWidth;
    private int levelHeight;
    private java.util.function.Consumer<Bullet> onDestroy;

    public Bullet(GridPoint2 initialCoordinates, Direction direction, float speed, int damage) {
        super(initialCoordinates);
        this.direction = direction;
        this.speed = speed;
        this.damage = damage;
        this.destinationCoordinates = new GridPoint2(initialCoordinates);
    }

    public void setLevelBounds(int levelWidth, int levelHeight) {
        this.levelWidth = levelWidth;
        this.levelHeight = levelHeight;
    }

    public void setOnDestroy(java.util.function.Consumer<Bullet> onDestroy) {
        this.onDestroy = onDestroy;
    }

    public Direction getDirection() {
        return direction;
    }

    public int getDamage() {
        return damage;
    }

    public boolean isDestroyed() {
        return destroyed;
    }

    public void destroy() {
        if (!destroyed) {
            destroyed = true;
            if (onDestroy != null) {
                onDestroy.accept(this);
            }
        }
    }

    public void checkCollision(List<? extends Positionable> obstacles, List<TankObject> tanks, List<Bullet> otherBullets) {
        if (destroyed) return;

        GridPoint2 currentPos = getCoordinates();
        if (movementProgress < 1f) {
            float t = movementProgress;
            GridPoint2 from = coordinates;
            GridPoint2 to = destinationCoordinates;
            currentPos = new GridPoint2(
                (int)(from.x + (to.x - from.x) * t),
                (int)(from.y + (to.y - from.y) * t)
            );
        }

        for (Positionable obstacle : obstacles) {
            if (obstacle != this && currentPos.equals(obstacle.getCoordinates())) {
                destroy();
                return;
            }
        }

        for (TankObject tank : tanks) {
            if (tank.isAlive() && currentPos.equals(tank.getCoordinates())) {
                tank.takeDamage(damage);
                destroy();
                return;
            }
        }

        for (Bullet otherBullet : otherBullets) {
            if (otherBullet != this && !otherBullet.isDestroyed() && currentPos.equals(otherBullet.getCoordinates())) {
                destroy();
                otherBullet.destroy();
                return;
            }
        }
    }

    @Override
    public void tryMove(ru.mipt.bit.platformer.util.Direction direction, 
                       java.util.List<? extends Positionable> obstacles,
                       int levelWidth, int levelHeight) {
    }

    @Override
    public void tryMove(ru.mipt.bit.platformer.util.Direction direction,
                       java.util.List<? extends Positionable> obstacles,
                       int levelWidth, int levelHeight,
                       java.util.Set<GridPoint2> occupiedCells) {
    }

    @Override
    public void update(float deltaTime) {
        if (destroyed) return;

        if (movementProgress < 1f) {
            movementProgress += deltaTime / speed;
            if (movementProgress >= 1f) {
                movementProgress = 1f;
                GridPoint2 dest = destinationCoordinates;
                coordinates.set(dest.x, dest.y);
                
                if (levelWidth > 0 && levelHeight > 0) {
                    if (coordinates.x < 0 || coordinates.x >= levelWidth ||
                        coordinates.y < 0 || coordinates.y >= levelHeight) {
                        destroy();
                        return;
                    }
                }

                GridPoint2 newCoords = direction.move(coordinates);
                if (levelWidth > 0 && levelHeight > 0) {
                    if (newCoords.x < 0 || newCoords.x >= levelWidth ||
                        newCoords.y < 0 || newCoords.y >= levelHeight) {
                        destroy();
                        return;
                    }
                }
                destinationCoordinates.set(newCoords);
                movementProgress = 0f;
            }
        } else {
            GridPoint2 newCoords = direction.move(coordinates);
            if (levelWidth > 0 && levelHeight > 0) {
                if (newCoords.x < 0 || newCoords.x >= levelWidth ||
                    newCoords.y < 0 || newCoords.y >= levelHeight) {
                    destroy();
                    return;
                }
            }
            destinationCoordinates.set(newCoords);
            movementProgress = 0f;
        }
    }

    @Override
    public GridPoint2 getDestinationCoordinates() {
        return destinationCoordinates;
    }

    @Override
    public float getMovementProgress() {
        return movementProgress;
    }

    @Override
    public float getRotation() {
        return direction.getRotation();
    }
}

