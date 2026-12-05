package com.mrpororo.objects;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.graphics.glutils.ShaderProgram;
import com.mrpororo.systems.AssetManager;

public abstract class GameObject implements Collidable {

    private static final float FLASH_DURATION = 0.10f;
    private static final float FLASH_INTENSITY = 0.72f;
    private float flashRemaining;

    protected final void triggerHitFlash() {
        flashRemaining = FLASH_DURATION;
    }

    public final void updateHitFlash(float gameplayDelta) {
        flashRemaining = Math.max(0f, flashRemaining - gameplayDelta);
    }

    protected final void drawWithHitFlash(SpriteBatch batch, TextureRegion frame, float x, float y,
                                          float width, float height) {
        if (flashRemaining <= 0f) {
            batch.draw(frame, x, y, width, height);
            return;
        }
        ShaderProgram previous = batch.getShader();
        ShaderProgram flash = AssetManager.getInstance().getHitFlashShader();
        // Switching shaders flushes queued sprites. Keep the caller's packed color throughout.
        batch.setShader(flash);
        try {
            float fade = Math.min(1f, 2f * flashRemaining / FLASH_DURATION);
            flash.setUniformf("u_flash", FLASH_INTENSITY * fade);
            batch.draw(frame, x, y, width, height);
        } finally {
            batch.setShader(previous);
        }
    }

    protected float x;
    protected float y;

    protected float width;
    protected float height;

    protected float speed;

    protected Color color;
    protected boolean active = true;

    protected TextureRegion sprite;
    protected Animation<TextureRegion> animation;
    protected float stateTime = 0f;

    public GameObject(
        float x,
        float y,
        float width,
        float height,
        float speed,
        Color color
    ) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.speed = speed;
        this.color = color;
    }

    public void update(float delta) {
        if (!active) return;

        stateTime += delta;
    }

    public void render(ShapeRenderer renderer) {
        if (renderer != null && active && color != null) {
            renderer.setColor(color);
            renderer.rect(x, y, width, height);
        }
    }

    public void render(SpriteBatch batch) {
        if (batch == null || !active) return;

        if (animation != null) {
            TextureRegion frame =
                animation.getKeyFrame(stateTime, true);

            drawWithHitFlash(batch, frame, x, y, width, height);

        } else if (sprite != null) {
            drawWithHitFlash(batch, sprite, x, y, width, height);
        }
    }

    @Override
    public Rectangle getCoreHitbox() {
        return new Rectangle(x, y, width, height);
    }

    @Override
    public Rectangle getGrazeHitbox() {
        return new Rectangle(
            x - 10,
            y - 10,
            width + 20,
            height + 20
        );
    }

    @Override
    public void onCollision(Collidable other) {
        // To be implemented by subclasses if necessary.
    }

    public void destroy() {
        active = false;
    }

    public boolean isDestroyed() {
        return !active;
    }

    public boolean isOffScreen(float screenWidth, float screenHeight) {
        float margin = 50f;

        return x < -margin
            || x > screenWidth + margin
            || y < -margin
            || y > screenHeight + margin;
    }

    public float getX() { return x; }
    public void setX(float x) { this.x = x; }

    public float getY() { return y; }
    public void setY(float y) { this.y = y; }

    public float getWidth() { return width; }
    public void setWidth(float width) {
        if (width > 0) this.width = width;
    }

    public float getHeight() { return height; }
    public void setHeight(float height) {
        if (height > 0) this.height = height;
    }

    public float getSpeed() { return speed; }
    public void setSpeed(float speed) {
        if (speed >= 0) this.speed = speed;
    }

    public Color getColor() { return color; }
    public void setColor(Color color) { this.color = color; }

    public TextureRegion getSprite() { return sprite; }
    public void setSprite(TextureRegion sprite) {
        this.sprite = sprite;
    }

    public Animation<TextureRegion> getAnimation() {
        return animation;
    }

    public void setAnimation(Animation<TextureRegion> animation) {
        this.animation = animation;
    }

    public boolean isActive() { return active; }
    public void setActive(boolean active) {
        this.active = active;
    }

    public float getStateTime() { return stateTime; }
    public void setStateTime(float stateTime) {
        this.stateTime = stateTime;
    }
}
