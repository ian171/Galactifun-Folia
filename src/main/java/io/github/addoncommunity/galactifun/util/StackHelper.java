package io.github.addoncommunity.galactifun.util;

import io.github.thebusybiscuit.slimefun4.api.items.SlimefunItem;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

/**
 * ItemStack utility methods
 * Replaces InfinityLib's StackUtils
 *
 * @author Galactifun Team
 */
public final class StackHelper {

    private StackHelper() {}

    /**
     * Check if two ItemStacks are similar (same type and meta)
     */
    public static boolean isSimilar(@Nullable ItemStack a, @Nullable ItemStack b) {
        if (a == null || b == null) {
            return a == b;
        }
        return a.isSimilar(b);
    }

    /**
     * Get display name from ItemStack
     */
    @Nullable
    public static String getDisplayName(@Nonnull ItemStack item) {
        if (!item.hasItemMeta()) {
            return null;
        }
        ItemMeta meta = item.getItemMeta();
        return meta != null && meta.hasDisplayName() ? meta.getDisplayName() : null;
    }

    /**
     * Set amount with bounds checking
     */
    public static void setAmount(@Nonnull ItemStack item, int amount) {
        item.setAmount(Math.max(1, Math.min(amount, item.getMaxStackSize())));
    }

    /**
     * Decrease amount by value
     */
    public static void decreaseAmount(@Nonnull ItemStack item, int amount) {
        int newAmount = item.getAmount() - amount;
        if (newAmount <= 0) {
            item.setAmount(0);
        } else {
            item.setAmount(newAmount);
        }
    }

    /**
     * Check if ItemStack is null or air
     */
    public static boolean isNullOrAir(@Nullable ItemStack item) {
        return item == null || item.getType().isAir();
    }

    /**
     * Get Slimefun item ID from ItemMeta
     */
    @Nullable
    public static String getId(@Nullable ItemMeta meta) {
        if (meta == null) {
            return null;
        }
        return io.github.thebusybiscuit.slimefun4.implementation.Slimefun.getItemDataService()
                .getItemData(meta).orElse(null);
    }

    /**
     * Get Slimefun item ID or material type from ItemStack
     */
    @Nonnull
    public static String getIdOrType(@Nonnull ItemStack item) {
        SlimefunItem sfItem = SlimefunItem.getByItem(item);
        if (sfItem != null) {
            return sfItem.getId();
        }
        return item.getType().name();
    }

    @Nonnull
    public static ItemStack itemByIdOrType(@Nonnull String id) {
        SlimefunItem item = SlimefunItem.getById(id);
        return item == null ? new ItemStack(org.bukkit.Material.valueOf(id)) : item.getItem().clone();
    }
}
