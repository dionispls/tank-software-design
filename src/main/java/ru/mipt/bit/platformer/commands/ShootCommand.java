package ru.mipt.bit.platformer.commands;

import ru.mipt.bit.platformer.objects.Shooter;

public class ShootCommand implements Command {
    private final Shooter shooter;

    public ShootCommand(Shooter shooter) {
        this.shooter = shooter;
    }

    public void execute() {
        shooter.shoot();
    }
}

