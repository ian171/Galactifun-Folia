package io.github.addoncommunity.galactifun.base.universe.earth;

import java.util.Objects;

import javax.annotation.Nonnull;

import org.bukkit.World;
import org.bukkit.Bukkit;
import org.bukkit.WorldCreator;
import org.bukkit.inventory.ItemStack;

import io.github.addoncommunity.galactifun.Galactifun;
import io.github.addoncommunity.galactifun.api.universe.StarSystem;
import io.github.addoncommunity.galactifun.api.universe.attributes.DayCycle;
import io.github.addoncommunity.galactifun.api.universe.attributes.Gravity;
import io.github.addoncommunity.galactifun.api.universe.attributes.Orbit;
import io.github.addoncommunity.galactifun.api.universe.attributes.atmosphere.Atmosphere;
import io.github.addoncommunity.galactifun.api.universe.types.PlanetaryType;
import io.github.addoncommunity.galactifun.api.worlds.PlanetaryWorld;

/**
 * A class to connect the default earth world into the api
 *
 * @author Mooy1
 */
public final class Earth extends PlanetaryWorld {

    public Earth(String name, PlanetaryType type, Orbit orbit, StarSystem orbiting, ItemStack baseItem,
                 DayCycle dayCycle, Atmosphere atmosphere, Gravity gravity) {
        super(name, type, orbit, orbiting, baseItem, dayCycle, atmosphere, gravity);
    }

    @Nonnull
    @Override
    public World loadWorld() {
        String name = Galactifun.instance().getConfig().getString("worlds.earth-name");
        World world = Bukkit.getWorld(Objects.requireNonNull(name));
        if (world == null) {
            try {
                world = new WorldCreator(name).createWorld();
            } catch (UnsupportedOperationException exception) {
                throw new IllegalStateException("World '" + name
                        + "' is not loaded and this server does not support creating worlds from plugins.", exception);
            }
        }
        if (world == null) {
            throw new IllegalStateException("Failed to read earth world name from config; no default world found!");
        } else {
            return world;
        }
    }

}
