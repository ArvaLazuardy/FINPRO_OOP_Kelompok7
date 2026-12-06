package com.mrpororo.systems;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.TextureRegion;

import com.badlogic.gdx.graphics.glutils.ShaderProgram;

import java.util.HashMap;
import java.util.Map;

public class AssetManager {
    private static AssetManager instance;

    public static final String WINTER_TILESET = "Snowy winter game tileset.png";
    public static final String SNOW_GROUND = "snow_ground";
    public static final String SNOW_PLATFORM = "snow_platform";
    public static final String SNOW_LEDGE = "snow_ledge";
    public static final String SNOW_TREE_LEFT = "snow_tree_left";
    public static final String SNOW_TREE_MIDDLE = "snow_tree_middle";
    public static final String SNOW_TREE_RIGHT = "snow_tree_right";

    public static final String PARRYABLE_BULLET_AURA = "parryable_bullet_aura";
    public static final String PARRY_START = "parry_start";
    public static final String PARRY_START_V2 = "parry_start_v2";
    public static final String PARRY_SUCCESS = "parry_success";
    public static final String PARRY_SUCCESS_V2 = "parry_success_v2";

    public static final String PARRY_START_SHEET = "ParryStart_SpriteSheet.png";
    public static final String PARRY_START_V2_SHEET = "ParryStartVer2_SpriteSheet.png";
    public static final String PARRY_SUCCESS_SHEET = "ParrySuccessful_SpriteSheet.png";
    public static final String PARRY_SUCCESS_V2_SHEET = "ParrySuccessfulVer2_SpriteSheet.png";

    public static final String PLAYER_IDLE = "player_idle";
    public static final String PLAYER_WALK = "player_walk";
    public static final String PLAYER_JUMP = "player_jump";
    public static final String PLAYER_SHOOT = "player_shoot";
    public static final String PLAYER_PARRY = "player_parry";
    public static final String PLAYER_HIT = "player_hit";
    public static final String PLAYER_DYING = "player_dying";
    public static final String PLAYER_BULLET = "player_bullet";

    public static final String FREEZE_BORDER = "freeze_border";
    public static final String HUD_HP = "hud_hp_";
    public static final String HUD_ENERGY = "hud_energy_";
    public static final String HUD_COOLDOWN = "hud_cooldown_";
    public static final String PATROL_WALK = "patrol_walk";
    public static final String PATROL_SHOOT = "patrol_shoot";
    public static final String PATROL_DEATH = "patrol_death";

    public static final String PATROL_BULLET = "patrol_bullet";
    private static final float CLOUD_IDLE_FRAME_SECONDS = 0.12f;
    private static final float CLOUD_SHOOT_FRAME_SECONDS = 0.12f;
    private static final float CLOUD_DEATH_FRAME_SECONDS = 0.10f;
    private static final float CLOUD_BULLET_FRAME_SECONDS = 0.10f;
    public static final String CLOUD_IDLE = "cloud_idle";
    public static final String CLOUD_DEATH = "cloud_death";
    public static final String CLOUD_BULLET = "cloud_bullet";
    public static final String CLOUD_SHOOT = "cloud_shoot";

    public static final String GOLEM_IDLE = "golem_idle";
    public static final String GOLEM_SHOOT = "golem_shoot";
    public static final String GOLEM_RAISE = "golem_raise";
    public static final String GOLEM_DEATH = "golem_death";
    public static final String GOLEM_FLOOR_SPIKE = "golem_floor_spike";
    public static final String GOLEM_SLAM = "golem_slam";
    public static final String GOLEM_BULLET = "golem_bullet";
    public static final String GOLEM_SPIKE = "golem_spike";

    private ShaderProgram hitFlashShader;

    private Map<String, TextureRegion> textureRegionMap;
    private Map<String, Animation<TextureRegion>> animationMap;
    private Map<String, Texture> textureMap;

    private AssetManager() {
        textureRegionMap = new HashMap<>();
        animationMap = new HashMap<>();
        textureMap = new HashMap<>();
    }

    public static AssetManager getInstance() {
        if (instance == null) {
            instance = new AssetManager();
        }
        return instance;
    }

    public Texture loadTexture(String filename) {
        if (textureMap.containsKey(filename)) {
            return textureMap.get(filename);
        }

        if (Gdx.files == null || !Gdx.files.internal(filename).exists()) {
            return null;
        }

        Texture texture = new Texture(Gdx.files.internal(filename));
        texture.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        textureMap.put(filename, texture);

        return texture;
    }

    public void registerRegion(String key, TextureRegion region) {
        textureRegionMap.put(key, region);
    }

    public void registerPixelRegion(String key, String filename, int x, int y, int width, int height) {
        Texture sheet = loadTexture(filename);
        if (sheet == null) return;
        if (x < 0 || y < 0 || width <= 0 || height <= 0 || x + width > sheet.getWidth() || y + height > sheet.getHeight()) {
            throw new IllegalArgumentException("Invalid tileset region: " + key);
        }

        registerRegion(key, new TextureRegion(sheet, x, y, width, height));
    }

    public void registerRegionFromSheet(String key, String filename, int tileWidth, int tileHeight, int row, int col) {
        Texture tex = loadTexture(filename);
        if (tex != null) {
            TextureRegion[][] grid = TextureRegion.split(tex, tileWidth, tileHeight);
            textureRegionMap.put(key, grid[row][col]);
        }
    }

    public void registerAnimationFromSheet(String key, String filename, int tileWidth, int tileHeight, int row, int numFrames, float frameDuration) {
        registerAnimationFromSheet(key, filename, tileWidth, tileHeight, row, 0, numFrames, frameDuration, Animation.PlayMode.LOOP);
    }

    public void registerAnimationFromSheet(String key, String filename, int tileWidth, int tileHeight, int row, int startCol, int numFrames, float frameDuration, Animation.PlayMode playMode) {
        Texture tex = loadTexture(filename);
        if (tex != null) {
            TextureRegion[][] grid = TextureRegion.split(tex, tileWidth, tileHeight);
            TextureRegion[] frames = new TextureRegion[numFrames];

            for (int i = 0; i < numFrames; i++) {
                frames[i] = grid[row][startCol+i];
            }

            Animation<TextureRegion> anim = new Animation<>(frameDuration, frames);
            anim.setPlayMode(playMode);

            animationMap.put(key, anim);
            textureRegionMap.put(key, frames[0]);
        }
    }

    // Overload untuk animasi yang dibalik arahnya (misal menghadap kiri dengan flip horizontal)
    public void registerFlippedAnimationFromSheet(String key, String filename, int tileWidth, int tileHeight, int row, int numFrames, float frameDuration, boolean flipX, boolean flipY) {
        registerFlippedAnimationFromSheet(key, filename, tileWidth, tileHeight, row, 0, numFrames, frameDuration, Animation.PlayMode.LOOP, flipX, flipY);
    }

    public void registerFlippedAnimationFromSheet(String key, String filename, int tileWidth, int tileHeight, int row, int startCol, int numFrames, float frameDuration, Animation.PlayMode playMode, boolean flipX, boolean flipY) {
        Texture tex = loadTexture(filename);
        if (tex != null) {
            TextureRegion[][] grid = TextureRegion.split(tex, tileWidth, tileHeight);
            TextureRegion[] frames = new TextureRegion[numFrames];

            for (int i = 0; i < numFrames; i++) {
                TextureRegion frame = new TextureRegion(grid[row][startCol+i]);
                frame.flip(flipX, flipY);
                frames[i] = frame;
            }

            Animation<TextureRegion> anim = new Animation<>(frameDuration, frames);
            anim.setPlayMode(playMode);

            animationMap.put(key, anim);
            textureRegionMap.put(key, frames[0]);
        }
    }

    /**
     * Registers a sprite sheet laid out as an equally sized grid. Frames are read
     * left-to-right, then top-to-bottom. Returns false when the asset is missing,
     * so development builds work before artists supply the PNGs.
     *
     * For a 1x4 horizontal strip: columns=4, rows=1, frameCount=4.
     * For a 2x2 grid:         columns=2, rows=2, frameCount=4.
     */
    public boolean registerGridAnimation(String key, String filename, int columns, int rows, int frameCount, float frameDuration) {
        if (columns <= 0 || rows <= 0 || frameCount <= 0 || frameCount > columns * rows || frameDuration <= 0f) {
            throw new IllegalArgumentException("Invalid animation layout: " + key);
        }
        Texture texture = loadTexture(filename);
        if (texture == null) return false;
        if (texture.getWidth() % columns != 0 || texture.getHeight() % rows != 0) {
            throw new IllegalArgumentException(
                "Spritesheet dimensions must be divisible by its grid: " + filename);
        }

        int frameWidth = texture.getWidth() / columns;
        int frameHeight = texture.getHeight() / rows;
        TextureRegion[] frames = new TextureRegion[frameCount];
        for (int i = 0; i < frameCount; i++) {
            int row = i / columns;
            int col = i % columns;
            frames[i] = new TextureRegion(texture, col * frameWidth,
                row * frameHeight, frameWidth, frameHeight);
        }

        Animation<TextureRegion> animation = new Animation<>(frameDuration, frames);
        animation.setPlayMode(Animation.PlayMode.NORMAL);
        animationMap.put(key, animation);
        textureRegionMap.put(key, frames[0]);
        return true;
    }

    /**
     * For a sheet whose pixel dimensions are not exactly divisible by its grid
     * (ParryStart is 1774x887 for a 4x2 layout). Split using rounded cell
     * boundaries; this keeps all eight frames without stretching or crashing.
     */
    public boolean registerFlexibleGridAnimation(String key, String filename, int columns, int rows, int frameCount, float frameDuration) {
        if (columns <= 0 || rows <= 0 || frameCount <= 0 || frameCount > columns * rows || frameDuration <= 0f) {
            throw new IllegalArgumentException("Invalid parry grid: " + key);
        }
        Texture texture = loadTexture(filename);
        if (texture == null) return false;

        TextureRegion[] frames = new TextureRegion[frameCount];
        for (int i = 0; i < frameCount; i++) {
            int column = i % columns;
            int row = i / columns;
            int x0 = Math.round(column * texture.getWidth() / (float) columns);
            int x1 = Math.round((column + 1) * texture.getWidth() / (float) columns);
            int y0 = Math.round(row * texture.getHeight() / (float) rows);
            int y1 = Math.round((row + 1) * texture.getHeight() / (float) rows);
            frames[i] = new TextureRegion(texture, x0, y0, x1 - x0, y1 - y0);
        }

        Animation<TextureRegion> animation = new Animation<>(frameDuration, frames);
        animation.setPlayMode(Animation.PlayMode.NORMAL);
        animationMap.put(key, animation);
        textureRegionMap.put(key, frames[0]);
        return true;
    }

    // Mengambil region berdasarkan key
    public TextureRegion getTextureRegion(String key) {
        return textureRegionMap.get(key);
    }

    public TextureRegion getRegion(String key) {
        return getTextureRegion(key);
    }

    // Mengambil animasi berdasarkan key
    public Animation<TextureRegion> getAnimation(String key) {
        return animationMap.get(key);
    }

    /** Registers an animation made of separate numbered PNGs, not a grid. */
    public boolean registerAnimationFromFiles(String key, String folder, String prefix,
                                              int frameCount, float frameDuration, Animation.PlayMode playMode) {
        return registerAnimationFromFiles(key, folder, prefix, ".png", frameCount, frameDuration, playMode);
    }

    private boolean registerAnimationFromFiles(String key, String folder, String prefix, String suffix,
                                               int frameCount, float frameDuration, Animation.PlayMode playMode) {
        TextureRegion[] frames = new TextureRegion[frameCount];
        for (int i = 0; i < frameCount; i++) {
            Texture texture = loadTexture(folder + prefix + (i + 1) + suffix);
            if (texture == null) return false;
            frames[i] = new TextureRegion(texture);
        }
        Animation<TextureRegion> animation = new Animation<>(frameDuration, frames);
        animation.setPlayMode(playMode);
        animationMap.put(key, animation);
        textureRegionMap.put(key, frames[0]);
        return true;
    }

    public void registerHudAssets() {
        for (int hp = 0; hp <= 8; hp++) {
            registerPixelRegion(HUD_HP + hp, "hpbar_spritesheet.png", 0, hp * 24, 48, 24);
        }
        // The dials have uneven spacing and very faint alpha noise in the margins.
        // Use the bounds of the artwork so every state shares the same visible height.
        int[] energyLeft = {56, 410, 762, 1111, 1464, 1818};
        int[] energyWidth = {299, 298, 299, 298, 298, 300};
        for (int i = 0; i < energyLeft.length; i++) {
            registerPixelRegion(HUD_ENERGY + i, "parrybar_spritesheet.png",
                energyLeft[i], 193, energyWidth[i], 306);
        }
        int[] cooldownLeft = {36, 273, 509, 745, 981, 1217, 1454, 1689, 1924};
        for (int i = 0; i < cooldownLeft.length; i++) {
            registerPixelRegion(HUD_COOLDOWN + i, "parrycooldown_spritesheet.png",
                cooldownLeft[i], 251, 213, 213);
        }
    }

    private void registerPatrolAssets() {
        registerAnimationFromFiles(PATROL_WALK, "minion/", "minion", 8, 0.10f, Animation.PlayMode.LOOP);
        registerAnimationFromFiles(PATROL_SHOOT, "minion/", "minion-shoot", 2, 0.09f, Animation.PlayMode.NORMAL);
        registerAnimationFromFiles(PATROL_DEATH, "minion/", "minion-dying", 3, 0.14f, Animation.PlayMode.NORMAL);
    }

    private void registerPlayerAssets() {
        registerAnimationFromFiles(PLAYER_IDLE, "player/idle/", "idle", 2, 0.15f, Animation.PlayMode.LOOP);
        registerAnimationFromFiles(PLAYER_WALK, "player/walk/", "walk", 4, 0.10f, Animation.PlayMode.LOOP);
        registerAnimationFromFiles(PLAYER_JUMP, "player/jump/", "jump", 9, 0.10f, Animation.PlayMode.NORMAL);
        registerAnimationFromFiles(PLAYER_PARRY, "player/parry/", "parry", 5, 0.04f, Animation.PlayMode.NORMAL);
        registerAnimationFromFiles(PLAYER_HIT, "player/hit/", "hit-player", 2, 0.08f, Animation.PlayMode.NORMAL);
        registerAnimationFromFiles(PLAYER_SHOOT, "player/shoot/", "shoot", 2, 0.08f, Animation.PlayMode.NORMAL);
        // belom ada buat mati
        registerAnimationFromFiles(PLAYER_DYING, "player/dying/", "dying", 9, 0.12f, Animation.PlayMode.NORMAL);
        Texture bullet = loadTexture("player/bullet.png");
        if (bullet != null) registerRegion(PLAYER_BULLET, new TextureRegion(bullet));
    }


    // The original PNGs are reused; palette variants are generated in memory.
    public static String golemVisualKey(String key, boolean phaseTwo) {
        return phaseTwo ? key + "_purple" : key;
    }

    private Texture loadPurpleTexture(String path) {
        String cacheKey = path + "#purple";
        Texture cached = textureMap.get(cacheKey);
        if (cached != null) return cached;
        if (!Gdx.files.internal(path).exists()) return null;
        Pixmap source = new Pixmap(Gdx.files.internal(path));
        Pixmap recolored = new Pixmap(source.getWidth(), source.getHeight(), Pixmap.Format.RGBA8888);
        recolored.setBlending(Pixmap.Blending.None);
        try {
            for (int y = 0; y < source.getHeight(); y++) {
                for (int x = 0; x < source.getWidth(); x++) {
                    int rgba = source.getPixel(x, y);
                    int r = (rgba >>> 24) & 255;
                    int g = (rgba >>> 16) & 255;
                    int b = (rgba >>> 8) & 255;
                    int a = rgba & 255;
                    // Bring up red from blue instead of multiplying red by a tint.
                    int nr = Math.max(r, Math.round(b * 0.82f));
                    int ng = Math.round(g * 0.58f);
                    int nb = b;
                    recolored.drawPixel(x, y, (nr << 24) | (ng << 16) | (nb << 8) | a);
                }
            }
            Texture texture = new Texture(recolored);
            texture.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
            textureMap.put(cacheKey, texture);
            return texture;
        } finally {
            source.dispose();
            recolored.dispose();
        }
    }

    private void registerGolemAnimation(String key, String[] paths, float duration,
                                        Animation.PlayMode mode, int[][] crops) {
        for (boolean purple : new boolean[] {false, true}) {
            TextureRegion[] frames = new TextureRegion[paths.length];
            for (int i = 0; i < paths.length; i++) {
                String path = "Golem/" + paths[i];
                Texture texture = purple ? loadPurpleTexture(path) : loadTexture(path);
                if (texture == null) throw new IllegalStateException("Missing Golem asset: " + path);
                if (crops == null) frames[i] = new TextureRegion(texture);
                else {
                    int[] crop = crops[i];
                    frames[i] = new TextureRegion(texture, crop[0], crop[1], crop[2], crop[3]);
                }
            }
            String visualKey = golemVisualKey(key, purple);
            Animation<TextureRegion> animation = new Animation<>(duration, frames);
            animation.setPlayMode(mode);
            animationMap.put(visualKey, animation);
            registerRegion(visualKey, frames[0]);
        }
    }

    private static String[] golemFrames(String folder, String first, int count) {
        String[] paths = new String[count];
        for (int i = 0; i < count; i++) {
            paths[i] = folder + "/" + (i == 0 ? first : folder + (i + 1)) + ".png";
        }
        return paths;
    }

    private void registerGolemAssets() {
        Animation.PlayMode once = Animation.PlayMode.NORMAL;
        registerGolemAnimation(GOLEM_IDLE, golemFrames("Idle", "idle1", 6), 0.14f, Animation.PlayMode.LOOP, null);
        registerGolemAnimation(GOLEM_SHOOT, golemFrames("Menembak", "Menembak1", 4), 0.10f, once, null);
        registerGolemAnimation(GOLEM_RAISE, golemFrames("TanganAtas", "TanganAtas1", 9), 0.10f, once, null);
        registerGolemAnimation(GOLEM_SLAM, golemFrames("MemukulTanah", "MemukulTanah", 9), 0.10f, once, null);
        registerGolemAnimation(GOLEM_DEATH, golemFrames("Mati", "Mati1", 8), 0.13f, once, null);
        registerGolemAnimation(GOLEM_BULLET, new String[] {"Bullet.png"}, 1f, once, new int[][] {{23,120,56,56}});
        registerGolemAnimation(GOLEM_SPIKE, new String[] {"SpikeBiasa.png"}, 1f, once, new int[][] {{48,9,27,60}});
        // Alpha bounds, including the small ice fragments above the retracting surface.
        registerGolemAnimation(GOLEM_FLOOR_SPIKE, golemFrames("SpikeLantai", "SpikeLantai1", 12), 0.05f, once,
            new int[][] {{14,134,155,17}, {9,115,159,36}, {11,107,159,44}, {17,76,160,75},
                {14,48,163,103}, {11,17,161,135}, {12,11,164,154}, {18,29,164,136},
                {15,55,165,110}, {8,77,164,88}, {12,102,165,63}, {16,121,160,43}});
    }

    public ShaderProgram getHitFlashShader() {
        return hitFlashShader;
    }

    private void registerSnowTiles() {
        for (int row = 1; row <= 4; row++) {
            for (int col = 1; col <= 5; col++) {
                registerSnowTile("block/r" + row + "_c" + col + ".png");
            }
        }
        for (int col = 1; col <= 4; col++) {
            if (col == 2 || col == 3) registerSnowTile("steps/r1_c" + col + ".png");
            registerSnowTile("steps/r2_c" + col + ".png");
        }
    }

    private void registerSnowTile(String path) {
        registerPixelRegion(path, path, 0, 0, 90, 90);
    }

    private void registerParryableBulletAura() {
        Texture sheet = loadTexture("Six-frame expanding pink aura rings-forparries.png");
        if (sheet == null) return;

        // Center each ring independently. A little extra padding on the early
        // frames preserves the expansion while keeping the smallest ring visible.
        TextureRegion[] rings = {
            new TextureRegion(sheet, 135, 321, 104, 104),
            new TextureRegion(sheet, 451, 278, 190, 190),
            new TextureRegion(sheet, 780, 262, 226, 226),
            new TextureRegion(sheet, 1122, 240, 258, 258),
            new TextureRegion(sheet, 1473, 234, 272, 272),
            new TextureRegion(sheet, 1843, 236, 268, 268)
        };
        Animation<TextureRegion> aura = new Animation<>(0.10f, rings);
        aura.setPlayMode(Animation.PlayMode.LOOP); // LOOP or LOOP_PINGPONG
        animationMap.put(PARRYABLE_BULLET_AURA, aura);
        registerRegion(PARRYABLE_BULLET_AURA, rings[0]);
    }

    private void registerCloudAssets() {
        registerAnimationFromFiles(CLOUD_IDLE, "Awan/Idle/", "Idle", 9, CLOUD_IDLE_FRAME_SECONDS, Animation.PlayMode.LOOP);
        registerAnimationFromFiles(CLOUD_SHOOT, "Awan/Shoot/", "Shoot", 9, CLOUD_SHOOT_FRAME_SECONDS, Animation.PlayMode.NORMAL);
        registerAnimationFromFiles(CLOUD_DEATH, "Awan/Deaf/", "Deaf", 9, CLOUD_DEATH_FRAME_SECONDS, Animation.PlayMode.NORMAL);
        if (registerAnimationFromFiles(CLOUD_BULLET, "Awan/BulletAwan/", "BulletAwan", 8,
                                      CLOUD_BULLET_FRAME_SECONDS, Animation.PlayMode.LOOP)) {
            // Union of the visible pixels across the sequence, including the spark trail.
            for (TextureRegion frame : getAnimation(CLOUD_BULLET).getKeyFrames()) {
                frame.setRegion(25, 20, 39, 41);
            }
        }
    }

    public void init() {
        registerParryableBulletAura();
        registerSnowTiles();
        registerCloudAssets();
        registerHudAssets();
        registerRegion(FREEZE_BORDER, new TextureRegion(loadTexture("freezeOverlay.png")));
        registerPatrolAssets();
        if (registerAnimationFromFiles(PATROL_BULLET, "minion/", "bullet-minion",
                                      4, 0.10f, Animation.PlayMode.LOOP)) {
            TextureRegion[] frames = getAnimation(PATROL_BULLET).getKeyFrames();
            // Trim each frame to its visible trail so the shot stays centered on its hitbox.
            frames[0].setRegion(527, 506, 337, 264);
            frames[1].setRegion(407, 527, 453, 230);
            frames[2].setRegion(201, 545, 666, 209);
            frames[3].setRegion(8, 336, 1115, 608);
        }
        registerPlayerAssets();
        registerGolemAssets();
        if (hitFlashShader == null) {
            hitFlashShader = new ShaderProgram(Gdx.files.internal("shaders/hit-flash.vert"),
                Gdx.files.internal("shaders/hit-flash.frag"));
            if (!hitFlashShader.isCompiled()) {
                String log = hitFlashShader.getLog();
                hitFlashShader.dispose();
                hitFlashShader = null;
                throw new IllegalStateException("Golem hit flash shader: " + log);
            }
        }
        registerPixelRegion(SNOW_GROUND, WINTER_TILESET, 78, 1000, 450, 373);
        registerPixelRegion(SNOW_PLATFORM, WINTER_TILESET, 155, 737, 205, 216);
        registerPixelRegion(SNOW_LEDGE, WINTER_TILESET, 252, 639, 216, 81);
        registerPixelRegion(SNOW_TREE_LEFT, WINTER_TILESET, 0, 36, 345, 497);
        registerPixelRegion(SNOW_TREE_MIDDLE, WINTER_TILESET, 355, 83, 335, 447);
        registerPixelRegion(SNOW_TREE_RIGHT, WINTER_TILESET, 707, 0, 420, 530);

        // Version 1: 8 frames, 4 columns x 2 rows (1774 x 887 pixels).
        registerFlexibleGridAnimation(PARRY_START, PARRY_START_SHEET, 4, 2, 8, 0.025f);

        // Version 2: 6 frames, 6 columns x 1 row (312 x 48 pixels).
        registerGridAnimation(PARRY_START_V2, PARRY_START_V2_SHEET, 6, 1, 6, 0.033f);

        // Success version 1: 8 frames, 8 columns x 1 row (1024 x 96 pixels).
        registerGridAnimation(PARRY_SUCCESS, PARRY_SUCCESS_SHEET, 8, 1, 8, 0.045f);

        // Success version 2: 3 frames, 3 columns x 1 row (93 x 32 pixels).
        registerGridAnimation(PARRY_SUCCESS_V2, PARRY_SUCCESS_V2_SHEET, 3, 1, 3, 0.08f);
        // registerRegionFromSheet("item_power", "items.png", 16, 16, 0, 0);
        // placeholder
    }

    public void dispose() {
        if (hitFlashShader != null) {
            hitFlashShader.dispose();
            hitFlashShader = null;
        }
        for (Texture texture : textureMap.values()) {
            texture.dispose();
        }

        textureMap.clear();
        textureRegionMap.clear();
        animationMap.clear();
    }
}
