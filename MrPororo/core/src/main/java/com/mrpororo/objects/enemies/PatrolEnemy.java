package com.mrpororo.objects.enemies;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.mrpororo.systems.AssetManager;
import com.mrpororo.objects.patterns.minion.PatrolMovement;
import com.mrpororo.systems.EntityFactory;

public class PatrolEnemy extends Minion {
    public static final float WIDTH = 40f;
    private static final float SHOOT_INTERVAL = 2.0f;
    private static final float SHOOT_RANGE = 520f;
    private static final float BULLET_SPEED = 220f;
    private static final int BULLET_DAMAGE = 1;

    private final Animation<TextureRegion> walkHit;
    private final Animation<TextureRegion> shoot;
    private final Animation<TextureRegion> shootHit;
    private final Animation<TextureRegion> death;
    private float shotTime = Float.POSITIVE_INFINITY;
    private float hitRemaining;
    private boolean walking;

    private float shootTimer = SHOOT_INTERVAL;

    public PatrolEnemy(float x, float y, float leftBound, float rightBound) {
        super(x, y, WIDTH, 48f, 30, 10, 70f, new Color(0.9f, 0.4f, 0.2f, 1f));
        setMovement(new PatrolMovement(leftBound, rightBound));
        AssetManager assets = AssetManager.getInstance();
        setAnimation(assets.getAnimation(AssetManager.PATROL_WALK));
        walkHit = assets.getAnimation(AssetManager.PATROL_WALK_HIT);
        shoot = assets.getAnimation(AssetManager.PATROL_SHOOT);
        shootHit = assets.getAnimation(AssetManager.PATROL_SHOOT_HIT);
        death = assets.getAnimation(AssetManager.PATROL_DEATH);
        if (animation == null) setSprite(assets.getRegion(AssetManager.PATROL_SHOOT));
    }

    @Override
    public void update(float delta) {
        if (!active || delta <= 0f) return;
        if (isDead()) {
            stateTime += delta;
            if (death.isAnimationFinished(stateTime)) destroy();
            return;
        }

        float previousX = x;
        super.update(delta);
        walking = x != previousX;
        shotTime += delta;
        hitRemaining = Math.max(0f, hitRemaining - delta);
        if (bulletManager == null || target == null) return;

        shootTimer -= delta;
        float dist = Math.abs((target.getX() + target.getWidth() / 2f) - (x + width / 2f));
        if (shootTimer <= 0f && dist <= SHOOT_RANGE) {
            float bx = isFacingRight() ? x + width : x - 14f;
            float by = y + height * 0.5f - 7f;
            EntityFactory.createEnemyBullet(bulletManager, bx, by,
                isFacingRight() ? BULLET_SPEED : -BULLET_SPEED, 0f, BULLET_DAMAGE,
                MathUtils.randomBoolean(EntityFactory.ENEMY_PARRY_CHANCE), 14f, 14f);
            shootTimer = SHOOT_INTERVAL;
            shotTime = 0f;
        }
    }

    @Override
    public void takeDamage(int amount) {
        int previous = health;
        super.takeDamage(amount);
        if (health > 0 && health < previous) hitRemaining = 0.15f;
    }

    @Override
    protected void onDefeated() {
        if (death == null) {
            super.onDefeated();
            return;
        }
        setAnimation(death);
        stateTime = 0f;
    }

    @Override
    public void render(SpriteBatch batch) {
        if (!active) return;
        TextureRegion frame;
        if (isDead()) {
            frame = death.getKeyFrame(stateTime);
        } else if (shoot != null && shotTime < shoot.getAnimationDuration()) {
            frame = (hitRemaining > 0f && shootHit != null ? shootHit : shoot).getKeyFrame(shotTime);
        } else if (animation != null) {
            frame = (hitRemaining > 0f && walkHit != null ? walkHit : animation)
                .getKeyFrame(walking ? stateTime : 0f);
        } else {
            frame = sprite;
        }
        if (frame == null) return;

        // All poses share a 1254px canvas. Keep the planted foot and the center
        // of the torso anchored while the knees bend or the body collapses.
        float scale = height / 530f;
        float direction = isFacingRight() ? 1f : -1f;
        float drawX = x + width / 2f - direction * 645f * scale;
        float drawY = y - (frame.getRegionHeight() - 835f) * scale;
        batch.draw(frame, drawX, drawY, direction * frame.getRegionWidth() * scale,
            frame.getRegionHeight() * scale);
    }
}
