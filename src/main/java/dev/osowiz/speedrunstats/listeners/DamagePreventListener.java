package dev.osowiz.speedrunstats.listeners;

import dev.osowiz.speedrunstats.SpeedrunStats;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.entity.EntityDamageEvent;

public class DamagePreventListener extends SpeedrunListenerBase {

    public static final String name = "DamagePreventListener";
    public DamagePreventListener(SpeedrunStats plugin) {
        super(plugin, "DamagePreventListener");
    }

    @EventHandler
    public void onEntityDamage(EntityDamageEvent event) {
        if (event.getEntity() instanceof Player player) {
            event.setCancelled(true);
        }
    }
}
