package ru.mipt.bit.platformer.level;

import org.springframework.stereotype.Service;
import ru.mipt.bit.platformer.objects.Positionable;
import java.util.ArrayList;
import java.util.List;

@Service
public class LevelManager {
    private final List<Positionable> objects = new ArrayList<>();
    private final List<LevelObserver> observers = new ArrayList<>();

    public void addObserver(LevelObserver observer) {
        observers.add(observer);
    }

    public void removeObserver(LevelObserver observer) {
        observers.remove(observer);
    }

    public void addObject(Positionable object) {
        objects.add(object);
        for (LevelObserver observer : observers) {
            observer.onObjectAdded(object);
        }
    }

    public void removeObject(Positionable object) {
        objects.remove(object);
        for (LevelObserver observer : observers) {
            observer.onObjectRemoved(object);
        }
    }

    public List<Positionable> getObjects() {
        return new ArrayList<>(objects);
    }
}

