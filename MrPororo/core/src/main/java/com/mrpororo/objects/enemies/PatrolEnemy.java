package com.mrpororo.objects.enemies;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.math.MathUtils;
import com.mrpororo.objects.bullets.Bullet;
import com.mrpororo.objects.patterns.minion.PatrolMovement;
import com.mrpororo.systems.EntityFactory;

public class PatrolEnemy extends Minion {
    public static final float WIDTH = 40f;
    private static final float SHOOT_INTERVAL = 2.0f;
    private static final float SHOOT_RANGE = 520f;
    private static final float BULLET_SPEED = 220f;
    private static final int BULLET_DAMAGE = 10;

    private float shootTimer = SHOOT_INTERVAL;

    public PatrolEnemy(float x, float y, float leftBound, float rightBound) {
        super(x, y, WIDTH, 48f, 30, 10, 70f, new Color(0.9f, 0.4f, 0.2f, 1f));
        setMovement(new PatrolMovement(leftBound, rightBound));
    }

    @Override
    public void update(float delta) {
        super.update(delta); // patrol dijalankan strategy
        if (!active || bulletManager == null || target == null) return;

        shootTimer -= delta;
        float dist = Math.abs((target.getX() + target.getWidth() / 2f) - (x + width / 2f));
        if (shootTimer <= 0f && dist <= SHOOT_RANGE) {
            float bx = isFacingRight() ? x + width : x - 14f;
            float by = y + height * 0.5f - 7f;
            EntityFactory.createEnemyBullet(bulletManager, bx, by,
                isFacingRight() ? BULLET_SPEED : -BULLET_SPEED, 0f, BULLET_DAMAGE,
                MathUtils.randomBoolean(EntityFactory.ENEMY_PARRY_CHANCE), 14f, 14f);
            shootTimer = SHOOT_INTERVAL;
        }
    }
}
