package com.mrpororo.objects.patterns;

import com.badlogic.gdx.math.MathUtils;
import com.mrpororo.objects.Player;
import com.mrpororo.objects.enemies.Minion;

/** Slide ke x-coordinate player (Cloud). */
public class ChaseTargetXMovement implements MinionMovement {
    private final float speed;
    public ChaseTargetXMovement(float speed) { this.speed = speed; }

    @Override
    public void move(Minion m, float delta) {
        Player t = m.getTarget();
        if (t == null || t.isDestroyed()) return;
        float dx = (t.getX() + t.getWidth() / 2f) - (m.getX() + m.getWidth() / 2f);
        float step = speed * delta;
        m.setX(m.getX() + MathUtils.clamp(dx, -step, step));
    }
}
