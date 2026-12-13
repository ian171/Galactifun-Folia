package io.github.addoncommunity.galactifun.base.universe;

import java.util.List;

import javax.annotation.Nonnull;

import org.bukkit.Material;
import org.bukkit.block.Biome;
import org.bukkit.generator.BlockPopulator;
import org.bukkit.inventory.ItemStack;

import io.github.addoncommunity.galactifun.api.universe.PlanetaryObject;
import io.github.addoncommunity.galactifun.api.universe.StarSystem;
import io.github.addoncommunity.galactifun.api.universe.attributes.DayCycle;
import io.github.addoncommunity.galactifun.api.universe.attributes.Gravity;
import io.github.addoncommunity.galactifun.api.universe.attributes.Orbit;
import io.github.addoncommunity.galactifun.api.universe.attributes.atmosphere.Atmosphere;
import io.github.addoncommunity.galactifun.api.universe.types.PlanetaryType;
import io.github.addoncommunity.galactifun.api.worlds.FlatWorld;
import io.github.addoncommunity.galactifun.api.worlds.populators.OrePopulator;
import io.github.addoncommunity.galactifun.base.BaseMats;
import it.unimi.dsi.fastutil.ints.Int2ObjectLinkedOpenHashMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectSortedMap;

public final class Ceres extends FlatWorld {

    public Ceres(String name, PlanetaryType type, Orbit orbit, StarSystem orbiting, ItemStack baseItem,
                 DayCycle dayCycle, Atmosphere atmosphere, Gravity gravity) {
        super(name, type, orbit, orbiting, baseItem, dayCycle, atmosphere, gravity);
        addBlockMapping(Material.PACKED_ICE, BaseMats.DRY_ICE);
        addBlockMapping(Material.BLUE_ICE, BaseMats.METHANE_ICE);
    }

    @Nonnull
    @Override
    protected Int2ObjectSortedMap<Material> getLayers() {
        return new Int2ObjectLinkedOpenHashMap<>() {{
            put(18, Material.DEEPSLATE);
            put(26, Material.CALCITE);
            put(29, Material.PACKED_ICE);
            put(30, Material.BLUE_ICE);
        }};
    }

    @Nonnull
    @Override
    protected Biome getBiome() {
        return Biome.SNOWY_PLAINS;
    }

    @Override
    public void getPopulators(@Nonnull List<BlockPopulator> populators) {
        populators.add(new OrePopulator(2, 40, 4, 17, 2, 5,
                Material.RAW_IRON_BLOCK, Material.DEEPSLATE));
        populators.add(new OrePopulator(1, 25, 4, 18, 2, 4,
                Material.RAW_COPPER_BLOCK, Material.DEEPSLATE));
    }
}
