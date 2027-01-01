package dev.osowiz.speedrunstats.games;

import dev.osowiz.speedrunstats.SpeedrunStats;
import dev.osowiz.speedrunstats.games.settings.HeightRaceSettings;
import dev.osowiz.speedrunstats.listeners.HeightListener;
import dev.osowiz.speedrunstats.util.SpeedRunner;
import dev.osowiz.speedrunstats.util.SpeedrunConfig;

import java.util.List;

/**
 * First to reach the top or the bottom of the overworld wins.
 * The goals of a competitor are its members arriving at the target height.
 */
public class HeightRaceGame extends ObjectiveGame {

    private final HeightRaceSettings settings;

    public HeightRaceGame(SpeedrunStats plugin, SpeedrunConfig config, HeightRaceSettings settings) {
        super(plugin, config, settings);
        this.settings = settings;
        addListener(new HeightListener(plugin, this));
    }

    public boolean isTargetHeight(int y) {
        return settings.isReached(y);
    }

    public void reachedTarget(SpeedRunner runner) {
        completeObjective(runner, runner.uid.toString());
    }

    @Override
    protected ObjectiveProgress createProgress(List<SpeedRunner> members) {
        List<String> goals = members.stream().map(member -> member.uid.toString()).toList();
        return new ObjectiveProgress(goals, false, settings.wholeTeam() ? goals.size() : 1);
    }

    @Override
    protected String goalName(String goal) {
        return "the " + settings.direction().name().toLowerCase() + " of the world";
    }

    @Override
    protected double parTimeInSeconds() {
        return 600.d;
    }

    @Override
    public List<String> describeObjectives(SpeedRunner runner) {
        String who = settings.wholeTeam() ? "Get your whole team" : "Be the first";
        return List.of(who + " to the " + settings.direction().name().toLowerCase()
                + " of the world (y = " + settings.effectiveTargetY() + ")!");
    }
}
