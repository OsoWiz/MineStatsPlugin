package dev.osowiz.speedrunstats.games.settings;

import java.util.Map;

public record StandardSettings() implements ModeSettings {

    @Override
    public GameType type() {
        return GameType.STANDARD;
    }

    @Override
    public String variant() {
        return "";
    }

    @Override
    public Map<String, String> describe() {
        return Map.of();
    }
}
