package dev.osowiz.speedrunstats.util;

import dev.osowiz.speedrunstats.games.settings.*;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.loot.LootTable;

import java.util.Set;
import java.util.Locale;

public class SpeedrunConfig {

    FileConfiguration fileconfig;

    public final int standardTeamSize;
    public final String gameMode;
    public final boolean preventMovement;
    public final double catchupCooldown;
    public final LootTable lootTable;
    public final GameType gameType;
    public final Set<Modifier> modifiers;
    public final FormationStrategy teamFormation;
    public final RafflePolicy teamPolicy;
    public final int teamSizeOrCount;
    public SpeedrunConfig(FileConfiguration fileconfig) {
        this.fileconfig = fileconfig;
        standardTeamSize = fileconfig.getInt("standard_team_size");
        gameMode = fileconfig.getString("gamemode");
        preventMovement = fileconfig.getBoolean("prevent_movement_at_start");
        catchupCooldown = fileconfig.getDouble("catchup_cooldown");
        String lootTableString = fileconfig.getString("loot_table");
        switch (lootTableString) {
            default:
                lootTable = new StandardPiglinLootTable();
        }
        gameType = GameType.fromKey(gameMode);
        modifiers = Modifier.fromKeys(fileconfig.getStringList("modifiers"));
        teamFormation = FormationStrategy.valueOf(fileconfig.getString("team_formation", "SIZE").toUpperCase(Locale.ROOT));
        teamPolicy = RafflePolicy.valueOf(fileconfig.getString("team_policy", "RANDOM").toUpperCase(Locale.ROOT));
        teamSizeOrCount = fileconfig.getInt("team_size_or_count", Math.max(1, standardTeamSize));
        if (teamSizeOrCount < 1) throw new IllegalArgumentException("team_size_or_count must be positive");
    }

    public BingoSettings bingoSettings() {
        boolean fixed = "fixed".equalsIgnoreCase(fileconfig.getString("bingo.selection"));
        return new BingoSettings(
                fixed ? BingoSettings.Selection.FIXED : BingoSettings.Selection.RANDOM,
                fileconfig.getInt("bingo.card_size", 5),
                fileconfig.getInt("bingo.required"),
                fileconfig.getStringList("bingo.pool"),
                fileconfig.getStringList("bingo.card"));
    }

    public BossHuntSettings bossHuntSettings() {
        return BossHuntSettings.fromNames(
                fileconfig.getStringList("boss_hunt.bosses"),
                fileconfig.getBoolean("boss_hunt.ordered"));
    }

    public HeightRaceSettings heightRaceSettings() {
        boolean bottom = "bottom".equalsIgnoreCase(fileconfig.getString("height_race.direction"));
        return new HeightRaceSettings(
                bottom ? HeightRaceSettings.Direction.BOTTOM : HeightRaceSettings.Direction.TOP,
                fileconfig.isInt("height_race.target_y") ? fileconfig.getInt("height_race.target_y") : null,
                fileconfig.getBoolean("height_race.whole_team"));
    }

    public static boolean isValid(FileConfiguration fileconfig) {
        return fileconfig.contains("standard_team_size")
                && fileconfig.contains("gamemode")
                && fileconfig.contains("prevent_movement_at_start")
                && fileconfig.contains("db_connectionstring")
                && fileconfig.contains("delete_worlds_on_startup");
    }

}
