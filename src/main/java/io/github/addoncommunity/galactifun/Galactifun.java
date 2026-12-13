package io.github.addoncommunity.galactifun;

import java.io.File;
import java.util.logging.Level;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import lombok.Getter;

import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.generator.ChunkGenerator;
import org.bukkit.plugin.PluginDescriptionFile;
import org.bukkit.plugin.java.JavaPluginLoader;

import io.github.addoncommunity.galactifun.api.worlds.AlienWorld;
import io.github.addoncommunity.galactifun.api.worlds.PlanetaryWorld;
import io.github.addoncommunity.galactifun.base.BaseAlien;
import io.github.addoncommunity.galactifun.base.BaseItems;
import io.github.addoncommunity.galactifun.base.BaseMats;
import io.github.addoncommunity.galactifun.base.BaseUniverse;
import io.github.addoncommunity.galactifun.core.CoreItemGroup;
import io.github.addoncommunity.galactifun.core.commands.AlienRemoveCommand;
import io.github.addoncommunity.galactifun.core.commands.AlienSpawnCommand;
import io.github.addoncommunity.galactifun.core.commands.EffectsCommand;
import io.github.addoncommunity.galactifun.core.commands.GalactiportCommand;
import io.github.addoncommunity.galactifun.core.commands.SealedCommand;
import io.github.addoncommunity.galactifun.core.commands.StructureCommand;
import io.github.addoncommunity.galactifun.core.managers.AlienManager;
import io.github.addoncommunity.galactifun.core.managers.ProtectionManager;
import io.github.addoncommunity.galactifun.core.managers.WorldManager;
import io.github.addoncommunity.galactifun.core.command.CommandManager;
import io.github.addoncommunity.galactifun.util.FoliaScheduler;
import io.github.addoncommunity.galactifun.util.Metrics;
import org.bukkit.NamespacedKey;
import org.bukkit.plugin.java.JavaPlugin;
import io.github.thebusybiscuit.slimefun4.api.SlimefunAddon;
import io.github.thebusybiscuit.slimefun4.api.MinecraftVersion;
import io.github.thebusybiscuit.slimefun4.implementation.Slimefun;
import io.github.thebusybiscuit.slimefun4.libraries.dough.updater.BlobBuildUpdater;
import io.github.thebusybiscuit.slimefun4.libraries.paperlib.PaperLib;


public final class Galactifun extends JavaPlugin implements SlimefunAddon {

    @Getter
    private static Galactifun instance;

    private boolean isTest = false;

    private AlienManager alienManager;
    private WorldManager worldManager;
    private ProtectionManager protectionManager;
    private CommandManager commandManager;

    private boolean shouldDisable = false;

    public Galactifun() {
        super();
    }

    public Galactifun(JavaPluginLoader loader, PluginDescriptionFile description, File dataFolder, File file) {
        super(loader, description, dataFolder, file);
        isTest = true;
    }

    public static NamespacedKey createKey(String key) {
        return new NamespacedKey(instance, key);
    }

    public static Galactifun getInstance() {
        return instance;
    }

    public String getPluginVersion() {
        return getDescription().getVersion();
    }

    public static void log(Level level, String... messages) {
        for (String message : messages) {
            instance.getLogger().log(level, message);
        }
    }

    public static AlienManager alienManager() {
        return instance.alienManager;
    }

    public static WorldManager worldManager() {
        return instance.worldManager;
    }

    public static ProtectionManager protectionManager() {
        return instance.protectionManager;
    }

    @Override
    public void onEnable() {
        instance = this;
        saveDefaultConfig();

        if (!isTest) {
            if (!PaperLib.isPaper()) {
                log(Level.SEVERE, "Galactifun only supports Paper and its forks (i.e. Airplane and Purpur)");
                log(Level.SEVERE, "Please use Paper or a fork of Paper");
                shouldDisable = true;
            }
            if (Slimefun.getMinecraftVersion().isBefore(MinecraftVersion.MINECRAFT_1_17)) {
                log(Level.SEVERE, "Galactifun only supports Minecraft 1.17 and above");
                log(Level.SEVERE, "Please use Minecraft 1.17 or above");
                shouldDisable = true;
            }
            if (Bukkit.getPluginManager().isPluginEnabled("ClayTech")) {
                log(Level.SEVERE, "Galactifun will not work properly with ClayTech");
                log(Level.SEVERE, "Please disable ClayTech");
                shouldDisable = true;
            }

            if (Bukkit.getPluginManager().isPluginEnabled("ChatColor2")) {
                log(Level.SEVERE, "Galactifun will not work properly with ChatColor2");
                log(Level.SEVERE, "Please disable ChatColor2");
                shouldDisable = true;
            }

            if (shouldDisable) {
                Bukkit.getPluginManager().disablePlugin(this);
                return;
            }
        }

        new Metrics(this, 11613);

        if (!isTest && this.getConfig().getBoolean("auto-update") && !getPluginVersion().contains("MODIFIED")) {
            new BlobBuildUpdater(this, this.getFile(), "Galactifun").start();
        }

        this.alienManager = new AlienManager(this);
        this.worldManager = new WorldManager(this);
        this.protectionManager = new ProtectionManager();

        Runnable registerContent = () -> {
            BaseAlien.setup(this.alienManager);
            if (!isTest) {
                BaseUniverse.setup(this);
            }
            CoreItemGroup.setup(this);
            BaseMats.setup();
            BaseItems.setup(this);
            io.github.addoncommunity.galactifun.api.items.spacesuit.SpaceSuitProfile.start(this);
        };
        if (io.github.addoncommunity.galactifun.util.FoliaScheduler.isCanvas()) {
            getLogger().info("Canvas detected, registering worlds and addon content on the global region scheduler.");
            FoliaScheduler.run(this, registerContent);
        } else {
            registerContent.run();
        }

        // log after startup
        FoliaScheduler.run(this, () -> {
            getLogger().info("################# Galactifun " + getPluginVersion() + " #################");
            getLogger().info("");
            getLogger().info("Galactifun is open source, you can contribute or report bugs at: ");
            getLogger().info(getBugTrackerURL());
            getLogger().info("Join the Slimefun Addon Community Discord: discord.gg/SqD3gg5SAU");
            getLogger().info("");
            getLogger().info("###################################################");
        });

        // Setup command manager
        this.commandManager = new CommandManager(this, "galactifun");
        commandManager
                .addSub(new GalactiportCommand())
                .addSub(new AlienSpawnCommand())
                .addSub(new AlienRemoveCommand())
                .addSub(new StructureCommand(this))
                .addSub(new SealedCommand())
                .addSub(new EffectsCommand());
        commandManager.register();
    }

    @Override
    public void onDisable() {
        if (shouldDisable) return;

        if (this.alienManager != null) this.alienManager.onDisable();
        io.github.addoncommunity.galactifun.api.items.spacesuit.SpaceSuitProfile.clear();

        // Do this last
        instance = null;
    }

    public void load() {
        if (!isTest) {
            // Default to not logging world settings
            Bukkit.spigot().getConfig().set("world-settings.default.verbose", false);
        }
    }

    @Nullable
    @Override
    public ChunkGenerator getDefaultWorldGenerator(@Nonnull String worldName, @Nullable String id) {
        World world = Bukkit.getWorld(worldName);
        if (world == null) return null;

        PlanetaryWorld planetaryWorld = this.worldManager.getWorld(world);
        if (planetaryWorld instanceof AlienWorld) {
            return planetaryWorld.world().getGenerator();
        }

        return null;
    }

    @Nonnull
    @Override
    public JavaPlugin getJavaPlugin() {
        return this;
    }

    @Override
    public String getBugTrackerURL() {
        return "https://github.com/Slimefun-Addon-Community/Galactifun/issues";
    }

}
