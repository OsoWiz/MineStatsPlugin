package dev.osowiz.speedrunstats.listeners;

import dev.osowiz.speedrunstats.SpeedrunStats;
import dev.osowiz.speedrunstats.games.BossHuntGame;
import dev.osowiz.speedrunstats.games.settings.BossHuntSettings;
import dev.osowiz.speedrunstats.util.SpeedRunner;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.entity.EntityDeathEvent;

public class BossKillListener extends SpeedrunListenerBase {

    private final BossHuntGame game;
    public static final String name = "BossKillListener";

    public BossKillListener(SpeedrunStats plugin, BossHuntGame game) {
        super(plugin, name);
        this.game = game;
    }

    @EventHandler
    public void onBossDeath(EntityDeathEvent event) {
        BossHuntSettings.Boss boss = BossHuntSettings.Boss.fromName(event.getEntityType().name());
        if (boss == null) {
            return;
        }
        Player killer = event.getEntity().getKiller();
        // e.g. explosions caused by a player
        if (killer == null && event.getDamageSource().getCausingEntity() instanceof Player causingPlayer) {
            killer = causingPlayer;
        }
        if (killer == null) {
            return;
        }
        SpeedRunner runner = game.getRunnerByID(killer.getUniqueId());
        if (runner != null) {
            game.completeObjective(runner, boss.getKey());
        }
    }
}
