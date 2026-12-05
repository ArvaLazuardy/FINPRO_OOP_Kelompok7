package com.mrpororo.objects.enemies;

import com.mrpororo.systems.SoundManager;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.mrpororo.systems.AssetManager;
import com.badlogic.gdx.math.MathUtils;
import com.mrpororo.objects.bullets.Bullet;
import com.mrpororo.objects.patterns.ChaseTargetXMovement;
import com.mrpororo.objects.patterns.FleeMovement;
import com.mrpororo.objects.patterns.MinionMovement;
import com.mrpororo.objects.patterns.bullet.HomingMovement;
import com.mrpororo.systems.EntityFactory;

public class CloudEnemy extends Minion {
    private static final float ALIGN_TOLERANCE = 12f;
    private static final float WINDUP = 0.6f;
    private static final float FIRE_INTERVAL = 3.5f;
    private static final int MAX_SHOTS = 3;
    private static final float LEAVE_DISTANCE = 700f;

    private static final float ORB_SPEED = 500f;
    private static final float ORB_TURN_RATE = 1.8f;
    private static final float ORB_LIFETIME = 20f;
    private static final int ORB_DAMAGE = 1;

    private static final Color IDLE_COLOR = new Color(0.85f, 0.9f, 1f, 1f);
    private static final Color WINDUP_COLOR = new Color(1f, 0.9f, 0.5f, 1f);

    private final MinionMovement chase = new ChaseTargetXMovement(170f);
    private final MinionMovement flee = new FleeMovement(255f);

    private float cooldown = 0.8f, windup;
    private long windupId = -1L;
    private boolean winding;
    private int shotsFired;

    public CloudEnemy(float x, float y) {
        super(x, y, 90f, 50f, 20, 5, 170f, IDLE_COLOR);
        setMovement(chase);
        setAnimation(AssetManager.getInstance().getAnimation(AssetManager.CLOUD_SHOOT));
    }

    @Override
    public void update(float delta) {
        super.update(delta); // jalankan strategy yang sedang aktif
        if (!active || target == null || bulletManager == null) return;

        float dx = (target.getX() + target.getWidth() / 2f) - (x + width / 2f);

        if (shotsFired >= MAX_SHOTS) {               // fase: kabur
            if (Math.abs(dx) > LEAVE_DISTANCE) destroy();
            return;
        }

        if (winding) {                               // fase: windup (diam)
            windup -= delta;
            if (windup <= 0f) {
                stopWindupSound();
                fireHoming();
                winding = false;
                color = IDLE_COLOR;
                cooldown = FIRE_INTERVAL;
                shotsFired++;
                setMovement(shotsFired >= MAX_SHOTS ? flee : chase);
            }
            return;
        }

        cooldown -= delta;                           // fase: kejar x player
        if (cooldown <= 0f && Math.abs(dx) <= ALIGN_TOLERANCE) {
            windupId = SoundManager.getInstance().startCloudWindup();
            winding = true;
            windup = WINDUP;
            color = WINDUP_COLOR;
            setMovement(null);                       // berhenti dulu
        }
    }

    @Override
    public void render(SpriteBatch batch) {
        if (!active || animation == null) return;
        TextureRegion frame = animation.getKeyFrame(winding ? WINDUP - windup : 0f, false);
        // The body is centered inside a padded 68px frame; lightning extends below it.
        float size = height * 68f / 40f;
        drawWithHitFlash(batch, frame, x + (width - size) / 2f, y + (height - size) / 2f, size, size);
    }

    private void stopWindupSound() {
        SoundManager.getInstance().stopCloudWindup(windupId);
        windupId = -1L;
    }

    @Override
    public void destroy() {
        stopWindupSound();
        super.destroy();
    }

    private void fireHoming() {
        Bullet orb = EntityFactory.createEnemyBullet(bulletManager,
            x + width / 2f - 13f, y - 20f, 0f, -ORB_SPEED, ORB_DAMAGE, true, 26f, 26f);
        orb.setImpactSound(Bullet.ImpactSound.CLOUD_MINION);
        SoundManager.getInstance().playCloudShot();
        orb.setAnimation(AssetManager.getInstance().getAnimation(AssetManager.CLOUD_BULLET));
        orb.setMovementPattern(new HomingMovement(target, ORB_SPEED, ORB_TURN_RATE, ORB_LIFETIME));
    }
}
