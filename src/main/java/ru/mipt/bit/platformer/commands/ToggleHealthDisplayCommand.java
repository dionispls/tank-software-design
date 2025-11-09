package ru.mipt.bit.platformer.commands;

public class ToggleHealthDisplayCommand {
    private boolean healthDisplayEnabled = false;

    public void execute() {
        healthDisplayEnabled = !healthDisplayEnabled;
    }

    public boolean isHealthDisplayEnabled() {
        return healthDisplayEnabled;
    }
}

