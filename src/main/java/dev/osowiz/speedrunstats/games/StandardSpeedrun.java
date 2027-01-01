package dev.osowiz.speedrunstats.games;

import dev.osowiz.speedrunstats.SpeedrunStats;
import dev.osowiz.speedrunstats.games.settings.StandardSettings;
import dev.osowiz.speedrunstats.listeners.*;
import dev.osowiz.speedrunstats.util.*;

import java.util.List;

/**
 * The classic speedrun: first to kill the ender dragon wins.
 */
public class StandardSpeedrun extends Game {

    public StandardSpeedrun(SpeedrunStats plugin, SpeedrunConfig config) {
        super(plugin, config, new StandardSettings());
        addListener(new StandardAdvancementListener(plugin, this));
        addListener(new EndCrystalDestroyer(plugin));
        // addListener(new SpawnerFortifier(plugin));
    }

    @Override
    public int getProgress(SpeedRunner runner) {
        return runner.stats.currentObjectiveID;
    }

    @Override
    public List<String> describeObjectives(SpeedRunner runner) {
        String goal = "Speedrun: be the first to kill the ender dragon!";
        if (runner == null || runner.stats.currentObjectiveID > StandardSpeedrunScoring.finalMission) {
            return List.of(goal);
        }
        return List.of(goal, "Next objective: " + StandardSpeedrunScoring.coreObjectives[runner.stats.currentObjectiveID]);
    }

    @Override
    public int calculateFinalScore(SpeedRunner runner, float averageRank)
    {
        int baseScore = runner.stats.getPoints();
        baseScore += StandardSpeedrunScoring.calculateDeathScore(runner.stats.getDeaths());
        if(isTeamGame() && -1 < runner.teamID )
        {
            SpeedrunTeam runnerTeam = getTeamByID(runner.teamID);
            baseScore += StandardSpeedrunScoring.getEyeOfEnderScore(runnerTeam);
            baseScore = (int) ((float) baseScore * StandardSpeedrunScoring.calculateEloBoost(averageRank, runnerTeam.getAverageRank()));
        } else {
            baseScore += StandardSpeedrunScoring.getEyeOfEnderScore(runner);
            baseScore = (int) ((float) baseScore * StandardSpeedrunScoring.calculateEloBoost(averageRank, runner.rank.getCode()) );
        }

        if(runner.time < Double.POSITIVE_INFINITY)
        {
            double oneHour = 3600.d;
            double ratio = oneHour / runner.time;
            baseScore = (int) (baseScore * Math.max(1.d, ratio));
        }

        return baseScore;
    }

}
