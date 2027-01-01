package dev.osowiz.speedrunstats.commands;

import dev.osowiz.speedrunstats.SpeedrunStats;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class ResultsCommand extends SpeedrunCommandBase {
    public ResultsCommand(SpeedrunStats plugin) {
        super(plugin, "results");
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players can open the results menu.");
            return true;
        }
        plugin.openResults(player);
        return true;
    }

    @Override
    public boolean isDebug() {
        return false;
    }
}
