package io.github.addoncommunity.galactifun.core.machines;

import io.github.thebusybiscuit.slimefun4.api.items.ItemGroup;
import io.github.thebusybiscuit.slimefun4.api.items.SlimefunItemStack;
import io.github.thebusybiscuit.slimefun4.api.recipes.RecipeType;
import io.github.thebusybiscuit.slimefun4.core.attributes.EnergyNetComponent;
import io.github.thebusybiscuit.slimefun4.core.attributes.RecipeDisplayItem;
import io.github.thebusybiscuit.slimefun4.core.networks.energy.EnergyNetComponentType;
import me.mrCookieSlime.Slimefun.api.inventory.BlockMenu;
import me.mrCookieSlime.Slimefun.api.inventory.BlockMenuPreset;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import javax.annotation.Nonnull;
import javax.annotation.ParametersAreNonnullByDefault;
import java.util.ArrayList;
import java.util.List;

/**
 * Base class for abstract machine blocks
 * Replaces InfinityLib's AbstractMachineBlock
 *
 * @author Galactifun Team
 */
public abstract class AbstractMachineBlock extends TickingMenuBlock implements EnergyNetComponent, RecipeDisplayItem {

    protected int energyPerTick;
    protected int energyCapacity;
    protected int[] inputSlots = new int[0];
    protected int[] outputSlots = new int[0];
    protected int statusSlot = 4;

    // Common UI items

    @ParametersAreNonnullByDefault
    protected AbstractMachineBlock(ItemGroup itemGroup, SlimefunItemStack item, RecipeType recipeType, ItemStack[] recipe) {
        super(itemGroup, item, recipeType, recipe);
    }

    /**
     * Process the machine's operation
     * @return true if processing was successful
     */
    @ParametersAreNonnullByDefault
    protected abstract boolean process(Block b, BlockMenu menu);

    @Override
    @ParametersAreNonnullByDefault
    protected void tick(Block b, BlockMenu menu) {
        if (getCharge(b.getLocation()) >= energyPerTick && process(b, menu)) {
            removeCharge(b.getLocation(), energyPerTick);
        }
    }

    public AbstractMachineBlock energyPerTick(int energy) {
        this.energyPerTick = energy;
        return this;
    }

    public AbstractMachineBlock energyCapacity(int capacity) {
        this.energyCapacity = capacity;
        return this;
    }

    /**
     * Setup method that uses BlockMenuPreset (for compatibility)
     */
    @ParametersAreNonnullByDefault
    protected void setup(BlockMenuPreset preset) {
        // Override in subclass if needed
    }

    /**
     * Get the status slot index
     */
    protected int getStatusSlot() {
        return statusSlot;
    }

    /**
     * Get input slots
     */
    protected int[] getInputSlots() {
        return inputSlots;
    }

    /**
     * Get output slots
     */
    protected int[] getOutputSlots() {
        return outputSlots;
    }

    @Override
    @Nonnull
    public EnergyNetComponentType getEnergyComponentType() {
        return EnergyNetComponentType.CONSUMER;
    }

    @Override
    public int getCapacity() {
        return energyCapacity;
    }

    /**
     * Get energy consumption per tick
     */
    public int getEnergyPerTick() {
        return energyPerTick;
    }

    @Override
    protected int getMenuSize() {
        return 54;
    }

    @Override
    @Nonnull
    protected String getMenuTitle() {
        return getItemName();
    }

    @Override
    @Nonnull
    public List<ItemStack> getDisplayRecipes() {
        // Default implementation - override in subclasses
        return new ArrayList<>();
    }
}
