
package com.mrpororo.screens;

import com.badlogic.gdx.Application.ApplicationType;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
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
import com.badlogic.gdx.utils.TimeUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.mrpororo.Main;
import com.mrpororo.systems.AssetManager;
import com.mrpororo.systems.SoundManager;

public class HowToPlayScreen implements Screen {

    private static final float WIDTH = 960f;
    private static final float HEIGHT = 540f;

    private final Main game;
    private String[] assetPaths = new String[0];
    private int nextAsset;
    private boolean startRequested;

    private final OrthographicCamera camera;
    private final FitViewport viewport;

    private final SpriteBatch batch;
    private final ShapeRenderer shapes;
    private final BitmapFont font;

    private Texture backgroundTexture;
    private final TextureRegion fullEnergy;
    private final TextureRegion readyParry;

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
            if (keycode == Input.Keys.ESCAPE) return true;
            startRequested = true;
            return true;
        }

        @Override
        public boolean keyUp(int keycode) {
            if (keycode != Input.Keys.ESCAPE) return false;
            AssetManager.getInstance().dispose();
            game.setScreen(new MainMenuScreen(game, true));
            dispose();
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

        AssetManager assets = AssetManager.getInstance();
        if (Gdx.app.getType() == ApplicationType.WebGL) {
            assetPaths = Gdx.files.internal("assets.txt").readString("UTF-8").split("\\r?\\n");
        }
        assets.registerHudAssets();
        fullEnergy = assets.getRegion(AssetManager.HUD_ENERGY + 5);
        readyParry = assets.getRegion(AssetManager.HUD_COOLDOWN + 8);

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
        warmGameplayTextures();
        if (startRequested && nextAsset == assetPaths.length) {
            SoundManager.getInstance().stopBgm();
            game.setScreen(new GameScreen(game));
            dispose();
        }
    }

    private void warmGameplayTextures() {
        // Yield between uploads once this frame has spent its loading budget.
        long deadline = TimeUtils.millis() + 4;
        while (nextAsset < assetPaths.length) {
            String path = assetPaths[nextAsset++];
            if (!path.endsWith(".png")) continue;
            boolean player = path.startsWith("player/");
            boolean minion = path.startsWith("minion/") && !path.endsWith("-hit.png");
            boolean golem = path.startsWith("GolemPurple/")
                || (path.startsWith("Golem/") && !path.startsWith("Golem/HitFlash/"));
            if (player || minion || golem) {
                AssetManager.getInstance().loadTexture(path);
                if (TimeUtils.millis() >= deadline) return;
            }
        }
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

        float iconCenter = 192f;
        float energyHeight = 42f;
        float energyWidth = energyHeight * fullEnergy.getRegionWidth() / fullEnergy.getRegionHeight();
        batch.draw(fullEnergy, iconCenter - energyWidth / 2f, 186f, energyWidth, energyHeight);
        drawSectionTitle("PARRY ENERGY", 234f, 228f);
        font.getData().setScale(1f);
        font.setColor(0.88f, 0.92f, 0.98f, 1f);
        font.draw(batch, "Press F just before a pink-ringed shot hits. Each parry adds 20% energy.", 234f, 203f);
        font.draw(batch, "Five parries fill the dial beside HP. Press Q to spend it on a 3-second freeze.", 234f, 182f);

        float cooldownSize = 28f;
        batch.draw(readyParry, iconCenter - cooldownSize / 2f, 117f, cooldownSize, cooldownSize);
        drawSectionTitle("PARRY COOLDOWN", 234f, 149f);
        font.getData().setScale(1f);
        font.setColor(0.88f, 0.92f, 0.98f, 1f);
        font.draw(batch, "The small dial below energy refills after every attempt, even a miss.", 234f, 124f);
        font.draw(batch, "When it fills (1 second), you can press F again.", 234f, 103f);

        drawCentered(startRequested ? "Loading gameplay...   |   Esc - Back" : "Press any key to start   |   Esc - Back", WIDTH / 2f, 70f);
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
