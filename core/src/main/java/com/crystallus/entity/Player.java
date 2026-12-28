package com.crystallus.entity;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.*;
import com.crystallus.Hook;

public class Player extends Entity {
    private float maxHorizontalSpeed = 16f;
    private float hookSpeed = 18f;
    private float accelerationGround = 128f;
    private float decelerationGround = 176f;
    private float accelerationAir = 72f;
    private float decelerationAir = 48f;
    private float JUMP_SPEED = 26f;
    private int groundContacts;
    private Hook hook;

    private Animation<TextureRegion> running;
    private Animation<TextureRegion> idle;
    private float stateTime = 0f;
    private int currentState = 0;
    private float facingDirection = 1;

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

        Texture idleTexture = new Texture("Spite_And_Textures/Mari/mari_still02.png");
        TextureRegion[] idleRegions = TextureRegion.split(idleTexture, 14, 32)[0];
        idle = new Animation<TextureRegion>(0.08f, idleRegions);
        idle.setPlayMode(Animation.PlayMode.LOOP);

        Texture runningTexture = new Texture("Spite_And_Textures/Mari/mari_running02.png");
        TextureRegion[] runningRegions = TextureRegion.split(runningTexture, 22, 32)[0];
        running = new Animation<TextureRegion>(0.04f, runningRegions);
        running.setPlayMode(Animation.PlayMode.LOOP);
    }

    public void handleHorizontalMovement(float input, float deltaTime) {
        Vector2 velocity = body.getLinearVelocity();
        boolean grounded = groundContacts > 0;

        if (hook.isHooked() && !grounded) {
            if (input != 0f) {
                body.applyLinearImpulse(input * body.getMass() * hookSpeed * deltaTime, 0f, body.getWorldCenter().x, body.getWorldCenter().y, true);
            }
            return;
        }

        float targetVelocityX = input * maxHorizontalSpeed;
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

    public void update(float deltaTime) {
        boolean stateChange = false;

        if (Math.abs(body.getLinearVelocity().x) < 0.01f) {
            stateChange = currentState != 0;
            currentState = 0;
        } else {
            stateChange = currentState != 1;
            currentState = 1;
        }

        if (stateChange) {
            stateTime = 0f;
        } else {
            stateTime += deltaTime;
        }

        if(body.getLinearVelocity().x > 0.01f) {
            facingDirection = 1f;
        } else if(body.getLinearVelocity().x < -0.01f) {
            facingDirection = -1f;
        }
    }

    public void render(Batch batch) {
        TextureRegion frame;
        float drawWidth;
        float drawHeight;
        if (currentState == 0) {
            frame = idle.getKeyFrame(stateTime, true);
            drawWidth = 14f / 16f;
            drawHeight = 32f / 16f;
        } else {
            frame = running.getKeyFrame(stateTime, true);
            drawWidth = 22f / 16f;
            drawHeight = 32f / 16f;
        }
        float x = body.getPosition().x - drawWidth * 0.5f;
        float y = body.getPosition().y - drawHeight * 0.5f;

        batch.draw(frame, x + (facingDirection == -1 ? drawWidth : 0), y, drawWidth * facingDirection, drawHeight);
    }
}
