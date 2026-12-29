package dev.osowiz.speedrunstats.commands;

import dev.osowiz.speedrunstats.SpeedrunStats;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;

public abstract class SpeedrunCommandBase implements CommandExecutor {

    // TODO some kind of registering system
    // public static ArrayList<Class<SpeedrunCommandBase>> registeredPlugins = new ArrayList<>();
    protected SpeedrunStats plugin;
    protected String name;
    public SpeedrunCommandBase(SpeedrunStats plugin, String name) {
        this.plugin = plugin;
        this.name = name;
    }

    public abstract boolean onCommand(CommandSender sender, Command command, String label, String[] args);

    public String getName()
    {
        return name;
    }
    public abstract boolean isDebug();
}
