
package com.mrpororo.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.mrpororo.Main;

public class HowToPlayScreen implements Screen {

    private static final float WIDTH = 960f;
    private static final float HEIGHT = 540f;

    private final Main game;

    private final OrthographicCamera camera;
    private final FitViewport viewport;

    private final SpriteBatch batch;
    private final ShapeRenderer shapes;
    private final BitmapFont font;

    private Texture backgroundTexture;

    // Panel dimensions
    private static final float PANEL_X = 125f;
    private static final float PANEL_Y = 45f;
    private static final float PANEL_WIDTH = 710f;
    private static final float PANEL_HEIGHT = 450f;

    // Snow particle
    private static class SnowParticle {

        float x;
        float y;
        float speed;
        float size;

        SnowParticle(float x, float y, float speed, float size) {
            this.x = x;
            this.y = y;
            this.speed = speed;
            this.size = size;
        }
    }

    private final SnowParticle[] snow = new SnowParticle[65];

    // Input handler: any key opens GameScreen
    private final InputAdapter inputAdapter = new InputAdapter() {

        @Override
        public boolean keyDown(int keycode) {

            game.setScreen(new GameScreen(game));

            return true;
        }
    };

    public HowToPlayScreen(Main game) {

        this.game = game;

        camera = new OrthographicCamera();

        viewport = new FitViewport(
            WIDTH,
            HEIGHT,
            camera
        );

        batch = new SpriteBatch();
        shapes = new ShapeRenderer();
        font = new BitmapFont();

        // Reuse Main Menu background
        backgroundTexture = new Texture(
            Gdx.files.internal("MenuBG.png")
        );

        backgroundTexture.setFilter(
            Texture.TextureFilter.Nearest,
            Texture.TextureFilter.Nearest
        );

        // Initialize snow particles
        for (int i = 0; i < snow.length; i++) {

            snow[i] = new SnowParticle(
                (float) Math.random() * WIDTH,
                (float) Math.random() * HEIGHT,
                15f + (float) Math.random() * 30f,
                1.5f + (float) Math.random() * 2.5f
            );
        }
    }

    @Override
    public void show() {

        Gdx.input.setInputProcessor(inputAdapter);
    }

    @Override
    public void render(float delta) {

        float dt = Math.min(delta, 1f / 30f);

        updateSnow(dt);

        Gdx.gl.glClearColor(
            0.035f,
            0.075f,
            0.19f,
            1f
        );

        Gdx.gl.glClear(
            GL20.GL_COLOR_BUFFER_BIT
        );

        viewport.apply();

        drawBackground();
        drawSnow();
        drawPanel();
        drawDivider();
        drawContent();
    }

    // Update snow movement
    private void updateSnow(float delta) {

        for (SnowParticle particle : snow) {

            particle.y -= particle.speed * delta;

            particle.x +=
                (float) Math.sin(particle.y * 0.025f)
                    * 8f * delta;

            if (particle.y < 0) {

                particle.y = HEIGHT;

                particle.x =
                    (float) Math.random() * WIDTH;
            }
        }
    }

    // Draw darker Main Menu background
    private void drawBackground() {

        batch.setProjectionMatrix(camera.combined);

        batch.begin();

        batch.setColor(
            0.52f,
            0.57f,
            0.68f,
            1f
        );

        batch.draw(
            backgroundTexture,
            0,
            0,
            WIDTH,
            HEIGHT
        );

        batch.setColor(Color.WHITE);

        batch.end();
    }

    // Draw snow particles
    private void drawSnow() {

        shapes.setProjectionMatrix(camera.combined);

        shapes.begin(
            ShapeRenderer.ShapeType.Filled
        );

        shapes.setColor(
            0.85f,
            0.93f,
            1f,
            0.55f
        );

        for (SnowParticle particle : snow) {

            shapes.circle(
                particle.x,
                particle.y,
                particle.size
            );
        }

        shapes.end();
    }

    // Draw translucent panel
    private void drawPanel() {

        shapes.setProjectionMatrix(camera.combined);

        Gdx.gl.glEnable(GL20.GL_BLEND);

        Gdx.gl.glBlendFunc(
            GL20.GL_SRC_ALPHA,
            GL20.GL_ONE_MINUS_SRC_ALPHA
        );

        shapes.begin(
            ShapeRenderer.ShapeType.Filled
        );

        // Main dark translucent panel
        shapes.setColor(
            0.015f,
            0.035f,
            0.085f,
            0.84f
        );

        shapes.rect(
            PANEL_X,
            PANEL_Y,
            PANEL_WIDTH,
            PANEL_HEIGHT
        );

        // Subtle inner highlight
        shapes.setColor(
            0.18f,
            0.35f,
            0.48f,
            0.16f
        );

        shapes.rect(
            PANEL_X + 5f,
            PANEL_Y + PANEL_HEIGHT - 5f,
            PANEL_WIDTH - 10f,
            2f
        );

        shapes.end();

        // Panel border
        shapes.begin(
            ShapeRenderer.ShapeType.Line
        );

        shapes.setColor(
            0.55f,
            0.80f,
            0.95f,
            0.75f
        );

        shapes.rect(
            PANEL_X,
            PANEL_Y,
            PANEL_WIDTH,
            PANEL_HEIGHT
        );

        shapes.end();

        Gdx.gl.glDisable(GL20.GL_BLEND);
    }

    // Draw divider
    private void drawDivider() {

        shapes.setProjectionMatrix(camera.combined);

        shapes.begin(
            ShapeRenderer.ShapeType.Filled
        );

        shapes.setColor(
            0.55f,
            0.75f,
            0.9f,
            0.35f
        );

        shapes.rect(
            165f,
            250f,
            630f,
            1.5f
        );

        shapes.end();
    }

    // Draw all How To Play text
    private void drawContent() {

        batch.setProjectionMatrix(camera.combined);

        batch.begin();

        // Main title
        font.getData().setScale(2.8f);

        font.setColor(
            0.75f,
            0.91f,
            1f,
            1f
        );

        drawCentered(
            "HOW TO PLAY",
            WIDTH / 2f,
            448f
        );

        // Subtitle
        font.getData().setScale(1f);

        font.setColor(
            0.65f,
            0.82f,
            0.93f,
            1f
        );

        drawCentered(
            "MASTER YOUR MOVEMENT AND POWERS",
            WIDTH / 2f,
            417f
        );

        // Movement section
        drawSectionTitle(
            "MOVEMENT",
            180f,
            375f
        );

        drawControl(
            "A / D",
            "Move Left / Right",
            180f,
            342f
        );

        drawControl(
            "ARROW KEYS",
            "Move Left / Right",
            180f,
            311f
        );

        drawControl(
            "SPACE",
            "Jump",
            180f,
            280f
        );

        // Combat section
        drawSectionTitle(
            "COMBAT",
            510f,
            375f
        );

        drawControl(
            "J",
            "Shoot",
            510f,
            342f
        );

        drawControl(
            "F",
            "Perform Parry",
            510f,
            311f
        );

        drawControl(
            "Q",
            "Activate Time Freeze",
            510f,
            280f
        );

        // Special mechanics
        font.getData().setScale(1.25f);

        font.setColor(
            0.70f,
            0.88f,
            1f,
            1f
        );

        font.draw(
            batch,
            "SPECIAL MECHANICS",
            180f,
            225f
        );

        font.getData().setScale(0.95f);

        font.setColor(
            0.88f,
            0.92f,
            0.98f,
            1f
        );

        font.draw(
            batch,
            "- Parry enemy attacks with precise timing.",
            190f,
            195f
        );

        font.draw(
            batch,
            "- A successful parry grants 20 energy.",
            190f,
            170f
        );

        font.draw(
            batch,
            "- Fill the energy meter to 100 to unlock Time Freeze.",
            190f,
            145f
        );

        font.draw(
            batch,
            "- Press Q when the meter is full to freeze time.",
            190f,
            120f
        );

        batch.end();
    }

    // Draw section heading
    private void drawSectionTitle(
        String text,
        float x,
        float y
    ) {

        font.getData().setScale(1.3f);

        font.setColor(
            0.65f,
            0.86f,
            1f,
            1f
        );

        font.draw(
            batch,
            text,
            x,
            y
        );
    }

    // Draw keyboard control and description
    private void drawControl(
        String key,
        String description,
        float x,
        float y
    ) {

        font.getData().setScale(1.05f);

        font.setColor(
            0.85f,
            0.92f,
            1f,
            1f
        );

        font.draw(
            batch,
            key,
            x,
            y
        );

        font.setColor(
            0.80f,
            0.85f,
            0.93f,
            1f
        );

        font.draw(
            batch,
            "- " + description,
            x + 115f,
            y
        );
    }

    // Draw centered text
    private void drawCentered(
        String text,
        float centerX,
        float y
    ) {

        GlyphLayout layout = new GlyphLayout(
            font,
            text
        );

        font.draw(
            batch,
            layout,
            centerX - layout.width / 2f,
            y
        );
    }

    @Override
    public void resize(int width, int height) {

        viewport.update(
            width,
            height,
            true
        );
    }

    @Override
    public void pause() {}

    @Override
    public void resume() {}

    @Override
    public void hide() {

        if (Gdx.input.getInputProcessor() == inputAdapter) {
            Gdx.input.setInputProcessor(null);
        }
    }

    @Override
    public void dispose() {

        if (backgroundTexture != null) {
            backgroundTexture.dispose();
        }

        batch.dispose();
        shapes.dispose();
        font.dispose();
    }
}
