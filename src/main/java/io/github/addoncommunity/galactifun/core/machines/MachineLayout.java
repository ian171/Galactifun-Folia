package io.github.addoncommunity.galactifun.core.machines;

import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

import javax.annotation.Nonnull;

/**
 * Machine layout helper
 * Replaces InfinityLib's MachineLayout
 *
 * @author Galactifun Team
 */
public final class MachineLayout {

    private int[] inputs = INPUT_SLOTS;
    private int[] outputs = OUTPUT_SLOTS;
    private int status = STATUS_SLOT;
    private int[] inputBorders = inputBorder();
    private int[] outputBorders = outputBorder();
    private int[] backgrounds = new int[0];

    public MachineLayout() {}
    public MachineLayout inputSlots(int... slots) { inputs = slots.clone(); return this; }
    public MachineLayout outputSlots(int... slots) { outputs = slots.clone(); return this; }
    public MachineLayout statusSlot(int slot) { status = slot; return this; }
    public MachineLayout inputBorder(int[] slots) { inputBorders = slots.clone(); return this; }
    public MachineLayout outputBorder(int[] slots) { outputBorders = slots.clone(); return this; }
    public MachineLayout background(int[] slots) { backgrounds = slots.clone(); return this; }
    public int[] inputs() { return inputs.clone(); }
    public int[] outputs() { return outputs.clone(); }
    public int status() { return status; }

    public void apply(me.mrCookieSlime.Slimefun.api.inventory.BlockMenuPreset preset) {
        preset.drawBackground(backgrounds);
        for (int slot : inputBorders) preset.addItem(slot, INPUT_BORDER,
                io.github.thebusybiscuit.slimefun4.utils.ChestMenuUtils.getEmptyClickHandler());
        for (int slot : outputBorders) preset.addItem(slot, OUTPUT_BORDER,
                io.github.thebusybiscuit.slimefun4.utils.ChestMenuUtils.getEmptyClickHandler());
    }

    // Common slot indices for machine layouts
    public static final int[] INPUT_SLOTS = {19, 20};
    public static final int[] OUTPUT_SLOTS = {24, 25};
    public static final int STATUS_SLOT = 22;

    // Common UI items
    public static final ItemStack BACKGROUND_ITEM = new ItemStack(Material.GRAY_STAINED_GLASS_PANE);
    public static final ItemStack INPUT_BORDER = new ItemStack(Material.BLUE_STAINED_GLASS_PANE);
    public static final ItemStack OUTPUT_BORDER = new ItemStack(Material.ORANGE_STAINED_GLASS_PANE);

    /**
     * Get input border slots
     */
    @Nonnull
    public static int[] inputBorder() {
        return new int[]{10, 11, 12, 18, 21, 27, 28, 29};
    }

    /**
     * Get output border slots
     */
    @Nonnull
    public static int[] outputBorder() {
        return new int[]{14, 15, 16, 23, 26, 32, 33, 34};
    }

    /**
     * Get standard machine layout
     */
    @Nonnull
    public static int[] standard() {
        return new int[]{
            0, 1, 2, 3, 4, 5, 6, 7, 8,
            9, 10, 11, 12, 13, 14, 15, 16, 17,
            18, 19, 20, 21, 22, 23, 24, 25, 26,
            27, 28, 29, 30, 31, 32, 33, 34, 35,
            36, 37, 38, 39, 40, 41, 42, 43, 44,
            45, 46, 47, 48, 49, 50, 51, 52, 53
        };
    }
}
