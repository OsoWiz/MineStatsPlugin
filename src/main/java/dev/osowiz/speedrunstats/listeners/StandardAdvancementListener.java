package dev.osowiz.speedrunstats.listeners;

import dev.osowiz.speedrunstats.SpeedrunStats;
import dev.osowiz.speedrunstats.games.StandardSpeedrun;
import dev.osowiz.speedrunstats.util.*;
import org.bukkit.event.EventHandler;
import org.bukkit.event.player.PlayerAdvancementDoneEvent;

import static dev.osowiz.speedrunstats.util.StandardSpeedrunScoring.noMission;

public class StandardAdvancementListener extends SpeedrunListenerBase {

    private final StandardSpeedrun game;
    public static final String name = "StandardAdvancementListener";
    public StandardAdvancementListener(SpeedrunStats plugin, StandardSpeedrun speedrunGame) {
        super(plugin, name);
        this.game = speedrunGame;
    }

    @EventHandler
    public void onAdvancement(PlayerAdvancementDoneEvent event) {
        SpeedRunner runner = game.getRunnerByID(event.getPlayer().getUniqueId());
        if(runner == null) {
            return;
        }
        String advancementKey = event.getAdvancement().getKey().getKey();
        AdvancementResult res = StandardSpeedrunScoring.getScoreForAdvancement(advancementKey);
        SpeedrunTeam team = null;
        if(game.isTeamGame() && res.getAdvancementLevel() > noMission)
        {   // team advancement
            team = game.getTeamByID(runner.teamID);
            team.advancementDone(res);
        }
        else {
            runner.advancementDone(res);
        }

        if(res.getAdvancementLevel() == StandardSpeedrunScoring.finalMission)
        {
            game.finish(runner);
            this.unregister(); // no more advancements points
        }
    } // end of function

}
