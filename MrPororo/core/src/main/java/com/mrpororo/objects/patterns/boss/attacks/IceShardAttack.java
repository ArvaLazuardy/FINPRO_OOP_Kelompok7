package com.mrpororo.objects.patterns.boss.attacks;

import com.mrpororo.systems.SoundManager;
import com.badlogic.gdx.math.MathUtils;
import com.mrpororo.objects.bullets.Bullet;
import com.mrpororo.objects.enemies.SnowGolem;
import com.mrpororo.objects.patterns.boss.BossAttackPattern;

public class IceShardAttack extends BossAttackPattern {
    private static final int SHOTS = 6;
    private static final float WINDUP = 0.7f;
    private static final float INTERVAL = 0.65f;
    private static final float SPEED = 380f;
    private static final int DAMAGE = 1;

    private int fired;

    public IceShardAttack() { super(1.2f, SnowGolem.Pose.SHOOT, WINDUP); }

    @Override
    protected void onStart(SnowGolem boss) { fired = 0; }

    @Override
    protected void onUpdate(SnowGolem boss, float delta) {
        if (fired < SHOTS && timer >= WINDUP + fired * INTERVAL) {
            boss.releasePose(0.12f, fired + 1 < SHOTS ? INTERVAL : 0f);
            float g = boss.getGroundY();
            float y = MathUtils.random(g + 8f, g + 260f); // y acak, masih terjangkau lompat
            // NOTICE ME! (PARRY) ROLL PARRYABLE JUGA!
            spawnBullet(boss, boss.getShootX(), y, -SPEED, 0f, DAMAGE, rollParryable(), 44f, 14f, Bullet.GolemVisual.DIRECTIONAL_SPIKE);
            SoundManager.getInstance().playNormalShot();
            fired++;
        }
        if (fired >= SHOTS && timer >= WINDUP + (SHOTS - 1) * INTERVAL + 0.4f) finished = true;
    }


    //DEBUG
    @Override
    public String getName() { return "Pattern 1 - Ice Shard"; }
}
