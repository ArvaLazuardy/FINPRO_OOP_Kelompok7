package com.mrpororo.levels;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;
import com.mrpororo.objects.Platform;
import com.mrpororo.objects.Player;
import com.mrpororo.objects.enemies.CloudEnemy;
import com.mrpororo.objects.enemies.Enemy;
import com.mrpororo.objects.enemies.Minion;
import com.mrpororo.objects.enemies.PatrolEnemy;
import com.mrpororo.systems.AssetManager;
import com.mrpororo.systems.BulletManager;
import com.mrpororo.systems.EntityFactory;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class RunGunLevel extends Level {
    private SnowTerrain terrain;
    private float finishX;
    private float finishY;

    private static final int[] TREE_COLUMNS = {4, 16, 26, 35, 46, 57, 67, 77};

    // Cloud
    private static final float CLOUD_Y = 365f;
    private static final float CLOUD_ENTER_OFFSET = 560f;
    private static final float CLOUD_SPAWN_INTERVAL = 7f;
    private static final int MAX_CLOUDS = 2;
    private static final float CLOUD_ZONE_START = 640f;

    private final List<Minion> minions = new ArrayList<>();
    private float cloudTimer;

    @Override
    public void load() {
        resetLevel();
        minions.clear();
        cloudTimer = 3f;
        terrain = new SnowTerrain(platforms);

        // Climb out of the starting grove to the first broken ridge.
        Platform start = terrain.ground(8, 64);
        terrain.ground(2, 96);
        terrain.ground(2, 128);
        addPatrol(terrain.ground(8, 160));
        terrain.gap(3);
        terrain.ground(5, 128);
        terrain.ground(2, 96);

        // The riverbed and the optional high route meet again at the second gap.
        addPatrol(terrain.ground(10, 64));
        terrain.ground(2, 96);
        terrain.ground(1, 128);
        terrain.ground(6, 160);
        terrain.gap(4);
        addPatrol(terrain.ground(8, 128));
        terrain.ground(2, 96);
        terrain.ground(5, 64);

        terrain.ground(2, 96);
        terrain.ground(2, 128);
        Platform finish = terrain.ground(10, 160);
        addPatrol(finish);

        terrain.ledge(24, 4, 240);
        addPatrol(terrain.ledge(31, 5, 260));
        terrain.ledge(38, 4, 222);
        terrain.prepareTiles();

        worldWidth = terrain.width();
        spawnX = start.getX() + 48f;
        spawnY = start.getSurfaceY();
        finishX = finish.getX() + finish.getWidth() - 2 * SnowTerrain.TILE;
        finishY = finish.getSurfaceY();
    }

    private void addPatrol(Platform p) {
        float left = p.getX() + 8f;
        float right = p.getX() + p.getWidth() - PatrolEnemy.WIDTH - 8f;
        spawn(EntityFactory.createPatrolEnemy((left + right) / 2f, p.getSurfaceY(), left, right));
    }

    /** Satu pintu masuk untuk menambah minion: langsung di-bind kalau dependency sudah ada. */
    private void spawn(Minion m) {
        if (player != null && bulletManager != null) {
            m.bind(bulletManager, player, worldWidth, worldHeight);
        }
        minions.add(m);
    }

    /** Dipanggil GameScreen tiap frame, jadi aman saat Player di-respawn (objek baru). */
    @Override
    public void bind(BulletManager bulletManager, Player player) {
        super.bind(bulletManager, player);
        for (Minion m : minions) m.bind(bulletManager, player, worldWidth, worldHeight);
    }

    @Override
    protected void updateLevel(float delta) {
        if (player == null || bulletManager == null) return;

        // enemyDelta == 0 saat Time Freeze: minion dan spawner cloud ikut berhenti
        if (enemyDelta > 0f) {
            for (Minion m : minions) m.update(enemyDelta);
            updateCloudSpawner(enemyDelta);
        }
        minions.removeIf(Minion::isDestroyed);
    }

    private void updateCloudSpawner(float dt) {
        cloudTimer -= dt;
        if (cloudTimer > 0f) return;
        cloudTimer = CLOUD_SPAWN_INTERVAL;

        float px = player.getX();
        if (px <= CLOUD_ZONE_START || px >= finishX - 200f) return;

        int clouds = 0;
        for (Minion m : minions) if (m instanceof CloudEnemy && !m.isDead()) clouds++;
        if (clouds >= MAX_CLOUDS) return;

        boolean fromRight = MathUtils.randomBoolean();
        float sx = px + (fromRight ? CLOUD_ENTER_OFFSET : -CLOUD_ENTER_OFFSET);
        sx = MathUtils.clamp(sx, -100f, worldWidth + 100f);
        spawn(EntityFactory.createCloudEnemy(sx, CLOUD_Y));
    }

    @Override
    public List<? extends Enemy> getEnemies() {
        return Collections.unmodifiableList(minions);
    }

    @Override
    public Color getBackgroundColor() { return new Color(0.54f, 0.77f, 0.94f, 1f); }

    @Override
    public void render(SpriteBatch batch, ShapeRenderer renderer) {
        AssetManager assets = AssetManager.getInstance();
        batch.begin();

        for (int i = 0; i < TREE_COLUMNS.length; i++) {
            String key = i % 2 == 0 ? AssetManager.SNOW_TREE_LEFT : AssetManager.SNOW_TREE_MIDDLE;
            float center = TREE_COLUMNS[i] * SnowTerrain.TILE;
            float ground = terrain.groundAt(center);
            if (!Float.isNaN(ground) && assets.getRegion(key) != null) {
                batch.setColor(1f, 1f, 1f, 0.75f);
                batch.draw(assets.getRegion(key), center - 135f, ground - 12f, 270f, 310f);
                batch.setColor(Color.WHITE);
            }
        }
        terrain.render(batch);
        for (Minion m : minions) {
            if (m.getAnimation() != null || m.getSprite() != null) m.render(batch);
        }
        batch.end();

        renderer.begin(ShapeRenderer.ShapeType.Filled);
        renderer.setColor(Color.GOLD);
        renderer.rect(finishX, finishY, 8f, 175f);
        for (Minion m : minions) {
            if (m.getAnimation() == null && m.getSprite() == null) m.render(renderer);
        }
        renderer.end();
    }

    public void checkFinish(float playerX) {
        if (playerX >= finishX) complete();
    }
}
