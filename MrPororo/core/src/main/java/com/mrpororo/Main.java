package com.mrpororo;

import com.mrpororo.screens.MainMenuScreen;
import com.mrpororo.systems.SoundManager;
import com.badlogic.gdx.Game;
import com.mrpororo.screens.GameScreen;

public class Main extends Game {
    @Override
    public void create() {
        //setScreen(new GameScreen(this));
        setScreen(new MainMenuScreen(this));
    }

    @Override
    public void dispose() {
        if (getScreen() != null) getScreen().dispose();
        SoundManager.getInstance().dispose();
        super.dispose();
    }
}
