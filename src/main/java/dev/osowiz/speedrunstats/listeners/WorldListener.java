package dev.osowiz.speedrunstats.listeners;

import dev.osowiz.speedrunstats.SpeedrunStats;
import dev.osowiz.speedrunstats.games.Game;
import org.bukkit.GameRule;
import org.bukkit.event.EventHandler;
import org.bukkit.event.world.WorldLoadEvent;

/**
 * WorldListener is used to initialize members available only after the world has loaded.
 */
public class WorldListener extends SpeedrunListenerBase {

    private final Game game;

    public WorldListener(SpeedrunStats plugin, Game game) {
        super(plugin, WorldListener.class.getName());
        this.game = game;
    }

    @EventHandler
    public void onWorldLoad(WorldLoadEvent event) {
        game.registerScoreBoardManager();
        if (!event.getWorld().setGameRule(GameRule.LOCATOR_BAR, false)) {
            plugin.getLogger().warning("Unable to turn off the locator bar for world " + event.getWorld().getName());
        }
        this.unregister();
    }

}
