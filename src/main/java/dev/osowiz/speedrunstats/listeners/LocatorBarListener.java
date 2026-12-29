package dev.osowiz.speedrunstats.listeners;

import dev.osowiz.speedrunstats.SpeedrunStats;
import org.bukkit.GameRule;
import org.bukkit.World;
import org.bukkit.event.EventHandler;
import org.bukkit.event.player.PlayerChangedWorldEvent;
import org.bukkit.event.player.PlayerJoinEvent;

import java.util.ArrayList;

public class LocatorBarListener extends SpeedrunListenerBase {
    public static String name = "LocatorBarListener";
    private final ArrayList<Boolean> handledDimensions = new ArrayList<>(3);
    private static int WORLD_OVERWORLD = 0;
    private static int WORLD_NETHER = 1;
    private static int WORLD_END = 2;
    public LocatorBarListener(SpeedrunStats plugin) {
        super(plugin, name);
        handledDimensions.add(false);
        handledDimensions.add(false);
        handledDimensions.add(false);
    }

    @EventHandler
    public void playerConnectEvent(PlayerJoinEvent event) {
        World playersWorld = event.getPlayer().getWorld();
        this.plugin.getLogger().info("Turning locator bar off for world " + playersWorld.getName());
        doTurnOffLocatorBar(playersWorld);
    }

    @EventHandler
    public void onWorldChange(PlayerChangedWorldEvent event)
    {
        World playersWorld = event.getPlayer().getWorld();
        this.plugin.getLogger().info("Turning locator bar off for world " + playersWorld.getName());
        doTurnOffLocatorBar(playersWorld);
    }

    private void doTurnOffLocatorBar(World world) {
        if (world.getEnvironment() == World.Environment.NORMAL && !handledDimensions.get(WORLD_OVERWORLD)) {
                world.setGameRule(GameRule.LOCATOR_BAR, false);
                handledDimensions.set(WORLD_OVERWORLD, true);
        } else if (world.getEnvironment() == World.Environment.NETHER && !handledDimensions.get(WORLD_NETHER)) {
                world.setGameRule(GameRule.LOCATOR_BAR, false);
                handledDimensions.set(WORLD_NETHER, true);
        } else if (world.getEnvironment() == World.Environment.THE_END && !handledDimensions.get(WORLD_END)) {
                world.setGameRule(GameRule.LOCATOR_BAR, false);
                handledDimensions.set(WORLD_END, true);
        }

        if (handledDimensions.stream().allMatch(x -> x)) {
            this.plugin.getLogger().info("Locator bar turned off for all dimensions, unregistering listener.");
            this.unregister();
        }
    }
}
