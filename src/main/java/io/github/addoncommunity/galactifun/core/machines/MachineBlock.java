package io.github.addoncommunity.galactifun.core.machines;

import io.github.thebusybiscuit.slimefun4.api.items.ItemGroup;
import io.github.thebusybiscuit.slimefun4.api.items.SlimefunItemStack;
import io.github.thebusybiscuit.slimefun4.api.recipes.RecipeType;
import io.github.thebusybiscuit.slimefun4.utils.SlimefunUtils;
import me.mrCookieSlime.Slimefun.api.inventory.BlockMenu;
import me.mrCookieSlime.Slimefun.api.inventory.BlockMenuPreset;
import org.bukkit.block.Block;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;

/** Single-input powered processor with multiple outputs. */
public final class MachineBlock extends AbstractMachineBlock {
    private final List<Recipe> recipes = new ArrayList<>();
    private int ticksPerOutput = 1;

    public MachineBlock(ItemGroup group, SlimefunItemStack item, RecipeType type, ItemStack[] recipe) {
        super(group, item, type, recipe);
        inputSlots = new int[] {19};
        outputSlots = new int[] {24, 25, 33, 34};
    }

    public void addRecipe(ItemStack input, ItemStack... outputs) {
        recipes.add(new Recipe(input.clone(), java.util.Arrays.stream(outputs)
                .map(ItemStack::clone).toArray(ItemStack[]::new)));
    }

    public void ticksPerOutput(int ticks) {
        if (ticks < 1) throw new IllegalArgumentException("ticks must be positive");
        ticksPerOutput = ticks;
    }

    @Override
    protected void setup(BlockMenuPreset preset) {
        for (int slot = 0; slot < 54; slot++) {
            final int index = slot;
            if (java.util.Arrays.stream(inputSlots).anyMatch(s -> s == index)
                    || java.util.Arrays.stream(outputSlots).anyMatch(s -> s == index)) continue;
            preset.addItem(slot, BACKGROUND_ITEM,
                    io.github.thebusybiscuit.slimefun4.utils.ChestMenuUtils.getEmptyClickHandler());
        }
    }

    @Override
    protected boolean process(Block block, BlockMenu menu) {
        ItemStack input = menu.getItemInSlot(inputSlots[0]);
        for (int recipeIndex = 0; recipeIndex < recipes.size(); recipeIndex++) {
            Recipe recipe = recipes.get(recipeIndex);
            if (input == null || input.getAmount() < recipe.input().getAmount()
                    || !SlimefunUtils.isItemSimilar(input, recipe.input(), true, false)) continue;
            ItemStack[] simulated = java.util.Arrays.stream(outputSlots)
                    .mapToObj(menu::getItemInSlot).map(item -> item == null ? null : item.clone())
                    .toArray(ItemStack[]::new);
            if (!io.github.addoncommunity.galactifun.util.InventoryCapacity.canFit(simulated, recipe.outputs())) return false;
            String stored = me.mrCookieSlime.Slimefun.api.BlockStorage.getLocationInfo(block.getLocation(), "progress");
            String storedRecipe = me.mrCookieSlime.Slimefun.api.BlockStorage.getLocationInfo(
                    block.getLocation(), "progressRecipe");
            int progress = 0;
            if (String.valueOf(recipeIndex).equals(storedRecipe) && stored != null) {
                try {
                    progress = Math.max(0, Math.min(Integer.parseInt(stored), ticksPerOutput - 1));
                } catch (NumberFormatException ignored) {
                    // Recover invalid persisted progress on the next processing tick.
                }
            }
            if (++progress >= ticksPerOutput) {
                menu.consumeItem(inputSlots[0], recipe.input().getAmount());
                for (ItemStack output : recipe.outputs()) menu.pushItem(output.clone(), outputSlots);
                progress = 0;
            }
            me.mrCookieSlime.Slimefun.api.BlockStorage.addBlockInfo(block, "progress", String.valueOf(progress));
            me.mrCookieSlime.Slimefun.api.BlockStorage.addBlockInfo(
                    block, "progressRecipe", String.valueOf(recipeIndex));
            return true;
        }
        me.mrCookieSlime.Slimefun.api.BlockStorage.addBlockInfo(block, "progress", "0");
        me.mrCookieSlime.Slimefun.api.BlockStorage.addBlockInfo(block, "progressRecipe", "");
        return false;
    }

    @Override
    public List<ItemStack> getDisplayRecipes() {
        List<ItemStack> display = new ArrayList<>();
        for (Recipe recipe : recipes) {
            for (ItemStack output : recipe.outputs()) {
                display.add(recipe.input().clone());
                display.add(output.clone());
            }
        }
        return display;
    }

    private record Recipe(ItemStack input, ItemStack[] outputs) {}
}
