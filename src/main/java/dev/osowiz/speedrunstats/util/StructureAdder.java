package dev.osowiz.speedrunstats.util;

import org.bukkit.*;
import org.bukkit.block.structure.Mirror;
import org.bukkit.block.structure.StructureRotation;
import org.bukkit.generator.structure.GeneratedStructure;
import  org.bukkit.structure.Structure;
import org.bukkit.structure.StructureManager;
import org.bukkit.util.BoundingBox;
import org.bukkit.util.StructureSearchResult;

import java.util.*;

public class StructureAdder {

    private StructureManager manager;
    private World world;
    private Structure fortress;
    private Structure bastion;
    private Random rand = new Random();

    public StructureAdder(StructureManager manager)
    {
        System.out.println("Creating structure adder...");
        for(World world : Bukkit.getWorlds())
        {
            System.out.println("Checking world " + world.getName());
            if(world.getEnvironment() == World.Environment.NETHER)
            {
                this.world = world;
                break;
            }
        }
        if(this.world == null)
        {
            throw new IllegalStateException("No nether world found.");
        }
        this.manager = manager;
        NamespacedKey fortressKey = NamespacedKey.minecraft("fortress");
        NamespacedKey bastionKey = NamespacedKey.minecraft("bastion_remnant");
        NamespacedKey ancientCity = NamespacedKey.minecraft("ancient_city");
        NamespacedKey buriedTreasure = NamespacedKey.minecraft("buried_treasure");
        NamespacedKey desertPyramid = NamespacedKey.minecraft("desert_pyramid");
        NamespacedKey stronghold = NamespacedKey.minecraft("stronghold");
        NamespacedKey shipwreck = NamespacedKey.minecraft("shipwreck");

        this.fortress = manager.getStructure(fortressKey);
        if(this.fortress == null)
        {
            System.out.println("Fortress not found by key, loading...");
            this.fortress = manager.loadStructure(fortressKey);
        }
        this.bastion = manager.getStructure(bastionKey);
        if(this.bastion == null)
        {
            System.out.println("Bastion not found by key, loading...");
            this.bastion = manager.loadStructure(bastionKey);
        }



    }

    public int createMoreNetherStructures()
    {
        // List<GeneratedStructure> generatedStructures = findStructuresInArea(2000, 2000);
        List<GeneratedStructure> generatedStructures = new ArrayList<>();
        List<Location> availableLocations = getAvailableLocations(generatedStructures.stream().map(GeneratedStructure::getBoundingBox).toList());
        if(availableLocations.isEmpty())
        {
            System.out.println("No available locations found.");
            return 0;
        }
        Collections.shuffle(availableLocations);
        int bastionCount = 2;
        int fortressCount = 1;
        for(GeneratedStructure struct : generatedStructures)
        {
            if (struct.getStructure() == org.bukkit.generator.structure.Structure.FORTRESS)
            {
                fortressCount++;
            }
            else if(struct.getStructure() == org.bukkit.generator.structure.Structure.BASTION_REMNANT)
            {
                bastionCount++;
            }
        }
        final int maxPerArea = 8;
        int totalCurrent = bastionCount + fortressCount;
        int placedBastions = 0;
        int placedFortresses = 0;
        for(int i = totalCurrent; i < maxPerArea; i++)
        {
            if(availableLocations.isEmpty())
            {
                break;
            }
            Location location = availableLocations.getFirst();
            Mirror mirror = pickRandomMirroring();
            StructureRotation rotation = pickRandomRotation();
            if(rand.nextInt(totalCurrent) >= bastionCount)
            {
                bastion.place(location, true, rotation, mirror, -1, 1.0f, rand);
                System.out.println("Placed bastion at " + location);
                placedBastions++;
            }
            else
            {
                fortress.place(location, true, rotation, mirror, -1, 1.0f, rand);
                System.out.println("Placed fortress at " + location);
                placedFortresses++;
            }
            availableLocations.removeFirst();
        }
        System.out.println("Placed " + placedBastions + " bastions and " + placedFortresses + " fortresses.");

        return placedBastions + placedFortresses; // placeholder
    }

    private List<Location> getAvailableLocations(List<BoundingBox> usedBoxes)
    {
        BoundingBox worldBox = new BoundingBox(-1000, 0, -1000, 1000, 256, 1000);
        /*for(var box : usedBoxes)
        { // todo remove used boxes from world box
        }*/

        ArrayList<Location> locations = new ArrayList<>();
        Location allowedLocation = world.getSpawnLocation();
        StructureSearchResult fortressRes = world.locateNearestStructure(allowedLocation, org.bukkit.generator.structure.Structure.FORTRESS, 1000, false);
        StructureSearchResult bastionRes = world.locateNearestStructure(allowedLocation, org.bukkit.generator.structure.Structure.BASTION_REMNANT, 1000, false);
        if(fortressRes != null)
        {
            System.out.println("Found fortress at " + fortressRes.getLocation());
            allowedLocation = allowedLocation.subtract(fortressRes.getLocation().multiply(0.5));
        }

        if(bastionRes != null)
        {
            System.out.println("Found bastion at " + bastionRes.getLocation());
            allowedLocation = allowedLocation.subtract(bastionRes.getLocation().multiply(0.5));
        }
        locations.add(allowedLocation);
        locations.add(allowedLocation.clone().add(400, 0, 400));
        locations.add(allowedLocation.clone().add(-400, 0, -400));
        locations.add(allowedLocation.clone().add(400, 0, -400));
        locations.add(allowedLocation.clone().add(-400, 0, 400));

        return locations;
    }

    /**
     * Finds all the structures in a box centered around the world spawn with the given lengths (rounded to 100).
     * @param xdiff
     * @param zdiff
     * @return
     */
    private List<GeneratedStructure> findStructuresInArea(int xdiff, int zdiff)
    {
        final int chunkSize = 100;
        final int halfXChunks = (xdiff >> 1) / chunkSize; // half of totalChunks
        final int halfZChunks = (zdiff >> 1) / chunkSize;
        ArrayList<GeneratedStructure> foundStructures = new ArrayList<>();
        ArrayList<BoundingQuad> boundingQuads = new ArrayList<>();
        // 2000 blocks in each direction
        for(int chunkZ = -halfZChunks; chunkZ < halfZChunks; chunkZ++)
        {
            System.out.print("Number of structures: " + foundStructures.size());
            for(int chunkX = -halfXChunks; chunkX < halfXChunks; chunkX++)
            {
                Location location = new Location(world, chunkX * chunkSize, 0, chunkZ * chunkSize);
                if(boundingQuads.stream().anyMatch(box -> box.contains(location.toVector())))
                {
                    System.out.println("Skipping chunk at " + chunkX + ", " + chunkZ + " as some bounding box already contains it.");
                    continue;
                }
                Chunk chunk = world.getChunkAt(location);
                System.out.println("Checking location at " + location.getX() + ", " + location.getZ() + " with " + chunk.getStructures().size() + " structures.");
                for(var structure : chunk.getStructures())
                {
                    System.out.println("Found structure " + structure.getStructure() + " with bounding box " + structure.getBoundingBox());
                    foundStructures.add(structure);
                    BoundingBox box = structure.getBoundingBox();
                    boundingQuads.add(new BoundingQuad(box.getMinX(), box.getMaxX(), box.getMinZ(), box.getMaxZ()));
                }
            }
        }
        return foundStructures;
    }

    private Mirror pickRandomMirroring()
    {
        Mirror[] mirrors = Mirror.values();
        return mirrors[rand.nextInt(mirrors.length)];
    }

    private StructureRotation pickRandomRotation()
    {
        StructureRotation[] rotations = StructureRotation.values();
        return rotations[rand.nextInt(rotations.length)];
    }

}
