package com.mrpororo.levels;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.mrpororo.objects.Platform;
import com.mrpororo.objects.enemies.SnowGolem;
import com.mrpororo.systems.EntityFactory;

public class BossLevel extends Level {

    private SnowTerrain terrain;

    private SnowGolem boss;

    @Override
    public void load() {
        resetLevel();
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
        terrain.render(batch);
        if (boss != null && boss.hasVisual()) boss.render(batch);
        batch.end();

        if (boss == null) return;

        renderer.begin(ShapeRenderer.ShapeType.Filled);
        if (!boss.hasVisual()) boss.render(renderer);

        // boss health bar (kanan atas)
        float ratio = (float) boss.getHealth() / boss.getMaxHealth();
        float barX = worldWidth - 20f - 400f, barY = worldHeight - 40f;
        renderer.setColor(0.15f, 0.15f, 0.15f, 1f);
        renderer.rect(barX - 2f, barY - 2f, 404f, 20f);
        renderer.setColor(0.8f, 0.15f, 0.15f, 1f);
        renderer.rect(barX, barY, 400f * ratio, 16f);
        renderer.end();
    }

    public SnowGolem getBoss() { return boss; }

    // kompatibel dengan versi lama
    public int getBossHealth() { return boss == null ? 0 : boss.getHealth(); }
    public void setBossHealth(int value) {
        if (boss != null && value < boss.getHealth()) boss.takeDamage(boss.getHealth() - value);
    }
}
