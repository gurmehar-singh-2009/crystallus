package com.crystallus.entity;

public class Player extends Entity {
    public void setHealth(int health) throws IllegalArgumentException {
        if (health < 0 || health > 4) {
            throw new IllegalArgumentException("Invalid argument passed to `setHealth`.");
        }

        this.health = health;
    }
}
