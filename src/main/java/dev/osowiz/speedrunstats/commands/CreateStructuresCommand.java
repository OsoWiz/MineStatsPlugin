package dev.osowiz.speedrunstats.commands;

import dev.osowiz.speedrunstats.SpeedrunStats;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.NamespacedKey;
import org.bukkit.World;
import org.bukkit.block.structure.Mirror;
import org.bukkit.block.structure.StructureRotation;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.structure.Structure;
import org.bukkit.structure.StructureManager;

import java.util.Random;

public class CreateStructuresCommand extends SpeedrunCommandBase {

    private static String name = "createstructures";
    private World world;
    private Random rand = new Random();
    public CreateStructuresCommand(SpeedrunStats plugin)
    {
        super(plugin, name);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {

        NamespacedKey[] keys = { NamespacedKey.minecraft("fortress"),
                NamespacedKey.minecraft("bastion_remnant"),
                NamespacedKey.minecraft("ancient_city"),
                NamespacedKey.minecraft("buried_treasure"),
                NamespacedKey.minecraft("desert_pyramid"),
                NamespacedKey.minecraft("stronghold"),
                NamespacedKey.minecraft("shipwreck"),
                NamespacedKey.fromString("monument"),
                NamespacedKey.fromString("pillager_outpost"),
                NamespacedKey.fromString("trial_chambers"),
                NamespacedKey.fromString("village_plains"),
                NamespacedKey.fromString("#minecraft:shipwreck"),
                NamespacedKey.fromString("village_plains"),
                NamespacedKey.fromString("village_desert")
        };

        NamespacedKey structureKey = NamespacedKey.minecraft("mineshaft");
        Structure structure = Bukkit.getStructureManager().getStructure(structureKey);
        StructureManager mngr = this.plugin.getServer().getStructureManager();
        if (structure == null) {
            structure = Bukkit.getStructureManager().loadStructure(structureKey); // Try and load it if it isn't already
            if (structure == null) {
                plugin.getLogger().info("Structure is still null");
                return false; // The structure doesn't exist
            }
        }

        Location location = new Location(Bukkit.getWorlds().getFirst(), 0, 0, 0);
        structure.place(
                location,
                false, // include entities
                StructureRotation.NONE,
                Mirror.NONE,
                -1, // a pallet index. If you don't know what this does, -1 is probably fine. It will pick a random one
                1.0F, // integrity of the structure. 1.0 means it will place all the blocks in the structure
                rand // or whatever Random instance you want
        );

        StructureManager manager = Bukkit.getStructureManager();
        for(NamespacedKey key : keys)
        {
            if(key == null) {
                plugin.getLogger().info("Key is null for some odd reason.");
                continue;
            }

            Structure struct = manager.getStructure(key);
            if(struct == null)
            {
                plugin.getLogger().info("Structure " + key + " not found, loading...");
                struct = manager.loadStructure(key);
                if(struct == null)
                {
                    plugin.getLogger().info("Structure " + key + " could not be loaded.");
                }
            } else
            {
                plugin.getLogger().info("Structure " + key + " found.");
            }

            if(sender instanceof Player player && struct != null)
            {
                struct.place(player.getLocation(), true, StructureRotation.NONE, Mirror.NONE, -1, 1.0F,  rand);
            }
            else if(struct != null)
            {
                plugin.getLogger().info("No player found, placing structure at 0, 0, 0");
                Location loc = new Location(Bukkit.getWorlds().getFirst(), 0, 0, 0);
                struct.place(loc, true, StructureRotation.NONE, Mirror.NONE, -1, 1.0F,  rand);
            }
        }

        for(var entry: manager.getStructures().entrySet())
        {
            plugin.getLogger().info("Structure key: " + entry.getKey());
        }

        return true;
    }

    @Override
    public boolean isDebug() {
        return true;
    }
}
