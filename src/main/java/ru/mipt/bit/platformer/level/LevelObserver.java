package ru.mipt.bit.platformer.level;

import ru.mipt.bit.platformer.objects.Positionable;

public interface LevelObserver {
    void onObjectAdded(Positionable object);
    void onObjectRemoved(Positionable object);
}

