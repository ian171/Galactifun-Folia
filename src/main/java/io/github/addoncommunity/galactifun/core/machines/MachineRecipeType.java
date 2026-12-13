package io.github.addoncommunity.galactifun.core.machines;

import io.github.thebusybiscuit.slimefun4.api.items.SlimefunItem;
import io.github.thebusybiscuit.slimefun4.api.items.SlimefunItemStack;
import org.bukkit.inventory.ItemStack;

import javax.annotation.Nonnull;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;

/**
 * Machine recipe type for custom machines
 * Replaces InfinityLib's MachineRecipeType
 *
 * @author Galactifun Team
 */
public class MachineRecipeType extends io.github.thebusybiscuit.slimefun4.api.recipes.RecipeType {

    private final String id;
    private final ItemStack displayItem;
    private final Map<ItemStack[], ItemStack> recipeMap = new java.util.LinkedHashMap<>();
    private final List<BiConsumer<ItemStack[], ItemStack>> consumers = new ArrayList<>();

    public MachineRecipeType(@Nonnull String id, @Nonnull ItemStack displayItem) {
        super(io.github.addoncommunity.galactifun.Galactifun.createKey(id), displayItem);
        this.id = id;
        this.displayItem = displayItem;
    }

    public MachineRecipeType(@Nonnull String id, @Nonnull SlimefunItem displayItem) {
        this(id, displayItem.getItem());
    }

    public MachineRecipeType(@Nonnull String id, @Nonnull SlimefunItemStack displayItem) {
        this(id, (ItemStack) displayItem);
    }

    @Nonnull
    public String getId() {
        return id;
    }

    @Nonnull
    public ItemStack getDisplayItem() {
        return displayItem.clone();
    }

    /**
     * Register a recipe
     */
    @Override
    public void register(@Nonnull ItemStack[] input, @Nonnull ItemStack output) {
        ItemStack[] copy = copyInput(input);
        recipeMap.put(copy, output.clone());
        for (BiConsumer<ItemStack[], ItemStack> consumer : consumers) {
            consumer.accept(copyInput(copy), output.clone());
        }
    }

    /**
     * Register a recipe (alternative signature for SlimefunItemStack)
     */
    public void register(@Nonnull ItemStack[] input, @Nonnull SlimefunItemStack output) {
        register(input, (ItemStack) output);
    }

    /**
     * Send all recipes to a consumer
     */
    public void sendRecipesTo(@Nonnull BiConsumer<ItemStack[], ItemStack> consumer) {
        consumers.add(consumer);
        for (Map.Entry<ItemStack[], ItemStack> entry : recipeMap.entrySet()) {
            consumer.accept(copyInput(entry.getKey()), entry.getValue().clone());
        }
    }

    /**
     * Get all recipes as a map
     */
    @Nonnull
    public Map<ItemStack[], ItemStack> recipes() {
        Map<ItemStack[], ItemStack> copy = new java.util.LinkedHashMap<>();
        recipeMap.forEach((input, output) -> copy.put(copyInput(input), output.clone()));
        return copy;
    }

    /**
     * Get all recipes
     */
    @Nonnull
    public List<Recipe> getRecipes() {
        List<Recipe> recipes = new ArrayList<>();
        for (Map.Entry<ItemStack[], ItemStack> entry : recipeMap.entrySet()) {
            recipes.add(new Recipe(copyInput(entry.getKey()), entry.getValue().clone()));
        }
        return recipes;
    }

    /**
     * Recipe record
     */
    public record Recipe(@Nonnull ItemStack[] input, @Nonnull ItemStack output) {}

    private static ItemStack[] copyInput(ItemStack[] input) {
        return java.util.Arrays.stream(input).map(item -> item == null ? null : item.clone())
                .toArray(ItemStack[]::new);
    }
}
