package io.github.addoncommunity.galactifun.core.machines;

import io.github.thebusybiscuit.slimefun4.api.items.ItemGroup;
import io.github.thebusybiscuit.slimefun4.api.items.SlimefunItemStack;
import io.github.thebusybiscuit.slimefun4.api.recipes.RecipeType;
import me.mrCookieSlime.Slimefun.api.inventory.BlockMenu;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import javax.annotation.Nonnull;
import javax.annotation.ParametersAreNonnullByDefault;

/**
 * Base class for crafting machines
 * Replaces InfinityLib's CraftingBlock
 *
 * @author Galactifun Team
 */
public abstract class CraftingBlock extends AbstractMachineBlock {
    private MachineRecipeType recipes;
    private MachineLayout machineLayout = new MachineLayout();

    @ParametersAreNonnullByDefault
    protected CraftingBlock(ItemGroup itemGroup, SlimefunItemStack item, RecipeType recipeType, ItemStack[] recipe) {
        super(itemGroup, item, recipeType, recipe);
    }

    /**
     * Default process implementation - delegates to craft
     */
    @Override
    @ParametersAreNonnullByDefault
    protected boolean process(Block b, BlockMenu menu) {
        // Default implementation - subclasses can override
        return false;
    }

    /**
     * Called when a craft is triggered
     */
    @ParametersAreNonnullByDefault
    protected void craft(Block b, BlockMenu menu, Player p) {
        if (recipes == null) return;
        for (MachineRecipeType.Recipe recipe : recipes.getRecipes()) {
            ItemStack[] input = recipe.input();
            if (input.length != inputSlots.length || !menu.fits(recipe.output(), outputSlots)) continue;
            boolean matches = true;
            for (int i = 0; i < input.length; i++) {
                ItemStack actual = menu.getItemInSlot(inputSlots[i]);
                ItemStack expected = input[i];
                if (expected == null || expected.getType().isAir()) {
                    if (actual != null && !actual.getType().isAir()) matches = false;
                } else if (actual == null || !io.github.thebusybiscuit.slimefun4.utils.SlimefunUtils
                        .isItemSimilar(actual, expected, true, false)
                        || actual.getAmount() < expected.getAmount()) {
                    matches = false;
                }
            }
            if (!matches) continue;
            for (int i = 0; i < input.length; i++) {
                if (input[i] != null && !input[i].getType().isAir()) {
                    menu.consumeItem(inputSlots[i], input[i].getAmount());
                }
            }
            menu.pushItem(recipe.output().clone(), outputSlots);
            onSuccessfulCraft(menu, recipe.output());
            return;
        }
    }

    /**
     * Called when a new menu is created
     */
    @ParametersAreNonnullByDefault
    protected void onNewInstance(BlockMenu menu, Block b) {
        menu.addMenuClickHandler(getStatusSlot(), (player, slot, item, action) -> {
            craft(b, menu, player);
            return false;
        });
    }

    protected void onSuccessfulCraft(BlockMenu menu, ItemStack output) {}

    public CraftingBlock layout(MachineLayout layout) {
        machineLayout = layout;
        inputSlots = layout.inputs();
        outputSlots = layout.outputs();
        statusSlot = layout.status();
        return this;
    }

    @Override
    protected void setup(me.mrCookieSlime.Slimefun.api.inventory.BlockMenuPreset preset) {
        machineLayout.apply(preset);
        preset.addItem(getStatusSlot(), new ItemStack(org.bukkit.Material.CRAFTING_TABLE),
                io.github.thebusybiscuit.slimefun4.utils.ChestMenuUtils.getEmptyClickHandler());
    }

    /**
     * Builder method to set energy per tick
     */
    @Nonnull
    public CraftingBlock energyPerTick(int energy) {
        this.energyPerTick = energy;
        return this;
    }

    /**
     * Builder method to set energy capacity
     */
    @Nonnull
    public CraftingBlock energyCapacity(int capacity) {
        this.energyCapacity = capacity;
        return this;
    }

    /**
     * Builder method to set input slots
     */
    @Nonnull
    public CraftingBlock inputSlots(int... slots) {
        this.inputSlots = slots;
        return this;
    }

    /**
     * Builder method to add recipes from a MachineRecipeType
     */
    @Nonnull
    public CraftingBlock addRecipesFrom(@Nonnull MachineRecipeType recipeType) {
        recipes = recipeType;
        return this;
    }
}
