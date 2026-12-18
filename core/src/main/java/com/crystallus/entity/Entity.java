package com.crystallus.entity;

import com.badlogic.gdx.physics.box2d.Body;

abstract public class Entity {
    protected Body body;

    public Entity(Body body) {
        this.body = body;
    }

    public Body getBody() {
        return body;
    }

    public void setBody(Body body) {
        this.body = body;
    }
}
