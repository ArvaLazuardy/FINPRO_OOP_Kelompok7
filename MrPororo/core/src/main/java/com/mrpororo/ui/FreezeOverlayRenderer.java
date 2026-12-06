package com.mrpororo.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Matrix4;
import com.mrpororo.systems.AssetManager;

/** Screen-space frost and analog clock for Time Freeze. */
public class FreezeOverlayRenderer {
    private static final float BORDER_FADE_IN_SECONDS = 0.15f;
    private static final float BORDER_FADE_OUT_SECONDS = 0.25f;
    private static final float BORDER_OPACITY = 0.85f;
    private static final float BORDER_SCALE = 1f;
    private static final float TINT_OPACITY = 0.07f;

    private static final float CLOCK_OPACITY = 0.45f;
    private static final float CLOCK_RADIUS = 150f;
    private static final float CLOCK_SPEED = 1f;

    private final Matrix4 projection;
    private final float width, height;
    private final TextureRegion border;
    private final float borderWidth, borderHeight;
    private float fade;

    public FreezeOverlayRenderer(float width, float height) {
        this.width = width;
        this.height = height;
        projection = new Matrix4().setToOrtho2D(0f, 0f, width, height);
        border = AssetManager.getInstance().getRegion(AssetManager.FREEZE_BORDER);
        // Uniformly cover the viewport despite the small difference in aspect ratio.
        float scale = Math.max(width / border.getRegionWidth(), height / border.getRegionHeight()) * BORDER_SCALE;
        borderWidth = border.getRegionWidth() * scale;
        borderHeight = border.getRegionHeight() * scale;
    }

    public void reset() {
        fade = 0f;
    }

    public void render(SpriteBatch batch, ShapeRenderer shapes, boolean frozen, float remaining, float delta) {
        float elapsed = Math.max(0f, delta);
        fade = frozen ? Math.min(1f, fade + elapsed / BORDER_FADE_IN_SECONDS)
                      : Math.max(0f, fade - elapsed / BORDER_FADE_OUT_SECONDS);
        if (fade == 0f && !frozen) return;

        shapes.setProjectionMatrix(projection);
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        shapes.begin(ShapeRenderer.ShapeType.Filled);
        shapes.setColor(0.28f, 0.67f, 1f, TINT_OPACITY * fade);
        shapes.rect(0f, 0f, width, height);
        shapes.end();
        if (frozen) drawClock(shapes, remaining);
        Gdx.gl.glDisable(GL20.GL_BLEND);

        float previousColor = batch.getPackedColor();
        batch.setProjectionMatrix(projection);
        batch.begin();
        batch.setColor(1f, 1f, 1f, BORDER_OPACITY * fade);
        batch.draw(border, (width - borderWidth) / 2f, (height - borderHeight) / 2f, borderWidth, borderHeight);
        batch.setPackedColor(previousColor);
        batch.end();
    }

    private void drawClock(ShapeRenderer shapes, float remaining) {
        float x = width / 2f, y = height / 2f;
        float angle = remaining * CLOCK_SPEED;
        shapes.begin(ShapeRenderer.ShapeType.Line);
        shapes.setColor(0.84f, 0.98f, 1f, CLOCK_OPACITY);
        shapes.circle(x, y, CLOCK_RADIUS, 72);
        shapes.circle(x, y, CLOCK_RADIUS * (134f / 150f), 72);
        drawHand(shapes, x, y, CLOCK_RADIUS * (110f / 150f), angle);
        drawHand(shapes, x, y, CLOCK_RADIUS * (72f / 150f), angle * 0.3f);
        shapes.end();
    }

    private void drawHand(ShapeRenderer shapes, float x, float y, float length, float angle) {
        shapes.line(x, y, x + length * (float)Math.sin(angle), y + length * (float)Math.cos(angle));
    }
}
