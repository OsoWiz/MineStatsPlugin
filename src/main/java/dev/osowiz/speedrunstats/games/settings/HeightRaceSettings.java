package dev.osowiz.speedrunstats.games.settings;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Settings for the race to the top or bottom of the overworld.
 *
 * @param direction to race to
 * @param targetY custom height to reach, or null for the default of the direction
 * @param wholeTeam whether every team member has to reach the target
 */
public record HeightRaceSettings(Direction direction, Integer targetY, boolean wholeTeam) implements ModeSettings {

    public enum Direction {
        TOP, BOTTOM
    }

    // the build limit, and the top of the uneven bedrock floor
    public static final int DEFAULT_TOP_Y = 320;
    public static final int DEFAULT_BOTTOM_Y = -60;

    public int effectiveTargetY() {
        if (targetY != null) {
            return targetY;
        }
        return direction == Direction.TOP ? DEFAULT_TOP_Y : DEFAULT_BOTTOM_Y;
    }

    public boolean isReached(int y) {
        return direction == Direction.TOP ? y >= effectiveTargetY() : y <= effectiveTargetY();
    }

    @Override
    public GameType type() {
        return GameType.HEIGHT_RACE;
    }

    @Override
    public String variant() {
        String variant = direction.name().toLowerCase();
        if (targetY != null && targetY != (direction == Direction.TOP ? DEFAULT_TOP_Y : DEFAULT_BOTTOM_Y)) {
            variant += "-y=" + targetY;
        }
        return wholeTeam ? variant + "-whole_team" : variant;
    }

    @Override
    public Map<String, String> describe() {
        Map<String, String> settings = new LinkedHashMap<>();
        settings.put("direction", direction.name().toLowerCase());
        settings.put("target_y", String.valueOf(effectiveTargetY()));
        settings.put("whole_team", String.valueOf(wholeTeam));
        return settings;
    }
}
