package com.mrpororo.systems;

import com.mrpororo.objects.Player;
import com.mrpororo.objects.Platform;
import com.mrpororo.objects.bullets.Bullet;
import com.mrpororo.objects.bullets.BulletType;
import com.mrpororo.objects.enemies.CloudEnemy;
import com.mrpororo.objects.enemies.PatrolEnemy;
import com.mrpororo.objects.enemies.SnowGolem;
import com.badlogic.gdx.graphics.Color;
public final class EntityFactory {
    private EntityFactory() {}

    /** Satu pintu untuk peluru musuh non-boss. Boss pun bisa pindah ke sini nanti. */
    public static final float ENEMY_PARRY_CHANCE = 0.25f;
    private static final Color ENEMY_BULLET_COLOR = new Color(0.55f, 0.9f, 1f, 1f);
    private static final Color PARRY_BULLET_COLOR = Color.PINK;


    public static Player createPlayer(float x, float y) {
        return new Player(x, y); // no player sprite for now
    }

    public static SnowGolem createBoss(float x, float y) {
        return new SnowGolem(x, y);
    }

    public static PatrolEnemy createPatrolEnemy(float x, float y, float leftBound, float rightBound) {
        return new PatrolEnemy(x, y, leftBound, rightBound);
    }

    public static CloudEnemy createCloudEnemy(float x, float y) {
        return new CloudEnemy(x, y);
    }

    public static Platform createPlatform(float x, float y, float width, float height, String spriteKey) {
        return new Platform(x, y, width, height,
            spriteKey == null ? null : AssetManager.getInstance().getRegion(spriteKey),
            AssetManager.SNOW_LEDGE.equals(spriteKey));
    }

    public static Platform createTerrainPlatform(float x, float y, float width, float height, boolean oneWay) {
        return new Platform(x, y, width, height, oneWay);
    }

    public static Bullet createBullet() {
        return new Bullet(); // called only when an object pool has no free bullets
    }

    public static Bullet createBullet(float x, float y, float vx, float vy, int damage, BulletType type) {
        Bullet bullet = createBullet();
        bullet.init(x, y, vx, vy, damage, type);
        return bullet;
    }

    public static Bullet createEnemyBullet(BulletManager bm, float x, float y, float vx, float vy,
                                           int damage, boolean parryable, float w, float h) {
        Bullet b = bm.spawnEnemyBullet(x, y, vx, vy, damage, parryable);
        b.setWidth(w);
        b.setHeight(h);
        b.setColor(parryable ? PARRY_BULLET_COLOR : ENEMY_BULLET_COLOR);
        return b;
    }
}
