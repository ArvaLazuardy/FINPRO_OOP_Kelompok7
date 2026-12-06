package com.mrpororo.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.mrpororo.Main;
import com.mrpororo.levels.Level;
import com.mrpororo.levels.BossLevel;
import com.mrpororo.levels.RunGunLevel;
import com.mrpororo.objects.Player;
import com.mrpororo.objects.bullets.Bullet;
import com.mrpororo.systems.*;
import com.mrpororo.ui.FreezeOverlayRenderer;
import com.mrpororo.ui.GameHUD;
import com.mrpororo.ui.LeaderboardPanel;
import com.mrpororo.objects.enemies.SnowGolem;
import com.mrpororo.ui.GameOverOverlay;
import com.mrpororo.ui.PauseOverlay;


public class GameScreen implements Screen {

    private static final float VIEW_WIDTH = 960f;
    private static final float VIEW_HEIGHT = 540f;

    // Game over
    private final GameOverOverlay gameOver;

    private final Main game;

    private final OrthographicCamera camera;
    private final FitViewport viewport;
    private final SpriteBatch batch;
    private final ShapeRenderer shapeRenderer;
    private final ParrySystem parrySystem;
    private final TimeManager timeManager;
    private final BulletManager bulletManager;
    private final CollisionReferee collisionReferee;

    private final PauseOverlay pauseOverlay = new PauseOverlay();
    private boolean userPaused;



    private final LevelManager levelManager;
    private Player player;

    private final RunTimer runTimer = new RunTimer();
    private final LeaderboardPanel leaderboardPanel = new LeaderboardPanel();
    private boolean rankedRun;
    private boolean paused;

    private final GameHUD hud;
    private final FreezeOverlayRenderer freezeOverlay;

    private float dummyShootTimer;
    private float playerShootTimer;

    private String parryStartKey = AssetManager.PARRY_START;
    private String parrySuccessKey = AssetManager.PARRY_SUCCESS_V2;
    private float parryAnimationTime = 0f;
    private float parrySuccessTime = 0f;
    private boolean parrySuccessPlaying = false;

    public GameScreen(Main game) {
        this.game = game;

        camera = new OrthographicCamera();
        viewport = new FitViewport(VIEW_WIDTH, VIEW_HEIGHT, camera);
        batch = new SpriteBatch();
        shapeRenderer = new ShapeRenderer();

        AssetManager.getInstance().init(); // daftarkan region tileset sebelum level dibuat
        gameOver = new GameOverOverlay();
        SoundManager.getInstance().init();

        parrySystem = new ParrySystem();
        timeManager = new TimeManager();
        bulletManager = new BulletManager();
        collisionReferee = new CollisionReferee();

        levelManager = new LevelManager();
        hud = new GameHUD(VIEW_WIDTH, VIEW_HEIGHT);
        freezeOverlay = new FreezeOverlayRenderer(VIEW_WIDTH, VIEW_HEIGHT);
    }

    @Override
    public void show() {
        // Keep practice as the development default; use startRankedRun() here for release.
        startRankedRun();
    }

    private void startRankedRun() {
        leaderboardPanel.close();
        loadLevel(LevelManager.LevelType.RUN_GUN);
        runTimer.start();
        rankedRun = true;
    }

    private void loadPracticeLevel(LevelManager.LevelType type) {
        runTimer.stop();
        rankedRun = false;
        loadLevel(type);
    }

    private void loadLevel(LevelManager.LevelType type) {
        levelManager.load(type);
        resetLevelState();
        parrySystem.reset();
        parryAnimationTime = 0f;
        parrySuccessTime = 0f;
        parrySuccessPlaying = false;
        respawnPlayer();
    }

    private void resetLevelState() {

        // GAME OVER FADE
        SoundManager sm = SoundManager.getInstance();
        if (levelManager.getCurrentType() == LevelManager.LevelType.BOSS) {
            sm.loadBgm("audio/bgm/boss.mp3", 0.4f); // volume to taste
            sm.playBgm();
        } else {
            sm.stopBgm();
        }

        gameOver.reset(); // gameover
        freezeOverlay.reset();
        stopAbilityEffects();
        bulletManager.clear();
        collisionReferee.reset();
    }

    private void stopAbilityEffects() {
        SoundManager.getInstance().stopEnemyAudio();
        SoundManager.getInstance().stopParry();
        if (timeManager.isFrozen()) SoundManager.getInstance().stopFreezeAudio();
        timeManager.reset();
    }

    private void respawnPlayer() {
        Level level = levelManager.getCurrentLevel();
        player = EntityFactory.createPlayer(level.getSpawnX(), level.getSpawnY());
        player.setWorldWidth(level.getWorldWidth());
        player.setGravity(1500f);
        player.setJumpForce(710f); // supaya bisa mencapai ledge
        updateCamera();
    }

    @Override
    public void render(float delta) {
        if (paused) return;
        if (userPaused) {
            updatePauseMenu();
            return;
        }
        SoundManager.getInstance().update(delta);
        if (leaderboardPanel.isOpen()) {
            if (leaderboardPanel.canLeave() && Gdx.input.isKeyJustPressed(Input.Keys.R)) {
                startRankedRun();
                renderWorld(delta);
                return;
            } else {
                leaderboardPanel.render();
                return;
            }
        }
        float dt = Math.max(0f, Math.min(delta, 1f / 30f));
        handleDebugKeys();
        if (leaderboardPanel.isOpen()) {
            leaderboardPanel.render();
            return;
        }
        Level level = levelManager.getCurrentLevel();

        player.updateBodyAnimations(dt);
        player.updateHitFlash(dt);
        level.updateHitFlashes(dt);


        //Updated to game over
        if (player.isDestroyed() || level.isCompleted()) {
            if (player.isDestroyed()) {
                player.updateDeathAnimation(dt);
                if (gameOver.update(dt)) {
                    returnToMainMenu();
                    return;
                }
            }
            renderWorld(delta);
            return;
        }

        // The boss is no longer a collision target; let the death animation
        // finish safely before marking the final level complete.
        if (level instanceof BossLevel && level.getBoss() != null && level.getBoss().isDead()) {
            level.update(dt);
            if (level.isCompleted()) {
                leaderboardPanel.open(rankedRun ? runTimer : null);
                leaderboardPanel.render();
            } else {
                renderWorld(delta);
            }
            return;
        }

        // Pause related
        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            setUserPaused(true);
            renderWorld(0f);
            pauseOverlay.render(batch, shapeRenderer);
            return;
        }


        boolean wasParrying = parrySystem.isParryActive();
        parrySystem.update(dt);
        collisionReferee.update(dt);

        if (parrySystem.isParryActive()) parryAnimationTime += dt;
        if (parrySuccessPlaying) {
            parrySuccessTime += dt;
            Animation<TextureRegion> successAnim = AssetManager.getInstance().getAnimation(parrySuccessKey);
            if (successAnim == null || successAnim.isAnimationFinished(parrySuccessTime)) {
                parrySuccessPlaying = false;
            }
        }

        if (Gdx.input.isKeyJustPressed(Input.Keys.F) && parrySystem.beginParry()) {
            player.startParryAnimation();
            parryAnimationTime = 0f;
            parrySuccessPlaying = false;
            SoundManager.getInstance().startParry();
        }

        if (Gdx.input.isKeyJustPressed(Input.Keys.Q) && parrySystem.isMeterFull() && timeManager.activateFreeze()) {
            parrySystem.consumeFullMeter();
            runTimer.registerFreeze();
            SoundManager.getInstance().setEnemyAudioPaused(true);
            SoundManager.getInstance().startFreezeAudio();
        }

        boolean frozenThisFrame = timeManager.isFrozen();
        // Count real frame time, excluding at most the remaining freeze duration.
        runTimer.update(delta, timeManager.getRemainingTime());
        float enemyDelta = timeManager.getEnemyDelta(dt);

        // NOTICE ME SENPAI!
        // DUMMY INI GW NONAKTIFIN DULU YH BUAT TEST ATTACK PATTERN.
        // TEMPORARY BULLET TESTING
        /*
        if (levelManager.getCurrentType() == LevelManager.LevelType.TEST) {
            dummyShootTimer -= enemyDelta;
            if (dummyShootTimer <= 0f) {
                bulletManager.spawnEnemyBullet(850f, 117f, -190f, 0f, 10, true);
                dummyShootTimer = 2f;
            }
        }
        */


        //  UPDATE!
        SnowGolem boss = level.getBoss();
        if (boss != null) boss.bind(bulletManager, player, level.getWorldWidth(), level.getWorldHeight());
        level.bind(bulletManager, player); // biar level bisa spawn minion, boss bisa spawn bullet, dll
        level.setEnemyDelta(Math.min(enemyDelta, 1f / 30f));
        level.update(dt);
        player.update(dt, level.getPlatforms(), bulletManager);
        bulletManager.update(dt, enemyDelta, level.getWorldWidth(), level.getWorldHeight());
        if (collisionReferee.resolveParries(player.getParryHitbox(), bulletManager.getActiveEnemyBullets(), parrySystem)) {
            runTimer.registerParry();
            parryAnimationTime = 0f;
            parrySuccessTime = 0f;
            parrySuccessPlaying = true;
            SoundManager.getInstance().successfulParry();
        }

        collisionReferee.resolvePlayerHits(player, bulletManager.getActiveEnemyBullets());
        if (!player.isDestroyed()) {
            // Includes SnowGolem and, later, every minion returned by Level.getEnemies().
            collisionReferee.resolveEnemyHits(bulletManager.getActivePlayerBullets(), level.getEnemies());
            collisionReferee.resolveEnemyContact(player, level.getEnemies());
        }
        bulletManager.cleanup(level.getWorldWidth(), level.getWorldHeight());

        timeManager.update(Math.max(0f, delta));
        if (frozenThisFrame && !timeManager.isFrozen()) {
            SoundManager.getInstance().stopFreezeAudio();
            if (!player.isDestroyed() && (boss == null || !boss.isDead())) {
                SoundManager.getInstance().setEnemyAudioPaused(false);
            }
        }

        if (player.isDestroyed()) {
            runTimer.stop();
            stopAbilityEffects();
            SoundManager.getInstance().fadeOutBgm(1.5f); // <- new
            parrySuccessPlaying = false;
            renderWorld(delta);
            return;
        }

        if (!player.isDestroyed() && player.getY() < -200f) {
            respawnPlayer();
            collisionReferee.reset();
        } // jatuh keluar dunia

        if (level instanceof RunGunLevel) {
            ((RunGunLevel) level).checkFinish(player.getX());
        }
        // Finish scoring at impact; BossLevel completes after the collapse.
        if (level instanceof BossLevel && boss != null && boss.isDead()) {
            runTimer.stop();
            stopAbilityEffects();
            parrySystem.reset();
            parrySuccessPlaying = false;
            bulletManager.clear();
        }

        if (level.isCompleted()) {
            LevelManager.LevelType before = levelManager.getCurrentType();
            levelManager.nextLevel();
            level = levelManager.getCurrentLevel();
            if (levelManager.getCurrentType() != before) {
                resetLevelState();
                player.enterLevel(level.getSpawnX(), level.getSpawnY(), level.getWorldWidth());
            }
        }

        updateCamera();

        // Render
        renderWorld(delta);
    }

    // PAUSEz
    private void updatePauseMenu() {
        PauseOverlay.Action action = pauseOverlay.update();
        if (action == PauseOverlay.Action.MAIN_MENU) {
            returnToMainMenu();
            return;
        }
        if (action == PauseOverlay.Action.RESUME) setUserPaused(false);

        renderWorld(0f); // delta 0 keeps the freeze overlay animation still
        if (userPaused) pauseOverlay.render(batch, shapeRenderer);
    }

    private void setUserPaused(boolean value) {
        if (userPaused == value) return;
        userPaused = value;
        SoundManager sm = SoundManager.getInstance();
        sm.setPaused(value);
        if (value) {
            pauseOverlay.reset();
            sm.setEnemyAudioPaused(true);
        } else if (!timeManager.isFrozen()) {
            // If Time Freeze is active, enemy audio stays paused until the freeze ends.
            sm.setEnemyAudioPaused(false);
        }
    }

    // RETURN MAIN MENU FOR GAME OVER
    private void returnToMainMenu() {
        game.setScreen(new MainMenuScreen(game));
        dispose(); // setScreen() doesn't dispose the old screen, so free it here
    }

    /** Kamera mengikuti player secara horizontal, dibatasi lebar dunia level. */
    private void updateCamera() {
        float worldWidth = levelManager.getCurrentLevel().getWorldWidth();
        float half = VIEW_WIDTH / 2f;
        float targetX = player.getX() + player.getWidth() / 2f;

        camera.position.x = worldWidth <= VIEW_WIDTH ? half : MathUtils.clamp(targetX, half, worldWidth - half);
        camera.position.y = VIEW_HEIGHT / 2f;
        camera.update();
    }

    private void renderWorld(float delta) {
        Level level = levelManager.getCurrentLevel();
        Color bg = level.getBackgroundColor();
        Gdx.gl.glClearColor(bg.r, bg.g, bg.b, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        viewport.apply();
        batch.setProjectionMatrix(camera.combined);
        shapeRenderer.setProjectionMatrix(camera.combined);

        level.render(batch, shapeRenderer); // level mengurus begin/end sendiri

        batch.begin();
        for (Bullet bullet : bulletManager.getActiveEnemyBullets()) bullet.renderParryAura(batch);
        batch.end();

        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        if (!player.hasVisual()) player.render(shapeRenderer);

        for (Bullet bullet : bulletManager.getActiveEnemyBullets()) {
            if (bullet.isDestroyed() || bullet.hasEnemyVisual()) continue;
            shapeRenderer.setColor(bullet.getColor());
            shapeRenderer.rect(bullet.getX(), bullet.getY(), bullet.getWidth(), bullet.getHeight());
        }

        boolean hasBulletSprite = AssetManager.getInstance().getRegion(AssetManager.PLAYER_BULLET) != null;
        if (!hasBulletSprite) {
            for (Bullet bullet : bulletManager.getActivePlayerBullets()) {
                if (!bullet.isDestroyed()) bullet.render(shapeRenderer);
            }
        }

        shapeRenderer.end();

        batch.begin();
        player.render(batch);
        for (Bullet bullet : bulletManager.getActiveEnemyBullets()) {
            if (!bullet.isDestroyed() && bullet.hasEnemyVisual()) bullet.render(batch);
        }
        if (hasBulletSprite) {
            for (Bullet bullet : bulletManager.getActivePlayerBullets()) {
                if (!bullet.isDestroyed()) bullet.render(batch);
            }
        }
        batch.end();
        renderParrySprite();

        freezeOverlay.render(batch, shapeRenderer, timeManager.isFrozen(), delta);
        hud.render(batch, player, parrySystem);
        if (rankedRun) leaderboardPanel.renderTimer(runTimer, timeManager.isFrozen());
        gameOver.render(batch, shapeRenderer);
    }

    private void renderParrySprite() {
        boolean startActive = parrySystem.isParryActive();
        if (!parrySuccessPlaying && !startActive) return;

        Rectangle hitbox = player.getParryHitbox();
        String key = parrySuccessPlaying ? parrySuccessKey : parryStartKey;
        float elapsed = parrySuccessPlaying ? parrySuccessTime : parryAnimationTime;
        Animation<TextureRegion> anim = AssetManager.getInstance().getAnimation(key);
        if (anim == null) return;

        TextureRegion frame = anim.getKeyFrame(elapsed, false);
        // Center the visual around the full body. Collision remains unchanged.
        float visualSize = Math.max(hitbox.width, hitbox.height) * 1.15f;
        float scale = visualSize / Math.max(frame.getRegionWidth(), frame.getRegionHeight());
        float drawWidth = frame.getRegionWidth() * scale;
        float drawHeight = frame.getRegionHeight() * scale;
        float drawX = hitbox.x + (hitbox.width - drawWidth) / 2f;
        float drawY = hitbox.y + (hitbox.height - drawHeight) / 2f;

        batch.begin();
        batch.draw(frame, drawX, drawY, drawWidth, drawHeight);
        batch.end();
    }

    private void handleDebugKeys() {
        if (Gdx.input.isKeyJustPressed(Input.Keys.N)) { startRankedRun(); return; }
//        if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_1)) { loadPracticeLevel(LevelManager.LevelType.TEST); return; }
//        if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_2)) { loadPracticeLevel(LevelManager.LevelType.RUN_GUN); return; }
//        if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_3)) { loadPracticeLevel(LevelManager.LevelType.BOSS); return; }
        if (Gdx.input.isKeyJustPressed(Input.Keys.R)) {
            if (rankedRun) startRankedRun();
            else loadPracticeLevel(levelManager.getCurrentType());
            return;
        }
        if (!rankedRun && Gdx.input.isKeyJustPressed(Input.Keys.L)) {
            stopAbilityEffects();
            leaderboardPanel.open(null);
        }
    }

    @Override
    public void resize(int width, int height) {
        viewport.update(width, height, true);
        pauseOverlay.resize(width, height);
        leaderboardPanel.resize(width, height);
        updateCamera();
    }

    @Override public void pause()  { paused = true; levelManager.getCurrentLevel().pause(); }
    @Override public void resume() { paused = false; levelManager.getCurrentLevel().resume(); }
    @Override public void hide() {
        freezeOverlay.reset();
        SoundManager.getInstance().stopEnemyAudio();
    }

    @Override
    public void dispose() {
        stopAbilityEffects();
        levelManager.dispose();
        pauseOverlay.dispose();
        leaderboardPanel.dispose();
        hud.dispose();
        freezeOverlay.reset();
        batch.dispose();
        shapeRenderer.dispose();
        AssetManager.getInstance().dispose();
    }
}
