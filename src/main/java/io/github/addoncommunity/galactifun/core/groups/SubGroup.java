package io.github.addoncommunity.galactifun.core.groups;

import io.github.addoncommunity.galactifun.Galactifun;
import io.github.thebusybiscuit.slimefun4.api.items.ItemGroup;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import javax.annotation.Nonnull;
import javax.annotation.ParametersAreNonnullByDefault;

/**
 * Sub item group
 * Replaces InfinityLib's SubGroup
 *
 * @author Galactifun Team
 */
public class SubGroup extends ItemGroup {

    @ParametersAreNonnullByDefault
    public SubGroup(String name, ItemStack item) {
        super(Galactifun.createKey(name), item);
    }

    @Override
    @ParametersAreNonnullByDefault
    public boolean isAccessible(Player p) {
        return true;
    }
}
