package io.github.addoncommunity.galactifun.core.groups;

import io.github.thebusybiscuit.slimefun4.api.items.ItemGroup;
import io.github.thebusybiscuit.slimefun4.api.items.groups.FlexItemGroup;
import io.github.thebusybiscuit.slimefun4.api.player.PlayerProfile;
import io.github.thebusybiscuit.slimefun4.core.guide.SlimefunGuideMode;
import io.github.thebusybiscuit.slimefun4.implementation.Slimefun;
import io.github.thebusybiscuit.slimefun4.utils.ChestMenuUtils;
import me.mrCookieSlime.CSCoreLibPlugin.general.Inventory.ChestMenu;
import org.bukkit.ChatColor;
import org.bukkit.NamespacedKey;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import javax.annotation.ParametersAreNonnullByDefault;
import java.util.Arrays;
import java.util.List;

/**
 * Multi-page item group
 * Replaces InfinityLib's MultiGroup
 *
 * @author Galactifun Team
 */
public class MultiGroup extends FlexItemGroup {

    private final List<ItemGroup> subGroups;

    @ParametersAreNonnullByDefault
    public MultiGroup(NamespacedKey key, ItemStack item, ItemGroup... subGroups) {
        super(key, item);
        this.subGroups = Arrays.asList(subGroups);
    }

    @Override
    @ParametersAreNonnullByDefault
    public boolean isVisible(Player p, PlayerProfile profile, SlimefunGuideMode mode) {
        return true;
    }

    @Override
    @ParametersAreNonnullByDefault
    public void open(Player p, PlayerProfile profile, SlimefunGuideMode mode) {
        profile.getGuideHistory().add(this, 1);

        // Create menu with subgroups
        ChestMenu menu = new ChestMenu(ChatColor.stripColor(getDisplayName(p)));

        menu.setEmptySlotsClickable(false);
        menu.addMenuOpeningHandler(pl -> pl.playSound(pl.getLocation(), Sound.ITEM_BOOK_PAGE_TURN, 1, 1));

        int slot = 9;
        for (ItemGroup group : subGroups) {
            if (slot >= 45) break;

            menu.addItem(slot, group.getItem(p));
            menu.addMenuClickHandler(slot, (pl, s, item, action) -> {
                Slimefun.getRegistry().getSlimefunGuide(mode).openItemGroup(profile, group, 1);
                return false;
            });
            slot++;
        }

        // Back button
        menu.addItem(46, ChestMenuUtils.getBackButton(p));
        menu.addMenuClickHandler(46, (pl, s, item, action) -> {
            PlayerProfile.get(pl, prof -> prof.getGuideHistory().goBack(Slimefun.getRegistry().getSlimefunGuide(mode)));
            return false;
        });

        menu.open(p);
    }
}
