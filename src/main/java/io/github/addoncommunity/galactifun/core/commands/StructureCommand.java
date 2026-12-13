package io.github.addoncommunity.galactifun.core.commands;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.annotation.Nonnull;

import org.apache.commons.codec.Charsets;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.NamespacedKey;
import org.bukkit.block.Block;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import io.github.addoncommunity.galactifun.Galactifun;
import io.github.addoncommunity.galactifun.api.structures.Structure;
import io.github.addoncommunity.galactifun.api.structures.StructureRotation;
import io.github.addoncommunity.galactifun.core.command.SubCommand;
import org.bukkit.persistence.PersistentDataType;

public final class StructureCommand extends SubCommand {

    private final Map<String, Structure> savedStructures = new HashMap<>();
    private final NamespacedKey pos1;
    private final NamespacedKey pos2;
    private final File saveFolder;

    public StructureCommand(Galactifun galactifun) {
        super("structure", "The command for structures", "/galactifun structure <pos1|pos2|save|paste>");

        this.saveFolder = new File(galactifun.getDataFolder(), "saved_structures");
        this.pos1 = Galactifun.createKey("pos1");
        this.pos2 = Galactifun.createKey("pos2");
    }

    @Override
    public boolean onCommand(@Nonnull CommandSender sender, @Nonnull String[] args) {
        if (args.length == 0 || !(sender instanceof Player p)) {
            return false;
        }

        if (args[0].equals("save")) {
            if (args.length != 2) {
                p.sendMessage(ChatColor.RED + "Usage: /galactifun save <name>");
                return true;
            }

            Location pos1 = p.getPersistentDataContainer().get(this.pos1, PersistentDataType.STRING) != null
                ? deserializeLocation(p.getPersistentDataContainer().get(this.pos1, PersistentDataType.STRING)) : null;
            if (pos1 == null) {
                p.sendMessage(ChatColor.RED + "pos1 not set!");
                return true;
            }

            Location pos2 = p.getPersistentDataContainer().get(this.pos2, PersistentDataType.STRING) != null
                ? deserializeLocation(p.getPersistentDataContainer().get(this.pos2, PersistentDataType.STRING)) : null;
            if (pos2 == null) {
                p.sendMessage(ChatColor.RED + "pos2 not set!");
                return true;
            }

            StructureRotation rotation = StructureRotation.fromFace(p.getFacing());
            Structure struct = Structure.create(rotation, pos1.getBlock(), pos2.getBlock());

            File file = new File(this.saveFolder, args[1] + ".gs");
            file.getParentFile().mkdirs();
            try {
                Files.writeString(file.toPath(), struct.saveToString(), Charsets.UTF_8);
                this.savedStructures.put(args[1], struct);
                p.sendMessage(ChatColor.GREEN + "Saved as '" + args[1] + "'!");
            } catch (IOException e) {
                e.printStackTrace();
                p.sendMessage(ChatColor.RED + "Error saving file! Check the console!");
            }
            return true;
        }

        Block target = p.getTargetBlockExact(32);
        if (target == null || target.getType().isAir()) {
            p.sendMessage(ChatColor.RED + "You must tar a block!");
            return true;
        }

        if (args[0].equals("pos1")) {
            p.getPersistentDataContainer().set(this.pos1, PersistentDataType.STRING, serializeLocation(target.getLocation()));
            p.sendMessage(ChatColor.GREEN + "Set pos1 to " + toString(target));
            return true;
        }

        if (args[0].equals("pos2")) {
            p.getPersistentDataContainer().set(this.pos2, PersistentDataType.STRING, serializeLocation(target.getLocation()));
            p.sendMessage(ChatColor.GREEN + "Set pos2 to " + toString(target));
            return true;
        }

        if (args[0].equals("paste")) {
            if (args.length != 2) {
                p.sendMessage(ChatColor.RED + "Usage: /galactifun paste <name>");
                return true;
            }

            Structure saved = this.savedStructures.get(args[1]);

            if (saved == null) {
                saved = Structure.getByKey(args[1]);
                if (saved == null) {
                    p.sendMessage(ChatColor.RED + "Unknown structure '" + args[1] + "'!");
                    return true;
                }
            }

            saved.paste(target, StructureRotation.fromFace(p.getFacing()));
            p.sendMessage(ChatColor.GREEN + "Pasted!");
        }
        return true;
    }

    private String serializeLocation(Location loc) {
        return loc.getWorld().getName() + "," + loc.getX() + "," + loc.getY() + "," + loc.getZ();
    }

    private Location deserializeLocation(String str) {
        String[] parts = str.split(",");
        return new Location(
            Bukkit.getWorld(parts[0]),
            Double.parseDouble(parts[1]),
            Double.parseDouble(parts[2]),
            Double.parseDouble(parts[3])
        );
    }

    private static String toString(Block l) {
        return l.getX() + "x" + l.getY() + "y" + l.getZ() + "z in " + l.getWorld().getName();
    }

    @Override
    @Nonnull
    public List<String> onTabComplete(@Nonnull CommandSender commandSender, @Nonnull String[] args) {
        List<String> options = new java.util.ArrayList<>();
        if (args.length == 1) {
            options.addAll(Arrays.asList("pos1", "pos2", "save", "paste"));
        } else if (args.length == 2 && args[0].equals("paste")) {
            options.addAll(this.savedStructures.keySet());
            options.addAll(Structure.getLoadedKeys());
        }
        return options;
    }

    @Override
    public boolean hasPermission(@Nonnull CommandSender sender) {
        return sender.hasPermission("galactifun.command.structure") || sender.isOp();
    }

}
