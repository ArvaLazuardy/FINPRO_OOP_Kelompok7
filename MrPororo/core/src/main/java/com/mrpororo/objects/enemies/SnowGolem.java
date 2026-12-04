package com.mrpororo.objects.enemies;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShaderProgram;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.mrpororo.objects.patterns.boss.PhaseTwoState;
import com.mrpororo.objects.Player;
import com.mrpororo.objects.patterns.boss.BossState;
import com.mrpororo.objects.patterns.boss.PhaseOneState;
import com.mrpororo.systems.AssetManager;
import com.mrpororo.systems.BulletManager;

/**
 * Ice Golem boss. Diam di tempat (seperti Cuphead);
 * yang berganti hanya sprite + daftar serangan lewat BossState.
 */
public class SnowGolem extends Enemy {

    private BossState currentState;
    private String spriteKey;
    // Source-pixel anchors are measured between the feet, from the top of each PNG.
    // Slam effects can extend below the planted foot without moving the body.
    public enum Pose {
        IDLE(AssetManager.GOLEM_IDLE, 0, 120, new int[] {320,316,316,316,316,316}),
        SHOOT(AssetManager.GOLEM_SHOOT, 3, 120, new int[] {320,318,318,342}),
        RAISE(AssetManager.GOLEM_RAISE, 4, 126, new int[] {310,310,310,310,310,310,310,310,310}),
        SLAM(AssetManager.GOLEM_SLAM, 4, 120, new int[] {320,325,316,315,319,315,316,325,328}),
        DEATH(AssetManager.GOLEM_DEATH, 0, 120, new int[] {320,322,323,328,324,330,329,330});

        final String key;
        final int releaseFrame, anchorX;
        final int[] baseline;

        Pose(String key, int releaseFrame, int anchorX, int[] baseline) {
            this.key = key;
            this.releaseFrame = releaseFrame;
            this.anchorX = anchorX;
            this.baseline = baseline;
        }

        int anchorX(int frame) {
            if (this == SHOOT && frame == 3) return 258; // 432px-wide release canvas
            if (this == SHOOT && frame == 2) return 132;
            if (this == SLAM && frame >= 2 && frame <= 6) return 144; // planted rear foot
            return anchorX;
        }
    }

    private static final float FLASH_DURATION = 0.10f;
    private static final float RECOVERY = 0.24f;
    private Pose pose = Pose.IDLE;
    private float visualTime, flashRemaining;
    private float windup, hold, repeatAfter;
    private boolean released;
    private static final Color PHASE_TWO_FALLBACK = new Color(0.65f, 0.35f, 1f, 1f);

    private BulletManager bulletManager;
    private Player target;
    private float worldWidth = 960f;
    private float worldHeight = 540f;

    @FunctionalInterface
    public interface GroundSurface {
        float heightAt(float x);
    }

    private GroundSurface groundSurface;

    public SnowGolem(float x, float y) {
        super(x, y, 200f, 300f, 1200, 1, 0f, Color.CYAN);
        changeState(new PhaseOneState());
    }

    public void bind(BulletManager bulletManager, Player target, float worldWidth, float worldHeight) {
        this.bulletManager = bulletManager;
        this.target = target;
        this.worldWidth = worldWidth;
        this.worldHeight = worldHeight;
    }

    @Override
    public void update(float delta) {
        if (!active) {
            updateDeathAnimation(delta);
            return;
        }
        super.update(delta); // stateTime
        visualTime += delta;
        if (released && repeatAfter == 0f && visualTime >= hold + RECOVERY) setPose(Pose.IDLE);
        if (currentState == null || bulletManager == null) return;

        currentState.update(this, delta);

        BossState next = currentState.getNextState(this);
        if (next != null) {
            changeState(next);
        }
    }

    public void changeState(BossState next) {
        if (currentState != null) currentState.exit(this);
        currentState = next;
        currentState.enter(this);
    }

    /** Dipanggil BossState.enter(): ganti sprite (placeholder: warna rectangle). */
    public void setPhaseVisual(String spriteKey, Color placeholderColor) {
        this.spriteKey = spriteKey;
        this.color = isPhaseTwo() ? PHASE_TWO_FALLBACK : placeholderColor;
        setPose(Pose.IDLE);
    }

    @Override
    public void attack() {
        // Attack oleh BossAttackPattern di dalem BossState
    }

    public BossState getCurrentState() { return currentState; }
    public String getSpriteKey() { return spriteKey; }

    public BulletManager getBulletManager() { return bulletManager; }
    public Player getTarget() { return target; }
    public float getWorldWidth() { return worldWidth; }
    public float getWorldHeight() { return worldHeight; }
    /** Boss span dengan y = perm. tanah,
     *  y boss = tinggi tanah. */
    public float getGroundY() { return y; }

    public void setGroundSurface(GroundSurface groundSurface) {
        this.groundSurface = groundSurface;
    }

    public float getGroundY(float worldX) {
        return groundSurface == null ? y : groundSurface.heightAt(worldX);
    }
    /** Titik keluar proyektil (sisi kiri badan boss). */
    public float getShootX() { return x - 10f; }

    public float getCenterX() { return x + width / 2f; }
    public float getCenterY() { return y + height / 2f; }

    public boolean isPhaseTwo() { return currentState instanceof PhaseTwoState; }

    private void setPose(Pose pose) {
        this.pose = pose;
        visualTime = 0f;
        released = false;
    }

    public void windUp(Pose pose, float duration) {
        setPose(pose);
        windup = duration;
    }

    // Called once per release, independently of how many projectiles it creates.
    public void releasePose(float holdSeconds, float nextReleaseIn) {
        visualTime = 0f;
        released = true;
        hold = holdSeconds;
        repeatAfter = nextReleaseIn;
    }

    private int frameIndex(Animation<TextureRegion> animation) {
        if (pose == Pose.IDLE || pose == Pose.DEATH) return animation.getKeyFrameIndex(visualTime);
        int peak = pose.releaseFrame;
        if (!released) return Math.min(peak - 1, (int)(peak * visualTime / windup));
        if (visualTime < hold) return peak;

        float recoveryTime = visualTime - hold;
        if (recoveryTime < RECOVERY) {
            int steps = pose == Pose.SHOOT ? peak : pose.baseline.length - peak - 1;
            int step = Math.min(steps, 1 + (int)(steps * recoveryTime / RECOVERY));
            return pose == Pose.SHOOT ? peak - step : peak + step;
        }
        // Prepare the next volley across the remaining interval.
        float remainingWindup = repeatAfter - hold - RECOVERY;
        if (remainingWindup <= 0f) return 0;
        return Math.min(peak - 1, (int)(peak * (recoveryTime - RECOVERY) / remainingWindup));
    }

    private Animation<TextureRegion> getVisualAnimation() {
        return AssetManager.getInstance().getAnimation(AssetManager.golemVisualKey(pose.key, isPhaseTwo()));
    }

    public boolean hasVisual() { return getVisualAnimation() != null; }

    @Override
    public void takeDamage(int amount) {
        int previousHealth = health;
        super.takeDamage(amount);
        if (health >= previousHealth) return;
        flashRemaining = FLASH_DURATION;
        if (isDead()) setPose(Pose.DEATH);
    }

    public void updateHitFlash(float gameplayDelta) {
        flashRemaining = Math.max(0f, flashRemaining - gameplayDelta);
    }

    public void updateDeathAnimation(float delta) {
        if (isDead()) visualTime += Math.max(0f, delta);
    }

    public boolean isDeathAnimationFinished() {
        Animation<TextureRegion> a = getVisualAnimation();
        return isDead() && (a == null || a.isAnimationFinished(visualTime));
    }

    @Override
    public void render(SpriteBatch batch) {
        Animation<TextureRegion> a = getVisualAnimation();
        if (batch == null || a == null || (isDead() && a.isAnimationFinished(visualTime))) return;
        int index = frameIndex(a);
        TextureRegion frame = a.getKeyFrames()[index];
        // A 270px reference pose keeps the 257px idle body near combat height, with room for effects.
        float scale = height / 270f;
        float drawX = getCenterX() - pose.anchorX(index) * scale;
        float drawY = y - (frame.getRegionHeight() - pose.baseline[index]) * scale;
        float drawWidth = frame.getRegionWidth() * scale;
        float drawHeight = frame.getRegionHeight() * scale;
        if (flashRemaining <= 0f) {
            batch.draw(frame, drawX, drawY, drawWidth, drawHeight);
            return;
        }

        ShaderProgram previous = batch.getShader();
        float color = batch.getPackedColor();
        ShaderProgram flash = AssetManager.getInstance().getHitFlashShader();
        batch.setShader(flash);
        try {
            batch.setColor(Color.WHITE);
            flash.setUniformf("u_flash", 0.72f * Math.min(1f, 2f * flashRemaining / FLASH_DURATION));
            batch.draw(frame, drawX, drawY, drawWidth, drawHeight);
        } finally {
            batch.setShader(previous);
            batch.setPackedColor(color);
        }
    }
}
