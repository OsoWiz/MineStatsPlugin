package dev.osowiz.speedrunstats.listeners;

import dev.osowiz.speedrunstats.SpeedrunStats;
import dev.osowiz.speedrunstats.games.HeightRaceGame;
import dev.osowiz.speedrunstats.util.SpeedRunner;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.event.EventHandler;
import org.bukkit.event.player.PlayerMoveEvent;

public class HeightListener extends SpeedrunListenerBase {

    private final HeightRaceGame game;
    public static final String name = "HeightListener";

    public HeightListener(SpeedrunStats plugin, HeightRaceGame game) {
        super(plugin, name);
        this.game = game;
    }

    @EventHandler
    public void onPlayerMove(PlayerMoveEvent event) {
        Location to = event.getTo();
        // this event is frequent, so bail out early
        if (!game.isOn || to == null || to.getWorld().getEnvironment() != World.Environment.NORMAL
                || !game.isTargetHeight(to.getBlockY())) {
            return;
        }
        SpeedRunner runner = game.getRunnerByID(event.getPlayer().getUniqueId());
        if (runner != null) {
            game.reachedTarget(runner);
        }
    }
}
