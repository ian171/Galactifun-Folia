package io.github.addoncommunity.galactifun.core.machines;

import io.github.thebusybiscuit.slimefun4.api.items.ItemGroup;
import io.github.thebusybiscuit.slimefun4.api.items.SlimefunItemStack;
import io.github.thebusybiscuit.slimefun4.api.recipes.RecipeType;
import me.mrCookieSlime.CSCoreLibPlugin.general.Inventory.ChestMenu;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import javax.annotation.Nonnull;
import javax.annotation.ParametersAreNonnullByDefault;

/**
 * Base class for ticking menu-based machines
 * Replaces InfinityLib's TickingMenuBlock
 *
 * @author Galactifun Team
 */
public abstract class TickingMenuBlock extends MenuBlock {

    @ParametersAreNonnullByDefault
    protected TickingMenuBlock(ItemGroup itemGroup, SlimefunItemStack item, RecipeType recipeType, ItemStack[] recipe) {
        super(itemGroup, item, recipeType, recipe);
        addItemHandler(new me.mrCookieSlime.Slimefun.Objects.handlers.BlockTicker() {
            @Override
            public boolean isSynchronized() { return true; }

            @Override
            public void tick(Block block, io.github.thebusybiscuit.slimefun4.api.items.SlimefunItem item,
                             me.mrCookieSlime.CSCoreLibPlugin.Configuration.Config data) {
                Runnable action = () -> {
                    if (!me.mrCookieSlime.Slimefun.api.BlockStorage.check(block, getId())) return;
                    var menu = me.mrCookieSlime.Slimefun.api.BlockStorage.getInventory(block);
                    if (menu != null) TickingMenuBlock.this.tick(block, menu);
                };
                if (io.github.addoncommunity.galactifun.util.FoliaScheduler.isFolia()) {
                    io.github.addoncommunity.galactifun.util.FoliaScheduler.runAtLocation(
                            io.github.addoncommunity.galactifun.Galactifun.getInstance(), block.getLocation(), action);
                } else {
                    action.run();
                }
            }
        });
    }

    /**
     * Called every tick for this machine
     */
    @ParametersAreNonnullByDefault
    protected abstract void tick(Block b, me.mrCookieSlime.Slimefun.api.inventory.BlockMenu menu);

    protected boolean synchronous() { return true; }

    /**
     * Called every tick at this location
     */
    @ParametersAreNonnullByDefault
    protected void tick(Block b) {
        // Override in subclass if needed
    }
}
