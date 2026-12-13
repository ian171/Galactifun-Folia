package io.github.addoncommunity.galactifun.core.commands;

import java.util.List;

import javax.annotation.Nonnull;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import io.github.addoncommunity.galactifun.Galactifun;
import io.github.addoncommunity.galactifun.api.aliens.Alien;
import io.github.addoncommunity.galactifun.core.command.SubCommand;

public final class AlienSpawnCommand extends SubCommand {

    public AlienSpawnCommand() {
        super("spawn", "Spawns an alien", "/galactifun spawn <alien_id>");
    }

    @Override
    public boolean onCommand(@Nonnull CommandSender commandSender, @Nonnull String[] strings) {
        if (!(commandSender instanceof Player p) || strings.length != 1) {
            return false;
        }

        Alien<?> alien = Galactifun.alienManager().getAlien(strings[0]);

        if (alien != null) {
            alien.spawn(p.getLocation(), p.getWorld());
            return true;
        }
        return false;
    }

    @Override
    @Nonnull
    public List<String> onTabComplete(@Nonnull CommandSender commandSender, @Nonnull String[] strings) {
        List<String> ids = new java.util.ArrayList<>();
        if (strings.length == 1) {
            for (Alien<?> alien : Galactifun.alienManager().aliens()) {
                ids.add(alien.id());
            }
        }
        return ids;
    }

    @Override
    public boolean hasPermission(@Nonnull CommandSender sender) {
        return sender.hasPermission("galactifun.command.spawn") || sender.isOp();
    }

}
