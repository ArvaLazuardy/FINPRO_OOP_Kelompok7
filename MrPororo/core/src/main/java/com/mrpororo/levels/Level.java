package com.mrpororo.levels;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.mrpororo.objects.Platform;
import com.mrpororo.objects.Player;
import com.mrpororo.objects.enemies.SnowGolem;
import com.mrpororo.objects.enemies.Enemy;
import com.mrpororo.systems.BulletManager;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public abstract class Level {
    protected final List<Platform> platforms = new ArrayList<>();
    protected boolean isCompleted;
    protected boolean isPaused;
    protected float elapsedTime;
    protected float worldWidth = 960f;
    protected float worldHeight = 540f;
    protected float spawnX = 65f;
    protected float spawnY = 140f;

    protected float enemyDelta;
    protected BulletManager bulletManager;
    protected Player player;

    public void bind(BulletManager bulletManager, Player player) {
        this.bulletManager = bulletManager;
        this.player = player;
    }

    public abstract void load();
    protected void resetLevel() {
        platforms.clear();
        elapsedTime = 0f;
        isCompleted = false;
        isPaused = false;
    }

    public void update(float delta) {
        if (!isPaused && !isCompleted) {
            elapsedTime += delta;
            updateLevel(delta);
        }
    }
    public void updateHitFlashes(float gameplayDelta) {
        if (!isPaused) for (Enemy enemy : getEnemies()) enemy.updateHitFlash(gameplayDelta);
    }

    protected void updateLevel(float delta) {}

    public abstract Color getBackgroundColor();
    public abstract void render(SpriteBatch batch, ShapeRenderer renderer);

    public List<Platform> getPlatforms() { return Collections.unmodifiableList(platforms); }
    public float getWorldWidth() { return worldWidth; }
    public float getWorldHeight() { return worldHeight; }
    public float getSpawnX() { return spawnX; }
    public float getSpawnY() { return spawnY; }
    public float getElapsedTime() { return elapsedTime; }
    public boolean isCompleted() { return isCompleted; }
    public void complete() { isCompleted = true; }
    public void pause() { isPaused = true; }
    public void resume() { isPaused = false; }
    public void dispose() {}

    public void setEnemyDelta(float enemyDelta) { this.enemyDelta = enemyDelta; }
    public SnowGolem getBoss() { return null; } // di-override TestLevel & BossLevel

    /** Boss/Test already expose their boss. RunGunLevel can override this for minions later. */
    public List<? extends Enemy> getEnemies() {
        SnowGolem boss = getBoss();
        return boss == null ? Collections.emptyList() : Collections.singletonList(boss);
    }
}
