package io.github.addoncommunity.galactifun.base.items.protection;

import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

import javax.annotation.Nonnull;

import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.inventory.ItemStack;

import io.github.addoncommunity.galactifun.Galactifun;
import io.github.addoncommunity.galactifun.api.universe.attributes.atmosphere.Gas;
import io.github.addoncommunity.galactifun.base.BaseItems;
import io.github.addoncommunity.galactifun.core.CoreItemGroup;
import io.github.addoncommunity.galactifun.util.BSUtils;
import io.github.addoncommunity.galactifun.util.Util;
import io.github.addoncommunity.galactifun.core.machines.MenuBlock;
import io.github.thebusybiscuit.slimefun4.api.items.SlimefunItem;
import io.github.thebusybiscuit.slimefun4.api.items.SlimefunItemStack;
import io.github.thebusybiscuit.slimefun4.api.recipes.RecipeType;
import io.github.thebusybiscuit.slimefun4.core.attributes.EnergyNetComponent;
import io.github.thebusybiscuit.slimefun4.core.attributes.HologramOwner;
import io.github.thebusybiscuit.slimefun4.core.networks.energy.EnergyNetComponentType;
import io.github.thebusybiscuit.slimefun4.libraries.dough.blocks.BlockPosition;
import io.github.thebusybiscuit.slimefun4.utils.ChestMenuUtils;
import io.github.thebusybiscuit.slimefun4.utils.SlimefunUtils;
import me.mrCookieSlime.CSCoreLibPlugin.Configuration.Config;
import me.mrCookieSlime.Slimefun.Objects.handlers.BlockTicker;
import me.mrCookieSlime.Slimefun.api.BlockStorage;
import me.mrCookieSlime.Slimefun.api.inventory.BlockMenu;
import me.mrCookieSlime.Slimefun.api.inventory.BlockMenuPreset;

public final class OxygenSealer extends MenuBlock implements EnergyNetComponent, HologramOwner {

    private static final String PROTECTING = "oxygenating";
    private static final String NO_OXYGEN = "no_oxygen";
    private final java.util.Map<BlockPosition, Object> scans = new java.util.concurrent.ConcurrentHashMap<>();
    private static final int OXYGEN_SLOT = 4;
    private final int range;

    public OxygenSealer(SlimefunItemStack item, ItemStack[] recipe, int range) {
        super(CoreItemGroup.MACHINES, item, RecipeType.ENHANCED_CRAFTING_TABLE, recipe);
        this.range = range;

        addItemHandler(new BlockTicker() {
            @Override
            public boolean isSynchronized() {
                return true;
            }

            @Override
            public void tick(Block b, SlimefunItem item, Config data) {
                io.github.addoncommunity.galactifun.util.FoliaScheduler.runAtLocation(
                        Galactifun.getInstance(), b.getLocation(), () -> {
                if (!BlockStorage.check(b, getId())) return;
                BlockPosition position = new BlockPosition(b);
                int count = (BSUtils.getStoredInt(b.getLocation(), "oxygenTicks") + 1) % 18;
                BlockStorage.addBlockInfo(b, "oxygenTicks", String.valueOf(count));
                int req = 64;
                if (getCharge(b.getLocation()) < req) {
                    BlockStorage.addBlockInfo(b, PROTECTING, "false");
                } else {
                    BlockStorage.addBlockInfo(b, PROTECTING, "true");
                    removeCharge(b.getLocation(), req);
                }
                if (count % 6 == 0 || !BSUtils.getStoredBoolean(b.getLocation(), PROTECTING)) {
                    updateProtections(position);
                }
                });
            }
        });
    }

    @Nonnull
    @Override
    protected String getMenuTitle() {
        return "Oxygen Sealer";
    }

    @Override
    protected int getMenuSize() {
        return 9;
    }

    @Override
    protected void onPlace(@Nonnull BlockPlaceEvent e, @Nonnull Block b) {
        updateProtections(new BlockPosition(b));
    }

    @Override
    protected void onBreak(@Nonnull BlockBreakEvent e, @Nonnull BlockMenu menu) {
        removeHologram(e.getBlock());
        BlockPosition position = new BlockPosition(e.getBlock());
        scans.remove(position);
        Galactifun.protectionManager().removeOxygenArea(position);
    }

    @Override
    protected void setup(@Nonnull BlockMenuPreset preset) {
        for (int i = 0; i < 9; i++) {
            if (i == 4) continue;
            preset.addItem(i, io.github.addoncommunity.galactifun.core.machines.MachineLayout.BACKGROUND_ITEM, ChestMenuUtils.getEmptyClickHandler());
        }
    }

    @Override
    protected int[] getInputSlots() {
        return new int[] { OXYGEN_SLOT };
    }

    @Override
    protected int[] getOutputSlots() {
        return new int[0];
    }

    @Nonnull
    @Override
    public EnergyNetComponentType getEnergyComponentType() {
        return EnergyNetComponentType.CONSUMER;
    }

    @Override
    public int getCapacity() {
        return 256;
    }

    private void updateProtections(BlockPosition pos) {
        Location l = pos.toLocation();
        Block b = pos.getBlock();

        if (!BSUtils.getStoredBoolean(l, PROTECTING)) {
            Galactifun.protectionManager().removeOxygenArea(pos);
            updateHologram(b, "&cNot Enough Energy");
            return;
        }

        BlockMenu menu = BlockStorage.getInventory(b);
        if (menu == null || !SlimefunUtils.isItemSimilar(menu.getItemInSlot(OXYGEN_SLOT), Gas.OXYGEN.item(), false, false)) {
            Galactifun.protectionManager().removeOxygenArea(pos);
            updateHologram(b, "&cNo Oxygen");
            BSUtils.addBlockInfo(b, NO_OXYGEN, true);
            return;
        }
        // to protect against people looping back and forth one oxygen tank and tricking it into thinking there is oxygen
        if (BSUtils.getStoredInt(l, "oxygenTicks") == 0 || BSUtils.getStoredBoolean(l, NO_OXYGEN)) {
            menu.consumeItem(OXYGEN_SLOT);
            BSUtils.addBlockInfo(b, NO_OXYGEN, false);
        }

        // check if sealed using flood fill
        Object token = new Object();
        if (scans.putIfAbsent(pos, token) != null) return;
        io.github.addoncommunity.galactifun.util.SealedAreaScanner.scanWithFans(l, range)
                .whenComplete((returned, error) ->
                    io.github.addoncommunity.galactifun.util.FoliaScheduler.runAtLocation(
                            Galactifun.getInstance(), l, () -> {
                        if (!scans.remove(pos, token)) return;
                        if (!BlockStorage.check(b, getId()) || !BSUtils.getStoredBoolean(l, PROTECTING)) {
                            Galactifun.protectionManager().removeOxygenArea(pos);
                            return;
                        }
                        if (error != null || returned.isEmpty()) {
                            Galactifun.protectionManager().removeOxygenArea(pos);
                            updateHologram(b, "&cArea Not Sealed or Too Big");
                            return;
                        }
                        Galactifun.protectionManager().replaceOxygenArea(pos, returned.get());
                        updateHologram(b, "&aOperational");
                    }));
    }

}
