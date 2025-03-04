package dev.osowiz.speedrunstats.util;

import org.bukkit.Location;
import org.bukkit.util.Vector;

public class CubicReplayNode {

    private final long start;

    private final long end;

    private final TimedLocation[] locations;

    public CubicReplayNode(TimedLocation a, TimedLocation b, TimedLocation c, TimedLocation d)
    {
        this.locations = new TimedLocation[]{a, b, c, d};
        this.start = a.getTime();
        this.end = d.getTime();
    }

    /**
     * Returns the duration of this replaynode in milliseconds.
     * @return duration of this node.
     */
    public long getDuration()
    {
        return end - start;
    }


    /**
     * Cubic bezier (spline) interpolation between 4 nodes. t is the ratio between 0 and 1.
     * @param time is the time to get location for. Retrieve using System.currentTimeMillis()
     * @return
     */
    public Location cubicBezier(long time, long approxMsToNextTick)
    {
        double inverseDuration = 1.0 / getDuration();
        double t = (double) (time - start) * inverseDuration; // between 0 and 1
        double t1 = (time + approxMsToNextTick - start) * inverseDuration;
        TimedLocation a = this.locations[0];
        TimedLocation b = this.locations[1];
        TimedLocation c = this.locations[2];
        TimedLocation d = this.locations[3];
        Location interpolatedLocation = TimedLocation.cubicBezier(a, b, c , d, t);
        Location approximateNext = TimedLocation.cubicBezier(a, b, c, d, t1);
        Vector direction = approximateNext.toVector().subtract(interpolatedLocation.toVector());
        interpolatedLocation.setDirection(direction);
        return interpolatedLocation;
    }


    public Location cubicBezier(long time)
    {
        return cubicBezier(time, 50); // default server tickrate is 20 so 50ms is considering once a tick.
    }


}
