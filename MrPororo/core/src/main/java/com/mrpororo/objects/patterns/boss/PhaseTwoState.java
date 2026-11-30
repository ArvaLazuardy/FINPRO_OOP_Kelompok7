package com.mrpororo.objects.patterns.boss;

import com.badlogic.gdx.graphics.Color;
import com.mrpororo.objects.patterns.boss.attacks.*;


public class PhaseTwoState extends BossState {

    public PhaseTwoState() {

        addAttack(new FloorSpikeAttack());
        addAttack(new HomingSpikeRainAttack());
        addAttack(new IceShardAttack());
        addAttack(new SlowHomingAttack());
        addAttack(new RingShotAttack());
    }

    @Override public String getName() { return "PHASE 2"; }
    @Override public String getSpriteKey() { return "boss_phase2"; }
    @Override public Color getPlaceholderColor() { return new Color(0.25f, 0.35f, 0.95f, 1f); }
}
