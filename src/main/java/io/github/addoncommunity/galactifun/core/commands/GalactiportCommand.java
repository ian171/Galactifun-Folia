package io.github.addoncommunity.galactifun.core.commands;

import java.util.List;

import javax.annotation.Nonnull;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.World;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import io.github.addoncommunity.galactifun.Galactifun;
import io.github.addoncommunity.galactifun.api.worlds.PlanetaryWorld;
import io.github.addoncommunity.galactifun.base.items.knowledge.KnowledgeLevel;
import io.github.addoncommunity.galactifun.core.command.SubCommand;
import io.github.thebusybiscuit.slimefun4.libraries.paperlib.PaperLib;

/**
 * Command to teleport to world spawns
 *
 * @author Seggan
 * @author Mooy1
 */
public final class GalactiportCommand extends SubCommand {

    public GalactiportCommand() {
        super("world", "Teleports you to the spawn of the specified world", "/galactifun world <world_name>");
    }

    @Override
    public boolean onCommand(@Nonnull CommandSender commandSender, @Nonnull String[] strings) {
        if (!(commandSender instanceof Player p) || strings.length != 1) {
            return false;
        }

        World world = Bukkit.getWorld(strings[0]);

        if (world == null) {
            p.sendMessage(ChatColor.RED + "Invalid World!");
            return false;
        }
        //I have no idea that why there will throw an exception, so I do that.
        try {
            PaperLib.teleportAsync(p, world.getSpawnLocation());
        } catch (UnsupportedOperationException e) {
            p.teleportAsync(world.getSpawnLocation());
        }


        PlanetaryWorld planetaryWorld = Galactifun.worldManager().getWorld(world);
        if (planetaryWorld != null && KnowledgeLevel.get(p, planetaryWorld) == KnowledgeLevel.NONE) {
            KnowledgeLevel.BASIC.set(p, planetaryWorld);
        }
        return true;
    }

    @Override
    @Nonnull
    public List<String> onTabComplete(@Nonnull CommandSender commandSender, @Nonnull String[] strings) {
        List<String> worlds = new java.util.ArrayList<>();
        if (strings.length == 1) {
            for (World world : Bukkit.getWorlds()) {
                worlds.add(world.getName());
            }
        }
        return worlds;
    }

    @Override
    public boolean hasPermission(@Nonnull CommandSender sender) {
        return sender.hasPermission("galactifun.command.world") || sender.isOp();
    }

}
