package dev.osowiz.speedrunstats.games.settings;

import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Settings for the boss slaying game.
 *
 * @param bosses to slay
 * @param ordered whether the bosses must be slain in the listed order
 */
public record BossHuntSettings(List<Boss> bosses, boolean ordered) implements ModeSettings {

    /**
     * Constant names match the Bukkit entity type names.
     */
    public enum Boss {
        ENDER_DRAGON, WITHER, ELDER_GUARDIAN, WARDEN;

        public String getKey() {
            return name().toLowerCase();
        }

        public static Boss fromName(String name) {
            for (Boss boss : values()) {
                if (boss.name().equalsIgnoreCase(name)) {
                    return boss;
                }
            }
            return null;
        }
    }

    public BossHuntSettings {
        bosses = bosses.isEmpty() ? List.of(Boss.ENDER_DRAGON) : bosses.stream().distinct().toList();
        ordered = ordered && bosses.size() > 1;
    }

    public static BossHuntSettings fromNames(List<String> names, boolean ordered) {
        return new BossHuntSettings(names.stream().map(Boss::fromName).filter(Objects::nonNull).toList(), ordered);
    }

    public List<String> bossKeys() {
        return bosses.stream().map(Boss::getKey).toList();
    }

    @Override
    public GameType type() {
        return GameType.BOSS_HUNT;
    }

    @Override
    public String variant() {
        if (ordered) {
            return "ordered=" + String.join(",", bossKeys());
        }
        return "any=" + String.join(",", bossKeys().stream().sorted().toList());
    }

    @Override
    public Map<String, String> describe() {
        return Map.of("bosses", String.join(",", bossKeys()), "ordered", String.valueOf(ordered));
    }
}
