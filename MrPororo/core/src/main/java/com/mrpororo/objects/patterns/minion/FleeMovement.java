package com.mrpororo.objects.patterns;

import com.mrpororo.objects.Player;
import com.mrpororo.objects.enemies.Minion;

/** Menjauh dari player sampai keluar layar. */
public class FleeMovement implements MinionMovement {
    private final float speed;
    public FleeMovement(float speed) { this.speed = speed; }

    @Override
    public void move(Minion m, float delta) {
        Player t = m.getTarget();
        if (t == null) return;
        float dx = (t.getX() + t.getWidth() / 2f) - (m.getX() + m.getWidth() / 2f);
        m.setX(m.getX() + (dx > 0 ? -speed : speed) * delta);
    }
}
