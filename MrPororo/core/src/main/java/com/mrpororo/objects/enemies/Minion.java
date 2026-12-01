package com.mrpororo.objects.enemies;

import com.badlogic.gdx.graphics.Color;
import com.mrpororo.objects.Player;
import com.mrpororo.objects.patterns.MinionMovement;
import com.mrpororo.systems.BulletManager;

/** Base musuh kecil run n gun. Dependency di-bind oleh Level tiap frame. */
public abstract class Minion extends Enemy {

    protected BulletManager bulletManager;
    protected Player target;
    protected float worldWidth = 960f;
    protected float worldHeight = 540f;

    private MinionMovement movement;       // Strategy, bisa diganti saat runtime
    private boolean facingRight = true;

    public Minion(float x, float y, float w, float h,
                  int health, int damage, float speed, Color color) {
        super(x, y, w, h, health, damage, speed, color);
    }

    public void bind(BulletManager bulletManager, Player target, float worldWidth, float worldHeight) {
        this.bulletManager = bulletManager;
        this.target = target;
        this.worldWidth = worldWidth;
        this.worldHeight = worldHeight;
    }

    @Override
    public void update(float delta) {
        super.update(delta);
        if (active && movement != null) movement.move(this, delta);
    }

    public void setMovement(MinionMovement movement) { this.movement = movement; }
    public Player getTarget() { return target; }
    public boolean isFacingRight() { return facingRight; }
    public void setFacingRight(boolean facingRight) { this.facingRight = facingRight; }

    @Override
    public void attack() { }
}
