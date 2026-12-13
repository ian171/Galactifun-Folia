package io.github.addoncommunity.galactifun.util;

import org.bukkit.inventory.ItemStack;

/** Simulates a complete insertion without modifying the inventory or its items. */
public final class InventoryCapacity {
    private InventoryCapacity() {}

    public static boolean canFit(ItemStack[] contents, ItemStack... outputs) {
        ItemStack[] slots = java.util.Arrays.stream(contents)
                .map(item -> item == null ? null : item.clone()).toArray(ItemStack[]::new);
        for (ItemStack output : outputs) {
            if (output == null || output.isEmpty()) continue;
            int remaining = output.getAmount();
            // Fill existing stacks before assigning empty slots.
            for (int pass = 0; pass < 2 && remaining > 0; pass++) {
                for (int i = 0; i < slots.length && remaining > 0; i++) {
                    ItemStack stack = slots[i];
                    boolean empty = stack == null || stack.isEmpty();
                    if (pass == 0 ? empty || !stack.isSimilar(output) : !empty) continue;
                    int present = empty ? 0 : stack.getAmount();
                    int moved = Math.min(remaining, output.getMaxStackSize() - present);
                    if (moved <= 0) continue;
                    slots[i] = output.clone();
                    slots[i].setAmount(present + moved);
                    remaining -= moved;
                }
            }
            if (remaining > 0) return false;
        }
        return true;
    }
}
