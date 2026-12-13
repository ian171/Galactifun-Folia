package io.github.addoncommunity.galactifun.core.commands;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import javax.annotation.Nonnull;

import io.github.addoncommunity.galactifun.Galactifun;

import org.bukkit.ChatColor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import io.github.addoncommunity.galactifun.util.Util;
import io.github.addoncommunity.galactifun.core.command.SubCommand;
import io.github.thebusybiscuit.slimefun4.libraries.dough.blocks.BlockPosition;

public final class SealedCommand extends SubCommand {

    public SealedCommand() {
        super("sealed", "Checks if the area is sealed", "/galactifun sealed <range>");
    }

    @Override
    public boolean onCommand(@Nonnull CommandSender commandSender, @Nonnull String[] strings) {
        if (!(commandSender instanceof Player p)) return false;
        if (strings.length != 1) {
            p.sendMessage(ChatColor.RED + "Usage: /galactifun sealed <range>");
            return false;
        }

        int range;

        try {
            range = Integer.parseInt(strings[0]);
        } catch (NumberFormatException e) {
            p.sendMessage(ChatColor.RED + "Range must be an integer between 1 and " + Galactifun.getInstance().getConfig().getInt("other.sealed-command-max-range"));
            return false;
        }

        if (range < 1 || range > Galactifun.getInstance().getConfig().getInt("other.sealed-command-max-range")) {
            p.sendMessage(ChatColor.RED + "Range must be an integer between 1 and " + Galactifun.getInstance().getConfig().getInt("other.sealed-command-max-range"));
            return false;
        }

        double time = System.nanoTime();
        Optional<Set<BlockPosition>> filled = Util.floodFill(p.getLocation(), range);

        if (filled.isPresent()) {
            p.sendMessage("Sealed");
        } else {
            p.sendMessage("Not sealed");
        }

        p.sendMessage(Util.timeSince(time));
        return true;
    }

    @Override
    @Nonnull
    public List<String> onTabComplete(@Nonnull CommandSender commandSender, @Nonnull String[] strings) {
        return List.of();
    }

}
