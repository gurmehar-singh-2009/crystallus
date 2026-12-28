package com.crystallus;

import com.badlogic.gdx.math.Vector;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.*;
import com.badlogic.gdx.physics.box2d.joints.RopeJoint;
import com.badlogic.gdx.physics.box2d.joints.RopeJointDef;
import com.crystallus.entity.Player;

public class Hook {
    private World world;
    private Player player;
    private float closestFraction;
    private boolean hitFound;
    private Vector2 hitPoint;
    private boolean hooked;
    private RopeJoint ropeJoint;
    private Body anchorBody;

    public Hook(Player player, World world) {
        this.player = player;
        this.world = world;

        hitPoint = new Vector2();
        hooked = false;
    }

    public void fire(Vector2 dir) {
        release();

        Vector2 origin = player.getBody().getPosition();
        Vector2 end = new Vector2(origin).mulAdd(dir, 20f);

        hitFound = false;
        closestFraction = 1f;

        world.rayCast(new RayCastCallback() {
            @Override
            public float reportRayFixture(Fixture fixture, Vector2 point, Vector2 normal, float fraction) {
                if (fixture.isSensor() || fixture.getBody() == player.getBody()) {
                    return -1f;
                }
                if (fraction < closestFraction) {
                    closestFraction = fraction;
                    hitPoint.set(point);
                    hitFound = true;
                }
                return fraction;
            }
        }, origin, end);

        if (!hitFound) {
            return;
        }

        CircleShape anchorShape = new CircleShape();
        anchorShape.setRadius(0.1f);
        FixtureDef anchorFixture = new FixtureDef();
        anchorFixture.shape = anchorShape;
        BodyDef anchorBodyDef = new BodyDef();
        anchorBodyDef.type = BodyDef.BodyType.StaticBody;
        anchorBody = world.createBody(anchorBodyDef);
        anchorBody.createFixture(anchorFixture);
        anchorBody.setTransform(hitPoint.x, hitPoint.y, 0f);
        anchorShape.dispose();

        RopeJointDef ropeDef = new RopeJointDef();
        ropeDef.bodyA = anchorBody;
        ropeDef.bodyB = player.getBody();
        ropeDef.localAnchorA.set(0f, 0f);
        ropeDef.localAnchorB.set(0f, 0f);
        ropeDef.maxLength = player.getBody().getTransform().getPosition().dst(hitPoint) - 0.01f;
        ropeDef.collideConnected = true;

        ropeJoint = (RopeJoint) world.createJoint(ropeDef);

        hooked = true;
    }

    public void release() {
        hooked = false;
        if (ropeJoint != null) {
            world.destroyJoint(ropeJoint);
            ropeJoint = null;
        }
        if (anchorBody != null) {
            world.destroyBody(anchorBody);
            anchorBody = null;
        }
    }

    public boolean isHooked() {
        return hooked;
    }
}
