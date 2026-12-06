package com.mrpororo.ui;

import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Matrix4;
import com.mrpororo.objects.Player;
import com.mrpororo.systems.AssetManager;
import com.mrpororo.systems.ParrySystem;

public class GameHUD {
    private static final float HUD_SCALE = 1.5f;
    private static final float MARGIN = 12f;
    private static final float DIAL_HEIGHT = 24f * HUD_SCALE;
    private static final float COOLDOWN_SIZE = 16f * HUD_SCALE;
    private static final float HP_WIDTH = 48f * HUD_SCALE;
    private static final float ENERGY_X = MARGIN + HP_WIDTH + 6f * HUD_SCALE;

    private final TextureRegion[] health = frames(AssetManager.HUD_HP, 9);
    private final TextureRegion[] energy = frames(AssetManager.HUD_ENERGY, 6);
    private final TextureRegion[] cooldown = frames(AssetManager.HUD_COOLDOWN, 9);
    private final BitmapFont font = new BitmapFont();
    private final Matrix4 projection;
    private final float top;

    public GameHUD(float viewWidth, float viewHeight) {
        projection = new Matrix4().setToOrtho2D(0f, 0f, viewWidth, viewHeight);
        top = viewHeight - MARGIN;
    }

    private static TextureRegion[] frames(String prefix, int count) {
        TextureRegion[] result = new TextureRegion[count];
        for (int i = 0; i < count; i++) {
            result[i] = AssetManager.getInstance().getRegion(prefix + i);
        }
        return result;
    }

    public void render(SpriteBatch batch, Player player, ParrySystem parry) {
        int hp = player.isDestroyed() ? 0
            : MathUtils.clamp(MathUtils.ceil(8f * player.getHealth() / player.getMaxHealth()), 1, 8);
        int charge = MathUtils.clamp((int)(parry.getEnergyPercentage() * 5f), 0, 5);
        int recovery = parry.isCoolingDown() ? MathUtils.clamp((int)(parry.getCooldownProgress() * 8f), 0, 7) : 8;
        TextureRegion dial = energy[charge];
        float dialWidth = DIAL_HEIGHT * dial.getRegionWidth() / dial.getRegionHeight();
        float y = top - DIAL_HEIGHT;

        // The world FitViewport already sets the letterboxed screen bounds.
        batch.setProjectionMatrix(projection);
        batch.begin();
        batch.draw(health[hp], MARGIN, y, HP_WIDTH, DIAL_HEIGHT);
        batch.draw(dial, ENERGY_X, y, dialWidth, DIAL_HEIGHT);
        batch.draw(cooldown[recovery], ENERGY_X + (dialWidth - COOLDOWN_SIZE) / 2f,
            y - 3f * HUD_SCALE - COOLDOWN_SIZE, COOLDOWN_SIZE, COOLDOWN_SIZE);
        font.draw(batch, "A/D move | SPACE jump | J shoot | F parry | Q freeze | 1/2/3 Levels | R respawn", 20f, 26f);
        batch.end();
    }

    public void dispose() {
        font.dispose();
    }
}
