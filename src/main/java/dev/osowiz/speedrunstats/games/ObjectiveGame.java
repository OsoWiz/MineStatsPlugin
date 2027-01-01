package dev.osowiz.speedrunstats.games;

import dev.osowiz.speedrunstats.SpeedrunStats;
import dev.osowiz.speedrunstats.games.settings.ModeSettings;
import dev.osowiz.speedrunstats.util.*;
import org.bukkit.ChatColor;

import java.util.*;

/**
 * Base for game modes where the first competitor to complete enough goals wins.
 */
public abstract class ObjectiveGame extends Game {

    private final Map<String, ObjectiveProgress> progressByCompetitor = new HashMap<>();

    protected ObjectiveGame(SpeedrunStats plugin, SpeedrunConfig config, ModeSettings settings) {
        super(plugin, config, settings);
    }

    /**
     * @return fresh progress for a competitor consisting of the given members.
     */
    protected abstract ObjectiveProgress createProgress(List<SpeedRunner> members);

    /**
     * Winning faster than this gives a score multiplier.
     */
    protected abstract double parTimeInSeconds();

    private ObjectiveProgress progressOf(SpeedRunner runner) {
        List<SpeedRunner> members = getCompetitorMembers(runner);
        String key = isTeamGame() && runner.teamID > SpeedrunTeam.NONE
                ? "team:" + runner.teamID
                : runner.uid.toString();
        return progressByCompetitor.computeIfAbsent(key, ignored -> createProgress(members));
    }

    /**
     * Marks the goal completed for the runner and their team, finishing the game if it was the last one needed.
     * Does nothing while the game is not on.
     */
    public void completeObjective(SpeedRunner runner, String goal) {
        if (!isOn) {
            return;
        }
        ObjectiveProgress progress = progressOf(runner);
        if (!progress.complete(goal)) {
            return;
        }
        getCompetitorMembers(runner).forEach(member -> member.stats.addPoints(ObjectiveScoring.POINTS_PER_OBJECTIVE));
        broadcastMessage(runner.getName() + " completed " + ChatColor.BOLD + goalName(goal) + ChatColor.RESET
                + " (" + progress.count() + "/" + progress.required() + ")");
        if (progress.isComplete()) {
            finish(runner);
        }
    }

    /**
     * @return human readable name of a goal.
     */
    protected String goalName(String goal) {
        return goal.replace('_', ' ');
    }

    protected String formatGoal(SpeedRunner runner, String goal) {
        boolean done = runner != null && progressOf(runner).isCompleted(goal);
        return (done ? ChatColor.GREEN + "[x] " : "[ ] ") + goalName(goal) + ChatColor.RESET;
    }

    @Override
    public int getProgress(SpeedRunner runner) {
        return progressOf(runner).count();
    }

    @Override
    public int calculateFinalScore(SpeedRunner runner, float averageRank) {
        float competitorRank = isTeamGame() && runner.teamID > SpeedrunTeam.NONE
                ? getTeamByID(runner.teamID).getAverageRank()
                : runner.rank.getCode();
        return ObjectiveScoring.score(
                runner.stats.getPoints(),
                StandardSpeedrunScoring.calculateDeathScore(runner.stats.getDeaths()),
                runner.time,
                parTimeInSeconds(),
                StandardSpeedrunScoring.calculateEloBoost(averageRank, competitorRank));
    }
}
