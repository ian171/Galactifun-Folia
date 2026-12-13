package io.github.addoncommunity.galactifun.core.command;

import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.plugin.java.JavaPlugin;

import javax.annotation.Nonnull;
import java.util.*;

/**
 * Command manager for handling subcommands
 * Replaces InfinityLib's command system
 *
 * @author Galactifun Team
 */
public class CommandManager implements CommandExecutor, TabCompleter {

    private final JavaPlugin plugin;
    private final String name;
    private final Map<String, SubCommand> subCommands = new HashMap<>();

    public CommandManager(@Nonnull JavaPlugin plugin, @Nonnull String name) {
        this.plugin = plugin;
        this.name = name;
    }

    /**
     * Register this command manager
     */
    public void register() {
        Objects.requireNonNull(plugin.getCommand(name)).setExecutor(this);
        Objects.requireNonNull(plugin.getCommand(name)).setTabCompleter(this);
    }

    /**
     * Add a subcommand
     */
    public CommandManager addSub(@Nonnull SubCommand subCommand) {
        subCommands.put(subCommand.getName().toLowerCase(), subCommand);
        return this;
    }

    @Override
    public boolean onCommand(@Nonnull CommandSender sender, @Nonnull Command command,
                            @Nonnull String label, @Nonnull String[] args) {
        if (args.length == 0) {
            sendHelp(sender);
            return true;
        }

        SubCommand subCommand = subCommands.get(args[0].toLowerCase());
        if (subCommand == null) {
            sender.sendMessage(ChatColor.RED + "Unknown subcommand: " + args[0]);
            sendHelp(sender);
            return true;
        }

        if (!subCommand.hasPermission(sender)) {
            sender.sendMessage(ChatColor.RED + "You don't have permission to use this command!");
            return true;
        }

        String[] subArgs = Arrays.copyOfRange(args, 1, args.length);
        try {
            subCommand.onCommand(sender, subArgs);
        } catch (Exception e) {
            sender.sendMessage(ChatColor.RED + "Error executing command: " + e.getMessage());
            plugin.getLogger().warning("Error executing command " + args[0] + ": " + e.getMessage());
            e.printStackTrace();
        }

        return true;
    }

    @Override
    public List<String> onTabComplete(@Nonnull CommandSender sender, @Nonnull Command command,
                                     @Nonnull String alias, @Nonnull String[] args) {
        if (args.length == 1) {
            List<String> completions = new ArrayList<>();
            String input = args[0].toLowerCase();
            for (Map.Entry<String, SubCommand> entry : subCommands.entrySet()) {
                if (entry.getKey().startsWith(input) && entry.getValue().hasPermission(sender)) {
                    completions.add(entry.getKey());
                }
            }
            return completions;
        } else if (args.length > 1) {
            SubCommand subCommand = subCommands.get(args[0].toLowerCase());
            if (subCommand != null && subCommand.hasPermission(sender)) {
                String[] subArgs = Arrays.copyOfRange(args, 1, args.length);
                return subCommand.onTabComplete(sender, subArgs);
            }
        }
        return List.of();
    }

    private void sendHelp(@Nonnull CommandSender sender) {
        sender.sendMessage(ChatColor.GREEN + "=== " + name + " Commands ===");
        for (SubCommand subCommand : subCommands.values()) {
            if (subCommand.hasPermission(sender)) {
                sender.sendMessage(ChatColor.YELLOW + "/" + name + " " + subCommand.getName()
                    + ChatColor.GRAY + " - " + subCommand.getDescription());
            }
        }
    }
}
