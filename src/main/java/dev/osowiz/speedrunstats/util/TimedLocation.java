package dev.osowiz.speedrunstats.util;

import org.bukkit.Location;
import org.bukkit.util.Vector;

public class TimedLocation {

    private Location location;
    private long time;


    public TimedLocation(Location location, long time) {
        this.location = location;
        this.time = time;
    }


    public Location getLocation() {
        return location;
    }

    public long getTime() {
        return time;
    }


    /**
     * Linearly interpolates between this replay node and the other replay node. Other being the "target" node. Ratio of 1 would return the other node, ratio of 0 would return this node.
     * @param other
     * @param ratio
     * @return
     */
    public TimedLocation interpolateLinear(TimedLocation other, double ratio)
    {
        Location interpolatedLocation = location.clone().add(other.location.clone().subtract(location).multiply(ratio));
        float interpolatedYaw = (float) (location.getYaw() + (other.location.getYaw() - location.getYaw()) * ratio);
        float interpolatedPitch = (float) (location.getPitch() + (other.location.getPitch() - location.getPitch()) * ratio);
        interpolatedLocation.setYaw(interpolatedYaw);
        interpolatedLocation.setPitch(interpolatedPitch);
        long interpolatedTime = (long) (time + (other.time - time) * ratio);
        return new TimedLocation(interpolatedLocation, interpolatedTime);
    }

    /**
     * Smoothly interpolates between this replay node and the other replay node using smoothstep. Other being the "target" node. Ratio of 1 would return the other node, ratio of 0 would return this node.
     * @param other
     * @param ratio
     * @return
     */
    public TimedLocation interpolateSmooth(TimedLocation other, double ratio)
    {
        double trueRatio = (3 * ratio * ratio) - (2 * ratio * ratio * ratio);
        Location interpolatedLocation = location.clone().add(other.location.clone().subtract(location).multiply(trueRatio));
        float interpolatedYaw = (float) (location.getYaw() + (other.location.getYaw() - location.getYaw()) * trueRatio);
        float interpolatedPitch = (float) (location.getPitch() + (other.location.getPitch() - location.getPitch()) * trueRatio);
        interpolatedLocation.setYaw(interpolatedYaw);
        interpolatedLocation.setPitch(interpolatedPitch);
        long interpolatedTime = (long) (time + (other.time - time) * trueRatio);
        return new TimedLocation(interpolatedLocation, interpolatedTime);
    }

    public static TimedLocation interpolateLinear(TimedLocation a, TimedLocation b, double ratio)
    {
        return a.interpolateLinear(b, ratio);
    }

    public static TimedLocation interpolateSmooth(TimedLocation a, TimedLocation b, double ratio)
    {
        return a.interpolateSmooth(b, ratio);
    }


    public static Vector getDirectionBetweenNodes(TimedLocation a, TimedLocation b)
    {
        return b.location.toVector().subtract(a.location.toVector()).normalize();
    }

    /**
     * Cubic bezier (spline) interpolation between 4 nodes. t is the ratio between 0 and 1.
     * @param a
     * @param b
     * @param c
     * @param d
     * @param t
     * @return
     */
    public static Location cubicBezier(TimedLocation a, TimedLocation b, TimedLocation c, TimedLocation d, double t)
    {
        double t2 = t * t;
        double mt1 = (1-t);
        double w0 = mt1 * mt1 * mt1;
        double w1 = 3 * mt1 * mt1 * t;
        double w2 = 3 * mt1 * t2;
        double w3 = t2 * t;
        Location interpolatedLocation = a.location.clone().multiply(w0).add(b.location.clone().multiply(w1)).add(c.location.clone().multiply(w2)).add(d.location.clone().multiply(w3));
        float interpolatedYaw = (float) (a.location.getYaw() * w0 + b.location.getYaw() * w1 + c.location.getYaw() * w2 + d.location.getYaw() * w3);
        float interpolatedPitch = (float) (a.location.getPitch() * w0 + b.location.getPitch() * w1 + c.location.getPitch() * w2 + d.location.getPitch() * w3);
        interpolatedLocation.setYaw(interpolatedYaw);
        interpolatedLocation.setPitch(interpolatedPitch);
        return interpolatedLocation;
    }


}
