package dev.osowiz.speedrunstats.games;

import dev.osowiz.speedrunstats.SpeedrunStats;
import dev.osowiz.speedrunstats.games.settings.BingoSettings;
import dev.osowiz.speedrunstats.listeners.BingoAdvancementListener;
import dev.osowiz.speedrunstats.util.SpeedRunner;
import dev.osowiz.speedrunstats.util.SpeedrunConfig;
import org.bukkit.Bukkit;
import org.bukkit.NamespacedKey;
import org.bukkit.advancement.Advancement;
import org.bukkit.advancement.AdvancementProgress;

import java.util.*;

/**
 * First to complete the required number of achievements from a shared card wins.
 */
public class BingoGame extends ObjectiveGame {

    private final BingoSettings settings;
    private List<String> card = List.of();

    public BingoGame(SpeedrunStats plugin, SpeedrunConfig config, BingoSettings settings) {
        super(plugin, config, settings);
        this.settings = settings;
        addListener(new BingoAdvancementListener(plugin, this));
    }

    @Override
    protected boolean prepare() {
        card = settings.drawCard(new Random(), key -> findAdvancement(key) != null);
        if (card.isEmpty()) {
            getLogger().warning("None of the configured achievements exist, cannot start bingo.");
            return false;
        }
        return true;
    }

    @Override
    protected void onStart() {
        // achievements earned earlier would never trigger again, so revoke them
        for (String key : card) {
            Advancement advancement = findAdvancement(key);
            for (SpeedRunner runner : getRunners()) {
                AdvancementProgress progress = runner.spigotPlayer.getAdvancementProgress(advancement);
                new ArrayList<>(progress.getAwardedCriteria()).forEach(progress::revokeCriteria);
            }
        }
    }

    private static Advancement findAdvancement(String key) {
        NamespacedKey namespacedKey = NamespacedKey.fromString(key);
        return namespacedKey == null ? null : Bukkit.getAdvancement(namespacedKey);
    }

    private int required() {
        return Math.min(settings.required(), card.size());
    }

    @Override
    protected ObjectiveProgress createProgress(List<SpeedRunner> members) {
        return new ObjectiveProgress(card, false, required());
    }

    @Override
    protected double parTimeInSeconds() {
        return 1800.d;
    }

    @Override
    public List<String> describeObjectives(SpeedRunner runner) {
        if (card.isEmpty()) {
            return List.of("Bingo: the card is revealed when the game starts.");
        }
        List<String> lines = new ArrayList<>();
        lines.add("Bingo: be the first to get " + required() + " of these achievements:");
        card.forEach(goal -> lines.add(formatGoal(runner, goal)));
        return lines;
    }

    @Override
    public Map<String, String> getSettingsDescription() {
        Map<String, String> description = new HashMap<>(super.getSettingsDescription());
        description.put("card", String.join(",", card));
        return description;
    }
}
