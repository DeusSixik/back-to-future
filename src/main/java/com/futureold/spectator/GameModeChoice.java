package com.futureold.spectator;

/** 26.3's GameModeSwitcherScreen.GameModeIcon: the modes of F3 + F4, in its order. */
public enum GameModeChoice {

    CREATIVE("creative"),
    SURVIVAL("survival"),
    ADVENTURE("adventure"),
    SPECTATOR("spectator");

    /** The mode as /gamemode takes it. */
    public final String command;

    GameModeChoice(String command) {
        this.command = command;
    }

    public String langKey() {
        return "gameMode." + this.command;
    }
}
