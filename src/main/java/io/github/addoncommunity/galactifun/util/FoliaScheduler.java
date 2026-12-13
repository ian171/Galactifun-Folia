package io.github.addoncommunity.galactifun.util;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.plugin.Plugin;

import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;

/**
 * Folia-compatible scheduler wrapper
 *
 * @author Galactifun Team
 */
public final class FoliaScheduler {

    private static final boolean IS_FOLIA;

    static {
        boolean folia = false;
        try {
            Class.forName("io.papermc.paper.threadedregions.RegionizedServer");
            folia = true;
        } catch (ClassNotFoundException e) {
            // Not Folia
        }
        IS_FOLIA = folia;
    }

    private FoliaScheduler() {}

    /**
     * Check if running on Folia
     */
    public static boolean isFolia() {
        return IS_FOLIA;
    }

    public static boolean isCanvas() {
        return Bukkit.getName().toLowerCase(java.util.Locale.ROOT).contains("canvas")
                || hasCanvasClass();
    }

    private static boolean hasCanvasClass() {
        try {
            Class.forName("io.canvasmc.canvas.threadedregions.RegionizedServer");
            return true;
        } catch (ClassNotFoundException ignored) {
            return false;
        }
    }

    /**
     * Run task on global region (Folia) or main thread (Bukkit)
     */
    public static void run(Plugin plugin, Runnable task) {
        if (IS_FOLIA) {
            Bukkit.getGlobalRegionScheduler().run(plugin, $ -> task.run());
        } else {
            Bukkit.getScheduler().runTask(plugin, task);
        }
    }

    /**
     * Run task later on global region
     */
    public static void runLater(Plugin plugin, Runnable task, long delay) {
        if (IS_FOLIA) {
            Bukkit.getGlobalRegionScheduler().runDelayed(plugin, $ -> task.run(), Math.max(1, delay));
        } else {
            Bukkit.getScheduler().runTaskLater(plugin, task, delay);
        }
    }

    public static void run(Plugin plugin, long delay, Runnable task) {
        runLater(plugin, task, delay);
    }

    /**
     * Run task at entity location
     */
    public static void runAtEntity(Plugin plugin, Entity entity, Runnable task) {
        if (IS_FOLIA) {
            entity.getScheduler().run(plugin, $ -> task.run(), null);
        } else {
            Bukkit.getScheduler().runTask(plugin, task);
        }
    }

    /**
     * Run task at entity location with delay
     */
    public static void runAtEntityLater(Plugin plugin, Entity entity, Runnable task, long delay) {
        if (IS_FOLIA) {
            entity.getScheduler().runDelayed(plugin, $ -> task.run(), null, Math.max(1, delay));
        } else {
            Bukkit.getScheduler().runTaskLater(plugin, task, delay);
        }
    }

    /**
     * Run task at location
     */
    public static void runAtLocation(Plugin plugin, Location location, Runnable task) {
        if (IS_FOLIA) {
            Bukkit.getRegionScheduler().run(plugin, location, $ -> task.run());
        } else {
            Bukkit.getScheduler().runTask(plugin, task);
        }
    }

    /**
     * Run task at location with delay
     */
    public static void runAtLocationLater(Plugin plugin, Location location, Runnable task, long delay) {
        if (IS_FOLIA) {
            Bukkit.getRegionScheduler().runDelayed(plugin, location, $ -> task.run(), Math.max(1, delay));
        } else {
            Bukkit.getScheduler().runTaskLater(plugin, task, delay);
        }
    }

    public static void runAtLocationTimer(Plugin plugin, Location location,
                                          Consumer<Runnable> task, long delay, long period) {
        if (IS_FOLIA) {
            Bukkit.getRegionScheduler().runAtFixedRate(plugin, location,
                    scheduled -> task.accept(scheduled::cancel), Math.max(1, delay), period);
        } else {
            new org.bukkit.scheduler.BukkitRunnable() {
                @Override
                public void run() {
                    task.accept(this::cancel);
                }
            }.runTaskTimer(plugin, delay, period);
        }
    }

    public static void runAtEntityTimer(Plugin plugin, Entity entity,
                                        Consumer<Runnable> task, long delay, long period) {
        if (IS_FOLIA) {
            entity.getScheduler().runAtFixedRate(plugin,
                    scheduled -> task.accept(scheduled::cancel), null, Math.max(1, delay), period);
        } else {
            new org.bukkit.scheduler.BukkitRunnable() {
                @Override
                public void run() {
                    task.accept(this::cancel);
                }
            }.runTaskTimer(plugin, delay, period);
        }
    }

    /**
     * Run async task
     */
    public static void runAsync(Plugin plugin, Runnable task) {
        if (IS_FOLIA) {
            Bukkit.getAsyncScheduler().runNow(plugin, $ -> task.run());
        } else {
            Bukkit.getScheduler().runTaskAsynchronously(plugin, task);
        }
    }

    /**
     * Run async task with delay
     */
    public static void runAsyncLater(Plugin plugin, Runnable task, long delay) {
        if (IS_FOLIA) {
            Bukkit.getAsyncScheduler().runDelayed(plugin, $ -> task.run(), delay * 50, TimeUnit.MILLISECONDS);
        } else {
            Bukkit.getScheduler().runTaskLaterAsynchronously(plugin, task, delay);
        }
    }

    /**
     * Run repeating task on global region
     */
    public static void runTimer(Plugin plugin, Runnable task, long delay, long period) {
        if (IS_FOLIA) {
            Bukkit.getGlobalRegionScheduler().runAtFixedRate(plugin, $ -> task.run(), Math.max(1, delay), period);
        } else {
            Bukkit.getScheduler().runTaskTimer(plugin, task, delay, period);
        }
    }

    /**
     * Run async repeating task
     */
    public static void runAsyncTimer(Plugin plugin, Runnable task, long delay, long period) {
        if (IS_FOLIA) {
            Bukkit.getAsyncScheduler().runAtFixedRate(plugin, $ -> task.run(), delay * 50, period * 50, TimeUnit.MILLISECONDS);
        } else {
            Bukkit.getScheduler().runTaskTimerAsynchronously(plugin, task, delay, period);
        }
    }
}
