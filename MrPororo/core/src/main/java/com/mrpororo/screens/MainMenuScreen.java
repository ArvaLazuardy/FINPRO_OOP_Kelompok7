
package com.mrpororo.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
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
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.IntSet;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.mrpororo.Main;
import com.mrpororo.systems.SoundManager;
import com.mrpororo.ui.LeaderboardPanel;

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

    private enum MenuState { TITLE, OPTIONS, LEADERBOARD }

    private static final String[] OPTIONS = {"PLAY GAME", "LEADERBOARD"};
    private final Rectangle[] optionBounds = {
        new Rectangle((WIDTH - 284f) / 2f, 65f, 284f, 40f),
        new Rectangle((WIDTH - 284f) / 2f, 15f, 284f, 40f)
    };
    private final Rectangle backBounds = new Rectangle(794f, 18f, 132f, 40f);
    private final Vector2 pointerPosition = new Vector2();
    private final GlyphLayout labelLayout = new GlyphLayout();
    private final IntSet heldKeys = new IntSet();
    private MenuState state;
    private LeaderboardPanel leaderboard;
    private int selectedOption;
    private int confirmKey = -1;
    private boolean backHovered;

    // Input handler
    private final InputAdapter inputAdapter = new InputAdapter() {

        @Override
        public boolean keyDown(int keycode) {
            if (!heldKeys.add(keycode)) return true;
            if (state == MenuState.TITLE) {
                showOptions();
            } else if (state == MenuState.LEADERBOARD) {
                if (keycode == Input.Keys.ESCAPE) closeLeaderboard();
            } else {
                switch (keycode) {
                    case Input.Keys.W, Input.Keys.UP ->
                        selectedOption = (selectedOption + OPTIONS.length - 1) % OPTIONS.length;
                    case Input.Keys.S, Input.Keys.DOWN ->
                        selectedOption = (selectedOption + 1) % OPTIONS.length;
                    case Input.Keys.ENTER, Input.Keys.SPACE -> confirmKey = keycode;
                    case Input.Keys.ESCAPE -> {
                        state = MenuState.TITLE;
                        confirmKey = -1;
                        showPrompt = true;
                        promptTimer = 0f;
                    }
                }
            }
            return true;
        }

        @Override
        public boolean keyUp(int keycode) {
            heldKeys.remove(keycode);
            // Finish the confirm gesture before giving the tutorial its input.
            if (state == MenuState.OPTIONS && keycode == confirmKey) {
                confirmKey = -1;
                activateOption();
            }
            return true;
        }

        @Override
        public boolean mouseMoved(int screenX, int screenY) {
            viewport.unproject(pointerPosition.set(screenX, screenY));
            if (state == MenuState.LEADERBOARD) {
                backHovered = backBounds.contains(pointerPosition);
            } else if (state == MenuState.OPTIONS) {
                int option = optionAtPointer();
                if (option >= 0) selectedOption = option;
            }
            return true;
        }

        @Override
        public boolean touchDown(
            int screenX, int screenY, int pointer, int button
        ) {
            if (pointer != 0 || button != Input.Buttons.LEFT) return false;
            viewport.unproject(pointerPosition.set(screenX, screenY));
            if (state == MenuState.TITLE) {
                showOptions();
            } else if (state == MenuState.LEADERBOARD) {
                if (backBounds.contains(pointerPosition)) closeLeaderboard();
            } else {
                int option = optionAtPointer();
                if (option >= 0) {
                    selectedOption = option;
                    activateOption();
                }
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
        this(game, false);
    }

    MainMenuScreen(Main game, boolean returningFromTutorial) {
        this.game = game;
        state = returningFromTutorial ? MenuState.OPTIONS : MenuState.TITLE;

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
        if (state == MenuState.TITLE) {
            SoundManager.getInstance().loadBgm("audio/bgm/mainmenu.mp3");
        }
        SoundManager.getInstance().playBgm();
    }

    private void showOptions() {
        selectedOption = 0;
        state = MenuState.OPTIONS;
    }

    private int optionAtPointer() {
        for (int i = 0; i < optionBounds.length; i++) {
            if (optionBounds[i].contains(pointerPosition)) return i;
        }
        return -1;
    }

    private void activateOption() {
        confirmKey = -1;
        if (selectedOption == 0) {
            game.setScreen(new HowToPlayScreen(game));
            dispose();
        } else {
            if (leaderboard == null) {
                leaderboard = new LeaderboardPanel();
                leaderboard.resize(Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
            }
            state = MenuState.LEADERBOARD;
            backHovered = false;
            leaderboard.openFromMenu();
        }
    }

    private void closeLeaderboard() {
        leaderboard.close();
        state = MenuState.OPTIONS;
    }

    @Override
    public void render(float delta) {

        float dt = Math.min(delta, 1f / 30f);

        updateSnow(dt);

        // Update animations
        titleAnimationTime += dt;
        spinningAnimationTime += dt;

        if (state == MenuState.LEADERBOARD) {
            leaderboard.render();
            viewport.apply();
            drawButton(backBounds, "BACK", backHovered);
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
        if (state == MenuState.OPTIONS) {
            for (int i = 0; i < OPTIONS.length; i++) {
                drawButton(optionBounds[i], OPTIONS[i], i == selectedOption);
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

        float spinningY = state == MenuState.OPTIONS ? 110f : 75f;

        batch.draw(
            currentSpinningFrame,
            spinningX,
            spinningY,
            spinningWidth,
            spinningHeight
        );

        // Press Any Key
        if (state == MenuState.TITLE && showPrompt) {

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

    private void drawButton(Rectangle bounds, String label, boolean highlighted) {
        shapes.setProjectionMatrix(camera.combined);
        shapes.begin(ShapeRenderer.ShapeType.Filled);
        if (highlighted) shapes.setColor(0.68f, 0.91f, 1f, 1f);
        else shapes.setColor(0.32f, 0.50f, 0.65f, 1f);
        shapes.rect(bounds.x, bounds.y, bounds.width, bounds.height);
        float border = highlighted ? 3f : 1f;
        if (highlighted) shapes.setColor(0.12f, 0.32f, 0.47f, 1f);
        else shapes.setColor(0.05f, 0.13f, 0.22f, 1f);
        shapes.rect(bounds.x + border, bounds.y + border,
            bounds.width - 2f * border, bounds.height - 2f * border);
        shapes.end();

        batch.setProjectionMatrix(camera.combined);
        batch.begin();
        font.setColor(Color.WHITE);
        font.getData().setScale(1.5f);
        drawCentered(label, bounds.x + bounds.width / 2f,
            bounds.y + (bounds.height + font.getCapHeight()) / 2f);
        batch.end();
    }

    // Draw centered text
    private void drawCentered(
        String text, float centerX, float y
    ) {

        labelLayout.setText(font, text);

        font.draw(
            batch,
            labelLayout,
            centerX - labelLayout.width / 2f,
            y
        );
    }

    @Override
    public void resize(int width, int height) {
        viewport.update(width, height, true);
        if (leaderboard != null) leaderboard.resize(width, height);
    }

    @Override
    public void pause() {
        heldKeys.clear();
        confirmKey = -1;
    }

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
        if (leaderboard != null) leaderboard.dispose();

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
