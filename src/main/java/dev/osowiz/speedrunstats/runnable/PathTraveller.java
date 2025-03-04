package dev.osowiz.speedrunstats.runnable;

import dev.osowiz.speedrunstats.util.TimedLocation;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.ArrayList;

public class PathTraveller extends BukkitRunnable {

    private long prevTime = -1;
    private final ArrayList<TimedLocation> path;
    private final Player player;
    private final int size;

    public PathTraveller(ArrayList<TimedLocation> path, Player player)
    {
        this.path = path;
        this.player = player;
        this.size  = path.size();
    }

    /**
     * Increments the elapsed time and moves the player along the path.
     */
    @Override
    public void run() {
        long elapsedTime = System.currentTimeMillis(); // bit of an incorrect name at first
        if(prevTime < 0)
        {
            prevTime = elapsedTime;
        }
        elapsedTime = elapsedTime - prevTime; // but makes more sense here





    }
}
