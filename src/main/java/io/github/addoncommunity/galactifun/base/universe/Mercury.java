package io.github.addoncommunity.galactifun.base.universe;

import java.util.List;
import java.util.Random;

import javax.annotation.Nonnull;

import org.bukkit.Material;
import org.bukkit.block.Biome;
import org.bukkit.generator.BlockPopulator;
import org.bukkit.inventory.ItemStack;

import io.github.addoncommunity.galactifun.api.universe.StarSystem;
import io.github.addoncommunity.galactifun.api.universe.attributes.DayCycle;
import io.github.addoncommunity.galactifun.api.universe.attributes.Gravity;
import io.github.addoncommunity.galactifun.api.universe.attributes.Orbit;
import io.github.addoncommunity.galactifun.api.universe.attributes.atmosphere.Atmosphere;
import io.github.addoncommunity.galactifun.api.universe.types.PlanetaryType;
import io.github.addoncommunity.galactifun.api.worlds.SimpleAlienWorld;
import io.github.addoncommunity.galactifun.api.worlds.populators.OrePopulator;

public final class Mercury extends SimpleAlienWorld {

    public Mercury(String name, PlanetaryType type, Orbit orbit, StarSystem orbiting, ItemStack baseItem,
                   DayCycle dayCycle, Atmosphere atmosphere, Gravity gravity) {
        super(name, type, orbit, orbiting, baseItem, dayCycle, atmosphere, gravity);
    }

    @Nonnull
    @Override
    protected Material generateMaterial(@Nonnull Random random, int x, int y, int z, int top) {
        if (y < 8) return Material.DEEPSLATE;
        if (y < 24) return random.nextInt(4) == 0 ? Material.TUFF : Material.DEEPSLATE;
        return random.nextInt(5) == 0 ? Material.BASALT : Material.TUFF;
    }

    @Nonnull
    @Override
    protected Biome getBiome() {
        return Biome.DRIPSTONE_CAVES;
    }

    @Override
    protected int getAverageHeight() {
        return 86;
    }

    @Override
    protected int getMaxDeviation() {
        return 42;
    }

    @Override
    protected double getScale() {
        return 0.012;
    }

    @Override
    protected CraterSettings getCraterSettings() {
        return new CraterSettings(3, 0.008, 0.6, 0.16, 0.42);
    }

    @Override
    public void getPopulators(@Nonnull List<BlockPopulator> populators) {
        populators.add(new OrePopulator(2, 35, 5, 32, 2, 5,
                Material.RAW_IRON_BLOCK, Material.DEEPSLATE, Material.TUFF));
        populators.add(new OrePopulator(1, 18, 10, 36, 2, 4,
                Material.RAW_COPPER_BLOCK, Material.DEEPSLATE, Material.TUFF));
    }
}
