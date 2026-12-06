
package com.mrpororo.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.mrpororo.Main;
import com.mrpororo.systems.SoundManager;

public class MainMenuScreen implements Screen {

    private static final float WIDTH = 960f;
    private static final float HEIGHT = 540f;

    private final Main game;

    private final OrthographicCamera camera;
    private final FitViewport viewport;
    private final SpriteBatch batch;
    private final ShapeRenderer shapes;
    private final BitmapFont font;

    private Texture backgroundTexture;

    // Title animation
    private Texture[] titleTextures;
    private Animation<TextureRegion> titleAnimation;
    private float titleAnimationTime = 0f;

    private static final int TITLE_FRAME_COUNT = 6;
    private static final float TITLE_FRAME_DURATION = 0.13f;

    // Pororo spinning animation
    private Texture[] spinningTextures;
    private Animation<TextureRegion> spinningAnimation;
    private float spinningAnimationTime = 0f;

    private static final int SPINNING_FRAME_COUNT = 28;
    private static final float SPINNING_FRAME_DURATION = 0.17f;

    private static final float SPINNING_WIDTH = 220f;

    private float promptTimer = 0f;
    private boolean showPrompt = true;

    private boolean transitionRequested = false;

    // Input handler
    private final InputAdapter inputAdapter = new InputAdapter() {

        @Override
        public boolean keyDown(int keycode) {
            if (!transitionRequested) {
                transitionRequested = true;
            }
            return true;
        }

        @Override
        public boolean touchDown(
            int screenX, int screenY, int pointer, int button
        ) {
            if (!transitionRequested) {
                transitionRequested = true;
            }
            return true;
        }
    };

    // Snow particle
    private static class SnowParticle {
        float x, y, speed, size;

        SnowParticle(float x, float y, float speed, float size) {
            this.x = x;
            this.y = y;
            this.speed = speed;
            this.size = size;
        }
    }

    private final SnowParticle[] snow = new SnowParticle[65];

    public MainMenuScreen(Main game) {

        this.game = game;

        camera = new OrthographicCamera();
        viewport = new FitViewport(WIDTH, HEIGHT, camera);

        batch = new SpriteBatch();
        shapes = new ShapeRenderer();
        font = new BitmapFont();

        backgroundTexture = new Texture(
            Gdx.files.internal("MenuBG.png")
        );

        backgroundTexture.setFilter(
            Texture.TextureFilter.Nearest,
            Texture.TextureFilter.Nearest
        );

        loadTitleAnimation();
        loadSpinningAnimation();

        // Initialize snow particles
        for (int i = 0; i < snow.length; i++) {

            snow[i] = new SnowParticle(
                (float) Math.random() * WIDTH,
                (float) Math.random() * HEIGHT,
                15 + (float) Math.random() * 30,
                1.5f + (float) Math.random() * 2.5f
            );
        }
    }

    // Load title frames
    private void loadTitleAnimation() {

        titleTextures = new Texture[TITLE_FRAME_COUNT];

        Array<TextureRegion> frames = new Array<>();

        for (int i = 0; i < TITLE_FRAME_COUNT; i++) {

            String fileName = "title" + (i + 1) + ".png";

            titleTextures[i] = new Texture(
                Gdx.files.internal(fileName)
            );

            titleTextures[i].setFilter(
                Texture.TextureFilter.Linear,
                Texture.TextureFilter.Linear
            );

            frames.add(
                new TextureRegion(titleTextures[i])
            );
        }

        titleAnimation = new Animation<>(
            TITLE_FRAME_DURATION,
            frames
        );

        titleAnimation.setPlayMode(
            Animation.PlayMode.LOOP
        );
    }

    // Load Pororo spinning frames
    private void loadSpinningAnimation() {

        spinningTextures = new Texture[SPINNING_FRAME_COUNT];

        Array<TextureRegion> frames = new Array<>();

        for (int i = 0; i < SPINNING_FRAME_COUNT; i++) {

            String fileName =
                "menu/spinning" + (i + 1) + ".png";

            spinningTextures[i] = new Texture(
                Gdx.files.internal(fileName)
            );

            spinningTextures[i].setFilter(
                Texture.TextureFilter.Nearest,
                Texture.TextureFilter.Nearest
            );

            frames.add(
                new TextureRegion(spinningTextures[i])
            );
        }

        spinningAnimation = new Animation<>(
            SPINNING_FRAME_DURATION,
            frames
        );

        spinningAnimation.setPlayMode(
            Animation.PlayMode.LOOP
        );
    }


    @Override
    public void show() {
        Gdx.input.setInputProcessor(inputAdapter);
        SoundManager.getInstance().loadBgm("audio/bgm/mainmenu.mp3");
        SoundManager.getInstance().playBgm();
    }
    @Override
    public void render(float delta) {

        float dt = Math.min(delta, 1f / 30f);

        updateSnow(dt);

        // Update animations
        titleAnimationTime += dt;
        spinningAnimationTime += dt;

        // Transition to GameScreen
        if (transitionRequested) {
            game.setScreen(new HowToPlayScreen(game));
            return;
        }

        // Blinking prompt
        promptTimer += dt;

        if (promptTimer >= 0.5f) {
            showPrompt = !showPrompt;
            promptTimer = 0f;
        }

        Gdx.gl.glClearColor(0.035f, 0.075f, 0.19f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        viewport.apply();

        drawBackground();
        drawMainMenuText();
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
                particle.x = (float) Math.random() * WIDTH;
            }
        }
    }

    // Draw background and snow
    private void drawBackground() {

        batch.setProjectionMatrix(camera.combined);

        batch.begin();

        batch.draw(
            backgroundTexture,
            0,
            0,
            WIDTH,
            HEIGHT
        );

        batch.end();

        // Snow effect
        shapes.setProjectionMatrix(camera.combined);

        shapes.begin(ShapeRenderer.ShapeType.Filled);

        shapes.setColor(0.85f, 0.93f, 1f, 0.8f);

        for (SnowParticle particle : snow) {

            shapes.circle(
                particle.x,
                particle.y,
                particle.size
            );
        }

        shapes.end();
    }

    // Draw menu elements
    private void drawMainMenuText() {

        batch.setProjectionMatrix(camera.combined);

        batch.begin();

        // Animated game title
        TextureRegion currentTitleFrame =
            titleAnimation.getKeyFrame(titleAnimationTime);

        float titleWidth = 580f;

        float titleHeight =
            titleWidth
                * currentTitleFrame.getRegionHeight()
                / currentTitleFrame.getRegionWidth();

        float titleX = (WIDTH - titleWidth) / 2f;
        float titleY = 330f;

        batch.draw(
            currentTitleFrame,
            titleX,
            titleY,
            titleWidth,
            titleHeight
        );

        // Animated Pororo spinning
        TextureRegion currentSpinningFrame =
            spinningAnimation.getKeyFrame(spinningAnimationTime);

        float spinningWidth = SPINNING_WIDTH;

        float spinningHeight =
            spinningWidth
                * currentSpinningFrame.getRegionHeight()
                / currentSpinningFrame.getRegionWidth();

        // Center horizontally, lower position
        float spinningX =
            (WIDTH - spinningWidth) / 2f;

        float spinningY = 75f;

        batch.draw(
            currentSpinningFrame,
            spinningX,
            spinningY,
            spinningWidth,
            spinningHeight
        );

        // Press Any Key
        if (showPrompt) {

            font.getData().setScale(1.5f);
            font.setColor(0.85f, 0.95f, 1f, 1f);

            drawCentered(
                "PRESS ANY KEY TO START",
                WIDTH / 2f,
                75
            );
        }

        batch.end();
    }

    // Draw centered text
    private void drawCentered(
        String text, float centerX, float y
    ) {

        GlyphLayout layout = new GlyphLayout(font, text);

        font.draw(
            batch,
            layout,
            centerX - layout.width / 2f,
            y
        );
    }

    @Override
    public void resize(int width, int height) {
        viewport.update(width, height, true);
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

        if (titleTextures != null) {
            for (Texture texture : titleTextures) {
                if (texture != null) {
                    texture.dispose();
                }
            }
        }

        if (spinningTextures != null) {
            for (Texture texture : spinningTextures) {
                if (texture != null) {
                    texture.dispose();
                }
            }
        }

        batch.dispose();
        shapes.dispose();
        font.dispose();
    }
}
