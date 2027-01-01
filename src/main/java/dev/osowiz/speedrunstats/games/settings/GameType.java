package dev.osowiz.speedrunstats.games.settings;

import java.util.List;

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

    /** Configuration paths applicable to this mode. */
    public List<String> configurablePaths() {
        return switch (this) {
            case STANDARD -> List.of();
            case BINGO -> List.of("bingo.selection", "bingo.card_size", "bingo.required",
                    "bingo.pool", "bingo.card");
            case BOSS_HUNT -> List.of("boss_hunt.bosses", "boss_hunt.ordered");
            case HEIGHT_RACE -> List.of("height_race.direction", "height_race.target_y",
                    "height_race.whole_team");
        };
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
