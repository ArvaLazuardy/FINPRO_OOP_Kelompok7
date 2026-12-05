package com.mrpororo.objects.patterns.boss.attacks;

import com.mrpororo.systems.SoundManager;
import com.mrpororo.objects.bullets.Bullet;
import com.mrpororo.objects.enemies.SnowGolem;
import com.mrpororo.objects.patterns.boss.BossAttackPattern;
import com.mrpororo.objects.patterns.bullet.RisingSpikeMovement;


public class FloorSpikeAttack extends BossAttackPattern {
    private static final float WINDUP = 0.8f;     // boss ganti pose
    private static final float WARN = 1.0f;       // stub kuning bergetar
    private static final float RISE = 0.15f;
    private static final float HOLD = 0.6f;
    private static final float RETRACT = 0.35f;

    private static final int COLUMNS = 10;
    private static final float SPIKE_GAP = 8f;
    private static final float STUB_HEIGHT = 14f;
    private static final float SPIKE_HEIGHT = 90f;
    private static final int DAMAGE = 3;         // MEGA DAMAGE (player maxHealth = 1)

    private boolean spawned;

    public FloorSpikeAttack() { super(1.8f, SnowGolem.Pose.SLAM, WINDUP); }

    @Override
    protected void onStart(SnowGolem boss) {
        spawned = false;
    }

    @Override
    protected void onUpdate(SnowGolem boss, float delta) {
        if (!spawned && timer >= WINDUP) {
            boss.releasePose(WARN + RISE, 0f);
            spawnAllSpikes(boss);
            spawned = true;
        }
        if (spawned && timer >= WINDUP + WARN + RISE + HOLD + RETRACT + 0.1f) finished = true;
    }

    private void spawnAllSpikes(SnowGolem boss) {
        float colW = boss.getWorldWidth() / COLUMNS;
        float w = colW - SPIKE_GAP;

        boolean warningPlayed = false;
        Runnable riseCue = new Runnable() {
            private boolean played;

            @Override public void run() {
                if (!played) {
                    SoundManager.getInstance().playFloorRise();
                    played = true;
                }
            }
        };

        for (int i = 0; i < COLUMNS; i++) {
            float x = i * colW + SPIKE_GAP / 2f;
            float g = boss.getGroundY(x + w / 2f);
            if (Float.isNaN(g)) continue;
            // NOTICE ME (PARRY)! Floor spike = hazard lingkungan, SELALU non-parryable.
            Bullet b = spawnBullet(boss, x, g, 0f, 0f, DAMAGE, false, w, STUB_HEIGHT, Bullet.GolemVisual.FLOOR_SPIKE);
            b.setHarmless(true);
            b.setMovementPattern(new RisingSpikeMovement(x, WARN, RISE, HOLD, RETRACT, STUB_HEIGHT, SPIKE_HEIGHT, riseCue));
            if (!warningPlayed) {
                SoundManager.getInstance().playFloorWarning();
                warningPlayed = true;
            }
        }
    }

    //DEBUG
    @Override public String getName() { return "Pattern 1 - Floor Spike"; }
}
