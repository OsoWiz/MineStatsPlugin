package dev.osowiz.speedrunstats.listeners;

import dev.osowiz.speedrunstats.SpeedrunStats;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.entity.EnderCrystal;
import org.bukkit.entity.Entity;
import org.bukkit.event.EventHandler;
import org.bukkit.event.player.PlayerChangedWorldEvent;

import java.util.List;

public class EndCrystalDestroyer extends SpeedrunListenerBase {

    public EndCrystalDestroyer(SpeedrunStats plugin) {
        super(plugin, EndCrystalDestroyer.class.getName());
    }

    @EventHandler
    public void onEndCrystalDestroy(PlayerChangedWorldEvent event) {
        Bukkit.getScheduler().runTaskLater(this.plugin, () -> {
            World playersWorld = event.getPlayer().getWorld();
            if (playersWorld.getEnvironment() == World.Environment.THE_END) {
                this.plugin.getLogger().info("Destroying end crystals..");
                int numCrystals = 0;
                List<Entity> endEntities = playersWorld.getEntities();
                for (Entity entity : endEntities) {
                    if (entity instanceof EnderCrystal) {
                        entity.remove();
                        numCrystals++;
                    }
                }
                this.plugin.getLogger().info("Destroyed " + numCrystals + " crystals!");
                // crystals are destroyed, this can be unregistered
                if (numCrystals > 0) {
                    this.unregister();
                }
            } // end of if
        }, 40L); // end of runnable
    } // end of onEndCrystalDestroy
}
