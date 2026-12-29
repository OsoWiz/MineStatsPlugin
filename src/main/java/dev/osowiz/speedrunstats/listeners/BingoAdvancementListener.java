package dev.osowiz.speedrunstats.listeners;

import dev.osowiz.speedrunstats.SpeedrunStats;
import dev.osowiz.speedrunstats.games.BingoGame;
import dev.osowiz.speedrunstats.util.SpeedRunner;
import org.bukkit.NamespacedKey;
import org.bukkit.event.EventHandler;
import org.bukkit.event.player.PlayerAdvancementDoneEvent;

public class BingoAdvancementListener extends SpeedrunListenerBase {

    private final BingoGame game;
    public static final String name = "BingoAdvancementListener";

    public BingoAdvancementListener(SpeedrunStats plugin, BingoGame game) {
        super(plugin, name);
        this.game = game;
    }

    @EventHandler
    public void onAdvancement(PlayerAdvancementDoneEvent event) {
        SpeedRunner runner = game.getRunnerByID(event.getPlayer().getUniqueId());
        if (runner == null) {
            return;
        }
        NamespacedKey key = event.getAdvancement().getKey();
        // cards may list vanilla achievements without the namespace
        if (key.getNamespace().equals(NamespacedKey.MINECRAFT)) {
            game.completeObjective(runner, key.getKey());
        }
        game.completeObjective(runner, key.toString());
    }
}
