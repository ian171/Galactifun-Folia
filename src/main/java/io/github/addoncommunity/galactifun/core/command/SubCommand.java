package io.github.addoncommunity.galactifun.core.command;

import org.bukkit.command.CommandSender;

import javax.annotation.Nonnull;
import java.util.List;

/**
 * Base class for subcommands
 * Replaces InfinityLib's SubCommand
 *
 * @author Galactifun Team
 */
public abstract class SubCommand {

    private final String name;
    private final String description;
    private final String usage;

    protected SubCommand(@Nonnull String name, @Nonnull String description, @Nonnull String usage) {
        this.name = name;
        this.description = description;
        this.usage = usage;
    }

    @Nonnull
    public String getName() {
        return name;
    }

    @Nonnull
    public String getDescription() {
        return description;
    }

    @Nonnull
    public String getUsage() {
        return usage;
    }

    /**
     * Execute the subcommand
     *
     * @param sender The command sender
     * @param args The command arguments (excluding the subcommand name)
     * @return true if successful
     */
    public abstract boolean onCommand(@Nonnull CommandSender sender, @Nonnull String[] args);

    /**
     * Tab completion for this subcommand
     *
     * @param sender The command sender
     * @param args The command arguments
     * @return List of completions
     */
    @Nonnull
    public List<String> onTabComplete(@Nonnull CommandSender sender, @Nonnull String[] args) {
        return List.of();
    }

    /**
     * Check if sender has permission to use this command
     * Override this to add permission checks
     */
    public boolean hasPermission(@Nonnull CommandSender sender) {
        return true;
    }
}
