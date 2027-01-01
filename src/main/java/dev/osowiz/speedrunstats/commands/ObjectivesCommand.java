package dev.osowiz.speedrunstats.commands;

import dev.osowiz.speedrunstats.SpeedrunStats;
import dev.osowiz.speedrunstats.games.Game;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class ObjectivesCommand extends SpeedrunCommandBase {

    public static final String name = "objectives";
    private final Game game;

    public ObjectivesCommand(SpeedrunStats plugin, Game game) {
        super(plugin, name);
        this.game = game;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            return false;
        }
        game.describeObjectives(game.getRunnerByID(player.getUniqueId())).forEach(player::sendMessage);
        return true;
    }

    @Override
    public boolean isDebug() {
        return false;
    }
}
