package com.mrpororo.objects.bullets;

import com.badlogic.gdx.graphics.Color;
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
    public enum GolemVisual { NONE, PROJECTILE, FALLING_SPIKE, FLOOR_SPIKE }
    private GolemVisual golemVisual = GolemVisual.NONE;
    private boolean golemPhaseTwo;

    public void setGolemVisual(GolemVisual visual, boolean phaseTwo) {
        golemVisual = visual;
        golemPhaseTwo = phaseTwo;
    }

    private Animation<TextureRegion> getGolemAnimation() {
        if (golemVisual == GolemVisual.NONE) return null;
        String key = golemVisual == GolemVisual.PROJECTILE
            ? AssetManager.GOLEM_BULLET : AssetManager.GOLEM_SPIKE;
        return AssetManager.getInstance().getAnimation(
            AssetManager.golemVisualKey(key, golemPhaseTwo, false));
    }

    public boolean hasGolemVisual() {
        // Keep the existing conspicuous yellow floor warning before spikes rise.
        if (golemVisual == GolemVisual.FLOOR_SPIKE && movementPattern instanceof RisingSpikeMovement
            && ((RisingSpikeMovement) movementPattern).isWarning(stateTime)) return false;
        return getGolemAnimation() != null;
    }

    private void renderGolemVisual(SpriteBatch batch) {
        if (!hasGolemVisual()) return;
        Animation<TextureRegion> a = getGolemAnimation();
        if (golemVisual == GolemVisual.FLOOR_SPIKE) {
            TextureRegion[] frames = a.getKeyFrames();
            int index = movementPattern instanceof RisingSpikeMovement
                ? ((RisingSpikeMovement) movementPattern).getVisualFrame(stateTime, frames.length)
                : frames.length - 1;
            batch.draw(frames[index], x, y, width, height);
            return;
        }
        if (golemVisual == GolemVisual.FALLING_SPIKE) {
            // Floor art points up; rotate 180 degrees to point down.
            TextureRegion[] frames = a.getKeyFrames();
            TextureRegion frame = frames[frames.length - 1];
            batch.draw(frame, x, y, width / 2f, height / 2f, width, height, 1f, 1f, 180f);
            return;
        }
        TextureRegion frame = a.getKeyFrame(stateTime, true);
        // The original projectile points left. Rotate toward its actual velocity.
        float angle = (float) Math.toDegrees(Math.atan2(vy, vx)) - 180f;
        double rad = Math.toRadians(angle);
        float c = (float)Math.abs(Math.cos(rad)), sn = (float)Math.abs(Math.sin(rad));
        float w = width, h = height;
        // Keep the rotated picture within the existing axis-aligned hitbox.
        float scale = Math.min(width / Math.max(0.001f, c * w + sn * h),
            height / Math.max(0.001f, sn * w + c * h));
        w *= scale;
        h *= scale;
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
            else super.render(batch);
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
        this.parryable = false;
        this.harmless = false;
        this.golemVisual = GolemVisual.NONE;
        this.golemPhaseTwo = false;
    }

    /** Overload yang dipakai BulletManager / EntityFactory. */
    public void init(float x, float y, float vx, float vy, int damage, BulletType type) {
        init(x, y, vx, vy, damage, type, type == BulletType.PLAYER);
        this.parryable = (type == BulletType.ENEMY_PARRYABLE);
    }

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
