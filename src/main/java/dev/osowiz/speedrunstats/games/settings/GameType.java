package dev.osowiz.speedrunstats.games.settings;

/**
 * The available game modes, i.e. what the players are competing to do.
 */
public enum GameType {

    STANDARD("standard"),
    BINGO("bingo"),
    BOSS_HUNT("boss_hunt"),
    HEIGHT_RACE("height_race");

    private final String key;

    GameType(String key) {
        this.key = key;
    }

    /**
     * Key used both in the config file and in the database.
     */
    public String getKey() {
        return key;
    }

    /**
     * @return the matching game type, or STANDARD for unknown keys.
     */
    public static GameType fromKey(String key) {
        for (GameType type : values()) {
            if (type.key.equalsIgnoreCase(key)) {
                return type;
            }
        }
        return STANDARD;
    }
}
