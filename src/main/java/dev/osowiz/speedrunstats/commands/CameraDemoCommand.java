package dev.osowiz.speedrunstats.commands;

import dev.osowiz.speedrunstats.SpeedrunStats;
import dev.osowiz.speedrunstats.util.TimedLocation;
import org.bukkit.Location;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.util.Vector;

import java.util.ArrayList;
import java.util.Random;

import static org.bukkit.GameMode.SPECTATOR;

public class CameraDemoCommand extends SpeedrunCommandBase {

    private static String name = "demo";
    private Random rand = new Random();

    public CameraDemoCommand(SpeedrunStats plugin)
    {
        super(plugin, name);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if(!(sender instanceof Player player))
            return false;

        player.sendMessage("Welcome to camera demo!");
        player.setGameMode(SPECTATOR);
        ArrayList<TimedLocation> demoPath = getDemoPath(player.getLocation()); // demo paths work as control points.
        return false;
    }

    @Override
    public String getName() {
        return "demo";
    }

    @Override
    public boolean isDebug() {
        return true;
    }

    private ArrayList<TimedLocation> getDemoPath(Location currentLocation)
    {
        ArrayList<TimedLocation> demoPath = new ArrayList<>();
        TimedLocation start = new TimedLocation(currentLocation, 0);
        demoPath.add(start);
        int pathLength = 3 +  rand.nextInt(4, 12);
        long time = 1000;
        Vector nextDirection = currentLocation.getDirection();
        Location nextLocation = currentLocation.clone().add(nextDirection);
        for(int i = 0; i < pathLength; i++)
        {
            int factor = rand.nextInt(2, 20);
            nextDirection = nextDirection.clone().add(new Vector(rand.nextDouble(), rand.nextDouble(), rand.nextDouble()).multiply(factor));
            nextLocation = nextLocation.clone().add(nextDirection);
            demoPath.add(new TimedLocation(nextLocation, time));
            time += 1000L * rand.nextInt(1, 3);
        }

        return demoPath;
    }

}
