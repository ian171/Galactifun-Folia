package io.github.addoncommunity.galactifun.core.machines;

import io.github.thebusybiscuit.slimefun4.api.items.ItemGroup;
import io.github.thebusybiscuit.slimefun4.api.items.SlimefunItem;
import io.github.thebusybiscuit.slimefun4.api.items.SlimefunItemStack;
import io.github.thebusybiscuit.slimefun4.api.recipes.RecipeType;
import io.github.thebusybiscuit.slimefun4.core.attributes.RecipeDisplayItem;
import me.mrCookieSlime.CSCoreLibPlugin.general.Inventory.ChestMenu;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import javax.annotation.Nonnull;
import javax.annotation.ParametersAreNonnullByDefault;

/**
 * Base class for menu-based machines
 * Replaces InfinityLib's MenuBlock
 *
 * @author Galactifun Team
 */
public abstract class MenuBlock extends SlimefunItem {
    public static final ItemStack BACKGROUND_ITEM = new ItemStack(org.bukkit.Material.GRAY_STAINED_GLASS_PANE);
    public static final ItemStack INPUT_BORDER = new ItemStack(org.bukkit.Material.BLUE_STAINED_GLASS_PANE);
    public static final ItemStack OUTPUT_BORDER = new ItemStack(org.bukkit.Material.ORANGE_STAINED_GLASS_PANE);
    public static final ItemStack PROCESSING_ITEM = new ItemStack(org.bukkit.Material.LIME_STAINED_GLASS_PANE);
    public static final ItemStack IDLE_ITEM = new ItemStack(org.bukkit.Material.RED_STAINED_GLASS_PANE);

    @ParametersAreNonnullByDefault
    protected MenuBlock(ItemGroup itemGroup, SlimefunItemStack item, RecipeType recipeType, ItemStack[] recipe) {
        super(itemGroup, item, recipeType, recipe);
        addItemHandler(new io.github.thebusybiscuit.slimefun4.core.handlers.BlockPlaceHandler(false) {
            @Override
            public void onPlayerPlace(org.bukkit.event.block.BlockPlaceEvent event) {
                onPlace(event, event.getBlock());
            }
        }, new io.github.thebusybiscuit.slimefun4.core.handlers.BlockBreakHandler(false, false) {
            @Override
            public void onPlayerBreak(org.bukkit.event.block.BlockBreakEvent event, ItemStack item,
                                      java.util.List<ItemStack> drops) {
                var menu = me.mrCookieSlime.Slimefun.api.BlockStorage.getInventory(event.getBlock());
                if (menu != null) {
                    onBreak(event, menu);
                    if (!event.isCancelled()) {
                        menu.dropItems(event.getBlock().getLocation(), getInputSlots());
                        menu.dropItems(event.getBlock().getLocation(), getOutputSlots());
                    }
                }
            }
        });
    }

    /**
     * Setup the menu for this block
     */
    @ParametersAreNonnullByDefault
    protected void setup(me.mrCookieSlime.Slimefun.api.inventory.BlockMenuPreset preset) {}

    @Override
    public void preRegister() {
        new me.mrCookieSlime.Slimefun.api.inventory.BlockMenuPreset(getId(), getMenuTitle()) {
            @Override
            public void init() {
                setSize(MenuBlock.this.getMenuSize());
                MenuBlock.this.setup(this);
            }

            @Override
            public void newInstance(me.mrCookieSlime.Slimefun.api.inventory.BlockMenu menu, Block block) {
                onNewInstance(menu, block);
            }

            @Override
            public boolean canOpen(Block block, Player player) {
                return player.hasPermission("slimefun.inventory.bypass")
                        || io.github.thebusybiscuit.slimefun4.implementation.Slimefun.getProtectionManager()
                        .hasPermission(player, block.getLocation(),
                                io.github.thebusybiscuit.slimefun4.libraries.dough.protection.Interaction.INTERACT_BLOCK);
            }

            @Override
            public int[] getSlotsAccessedByItemTransport(
                    me.mrCookieSlime.Slimefun.api.item_transport.ItemTransportFlow flow) {
                return flow == me.mrCookieSlime.Slimefun.api.item_transport.ItemTransportFlow.INSERT
                        ? MenuBlock.this.getInputSlots() : MenuBlock.this.getOutputSlots();
            }
        };
    }

    protected void onNewInstance(me.mrCookieSlime.Slimefun.api.inventory.BlockMenu menu, Block block) {}
    protected void onPlace(org.bukkit.event.block.BlockPlaceEvent event, Block block) {}
    protected void onBreak(org.bukkit.event.block.BlockBreakEvent event,
                           me.mrCookieSlime.Slimefun.api.inventory.BlockMenu menu) {}
    protected int[] getInputSlots() { return new int[0]; }
    protected int[] getOutputSlots() { return new int[0]; }

    /**
     * Called when a player opens the menu
     */
    @ParametersAreNonnullByDefault
    protected void onOpen(Block b, Player p) {
        // Override in subclass if needed
    }

    /**
     * Get the menu size (must be multiple of 9)
     */
    protected int getMenuSize() { return 9; }

    /**
     * Get the menu title
     */
    @Nonnull
    protected String getMenuTitle() { return getItemName(); }
}
