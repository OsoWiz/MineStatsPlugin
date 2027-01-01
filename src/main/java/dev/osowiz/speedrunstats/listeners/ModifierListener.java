package dev.osowiz.speedrunstats.listeners;

import dev.osowiz.speedrunstats.SpeedrunStats;
import dev.osowiz.speedrunstats.games.Game;
import dev.osowiz.speedrunstats.games.settings.Modifier;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;

/**
 * Keeps the game modifiers applied to runners.
 */
public class ModifierListener extends SpeedrunListenerBase {

    private final Game game;
    public static final String name = "ModifierListener";

    public ModifierListener(SpeedrunStats plugin, Game game) {
        super(plugin, name);
        this.game = game;
    }

    public static void apply(Modifier modifier, Player player) {
        if (modifier == Modifier.ELYTRA) {
            PlayerInventory inventory = player.getInventory();
            ItemStack elytra = new ItemStack(Material.ELYTRA);
            if (inventory.contains(Material.ELYTRA)) {
                return; // inventory was kept
            }
            if (inventory.getChestplate() == null) {
                inventory.setChestplate(elytra);
            } else if (inventory.getChestplate().getType() != Material.ELYTRA) {
                inventory.addItem(elytra);
            } else {
                return;
            }
            inventory.addItem(new ItemStack(Material.FIREWORK_ROCKET, 64));
        }
    }

    @EventHandler
    public void onPlayerRespawn(PlayerRespawnEvent event) {
        Player player = event.getPlayer();
        if (game.isOn && game.containsPlayer(player)) {
            game.getModifiers().forEach(modifier -> apply(modifier, player));
        }
    }
}
