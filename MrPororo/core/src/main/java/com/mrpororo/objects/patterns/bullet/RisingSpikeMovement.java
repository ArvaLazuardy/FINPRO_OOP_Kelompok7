package com.mrpororo.objects.patterns.bullet;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.math.MathUtils;
import com.mrpororo.objects.bullets.Bullet;

/**
 * FLOOR SPIKE :
 * WARNING
 * -> RISE  -> HOLD -> RETRACT  -> destroyy
 * Bullet.y tettap di bawah, yang berubah hanya height.
 */
public class RisingSpikeMovement implements BulletMovementPattern {

    private static final Color WARN_COLOR = new Color(1f, 0.85f, 0.25f, 1f);
    private static final Color DANGER_COLOR = new Color(0.75f, 0.95f, 1f, 1f);

    private final float baseX;
    private final float warnTime, riseTime, holdTime, retractTime;
    private final float stubHeight, maxHeight;

    private final Runnable onRise;

    public RisingSpikeMovement(float baseX, float warnTime, float riseTime, float holdTime,
                               float retractTime, float stubHeight, float maxHeight) {
        this(baseX, warnTime, riseTime, holdTime, retractTime, stubHeight, maxHeight, null);
    }

    public RisingSpikeMovement(float baseX, float warnTime, float riseTime, float holdTime,
                               float retractTime, float stubHeight, float maxHeight, Runnable onRise) {
        this.onRise = onRise;
        this.baseX = baseX;
        this.warnTime = warnTime;
        this.riseTime = riseTime;
        this.holdTime = holdTime;
        this.retractTime = retractTime;
        this.stubHeight = stubHeight;
        this.maxHeight = maxHeight;
    }

    public boolean isWarning(float time) { return time < warnTime; }

    public static final int PEAK_FRAME = 6; // SpikeLantai7 (zero-based index)
    private static final int LAST_FRAME = 11;

    public float getMaxHeight() { return maxHeight; }

    public int getVisualFrame(float time) {
        if (isWarning(time)) return 0;
        float riseEnd = warnTime + riseTime;
        float holdEnd = riseEnd + holdTime;
        if (time < riseEnd) return Math.min(PEAK_FRAME - 1, (int)((time - warnTime) / riseTime * PEAK_FRAME));
        if (time < holdEnd) return PEAK_FRAME;
        float progress = (time - holdEnd) / retractTime;
        return Math.min(LAST_FRAME, PEAK_FRAME + 1 + (int)(progress * (LAST_FRAME - PEAK_FRAME)));
    }

    @Override
    public void move(Bullet b, float delta) {
        float t = b.getStateTime();
        float riseEnd = warnTime + riseTime;
        float holdEnd = riseEnd + holdTime;
        float end = holdEnd + retractTime;

        if (t < warnTime) {                       // WARNING:
            b.setHarmless(true);
            b.setColor(WARN_COLOR);
            b.setX(baseX + MathUtils.sin(t * 70f) * 3f);
            b.setHeight(stubHeight);
        } else if (t < riseEnd) {                 // RISE: DANGER
            if (b.isHarmless() && onRise != null) onRise.run();
            b.setHarmless(false);
            b.setColor(DANGER_COLOR);
            b.setX(baseX);
            float p = (t - warnTime) / riseTime;
            b.setHeight(stubHeight + (maxHeight - stubHeight) * p);
        } else if (t < holdEnd) {                 // HOLD
            b.setHeight(maxHeight);
        } else if (t < end) {                     // RETRACT: SAFE!
            b.setHarmless(true);
            float p = (t - holdEnd) / retractTime;
            b.setHeight(Math.max(1f, maxHeight * (1f - p)));
        } else {
            b.destroy();
        }
    }
}
