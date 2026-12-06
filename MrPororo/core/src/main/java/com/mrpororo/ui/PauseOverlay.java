package com.mrpororo.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.viewport.FitViewport;

/** Pause screen drawn on top of the frozen world: dim layer + Resume / Back to Menu. */
public class PauseOverlay {
    public enum Action { NONE, RESUME, MAIN_MENU }

    private static final float VIEW_W = 960f, VIEW_H = 540f;
    private static final float DIM_ALPHA = 0.60f; // dark, but the world is still visible
    private static final String[] LABELS = {"Resume", "Back to Menu"};
    private static final Action[] ACTIONS = {Action.RESUME, Action.MAIN_MENU};

    private static final float BTN_W = 300f, BTN_H = 52f, BTN_GAP = 18f;
    private static final float FIRST_BTN_Y = 270f;
    private static final float TITLE_Y = 390f;

    private final FitViewport viewport = new FitViewport(VIEW_W, VIEW_H);
    private final BitmapFont font = new BitmapFont();
    private final GlyphLayout layout = new GlyphLayout();
    private final Vector2 pointer = new Vector2();
    private final Rectangle[] bounds = new Rectangle[LABELS.length];

    private int selected;
    private int lastMouseX = -1, lastMouseY = -1;

    public PauseOverlay() {
        font.getRegion().getTexture().setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        for (int i = 0; i < bounds.length; i++) {
            bounds[i] = new Rectangle((VIEW_W - BTN_W) / 2f,
                FIRST_BTN_Y - i * (BTN_H + BTN_GAP), BTN_W, BTN_H);
        }
    }

    /** Call when the pause menu opens. */
    public void reset() {
        selected = 0;
        lastMouseX = Gdx.input.getX();
        lastMouseY = Gdx.input.getY();
    }

    /** Handles input. Returns what the player chose this frame. */
    public Action update() {
        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) return Action.RESUME;

        int n = LABELS.length;
        if (Gdx.input.isKeyJustPressed(Input.Keys.W) || Gdx.input.isKeyJustPressed(Input.Keys.UP)) {
            selected = (selected + n - 1) % n;
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.S) || Gdx.input.isKeyJustPressed(Input.Keys.DOWN)) {
            selected = (selected + 1) % n;
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.ENTER) || Gdx.input.isKeyJustPressed(Input.Keys.SPACE)) {
            return ACTIONS[selected];
        }

        // Mouse: hover only changes the selection when the mouse actually moved,
        // so keyboard navigation isn't overridden by a resting cursor.
        int mx = Gdx.input.getX(), my = Gdx.input.getY();
        viewport.unproject(pointer.set(mx, my));
        int hovered = -1;
        for (int i = 0; i < bounds.length; i++) {
            if (bounds[i].contains(pointer)) { hovered = i; break; }
        }
        if ((mx != lastMouseX || my != lastMouseY) && hovered >= 0) selected = hovered;
        lastMouseX = mx;
        lastMouseY = my;

        if (hovered >= 0 && Gdx.input.isButtonJustPressed(Input.Buttons.LEFT)) {
            return ACTIONS[hovered];
        }
        return Action.NONE;
    }

    public void render(SpriteBatch batch, ShapeRenderer shapes) {
        viewport.apply();
        shapes.setProjectionMatrix(viewport.getCamera().combined);
        batch.setProjectionMatrix(viewport.getCamera().combined);

        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        shapes.begin(ShapeRenderer.ShapeType.Filled);

        // Dim layer
        shapes.setColor(0f, 0f, 0f, DIM_ALPHA);
        shapes.rect(0f, 0f, VIEW_W, VIEW_H);

        // Buttons
        for (int i = 0; i < bounds.length; i++) {
            Rectangle r = bounds[i];
            boolean hot = i == selected;
            if (hot) shapes.setColor(0.68f, 0.91f, 1f, 1f);
            else shapes.setColor(0.32f, 0.50f, 0.65f, 1f);
            shapes.rect(r.x, r.y, r.width, r.height);
            float border = hot ? 3f : 1f;
            if (hot) shapes.setColor(0.12f, 0.32f, 0.47f, 1f);
            else shapes.setColor(0.05f, 0.13f, 0.22f, 1f);
            shapes.rect(r.x + border, r.y + border, r.width - 2f * border, r.height - 2f * border);
        }
        shapes.end();
        Gdx.gl.glDisable(GL20.GL_BLEND);

        batch.begin();
        drawCentered(batch, "PAUSED", VIEW_W / 2f, TITLE_Y, 3f);
        for (int i = 0; i < bounds.length; i++) {
            Rectangle r = bounds[i];
            font.setColor(1f, 1f, 1f, 1f);
            font.getData().setScale(1.5f);
            layout.setText(font, LABELS[i]);
            font.draw(batch, layout, r.x + (r.width - layout.width) / 2f,
                r.y + (r.height + layout.height) / 2f);
        }
        font.getData().setScale(1f);
        batch.end();
    }

    private void drawCentered(SpriteBatch batch, String text, float cx, float y, float scale) {
        font.getData().setScale(scale);
        font.setColor(0.85f, 0.95f, 1f, 1f);
        layout.setText(font, text);
        font.draw(batch, layout, cx - layout.width / 2f, y);
    }

    public void resize(int width, int height) { viewport.update(width, height, true); }

    public void dispose() { font.dispose(); }
}
