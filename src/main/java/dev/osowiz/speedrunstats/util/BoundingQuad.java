package dev.osowiz.speedrunstats.util;

import org.bukkit.util.Vector;

public class BoundingQuad {

    private double x1, x2, z1, z2;

    /**
     * Creates a bounding quad with the given coordinates.
     * @param x1 minimum x
     * @param x2 maximum x
     * @param z1 minimum z
     * @param z2 maximum z
     */
    public BoundingQuad(double x1, double x2, double z1, double z2) {
        this.x1 = x1;
        this.x2 = x2;
        this.z1 = z1;
        this.z2 = z2;
    }

    public BoundingQuad(Vector min, Vector max) {
        this.x1 = min.getX();
        this.x2 = max.getX();
        this.z1 = min.getZ();
        this.z2 = max.getZ();
    }

    public BoundingQuad(Vector center, double radius) {
        this.x1 = center.getX() - radius;
        this.x2 = center.getX() + radius;
        this.z1 = center.getZ() - radius;
        this.z2 = center.getZ() + radius;
    }

    public boolean contains(double x, double z) {
        return x >= x1 && x <= x2 && z >= z1 && z <= z2;
    }

    public boolean contains(Vector vec)
    {
        return contains(vec.getX(), vec.getZ());
    }

    public BoundingQuad union(BoundingQuad other) {
        return new BoundingQuad(Math.min(x1, other.x1), Math.max(x2, other.x2), Math.min(z1, other.z1), Math.max(z2, other.z2));
    }

    public BoundingQuad intersection(BoundingQuad other) {
        return new BoundingQuad(Math.max(x1, other.x1), Math.min(x2, other.x2), Math.max(z1, other.z1), Math.min(z2, other.z2));
    }

    public double getXMin() {
        return x1;
    }

    public double getXMax() {
        return x2;
    }

    public double getZMin() {
        return z1;
    }

    public double getZMax() {
        return z2;
    }

}
