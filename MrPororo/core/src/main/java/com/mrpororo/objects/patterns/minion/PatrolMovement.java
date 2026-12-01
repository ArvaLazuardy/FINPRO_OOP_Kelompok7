package com.mrpororo.objects.patterns.minion;

import com.mrpororo.objects.enemies.Minion;
import com.mrpororo.objects.patterns.MinionMovement;

public class PatrolMovement implements MinionMovement {
    private final float left, right;

    public PatrolMovement(float left, float right) {
        this.left = left;
        this.right = right;
    }

    @Override
    public void move(Minion m, float delta) {
        float dir = m.isFacingRight() ? 1f : -1f;
        float nx = m.getX() + dir * m.getSpeed() * delta;
        if (nx >= right) { nx = right; m.setFacingRight(false); }
        if (nx <= left)  { nx = left;  m.setFacingRight(true); }
        m.setX(nx);
    }
}
