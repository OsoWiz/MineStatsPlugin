package dev.osowiz.speedrunstats.commands;

import dev.osowiz.speedrunstats.SpeedrunStats;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class GetStructuresCommand extends SpeedrunCommandBase {

    private static String name = "getstructures";
    public GetStructuresCommand(SpeedrunStats plugin)
    {
        super(plugin, name);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (sender instanceof Player player) {
            player.sendMessage("Following structures are from bukkit");
            for(var entry: Bukkit.getStructureManager().getStructures().entrySet())
            {
                plugin.getLogger().info("Structure key: " + entry.getKey());
            }
            player.sendMessage("Following structures are from server");

            for(var entry: this.plugin.getServer().getStructureManager().getStructures().entrySet())
            {
                plugin.getLogger().info("Structure key: " + entry.getKey());
            }
            return true;
        }
        return false;
    }

    @Override
    public boolean isDebug() {
        return true;
    }


}
