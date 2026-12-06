package com.mrpororo.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Matrix4;
import com.mrpororo.systems.AssetManager;

/**
 * Game over screen drawn on top of the world:
 * wait for the death animation -> fade to black -> "GAME OVER" + image -> hold.
 *
 *
 *
 * READ ME!
 * IMAGE: put your art at  assets/ui/gameover.png  and it replaces the placeholder
 * automatically. It is scaled to fit the IMAGE_W x IMAGE_H box (aspect ratio kept).
 */
public class GameOverOverlay {
    public static final String IMAGE_PATH = "ui/gameover.png";

    // Timing ( in seconds
    private static final float DEATH_DELAY = 0.9f;   // let the player's dying animation finish
    private static final float FADE_DURATION = 1.2f; // fade to black
    private static final float CONTENT_FADE = 0.6f;  // text + image fade in
    private static final float HOLD = 3.5f;          // how long it stays before the main menu

    // Layout 960x540
    private static final float VIEW_W = 960f, VIEW_H = 540f;
    private static final float TITLE_Y = 315f;       // MIDDLE
    private static final float TITLE_SCALE = 6f;
    private static final float IMAGE_W = 384f, IMAGE_H = 216f;
    private static final float IMAGE_X = (VIEW_W - IMAGE_W) / 2f;
    private static final float IMAGE_Y = 130f;       // bottom edge of the image box

    private final Matrix4 projection = new Matrix4().setToOrtho2D(0f, 0f, VIEW_W, VIEW_H);
    private final BitmapFont font = new BitmapFont();
    private final GlyphLayout layout = new GlyphLayout();
    private TextureRegion image; // null -> placeholder is drawn
    private float timer;

    public GameOverOverlay() {
        font.getRegion().getTexture().setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        Texture texture = AssetManager.getInstance().loadTexture(IMAGE_PATH); // null if file is missing
        if (texture != null) image = new TextureRegion(texture);
    }

    public void reset() {
        timer = 0f;
    }

    /**
     *
     * Advance the sequence. Returns true when it is time to go back to the main menu.
     *
     */
    public boolean update(float delta) {
        timer += Math.max(0f, delta);
        float contentDone = DEATH_DELAY + FADE_DURATION + CONTENT_FADE;
        boolean skip = timer >= contentDone && Gdx.input.isKeyJustPressed(Input.Keys.ENTER);
        return skip || timer >= contentDone + HOLD;
    }

    public void render(SpriteBatch batch, ShapeRenderer shapes) {
        if (timer <= DEATH_DELAY) return;
        float fade = MathUtils.clamp((timer - DEATH_DELAY) / FADE_DURATION, 0f, 1f);
        float content = MathUtils.clamp((timer - DEATH_DELAY - FADE_DURATION) / CONTENT_FADE, 0f, 1f);

        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        shapes.setProjectionMatrix(projection);
        shapes.begin(ShapeRenderer.ShapeType.Filled);
        shapes.setColor(0f, 0f, 0f, fade);
        shapes.rect(0f, 0f, VIEW_W, VIEW_H);
        shapes.end();
        Gdx.gl.glDisable(GL20.GL_BLEND);

        if (content <= 0f) return;

        float previousColor = batch.getPackedColor();
        batch.setProjectionMatrix(projection);
        batch.begin();
        drawCentered(batch, "GAME OVER", TITLE_Y, TITLE_SCALE, 0.85f, 0.1f, 0.1f, content);
        drawCentered(batch, "Press ENTER to return to the main menu", 85f, 1.2f, 0.85f, 0.9f, 1f, content);
        font.getData().setScale(1f);
        font.setColor(1f, 1f, 1f, 1f);
        batch.setPackedColor(previousColor);
        batch.end();
    }

    private void drawCentered(SpriteBatch batch, String text, float y, float scale,
                              float r, float g, float b, float a) {
        font.getData().setScale(scale);
        font.setColor(r, g, b, a);
        layout.setText(font, text);
        font.draw(batch, layout, (VIEW_W - layout.width) / 2f, y);
    }

    public void dispose() {
        font.dispose(); // the image texture is owned (and disposed) by AssetManager
    }
}
