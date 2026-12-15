package com.crystallus.entity;

import com.badlogic.gdx.math.Vector2;

abstract public class Entity {
    protected int health;
    protected Vector2 pos;
    protected Vector2 vel;
    protected Vector2 accel;

    public int getHealth() {
        return health;
    }

    abstract public void setHealth(int health);

    public Vector2 getPos() {
        return pos;
    }

    public void setPos(Vector2 pos) {
        this.pos = pos;
    }

    public Vector2 getVel() {
        return vel;
    }

    public void setVel(Vector2 vel) {
        this.vel = vel;
    }

    public Vector2 getAccel() {
        return accel;
    }

    public void setAccel(Vector2 accel) {
        this.accel = accel;
    }
}
