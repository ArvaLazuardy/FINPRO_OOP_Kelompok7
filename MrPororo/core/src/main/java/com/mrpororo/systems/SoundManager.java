package com.mrpororo.systems;

import com.mrpororo.objects.bullets.Bullet;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.audio.Sound;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;

public class SoundManager {
    private static SoundManager instance;
    private final Map<String, Sound> sounds = new HashMap<>();
    private final Random random = new Random();
    private static final float NORMAL_SHOT_VOLUME = 0.45f;
    private static final float HOMING_VOLUME = 0.40f;
    private static final float RING_VOLUME = 0.35f;
    private static final float FLOOR_WARNING_VOLUME = 0.50f;
    private static final float FLOOR_RISE_VOLUME = 0.65f;
    private static final float RAIN_VOLUME = 0.12f;
    private static final float BOSS_IMPACT_VOLUME = 0.40f;
    private static final float CLOUD_WINDUP_VOLUME = 0.30f;
    private static final float CLOUD_SHOT_VOLUME = 0.35f;
    private static final float PATROL_SHOT_VOLUME = 0.30f;
    private static final float MINION_IMPACT_VOLUME = 0.35f;

    // pause related
    private boolean bgmPausedByMenu, freezeLoopPausedByMenu;

    private static final String RAIN = "boss_fallingspikebackgroundaudio";
    private static final String CLOUD_WINDUP = "cloud_minion_shoot_windup";
    private int nextBossImpact = 1;
    private int nextRing = 1;
    private long rainId = -1L;

    private float bgmVolume = 0.5f;
    private boolean bgmFading;
    private float bgmFadeTime, bgmFadeDuration;
    private Music bgm;


    private Music freezeLoop;
    private long parryaudioId = -1L;

    public static SoundManager getInstance() {
        if (instance == null) {
            instance = new SoundManager();
        }
        return instance;
    }

    public void loadSound(String key, String path) {
        if (!sounds.containsKey(key)) {
            Sound sound = Gdx.audio.newSound(Gdx.files.internal(path));
            sounds.put(key, sound);
        }
    }

    // New audio may not be present in every teammate's local checkout yet.
    private void loadOptionalSound(String key, String path) {
        if (Gdx.files.internal(path).exists()) {
            loadSound(key, path);
        }
    }

    // BGM
    public void loadBgm(String path) {
        loadBgm(path, 0.5f);
    }

    public void loadBgm(String path, float volume) {
        bgmFading = false;
        if (bgm != null) {
            bgm.stop();
            bgm.dispose();
            bgm = null;
        }
        if (!Gdx.files.internal(path).exists()) return; // don't crash if the file is missing
        bgmVolume = volume;
        bgm = Gdx.audio.newMusic(Gdx.files.internal(path));
        bgm.setLooping(true);
        bgm.setVolume(volume);
    }

    public void stopBgm() {
        bgmFading = false;
        if (bgm != null) {
            bgm.stop();
            bgm.setVolume(bgmVolume);
        }
    }

    /** Fades the current BGM to silence, then stops it. */
    public void fadeOutBgm(float seconds) {
        if (bgm == null || !bgm.isPlaying() || bgmFading) return;
        bgmFading = true;
        bgmFadeTime = 0f;
        bgmFadeDuration = Math.max(0.01f, seconds);
    }

    /** Call once per frame so fades progress. */
    public void update(float delta) {
        if (!bgmFading || bgm == null) return;
        bgmFadeTime += delta;
        float t = Math.min(1f, bgmFadeTime / bgmFadeDuration);
        bgm.setVolume(bgmVolume * (1f - t));
        if (t >= 1f) stopBgm();
    }

    public void init() {
        for (int i = 1; i <= 8; i++) {
            loadOptionalSound("player_walk" + i, "audio/player_walk" + i + ".mp3");
        }
        for (int i = 1; i <= 6; i++) {
            loadOptionalSound("player_shoot" + i, "audio/player_shoot" + i + ".mp3");
        }
        for (int i = 1; i <= 2; i++) {
            loadOptionalSound("bullet_impact" + i, "audio/bullet_impact" + i + ".mp3");
        }
        for (int i = 1; i <= 3; i++) {
            String suffix = i == 1 ? "" : Integer.toString(i);
            loadOptionalSound("boss_normalshoot" + i, "audio/boss/boss_normalshoot" + suffix + ".mp3");
            loadOptionalSound("boss_bulletimpact" + i, "audio/boss/boss_bulletimpact" + suffix + ".mp3");
        }
        registerEnemySounds("boss", RAIN, "boss_floorspike", "boss_floorspike_cue",
            "boss_homingbullet", "boss_ringshot1", "boss_ringshot2");
        registerEnemySounds("cloud_minion", CLOUD_WINDUP, "cloud_minion_shoot", "cloud_minion_shoot_impact");
        registerEnemySounds("patrol_minion", "patrol_minion_shoot", "patrol_minion_shootimpact");
        loadOptionalSound("player_jump", "audio/player_jump.mp3");

        loadSound("parry_start", "audio/melee_parry_start.mp3");
        loadSound("parry_success", "audio/melee_parry_success.mp3");
        loadSound("freeze_start", "audio/time_freeze_start.mp3");
        loadSound("freeze_end", "audio/time_freeze_end.mp3");

        loadSound("player_hit1", "audio/player_hit_1.mp3");
        loadSound("player_hit2", "audio/player_hit_2.mp3");
        loadSound("player_hit3", "audio/player_hit_3.mp3");


        if (freezeLoop == null && Gdx.files != null && Gdx.audio != null && Gdx.files.internal("audio/time_freeze_duration.mp3").exists()) {
            freezeLoop = Gdx.audio.newMusic(Gdx.files.internal("audio/time_freeze_duration.mp3"));
            freezeLoop.setLooping(true);
            freezeLoop.setVolume(0.18f);
        }
    }




    public void playSfx(String key) {
        Sound sound = sounds.get(key);

        if (sound != null) {
            sound.play(0.4f);
        }
    }

    public void playSfx(String key, float volume) {
        Sound sound = sounds.get(key);

        if (sound != null) {
            sound.play(volume);
        }
    }

    // custom volume
    public void startFreezeAudio() {
        playSfx("freeze_start");
        if (freezeLoop != null) freezeLoop.play();
    }

    // random play
    private void playRandomSfx(String prefix, int count) {
        int available = 0;
        String selected = null;
        for (int i = 1; i <= count; i++) {
            String key = prefix + i;
            if (sounds.containsKey(key) && random.nextInt(++available) == 0) {
                selected = key;
            }
        }
        if (selected != null) playSfx(selected);
    }

    // custom volume
    private void playRandomSfx(String prefix, int count, float volume) {
        int available = 0;
        String selected = null;
        for (int i = 1; i <= count; i++) {
            String key = prefix + i;
            if (sounds.containsKey(key) && random.nextInt(++available) == 0) {
                selected = key;
            }
        }
        if (selected != null) playSfx(selected, volume);
    }

    private void registerEnemySounds(String folder, String... keys) {
        for (String key : keys) loadOptionalSound(key, "audio/" + folder + "/" + key + ".mp3");
    }

    public void playNormalShot() { playRandomSfx("boss_normalshoot", 3, NORMAL_SHOT_VOLUME); }
    public void playHomingShot() { playSfx("boss_homingbullet", HOMING_VOLUME); }
    public void playFloorWarning() { playSfx("boss_floorspike_cue", FLOOR_WARNING_VOLUME); }
    public void playFloorRise() { playSfx("boss_floorspike", FLOOR_RISE_VOLUME); }
    public void playCloudShot() { playSfx("cloud_minion_shoot", CLOUD_SHOT_VOLUME); }
    public void playPatrolShot() { playSfx("patrol_minion_shoot", PATROL_SHOT_VOLUME); }

    public void playRingShot() {
        playSfx("boss_ringshot" + nextRing, RING_VOLUME);
        nextRing = nextRing % 2 + 1;
    }

    public void playEnemyImpact(Bullet.ImpactSound impact) {
        switch (impact) {
            case BOSS -> {
                playSfx("boss_bulletimpact" + nextBossImpact, BOSS_IMPACT_VOLUME);
                nextBossImpact = nextBossImpact % 3 + 1;
            }
            case CLOUD_MINION -> playSfx("cloud_minion_shoot_impact", MINION_IMPACT_VOLUME);
            case PATROL_MINION -> playSfx("patrol_minion_shootimpact", MINION_IMPACT_VOLUME);
            case NONE -> { }
        }
    }

    public long startCloudWindup() {
        Sound windup = sounds.get(CLOUD_WINDUP);
        return windup == null ? -1L : windup.play(CLOUD_WINDUP_VOLUME);
    }

    public void stopCloudWindup(long id) {
        Sound windup = sounds.get(CLOUD_WINDUP);
        if (windup != null && id >= 0L) windup.stop(id);
    }

    public void startSpikeRain() {
        Sound rain = sounds.get(RAIN);
        if (rain != null && rainId < 0L) rainId = rain.loop(RAIN_VOLUME);
    }

    public void stopSpikeRain() {
        Sound rain = sounds.get(RAIN);
        if (rain != null && rainId >= 0L) rain.stop(rainId);
        rainId = -1L;
    }

    public void setEnemyAudioPaused(boolean paused) {
        Sound rain = sounds.get(RAIN);
        if (rain != null && rainId >= 0L) {
            if (paused) rain.pause(rainId);
            else rain.resume(rainId);
        }
        Sound windup = sounds.get(CLOUD_WINDUP);
        if (windup != null) {
            if (paused) windup.pause();
            else windup.resume();
        }
    }

    public void stopEnemyAudio() {
        stopSpikeRain();
        Sound windup = sounds.get(CLOUD_WINDUP);
        if (windup != null) windup.stop();
    }

    public void playPlayerWalk() {
        playRandomSfx("player_walk", 8);
    }

    public void playPlayerShoot() {
        playRandomSfx("player_shoot", 6, 0.15f);
    }

    public void playPlayerJump() {
        playSfx("player_jump");
    }

    public void playBulletImpact() {
        playRandomSfx("bullet_impact", 2);
    }

    public void playPlayerHit() {
        playRandomSfx("player_hit", 3);
    }

    public void playBgm() {
        if (bgm != null && !bgm.isPlaying()) {
            bgm.play();
        }
    }

    public void startParry() {
        stopParry();
        Sound sound = sounds.get("parry_start");
        if (sound != null) parryaudioId = sound.play(0.4f);
    }

    public void stopParry() {
        Sound sound = sounds.get("parry_start");
        if (sound != null && parryaudioId >= 0L) sound.stop(parryaudioId);
        parryaudioId = -1L;
    }

    public void successfulParry() {
        stopParry();
        playSfx("parry_success");
    }

    public void stopFreezeAudio() {
        if (freezeLoop != null) freezeLoop.stop();
        playSfx("freeze_end");
    }




    // pause
    /** Pauses/resumes BGM and the time-freeze loop for the pause menu. */
    public void setPaused(boolean paused) {
        if (paused) {
            bgmPausedByMenu = bgm != null && bgm.isPlaying();
            if (bgmPausedByMenu) bgm.pause();
            freezeLoopPausedByMenu = freezeLoop != null && freezeLoop.isPlaying();
            if (freezeLoopPausedByMenu) freezeLoop.pause();
        } else {
            if (bgmPausedByMenu && bgm != null) bgm.play();
            if (freezeLoopPausedByMenu && freezeLoop != null) freezeLoop.play();
            bgmPausedByMenu = freezeLoopPausedByMenu = false;
        }
    }

    public void dispose() {
        stopEnemyAudio();
        for (Sound sound : sounds.values()) {
            sound.dispose();
        }

        sounds.clear();
        if (bgm != null) { bgm.dispose(); bgm = null; }
        if (freezeLoop != null) { freezeLoop.dispose(); freezeLoop = null; }
    }
}

