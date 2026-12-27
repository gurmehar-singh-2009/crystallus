package com.crystallus.entity;

import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.*;
import com.crystallus.Hook;

public class Player extends Entity {
    private float maxSpeed = 16f;
    private float accelerationGround = 128f;
    private float decelerationGround = 176f;
    private float accelerationAir = 72f;
    private float decelerationAir = 48f;
    private float JUMP_SPEED = 26f;
    private int groundContacts;
    private Hook hook;

    public Player(World world) {
        PolygonShape upperShape = new PolygonShape();
        upperShape.setAsBox(0.48f, 0.75f, new Vector2(0f, 0.25f), 0f);
        FixtureDef upperFixture = new FixtureDef();
        upperFixture.shape = upperShape;
        upperFixture.density = 1f;
        upperFixture.friction = 0f;

        CircleShape lowerShape = new CircleShape();
        lowerShape.setRadius(0.5f);
        lowerShape.setPosition(new Vector2(0f, -0.5f));
        FixtureDef lowerFixture = new FixtureDef();
        lowerFixture.shape = lowerShape;
        lowerFixture.density = 1f;
        lowerFixture.friction = 0f;

        PolygonShape footShape = new PolygonShape();
        footShape.setAsBox(0.25f, 0.1f, new Vector2(0f, -1.02f), 0f);
        FixtureDef footFixture = new FixtureDef();
        footFixture.shape = footShape;
        footFixture.isSensor = true;

        BodyDef bodyDef = new BodyDef();
        bodyDef.type = BodyDef.BodyType.DynamicBody;
        bodyDef.fixedRotation = true;

        body = world.createBody(bodyDef);
        body.createFixture(upperFixture);
        body.createFixture(lowerFixture);
        body.createFixture(footFixture).setUserData("foot");

        body.setTransform(10f, 10f, 0f);

        upperShape.dispose();
        lowerShape.dispose();
        footShape.dispose();

        groundContacts = 0;

        hook = new Hook(this, world);
    }

    public void handleHorizontalMovement(float input, float deltaTime) {
        Vector2 velocity = body.getLinearVelocity();
        boolean grounded = groundContacts > 0;

        float targetVelocityX = input * maxSpeed;
        float chosenAcceleration = getChosenAcceleration(input, grounded, velocity);
        float maxDeltaVelocity = chosenAcceleration * deltaTime;
        float deltaVelocity = MathUtils.clamp(targetVelocityX - velocity.x, -maxDeltaVelocity, maxDeltaVelocity);
        float impulseX = body.getMass() * deltaVelocity;

        body.applyLinearImpulse(impulseX, 0f, body.getWorldCenter().x, body.getWorldCenter().y, true);
    }

    private float getChosenAcceleration(float input, boolean grounded, Vector2 velocity) {
        float chosenAcceleration = 0f;
        if (input == 0f) {
            if (grounded) {
                chosenAcceleration = decelerationGround;
            } else {
                chosenAcceleration = decelerationAir;
            }
        } else if (velocity.x == 0f || ((input > 0) == (velocity.x > 0))) {
            if (grounded) {
                chosenAcceleration = accelerationGround;
            } else {
                chosenAcceleration = accelerationAir;
            }
        } else {
            if (grounded) {
                chosenAcceleration = decelerationGround;
            } else {
                chosenAcceleration = decelerationAir;
            }
        }
        return chosenAcceleration;
    }

    public void handleJump() {
        Vector2 velocity = body.getLinearVelocity();
        boolean grounded = groundContacts > 0;

        if (grounded) {
            float deltaVelocity = JUMP_SPEED - velocity.y;
            float impulseY = body.getMass() * deltaVelocity;

            body.applyLinearImpulse(0f, impulseY, body.getWorldCenter().x, body.getWorldCenter().y, true);
        }
    }

    public int getGroundContacts() {
        return groundContacts;
    }

    public void setGroundContacts(int groundContacts) {
        this.groundContacts = groundContacts;
    }

    public void fireHook(Vector2 dir) {
        hook.fire(dir);
    }
}
