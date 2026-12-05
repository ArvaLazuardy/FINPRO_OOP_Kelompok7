package com.mrpororo.objects.patterns.boss.attacks;

import com.mrpororo.systems.SoundManager;
import com.mrpororo.objects.bullets.Bullet;
import com.mrpororo.objects.enemies.SnowGolem;
import com.mrpororo.objects.patterns.boss.BossAttackPattern;
import com.mrpororo.objects.patterns.bullet.HomingMovement;

public class SlowHomingAttack extends BossAttackPattern {
    private static final float WINDUP = 0.8f;
    private static final float SPEED = 130f;
    private static final float TURN_RATE = 1.8f;  // rad/s
    private static final float LIFETIME = 6f;
    private static final int DAMAGE = 1;

    private static final float SECOND_DELAY = 1.5f;
    private boolean firedFirst, firedSecond;

    private boolean fired;

    public SlowHomingAttack() { super(1.5f, SnowGolem.Pose.SHOOT, WINDUP); }

    @Override
    protected void onStart(SnowGolem boss) {
        firedFirst = false;
        firedSecond = false;
    }

    @Override
    protected void onUpdate(SnowGolem boss, float delta) {
        float g = boss.getGroundY();

        // FIRST HOMING BULLET SPAWN
        if (!firedFirst && timer >= WINDUP) {
            // NOTICE ME!!!! THIS HOMING BULLET IS ALWAYS PARRYABLE!!!
            boss.releasePose(0.12f, SECOND_DELAY);
            spawnHoming(boss, g + 100f); // ADJUSTABLE y
            spawnHoming(boss, g + 220f);
            SoundManager.getInstance().playHomingShot();
            firedFirst = true;
        }

        // SECOND waave HOMING BULLET SPAWN
        if (!firedSecond && timer >= WINDUP + SECOND_DELAY) {
            boss.releasePose(0.12f, 0f);
            spawnHoming(boss, g + 150f);
            SoundManager.getInstance().playHomingShot();
            firedSecond = true;
        }

        if (firedSecond && timer >= WINDUP + SECOND_DELAY + 1.5f) finished = true; // orb bbkl tetap hidup sampai LIFETIME


    }

    private void spawnHoming(SnowGolem boss, float y) {
        // NOTEICE ME! (PARRY) HOMING  PARRYABLE IS ADJUSTABLE! NO ROLL
        Bullet orb = spawnBullet(boss, boss.getShootX(), y, -SPEED, 0f, DAMAGE, false, 30f, 30f, Bullet.GolemVisual.HOMING_ORB);
        orb.setMovementPattern(new HomingMovement(boss.getTarget(), SPEED, TURN_RATE, LIFETIME));
    }

    //DEBUG
    @Override
    public String getName() {
        return "Pattern 3 - Slow Homing";
    }
}
