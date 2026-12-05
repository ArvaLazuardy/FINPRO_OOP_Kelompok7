package com.mrpororo.objects.bullets;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.mrpororo.objects.patterns.bullet.RisingSpikeMovement;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.mrpororo.systems.AssetManager;

import com.mrpororo.objects.GameObject;
import com.mrpororo.objects.Collidable;
import com.mrpororo.objects.patterns.bullet.BulletMovementPattern;

public class Bullet extends GameObject {

    private static final float AURA_SCALE = 1.5f;

    private BulletType bulletType;
    private int damage;
    private float vx;
    private float vy;
    private boolean playerBullet;
    private boolean parryable;
    private BulletMovementPattern movementPattern;

    // THESE LINES ARE FOR PHASE 2
    private boolean harmless;
    public enum GolemVisual {
        NONE(null), DIRECTIONAL_SPIKE(AssetManager.GOLEM_SPIKE), HOMING_ORB(AssetManager.GOLEM_BULLET),
        FALLING_SPIKE(AssetManager.GOLEM_SPIKE), FLOOR_SPIKE(AssetManager.GOLEM_FLOOR_SPIKE);

        final String blueKey, purpleKey;

        GolemVisual(String key) {
            blueKey = key;
            purpleKey = key == null ? null : AssetManager.golemVisualKey(key, true);
        }
    }
    private GolemVisual golemVisual = GolemVisual.NONE;
    private boolean golemPhaseTwo;
    private boolean mirrorWithVelocity;

    public void setPatrolProjectileAnimation(Animation<TextureRegion> frames) {
        setAnimation(frames);
        mirrorWithVelocity = true;
    }

    public void setGolemVisual(GolemVisual visual, boolean phaseTwo) {
        golemVisual = visual;
        golemPhaseTwo = phaseTwo;
    }

    private Animation<TextureRegion> getGolemAnimation() {
        if (golemVisual == GolemVisual.NONE) return null;
        return AssetManager.getInstance().getAnimation(golemPhaseTwo ? golemVisual.purpleKey : golemVisual.blueKey);
    }

    public boolean hasGolemVisual() {
        // Keep the existing conspicuous yellow floor warning before spikes rise.
        if (golemVisual == GolemVisual.FLOOR_SPIKE && movementPattern instanceof RisingSpikeMovement
            && ((RisingSpikeMovement) movementPattern).isWarning(stateTime)) return false;
        return getGolemAnimation() != null;
    }

    public boolean hasEnemyVisual() {
        return sprite != null || animation != null || hasGolemVisual();
    }

    private void renderMinionProjectile(SpriteBatch batch) {
        TextureRegion frame = animation == null ? sprite : animation.getKeyFrame(stateTime);
        float scale = Math.min(width / frame.getRegionWidth(), height / frame.getRegionHeight());
        float w = frame.getRegionWidth() * scale;
        float h = frame.getRegionHeight() * scale;
        float left = x + (width - w) / 2f;
        float bottom = y + (height - h) / 2f;
        // Patrol art faces right. The animated cloud stays upright as its orb homes.
        if (mirrorWithVelocity && vx < 0f) batch.draw(frame, left + w, bottom, -w, h);
        else batch.draw(frame, left, bottom, w, h);
    }

    private void renderGolemVisual(SpriteBatch batch) {
        Animation<TextureRegion> animation = getGolemAnimation();
        TextureRegion frame = animation.getKeyFrames()[0];
        if (golemVisual == GolemVisual.FLOOR_SPIKE && movementPattern instanceof RisingSpikeMovement spike) {
            TextureRegion[] frames = animation.getKeyFrames();
            frame = frames[spike.getVisualFrame(stateTime)];
            // The art already grows and retracts. Scale relative to the peak (frame 7).
            TextureRegion peak = frames[RisingSpikeMovement.PEAK_FRAME];
            float w = width * frame.getRegionWidth() / peak.getRegionWidth();
            float h = spike.getMaxHeight() * frame.getRegionHeight() / peak.getRegionHeight();
            batch.draw(frame, x + (width - w) / 2f, y, w, h);
            return;
        }

        // The ordinary spike points down in the PNG. Rain keeps that pose even at rest.
        float angle = golemVisual == GolemVisual.DIRECTIONAL_SPIKE
            ? MathUtils.atan2(vy, vx) * MathUtils.radiansToDegrees + 90f : 0f;
        float c = Math.abs(MathUtils.cosDeg(angle)), s = Math.abs(MathUtils.sinDeg(angle));
        float fw = frame.getRegionWidth(), fh = frame.getRegionHeight();
        float scale = Math.min(width / (c * fw + s * fh), height / (s * fw + c * fh));
        float w = fw * scale, h = fh * scale;
        batch.draw(frame, x + (width - w) / 2f, y + (height - h) / 2f,
            w / 2f, h / 2f, w, h, 1f, 1f, angle);
    }

    /** Constructor kosong untuk object pool (EntityFactory.createBullet()). */
    public Bullet() {
        super(0f, 0f, 16f, 16f, 0f, Color.WHITE);
        this.active = false;
    }

    public Bullet(float x, float y, float vx, float vy, int damage,
                  BulletType bulletType, boolean playerBullet) {
        super(x, y, 16f, 16f, (float) Math.hypot(vx, vy), Color.WHITE);

        this.vx = vx;
        this.vy = vy;
        this.damage = damage;
        this.bulletType = bulletType;
        this.playerBullet = playerBullet;
        this.parryable = false;
    }

    @Override
    public void update(float delta) {
        if (!active) return;

        super.update(delta);

        if (movementPattern != null) {
            movementPattern.move(this, delta);
        } else {
            x += vx * delta;
            y += vy * delta;
        }
    }

    /** Drawn before all projectile bodies, including the ShapeRenderer fallbacks. */
    public void renderParryAura(SpriteBatch batch) {
        if (!active || playerBullet || !isParryable()) return;
        Animation<TextureRegion> aura = AssetManager.getInstance().getAnimation(AssetManager.PARRYABLE_BULLET_AURA);
        if (aura == null) return;

        // stateTime belongs to this bullet, advances on enemy delta, and resets in init.
        TextureRegion frame = aura.getKeyFrame(stateTime);
        float scale = AURA_SCALE * Math.max(width, height) / Math.max(frame.getRegionWidth(), frame.getRegionHeight());
        float w = frame.getRegionWidth() * scale;
        float h = frame.getRegionHeight() * scale;
        batch.draw(frame, x + (width - w) / 2f, y + (height - h) / 2f, w, h);
    }

    @Override
    public void render(SpriteBatch batch) {
        if (!active || batch == null) return;
        if (!playerBullet) {
            if (hasGolemVisual()) renderGolemVisual(batch);
            else if (sprite != null || animation != null) renderMinionProjectile(batch);
            return;
        }
        TextureRegion frame = AssetManager.getInstance().getRegion(AssetManager.PLAYER_BULLET);
        if (frame == null) return;
        float drawHeight = height;
        float drawWidth = drawHeight * frame.getRegionWidth() / frame.getRegionHeight();
        float drawX = x + (width - drawWidth) / 2f;
        if (vx >= 0f) batch.draw(frame, drawX, y, drawWidth, drawHeight);
        else batch.draw(frame, drawX + drawWidth, y, -drawWidth, drawHeight);
    }

    @Override
    public void onCollision(Collidable other) {
        // TODO: Handle bullet collision.
    }

    public void init(float x, float y, float vx, float vy, int damage,
                     BulletType bulletType, boolean playerBullet) {
        this.x = x;
        this.y = y;
        this.vx = vx;
        this.vy = vy;
        this.speed = (float) Math.hypot(vx, vy);
        this.damage = damage;
        this.bulletType = bulletType;
        this.playerBullet = playerBullet;

        // A pooled enemy spike may have changed these values previously.
        this.width = 16f;
        this.height = 16f;
        this.color = Color.WHITE;
        this.sprite = null;
        this.animation = null;
        this.active = true;
        this.stateTime = 0f;
        this.movementPattern = null;
        this.impactSound = ImpactSound.NONE;
        this.parryable = false;
        this.harmless = false;
        this.golemVisual = GolemVisual.NONE;
        this.golemPhaseTwo = false;
        this.mirrorWithVelocity = false;
    }

    /** Overload yang dipakai BulletManager / EntityFactory. */
    public void init(float x, float y, float vx, float vy, int damage, BulletType type) {
        init(x, y, vx, vy, damage, type, type == BulletType.PLAYER);
        this.parryable = (type == BulletType.ENEMY_PARRYABLE);
    }

    public enum ImpactSound { NONE, BOSS, CLOUD_MINION, PATROL_MINION }

    private ImpactSound impactSound = ImpactSound.NONE;

    public ImpactSound getImpactSound() { return impactSound; }
    public void setImpactSound(ImpactSound impactSound) { this.impactSound = impactSound; }

    public int getDamage() { return damage; }
    public BulletType getBulletType() { return bulletType; }

    public float getVx() { return vx; }
    public float getVy() { return vy; }
    public void setVx(float vx) { this.vx = vx; }
    public void setVy(float vy) { this.vy = vy; }

    public boolean isPlayerBullet() { return playerBullet; }

    public boolean isParryable() { return parryable; }
    public void setParryable(boolean parryable) { this.parryable = parryable; }

    public BulletMovementPattern getMovementPattern() { return movementPattern; }
    public void setMovementPattern(BulletMovementPattern movementPattern) {
        this.movementPattern = movementPattern;
    }

    // PHASE 2 Harmless GETTER & SETTER
    public boolean isHarmless() { return harmless; }
    public void setHarmless(boolean harmless) { this.harmless = harmless; }
}
