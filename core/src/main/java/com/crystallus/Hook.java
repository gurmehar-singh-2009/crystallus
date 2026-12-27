package com.crystallus;

import com.badlogic.gdx.math.Vector;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.Fixture;
import com.badlogic.gdx.physics.box2d.RayCastCallback;
import com.badlogic.gdx.physics.box2d.World;
import com.crystallus.entity.Player;

public class Hook {
    private World world;
    private Player player;
    private float closestFraction;
    private boolean hitFound;
    private Vector2 hitPoint;

    public Hook(Player player, World world) {
        this.player = player;
        this.world = world;

        hitPoint = new Vector2();
    }

    public void fire(Vector2 dir) {
        Vector2 origin = player.getBody().getPosition();
        Vector2 end = new Vector2(origin).mulAdd(dir, 100f);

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

        System.out.println(hitPoint);
    }
}
