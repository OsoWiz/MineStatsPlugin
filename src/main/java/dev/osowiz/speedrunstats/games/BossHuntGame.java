package dev.osowiz.speedrunstats.games;

import dev.osowiz.speedrunstats.SpeedrunStats;
import dev.osowiz.speedrunstats.games.settings.BossHuntSettings;
import dev.osowiz.speedrunstats.listeners.BossKillListener;
import dev.osowiz.speedrunstats.listeners.EndCrystalDestroyer;
import dev.osowiz.speedrunstats.util.SpeedRunner;
import dev.osowiz.speedrunstats.util.SpeedrunConfig;

import java.util.ArrayList;
import java.util.List;

/**
 * First to slay the configured bosses wins.
 */
public class BossHuntGame extends ObjectiveGame {

    private final BossHuntSettings settings;

    public BossHuntGame(SpeedrunStats plugin, SpeedrunConfig config, BossHuntSettings settings) {
        super(plugin, config, settings);
        this.settings = settings;
        addListener(new BossKillListener(plugin, this));
        if (settings.bosses().contains(BossHuntSettings.Boss.ENDER_DRAGON)) {
            addListener(new EndCrystalDestroyer(plugin));
        }
    }

    @Override
    protected ObjectiveProgress createProgress(List<SpeedRunner> members) {
        return new ObjectiveProgress(settings.bossKeys(), settings.ordered(), settings.bosses().size());
    }

    @Override
    protected double parTimeInSeconds() {
        return 3600.d;
    }

    @Override
    public List<String> describeObjectives(SpeedRunner runner) {
        List<String> lines = new ArrayList<>();
        lines.add("Boss hunt: be the first to slay these bosses"
                + (settings.ordered() ? " in this order:" : ":"));
        settings.bossKeys().forEach(boss -> lines.add(formatGoal(runner, boss)));
        return lines;
    }
}
