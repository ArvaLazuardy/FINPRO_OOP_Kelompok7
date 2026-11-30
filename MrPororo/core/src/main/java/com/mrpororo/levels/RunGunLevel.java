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
import com.mrpororo.systems.AssetManager;
import com.mrpororo.systems.BulletManager;
import com.mrpororo.systems.EntityFactory;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class RunGunLevel extends Level {
    private static final float FINISH_X = 2420f;
    private static final float GROUND_TOP = 92f;
    private static final float LEDGE_THICKNESS = 25f;
    private static final float PATROL_WIDTH = 40f; // lebar PatrolEnemy, supaya tidak keluar ledge

    // Cloud
    private static final float CLOUD_Y = 330f;
    private static final float CLOUD_ENTER_OFFSET = 560f;
    private static final float CLOUD_SPAWN_INTERVAL = 7f;
    private static final int MAX_CLOUDS = 2;
    private static final float CLOUD_ZONE_START = 600f;

    private final List<Minion> minions = new ArrayList<>();
    private float cloudTimer;

    @Override
    public void load() {
        resetLevel();
        minions.clear();
        cloudTimer = 3f;
        worldWidth = 2600f;
        spawnX = 70f;
        spawnY = 145f;

        for (int x = 0; x < 2600; x += 260) {
            platforms.add(EntityFactory.createPlatform(x, 0f, 260f, GROUND_TOP, AssetManager.SNOW_GROUND));
        }
        addLedge(265, 190, 200);
        addLedge(590, 260, 185);
        addLedge(950, 180, 210);
        addLedge(1300, 265, 200);
        addLedge(1710, 195, 205);
        addLedge(2070, 260, 180);

        // Patrol di tanah
        addGroundPatrol(600f, 450f, 800f);
        addGroundPatrol(1150f, 1050f, 1250f);
        addGroundPatrol(1550f, 1450f, 1700f);
        addGroundPatrol(1950f, 1850f, 2150f);

        // Patrol di ledge (ledge 950,180,210 dan 1710,195,205)
        addLedgePatrol(950f, 180f, 210f);
        addLedgePatrol(1710f, 195f, 205f);
    }

    private void addLedge(float x, float y, float width) {
        platforms.add(EntityFactory.createPlatform(x, y, width, LEDGE_THICKNESS, AssetManager.SNOW_LEDGE));
    }

    private void addGroundPatrol(float x, float left, float right) {
        spawn(EntityFactory.createPatrolEnemy(x, GROUND_TOP, left, right));
    }

    private void addLedgePatrol(float ledgeX, float ledgeY, float ledgeWidth) {
        spawn(EntityFactory.createPatrolEnemy(
            ledgeX, ledgeY + LEDGE_THICKNESS,
            ledgeX, ledgeX + ledgeWidth - PATROL_WIDTH));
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

        checkFinish(player.getX());
    }

    private void updateCloudSpawner(float dt) {
        cloudTimer -= dt;
        if (cloudTimer > 0f) return;
        cloudTimer = CLOUD_SPAWN_INTERVAL;

        float px = player.getX();
        if (px <= CLOUD_ZONE_START || px >= FINISH_X - 200f) return;

        int clouds = 0;
        for (Minion m : minions) if (m instanceof CloudEnemy) clouds++;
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

        for (int i = 0; i < 7; i++) {
            String key = i % 2 == 0 ? AssetManager.SNOW_TREE_LEFT : AssetManager.SNOW_TREE_MIDDLE;
            if (assets.getRegion(key) != null) {
                batch.setColor(1f, 1f, 1f, 0.75f);
                batch.draw(assets.getRegion(key), i * 420f + 40f, 80f, 270f, 310f);
                batch.setColor(Color.WHITE);
            }
        }
        for (Platform p : platforms) p.render(batch);
        batch.end();

        renderer.begin(ShapeRenderer.ShapeType.Filled);
        renderer.setColor(Color.GOLD);
        renderer.rect(FINISH_X, GROUND_TOP, 8f, 175f);
        for (Minion m : minions) m.render(renderer); // placeholder rectangle
        renderer.end();
    }

    public void checkFinish(float playerX) {
        if (playerX >= FINISH_X) complete();
    }
}
