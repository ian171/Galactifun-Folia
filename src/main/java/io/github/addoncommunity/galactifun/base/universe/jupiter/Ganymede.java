package io.github.addoncommunity.galactifun.base.universe.jupiter;

import java.util.List;
import java.util.Random;

import javax.annotation.Nonnull;

import org.bukkit.Material;
import org.bukkit.block.Biome;
import org.bukkit.generator.BiomeProvider;
import org.bukkit.generator.BlockPopulator;
import org.bukkit.generator.ChunkGenerator;
import org.bukkit.generator.WorldInfo;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.noise.SimplexOctaveGenerator;

import io.github.addoncommunity.galactifun.api.universe.PlanetaryObject;
import io.github.addoncommunity.galactifun.api.universe.attributes.DayCycle;
import io.github.addoncommunity.galactifun.api.universe.attributes.Gravity;
import io.github.addoncommunity.galactifun.api.universe.attributes.Orbit;
import io.github.addoncommunity.galactifun.api.universe.attributes.atmosphere.Atmosphere;
import io.github.addoncommunity.galactifun.api.universe.types.PlanetaryType;
import io.github.addoncommunity.galactifun.api.worlds.AlienWorld;
import io.github.addoncommunity.galactifun.api.worlds.populators.OrePopulator;
import io.github.addoncommunity.galactifun.util.GenUtils;

public final class Ganymede extends AlienWorld {

    public Ganymede(String name, PlanetaryType type, Orbit orbit, PlanetaryObject orbiting, ItemStack baseItem,
                    DayCycle dayCycle, Atmosphere atmosphere, Gravity gravity) {
        super(name, type, orbit, orbiting, baseItem, dayCycle, atmosphere, gravity);
    }

    @Override
    protected void generateChunk(@Nonnull ChunkGenerator.ChunkData chunk, @Nonnull Random random,
                                 @Nonnull WorldInfo world, int chunkX, int chunkZ) {
        SimplexOctaveGenerator terrain = new SimplexOctaveGenerator(world.getSeed(), 4);
        terrain.setScale(0.008);
        SimplexOctaveGenerator grooves = new SimplexOctaveGenerator(world.getSeed() ^ 0x47414e59L, 3);
        grooves.setScale(0.014);
        SimplexOctaveGenerator caves = new SimplexOctaveGenerator(world.getSeed() ^ 0x494345L, 3);
        caves.setScale(0.045);

        for (int x = 0; x < 16; x++) {
            for (int z = 0; z < 16; z++) {
                int worldX = (chunkX << 4) + x;
                int worldZ = (chunkZ << 4) + z;
                double relief = terrain.noise(worldX, worldZ, 0.5, 0.5, true);
                double groove = Math.abs(grooves.noise(worldX, worldZ, 0.5, 0.5, true));
                boolean dark = groove < 0.045;
                int height = 66 + (int) (relief * 12) + (dark ? -5 : groove < 0.09 ? 4 : 0);
                for (int y = 1; y <= height; y++) {
                    Material material;
                    if (y < 14) {
                        material = Material.DEEPSLATE;
                    } else if (y < 24) {
                        material = Material.TUFF;
                    } else if (y < 48) {
                        material = Material.PACKED_ICE;
                    } else if (dark && y > height - 4) {
                        material = Material.BASALT;
                    } else {
                        material = Material.ICE;
                    }
                    // Keep cavities below a solid ice roof and above the rocky core.
                    if (y >= 26 && y <= 39
                            && caves.noise(worldX, y, worldZ, 0.5, 0.5, true) > 0.46) {
                        material = y <= 28 ? Material.WATER : Material.AIR;
                    }
                    chunk.setBlock(x, y, z, material);
                }
            }
        }
    }

    @Nonnull
    @Override
    protected BiomeProvider getBiomeProvider(@Nonnull WorldInfo world) {
        return new GenUtils.SingleBiomeProvider(Biome.SNOWY_PLAINS);
    }

    @Override
    protected void getPopulators(@Nonnull List<BlockPopulator> populators) {
        populators.add(new OrePopulator(2, 35, 5, 23, 2, 5,
                Material.IRON_ORE, Material.DEEPSLATE, Material.TUFF));
        populators.add(new OrePopulator(1, 25, 26, 48, 2, 4,
                Material.BLUE_ICE, Material.PACKED_ICE));
    }
}
