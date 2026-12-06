package com.mrpororo.levels;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.mrpororo.objects.Platform;
import com.mrpororo.objects.enemies.SnowGolem;
import com.mrpororo.systems.AssetManager;
import com.mrpororo.systems.EntityFactory;

public class BossLevel extends Level {

    private static final String BACKGROUND_PATH = "finalBossBG.png";

    private SnowTerrain terrain;
    private Texture backgroundTexture;

    private SnowGolem boss;

    @Override
    public void load() {
        resetLevel();
        backgroundTexture = AssetManager.getInstance().loadTexture(BACKGROUND_PATH);
        terrain = new SnowTerrain(platforms);
        // Tread boundaries line up with the 96-unit floor-spike lanes.
        Platform start = terrain.ground(6, 96);
        terrain.ground(3, 80);
        terrain.ground(9, 64);
        terrain.ground(3, 80);
        Platform shelf = terrain.ground(9, 96);
        terrain.ledge(12, 4, 184);
        terrain.prepareTiles();

        worldWidth = terrain.width();
        spawnX = 64f;
        spawnY = start.getSurfaceY();
        boss = EntityFactory.createBoss(shelf.getX() + 48f, shelf.getSurfaceY() -12f);
        boss.setGroundSurface(terrain::groundAt);
    }

    @Override
    public Color getBackgroundColor() { return new Color(0.24f, 0.38f, 0.59f, 1f); }

    @Override
    protected void updateLevel(float delta) {
        if (boss == null) return;

        if (boss.isDead()) {
            boss.updateDeathAnimation(delta);
            if (boss.isDeathAnimationFinished()) complete();
        } else if (enemyDelta > 0f) {
            boss.update(enemyDelta);
        }
    }

    @Override
    public void render(SpriteBatch batch, ShapeRenderer renderer) {
        batch.begin();
        if (backgroundTexture != null) {
            batch.draw(backgroundTexture, 0f, 0f, worldWidth, worldHeight);
        }
        terrain.render(batch);
        if (boss != null && boss.hasVisual()) boss.render(batch);
        batch.end();

        // Fallback rectangle only if the boss has no sprite
        if (boss != null && !boss.hasVisual()) {
            renderer.begin(ShapeRenderer.ShapeType.Filled);
            boss.render(renderer);
            renderer.end();
        }
    }

    public SnowGolem getBoss() { return boss; }

    // kompatibel dengan versi lama
    public int getBossHealth() { return boss == null ? 0 : boss.getHealth(); }
    public void setBossHealth(int value) {
        if (boss != null && value < boss.getHealth()) boss.takeDamage(boss.getHealth() - value);
    }
}
