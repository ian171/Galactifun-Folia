package io.github.addoncommunity.galactifun.api.items;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.annotation.Nonnull;
import javax.annotation.ParametersAreNonnullByDefault;

import lombok.Getter;

import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.Chest;
import org.bukkit.block.Skull;
import org.bukkit.block.data.BlockData;
import org.bukkit.block.data.Rotatable;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Item;
import org.bukkit.entity.ItemDisplay;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.util.Transformation;

import io.github.addoncommunity.galactifun.Galactifun;
import io.github.addoncommunity.galactifun.api.worlds.PlanetaryWorld;
import io.github.addoncommunity.galactifun.base.BaseItems;
import io.github.addoncommunity.galactifun.base.items.knowledge.KnowledgeLevel;
import io.github.addoncommunity.galactifun.core.WorldSelector;
import io.github.addoncommunity.galactifun.core.managers.WorldManager;
import io.github.addoncommunity.galactifun.util.BSUtils;
import io.github.addoncommunity.galactifun.util.Util;
import io.github.addoncommunity.galactifun.util.PersistentDataHelper;
import io.github.addoncommunity.galactifun.util.FoliaScheduler;
import io.github.addoncommunity.galactifun.util.StackHelper;
import io.github.thebusybiscuit.slimefun4.api.items.ItemGroup;
import io.github.thebusybiscuit.slimefun4.api.items.SlimefunItem;
import io.github.thebusybiscuit.slimefun4.api.items.SlimefunItemStack;
import io.github.thebusybiscuit.slimefun4.api.recipes.RecipeType;
import io.github.thebusybiscuit.slimefun4.core.attributes.RecipeDisplayItem;
import io.github.thebusybiscuit.slimefun4.core.handlers.BlockBreakHandler;
import io.github.thebusybiscuit.slimefun4.core.handlers.BlockPlaceHandler;
import io.github.thebusybiscuit.slimefun4.core.handlers.BlockUseHandler;
import io.github.thebusybiscuit.slimefun4.implementation.Slimefun;
import io.github.thebusybiscuit.slimefun4.libraries.dough.collections.RandomizedSet;
import io.github.thebusybiscuit.slimefun4.libraries.dough.items.CustomItemStack;
import io.github.thebusybiscuit.slimefun4.libraries.dough.items.ItemUtils;
import io.github.thebusybiscuit.slimefun4.libraries.dough.protection.Interaction;
import io.github.thebusybiscuit.slimefun4.libraries.paperlib.PaperLib;
import io.github.thebusybiscuit.slimefun4.utils.ChatUtils;
import me.mrCookieSlime.Slimefun.api.BlockStorage;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;

public abstract class Rocket extends SlimefunItem implements RecipeDisplayItem {

    public static final NamespacedKey CARGO_KEY = Galactifun.createKey("cargo");

    // todo Move static to some sort of RocketManager
    private static final List<String> LAUNCH_MESSAGES = Galactifun.instance().getConfig().getStringList("rockets.launch-msgs");
    private static final double DISTANCE_PER_FUEL = 2_000_000 / Util.KM_PER_LY;

    @Getter
    private final int fuelCapacity;
    @Getter
    private final int storageCapacity;
    @Getter
    private final Map<String, Double> allowedFuels = new HashMap<>();

    public Rocket(ItemGroup category, SlimefunItemStack item, RecipeType recipeType, ItemStack[] recipe, int fuelCapacity, int storageCapacity) {
        super(category, item, recipeType, recipe);

        this.fuelCapacity = fuelCapacity;
        this.storageCapacity = storageCapacity;
        for (Map.Entry<ItemStack, Double> entry : getAllowedFuels().entrySet()) {
            allowedFuels.put(io.github.addoncommunity.galactifun.util.StackHelper.getIdOrType(entry.getKey()), entry.getValue());
        }

        addItemHandler((BlockUseHandler) e -> e.getClickedBlock().ifPresent(block -> {
            e.cancel();
            openGUI(e.getPlayer(), block);
        }));

        addItemHandler(new BlockPlaceHandler(false) {
            @Override
            public void onPlayerPlace(@Nonnull BlockPlaceEvent e) {
                Block b = e.getBlock();
                BlockData data = b.getBlockData();
                if (data instanceof Rotatable) {
                    ((Rotatable) data).setRotation(BlockFace.NORTH);
                }
                b.setBlockData(data, true);
            }
        });

        addItemHandler(new BlockBreakHandler(false, false) {
            @Override
            @ParametersAreNonnullByDefault
            public void onPlayerBreak(BlockBreakEvent e, ItemStack itemStack, List<ItemStack> list) {
                if (Boolean.parseBoolean(BlockStorage.getLocationInfo(e.getBlock().getLocation(), "isLaunching"))) {
                    e.setCancelled(true);
                    e.getPlayer().sendMessage(ChatColor.RED + "The rocket is currently launching!");
                }
            }
        });
    }

    private void openGUI(@Nonnull Player p, @Nonnull Block b) {
        if (!BlockStorage.check(b, this.getId())) return;

        if (BSUtils.getStoredBoolean(b.getLocation(), "isLaunching")) {
            p.sendMessage(ChatColor.RED + "The rocket is already launching!");
            return;
        }

        WorldManager worldManager = Galactifun.worldManager();
        PlanetaryWorld currentWorld = worldManager.getWorld(p.getWorld());
        if (currentWorld == null) {
            p.sendMessage(ChatColor.RED + "You cannot travel to space from this world!");
            return;
        }

        int fuel = BSUtils.getStoredInt(b.getLocation(), "fuel");
        if (fuel == 0) {
            p.sendMessage(ChatColor.RED + "The rocket has no fuel!");
            return;
        }

        String fuelType = BlockStorage.getLocationInfo(b.getLocation(), "fuelType");
        if (fuelType == null) return;
        Double efficiency = allowedFuels.get(fuelType);
        if (efficiency == null || efficiency <= 0) return;
        double eff = efficiency;

        // ly
        double maxDistance = fuel * DISTANCE_PER_FUEL * eff;

        new WorldSelector((player, obj, lore) -> {
            if (obj instanceof PlanetaryWorld) {
                double distance = obj.distanceTo(currentWorld);
                if (distance > maxDistance) return false;

                lore.add(Component.empty());
                lore.add(Component.text()
                        .color(NamedTextColor.YELLOW)
                        .append(Component.text("Fuel: "))
                        .append(Component.text((long) Math.ceil(distance / (DISTANCE_PER_FUEL * eff))))
                        .build());
            }
            return true;
        }, (player, destination) -> {
            player.closeInventory();
            int usedFuel = (int) Math.ceil(destination.distanceTo(currentWorld) / (DISTANCE_PER_FUEL * eff));
            p.sendMessage(ChatColor.YELLOW + "Please enter destination coordinates in the form of <x> <z> (i.e. -123 456) or type in anything else to cancel:");
            ChatUtils.awaitInput(p, s -> {
                if (Util.COORD_PATTERN.matcher(s).matches()) {
                    String[] coords = Util.SPACE_PATTERN.split(s);
                    final int x;
                    final int z;
                    try {
                        x = Integer.parseInt(coords[0]);
                        z = Integer.parseInt(coords[1]);
                    } catch (NumberFormatException exception) {
                        FoliaScheduler.runAtEntity(Galactifun.getInstance(), p,
                                () -> p.sendMessage(ChatColor.RED + "Invalid destination coordinates"));
                        return;
                    }
                    Location target = new Location(destination.world(), x, 0, z);
                    FoliaScheduler.runAtLocation(Galactifun.getInstance(), target, () -> {
                    Block destBlock = Util.getHighestBlockAt(
                            destination.world(),
                            x,
                            z,
                            l -> (l.isBuildable() || l.isLiquid()) && !BlockStorage.check(l, BaseItems.LANDING_HATCH.getItemId())
                    );
                    destBlock.getChunk().load();
                    if (!destBlock.getWorld().getWorldBorder().isInside(destBlock.getLocation())) {
                        FoliaScheduler.runAtEntity(Galactifun.getInstance(), p,
                                () -> p.sendMessage(ChatColor.RED + "Destination is outside of world border"));
                    } else if (!Slimefun.getProtectionManager().hasPermission(p, destBlock, Interaction.PLACE_BLOCK)) {
                        FoliaScheduler.runAtEntity(Galactifun.getInstance(), p,
                                () -> p.sendMessage(ChatColor.RED + "You do not have permission to land there"));
                    } else {
                        Block down = destBlock.getRelative(BlockFace.DOWN);
                        if (down.getType() == Material.CHEST) {
                            destBlock = down;
                        }
                        Block landingBlock = destBlock;
                        FoliaScheduler.runAtLocation(Galactifun.getInstance(), b.getLocation(), () -> {
                        if (!BlockStorage.check(b, getId()) || BSUtils.getStoredBoolean(b.getLocation(), "isLaunching")
                                || BSUtils.getStoredInt(b.getLocation(), "fuel") != fuel
                                || !fuelType.equals(BlockStorage.getLocationInfo(b.getLocation(), "fuelType"))) return;
                        launch(
                                p,
                                b,
                                io.github.addoncommunity.galactifun.util.StackHelper.itemByIdOrType(fuelType).asQuantity(fuel - usedFuel),
                                destination,
                                landingBlock
                        );
                        });
                    }
                    });
                } else {
                    FoliaScheduler.runAtEntity(Galactifun.getInstance(), p,
                            () -> p.sendMessage(ChatColor.RED + "Launch cancelled"));
                }
            });
        }).open(p);
    }

    private static final int ASCENT_TICKS = 60;

    private void launch(Player p, Block rocket, ItemStack fuelLeft, PlanetaryWorld destination, final Block destBlock) {
        BSUtils.addBlockInfo(rocket, "isLaunching", true);

        World playerWorld = rocket.getWorld();
        Location nozzle = rocket.getLocation().add(0.5, 0.1, 0.5);
        int[] times = {0};
        FoliaScheduler.runAtLocationTimer(Galactifun.getInstance(), rocket.getLocation(), cancel -> {
            int step = times[0]++;
            playerWorld.spawnParticle(Particle.CLOUD, nozzle, 6 + step, 0.55, 0.08, 0.55, 0.03);
            if (step >= 14 && step % 2 == 0) {
                playerWorld.playSound(nozzle, Sound.BLOCK_NOTE_BLOCK_PLING, 1, 1 + (step - 14) * 0.15f);
            }
            if (step == 19) cancel.run();
        }, 1, 10);

        RandomizedSet<String> launchMessages = new RandomizedSet<>(LAUNCH_MESSAGES);
        sendLaunchMessage(40, p, launchMessages);
        sendLaunchMessage(80, p, launchMessages);
        sendLaunchMessage(120, p, launchMessages);
        sendLaunchMessage(160, p, launchMessages);
        FoliaScheduler.runAtLocationLater(Galactifun.getInstance(), rocket.getLocation(), () -> {
            if (!BlockStorage.check(rocket, getId())) return;
            FoliaScheduler.runAtEntity(Galactifun.getInstance(), p,
                    () -> p.sendMessage(ChatColor.YELLOW + "Verifying blast awesomeness..."));
            Skull sourceState = (Skull) rocket.getState();
            PersistentDataContainer container = sourceState.getPersistentDataContainer();
            List<ItemStack> cargo = new ArrayList<>();
            if (fuelLeft.getAmount() > 0) cargo.add(fuelLeft.clone());
            cargo.add(getItem().clone());
            container.getOrDefault(CARGO_KEY, PersistentDataHelper.ITEM_STACK_LIST, new ArrayList<>())
                    .forEach(item -> cargo.add(item.clone()));
            // Consume the source before publishing its cargo in another region.
            String sourceDataJson = BlockStorage.getBlockInfoAsJson(rocket);
            BlockStorage.clearBlockInfo(rocket);
            rocket.setType(Material.AIR);
            FoliaScheduler.runAtLocation(Galactifun.getInstance(), destBlock.getLocation(), () -> {
                boolean obstructed = !destBlock.isEmpty() && destBlock.getType() != Material.CHEST;
                boolean full = !io.github.addoncommunity.galactifun.util.InventoryCapacity.canFit(
                                destBlock.getType() == Material.CHEST
                                        ? ((Chest) destBlock.getState()).getBlockInventory().getStorageContents()
                                        : new ItemStack[27],
                                cargo.toArray(ItemStack[]::new));
                if (obstructed || full) {
                    FoliaScheduler.runAtLocation(Galactifun.getInstance(), rocket.getLocation(), () -> {
                        if (rocket.isEmpty()) {
                            sourceState.update(true, false);
                            BlockStorage.setBlockInfo(rocket.getLocation(), sourceDataJson, false);
                            BSUtils.addBlockInfo(rocket, "isLaunching", false);
                        } else {
                            for (ItemStack item : cargo) {
                                rocket.getWorld().dropItemNaturally(rocket.getLocation(), item);
                            }
                        }
                    });
                    FoliaScheduler.runAtEntity(Galactifun.getInstance(), p,
                            () -> p.sendMessage(ChatColor.RED + "Landing location is blocked or full. Launch cancelled"));
                    return;
                }
                if (destBlock.getType() != Material.CHEST) destBlock.setType(Material.CHEST);
                Chest chest = (Chest) destBlock.getState();
                Inventory inv = chest.getBlockInventory();
                for (ItemStack item : cargo) {
                    inv.addItem(item).values().forEach(left ->
                            destBlock.getWorld().dropItemNaturally(destBlock.getLocation().add(0, 1, 0), left));
                }
                FoliaScheduler.runAtLocation(Galactifun.getInstance(), rocket.getLocation(), () -> {

                    launchPassengers(rocket.getLocation(), destBlock.getLocation().add(0, 1, 0), destination);
                    animateAscent(nozzle);
                });
            });
        }, 200);
    }

    private void animateAscent(Location nozzle) {
        World world = nozzle.getWorld();
        ItemDisplay display = world.spawn(nozzle.clone().add(0, 0.6, 0), ItemDisplay.class, model -> {
            model.setPersistent(false);
            model.setInvulnerable(true);
            model.setItemStack(getItem().clone());
            model.setInterpolationDuration(2);
            Transformation pose = model.getTransformation();
            pose.getScale().set(2.4f);
            model.setTransformation(pose);
        });
        world.playSound(nozzle, Sound.ENTITY_FIREWORK_ROCKET_LAUNCH, 3, 0.55f);
        world.spawnParticle(Particle.CLOUD, nozzle, 80, 1, 0.15, 1, 0.12);
        int[] ticks = {0};
        FoliaScheduler.runAtEntityTimer(Galactifun.getInstance(), display, cancel -> {
            int t = ticks[0] += 2;
            if (t > ASCENT_TICKS) {
                cancel.run();
                display.remove();
                return;
            }
            float height = 0.018f * t * t;
            Transformation pose = display.getTransformation();
            pose.getTranslation().set(0, height, 0);
            display.setInterpolationDelay(0);
            display.setTransformation(pose);
            Location exhaust = nozzle.clone().add(0, 0.018 * (t - 2) * (t - 2), 0);
            world.spawnParticle(Particle.FLAME, exhaust, 14, 0.14, 0.35, 0.14, 0.03);
            world.spawnParticle(getLaunchParticles(), exhaust, 8, 0.25, 0.45, 0.25, 0.02);
            world.spawnParticle(Particle.CLOUD, exhaust.add(0, -0.7, 0), 10, 0.32, 0.55, 0.32, 0.04);
            if (t % 12 == 0) world.playSound(exhaust, Sound.ITEM_FIRECHARGE_USE, 2, 0.6f + t / 100f);
        }, 1, 2);
    }

    private void launchPassengers(Location source, Location target, PlanetaryWorld destination) {
        World world = source.getWorld();
        for (int x = (source.getBlockX() - 5) >> 4; x <= (source.getBlockX() + 5) >> 4; x++) {
            for (int z = (source.getBlockZ() - 5) >> 4; z <= (source.getBlockZ() + 5) >> 4; z++) {
                int chunkX = x;
                int chunkZ = z;
                FoliaScheduler.runAtLocation(Galactifun.getInstance(),
                        new Location(world, x << 4, 0, z << 4), () -> {
                    if (!world.isChunkLoaded(chunkX, chunkZ)) return;
                    for (Entity entity : world.getChunkAt(chunkX, chunkZ).getEntities()) {
                        if (!((entity instanceof LivingEntity && !(entity instanceof ArmorStand))
                                || entity instanceof Item)) continue;
                        FoliaScheduler.runAtEntity(Galactifun.getInstance(), entity, () -> {
                            if (!entity.isValid() || entity.getWorld() != world
                                    || entity.getLocation().distanceSquared(source) > 25) return;
                            FoliaScheduler.runAtEntityLater(Galactifun.getInstance(), entity, () -> {
                            if (!entity.isValid() || entity.isDead() || entity.getWorld() != world
                                    || entity.getLocation().distanceSquared(source) > 25) return;
                            if (entity instanceof Player) {
                                entity.setMetadata("CanTpAlienWorld", new FixedMetadataValue(Galactifun.instance(), true));
                            }
                            entity.teleportAsync(target).whenComplete((success, error) ->
                                    FoliaScheduler.runAtEntity(Galactifun.getInstance(), entity, () -> {
                                entity.removeMetadata("CanTpAlienWorld", Galactifun.instance());
                                if (Boolean.TRUE.equals(success) && entity instanceof Player passenger
                                        && KnowledgeLevel.get(passenger, destination) == KnowledgeLevel.NONE) {
                                    KnowledgeLevel.BASIC.set(passenger, destination);
                                } else if (!Boolean.TRUE.equals(success) && entity instanceof Player passenger) {
                                    passenger.sendMessage(ChatColor.RED + "Teleport failed. Your cargo is at the destination.");
                                }
                            }));
                            }, ASCENT_TICKS);
                        });
                    }
                });
            }
        }
    }

    private static void sendLaunchMessage(int delay, Player p, RandomizedSet<String> choices) {
        String msg = choices.getRandom();
        choices.remove(msg);
        FoliaScheduler.runAtEntityLater(Galactifun.getInstance(), p, () -> p.sendMessage(Component.text()
                .color(NamedTextColor.GOLD)
                .append(Component.text(msg))
                .append(Component.text("..."))
                .build()), delay);
    }

    protected abstract Map<ItemStack, Double> getAllowedFuels();

    @Nonnull
    protected Particle getLaunchParticles() {
        return Particle.ASH;
    }

    @Nonnull
    @Override
    public List<ItemStack> getDisplayRecipes() {
        List<ItemStack> ret = new ArrayList<>();

        for (Map.Entry<ItemStack, Double> entry : getAllowedFuels().entrySet()) {
            ret.add(new CustomItemStack(
                    entry.getKey(),
                    ItemUtils.getItemName(entry.getKey()),
                    "&7Efficiency: " + entry.getValue() + 'x'
            ));
        }

        return ret;
    }
}
