package dev.osowiz.speedrunstats.runnable;

import dev.osowiz.speedrunstats.util.CubicReplayNode;
import dev.osowiz.speedrunstats.util.TimedLocation;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.ArrayList;

public class PathTraveller extends BukkitRunnable {

    private long prevTime = -1;
    private final ArrayList<CubicReplayNode> path;
    private final Player player;
    private int currentIndex = 0;

    public PathTraveller(ArrayList<TimedLocation> path, Player player)
    {
        this.path = resolveCubicNodes(path);
        int prevend = (path.size() - 1) + 3;
        this.player = player;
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
        if(currentIndex < path.size()) // use cubic bezier interpolation
        {
            CubicReplayNode node = path.get(currentIndex);
            if(elapsedTime > node.getDuration())
            {
                currentIndex++;
                prevTime = System.currentTimeMillis();
            }
            Location location = node.cubicBezier(elapsedTime);
            player.teleport(location);
            player.setVelocity(location.getDirection().multiply(0.1));
        }
        else
        {
            currentIndex = 0;
            prevTime = -1;
            player.teleport(path.getFirst().cubicBezier(0));
        }
    }

    private ArrayList<CubicReplayNode> resolveCubicNodes(ArrayList<TimedLocation> path)
    {
        ArrayList<CubicReplayNode> nodes = new ArrayList<>();
        for(int i = 0; i < path.size() - 3; i+=3)
        {
            nodes.add(new CubicReplayNode(path.get(i), path.get(i + 1), path.get(i + 2), path.get(i + 3)));
        }
        return nodes;
    }
}
