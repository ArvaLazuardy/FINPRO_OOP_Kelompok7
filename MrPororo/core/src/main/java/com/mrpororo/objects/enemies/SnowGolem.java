package com.mrpororo.objects.enemies;

import com.badlogic.gdx.graphics.Color;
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
    private String visualKey = AssetManager.GOLEM_IDLE;
    private float visualTime;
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
        super(x, y, 200f, 300f, 1200, 20, 0f, Color.CYAN);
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
        if (!visualKey.equals(AssetManager.GOLEM_IDLE)) {
            Animation<TextureRegion> a = getVisualAnimation();
            if (a == null || a.isAnimationFinished(visualTime)) resetPose();
        }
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
        playAnimation(AssetManager.GOLEM_IDLE);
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



    // PHASE 2 FLOOR SPIKE POSE, HERE!
    public float getCenterX() { return x + width / 2f; }
    public float getCenterY() { return y + height / 2f; }

    public void setPoseVisual(String key, Color placeholderColor) {
        // Keep the old floor-spike pose API compatible with the attack class.
        playAnimation("boss_phase2_grab".equals(key) ? AssetManager.GOLEM_SLAM : key);
    }

    public void resetPose() {
        playAnimation(AssetManager.GOLEM_IDLE);
    }

    public boolean isPhaseTwo() { return currentState instanceof PhaseTwoState; }

    public void playAnimation(String key) {
        visualKey = key;
        visualTime = 0f;
    }

    private Animation<TextureRegion> getVisualAnimation() {
        return AssetManager.getInstance().getAnimation(
            AssetManager.golemVisualKey(visualKey, isPhaseTwo(), false));
    }

    public boolean hasVisual() { return getVisualAnimation() != null; }

    @Override
    public void takeDamage(int amount) {
        boolean wasAlive = !isDead();
        super.takeDamage(amount);
        if (wasAlive && isDead()) playAnimation(AssetManager.GOLEM_DEATH);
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
        if (batch == null || a == null) return;
        TextureRegion frame = a.getKeyFrame(visualTime, visualKey.equals(AssetManager.GOLEM_IDLE));
        // Keep the original 200x300 combat rectangle. Align feet and body,
        // compensating for the transparent border of the 90x84 source frames.
        float sx = width / 62f;
        float sy = height / 57f;
        // Source row just below the planted feet in each sequence. Jump frames
        // share the takeoff baseline so the lift drawn into the animation survives.
        float foot = switch (visualKey) {
            case AssetManager.GOLEM_LAND -> 60f;
            case AssetManager.GOLEM_PROJECTILE, AssetManager.GOLEM_SLAM -> 62f;
            case AssetManager.GOLEM_DEATH -> 61f;
            default -> 68f;
        };
        float drawX = x + width / 2f - 44f * sx;
        float drawY = y - (84f - foot) * sy;
        batch.draw(frame, drawX, drawY, 90f * sx, 84f * sy);
    }
}
