package io.github.addoncommunity.galactifun.util;

import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class InventoryCapacityTest {
    @Test
    void differentOutputsCannotShareOneEmptySlot() {
        assertFalse(InventoryCapacity.canFit(new ItemStack[1], stack("oxygen", 1), stack("hydrogen", 1)));
    }

    @Test
    void identicalOutputsShareAvailableCapacity() {
        assertTrue(InventoryCapacity.canFit(new ItemStack[1], stack("oxygen", 32), stack("oxygen", 32)));
        assertFalse(InventoryCapacity.canFit(new ItemStack[1], stack("oxygen", 32), stack("oxygen", 33)));
    }

    @Test
    void existingStacksAreFilledBeforeEmptySlots() {
        assertTrue(InventoryCapacity.canFit(new ItemStack[] {null, stack("oxygen", 63)},
                stack("oxygen", 1), stack("hydrogen", 64)));
    }

    @Test
    void oversizedOutputsSplitAcrossSlots() {
        assertTrue(InventoryCapacity.canFit(new ItemStack[2], stack("oxygen", 128)));
        assertFalse(InventoryCapacity.canFit(new ItemStack[2], stack("oxygen", 129)));
    }

    @Test
    void nonStackableItemsRequireSeparateSlots() {
        assertFalse(InventoryCapacity.canFit(new ItemStack[1],
                new TestStack("tool", 1, 1), new TestStack("tool", 1, 1)));
    }

    @Test
    void simulationLeavesInputsUnchanged() {
        ItemStack existing = stack("oxygen", 60);
        ItemStack output = stack("oxygen", 8);
        ItemStack[] contents = {existing, null};
        assertTrue(InventoryCapacity.canFit(contents, output));
        assertSame(existing, contents[0]);
        assertEquals(60, existing.getAmount());
        assertNull(contents[1]);
        assertEquals(8, output.getAmount());
    }

    @Test
    void emptyAndZeroQuantityOutputsNeedNoCapacity() {
        assertTrue(InventoryCapacity.canFit(new ItemStack[0], null, stack("oxygen", 0)));
    }

    private static ItemStack stack(String id, int amount) {
        return new TestStack(id, amount, 64);
    }

    /** Implements only stack operations so these tests need no running server. */
    private static final class TestStack extends ItemStack {
        private final String id;
        private final int maximum;
        private int amount;

        private TestStack(String id, int amount, int maximum) {
            super();
            this.id = id;
            this.amount = amount;
            this.maximum = maximum;
        }

        @Override
        public Material getType() { return Material.STONE; }
        @Override
        public int getAmount() { return amount; }
        @Override
        public boolean isEmpty() { return amount <= 0; }
        @Override
        public void setAmount(int amount) { this.amount = amount; }
        @Override
        public int getMaxStackSize() { return maximum; }
        @Override
        public boolean isSimilar(ItemStack other) {
            return other instanceof TestStack stack && id.equals(stack.id);
        }
        @Override
        public ItemStack clone() { return new TestStack(id, amount, maximum); }
    }
}
