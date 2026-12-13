package io.github.addoncommunity.galactifun.core.managers;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import javax.annotation.Nonnull;

import lombok.NonNull;

import org.bukkit.Location;

import io.github.addoncommunity.galactifun.Galactifun;
import io.github.addoncommunity.galactifun.api.universe.attributes.atmosphere.Atmosphere;
import io.github.addoncommunity.galactifun.api.universe.attributes.atmosphere.AtmosphericEffect;
import io.github.addoncommunity.galactifun.api.worlds.AlienWorld;
import io.github.thebusybiscuit.slimefun4.libraries.dough.blocks.BlockPosition;

public final class ProtectionManager {

    private final Map<BlockPosition, Map<AtmosphericEffect, Integer>> protectedBlocks =
            new java.util.concurrent.ConcurrentHashMap<>();

    private final Set<BlockPosition> oxygen = java.util.concurrent.ConcurrentHashMap.newKeySet();
    private final Map<BlockPosition, ProtectionArea> protectionAreas = new java.util.concurrent.ConcurrentHashMap<>();
    private final Map<BlockPosition, OxygenArea> oxygenAreas = new java.util.concurrent.ConcurrentHashMap<>();
    private static final long AREA_LIFETIME = java.util.concurrent.TimeUnit.SECONDS.toNanos(15);

    @Nonnull
    public Map<AtmosphericEffect, Integer> protectionsAt(@Nonnull Location l) {
        BlockPosition position = new BlockPosition(l);
        Map<AtmosphericEffect, Integer> effects = new HashMap<>(
                this.protectedBlocks.getOrDefault(position, Map.of()));
        long now = System.nanoTime();
        protectionAreas.entrySet().removeIf(entry -> now - entry.getValue().expires >= 0);
        for (ProtectionArea area : protectionAreas.values()) {
            if (area.blocks.contains(position)) effects.merge(area.effect, area.level, Integer::sum);
        }
        return effects;
    }

    public int protectionAt(@Nonnull Location l, @Nonnull AtmosphericEffect effect) {
        return protectionsAt(l).getOrDefault(effect, 0);
    }

    public void addProtection(@Nonnull BlockPosition pos, @Nonnull AtmosphericEffect effect, int level) {
        this.protectedBlocks.computeIfAbsent(pos, k -> new java.util.concurrent.ConcurrentHashMap<>())
                .merge(effect, level, Integer::sum);
    }

    /**
     * @deprecated for internal use only
     */
    @Deprecated
    @SuppressWarnings("DeprecatedIsStillUsed")
    public void clearProtectedBlocks() {
        this.protectedBlocks.clear();
        this.protectionAreas.clear();
    }

    @Nonnull
    public Map<AtmosphericEffect, Integer> getEffectsAt(@Nonnull Location l) {
        AlienWorld world = Galactifun.worldManager().getAlienWorld(l.getWorld());
        if (world == null) return new HashMap<>();
        return subtractProtections(world.atmosphere(), protectionsAt(l));
    }

    public int getEffectAt(@Nonnull Location l, @Nonnull AtmosphericEffect effect) {
        return getEffectsAt(l).getOrDefault(effect, 0);
    }

    @Nonnull
    public Map<AtmosphericEffect, Integer> subtractProtections(@NonNull Atmosphere atmosphere, @NonNull Map<AtmosphericEffect, Integer> protections) {
        Map<AtmosphericEffect, Integer> ret = new HashMap<>();
        for (Map.Entry<AtmosphericEffect, Integer> eff : atmosphere.effects().entrySet()) {
            int val = eff.getValue() - protections.getOrDefault(eff.getKey(), 0);
            if (val > 0) ret.put(eff.getKey(), val);
        }

        return ret;
    }

    public void addOxygenBlock(@Nonnull BlockPosition l) {
        this.oxygen.add(l);
    }

    public boolean isOxygenBlock(@Nonnull Location l) {
        BlockPosition position = new BlockPosition(l);
        long now = System.nanoTime();
        oxygenAreas.entrySet().removeIf(entry -> now - entry.getValue().expires >= 0);
        return this.oxygen.contains(position)
                || oxygenAreas.values().stream().anyMatch(area -> area.blocks.contains(position));
    }

    /**
     * @deprecated for internal use only
     */
    @Deprecated
    @SuppressWarnings("DeprecatedIsStillUsed")
    public void clearOxygenBlocks() {
        this.oxygen.clear();
        this.oxygenAreas.clear();
    }

    public void replaceProtectionArea(BlockPosition source, Set<BlockPosition> blocks,
                                      AtmosphericEffect effect, int level) {
        protectionAreas.put(source, new ProtectionArea(Set.copyOf(blocks), effect, level,
                System.nanoTime() + AREA_LIFETIME));
    }

    public void removeProtectionArea(BlockPosition source) {
        protectionAreas.remove(source);
    }

    public void replaceOxygenArea(BlockPosition source, Set<BlockPosition> blocks) {
        oxygenAreas.put(source, new OxygenArea(Set.copyOf(blocks), System.nanoTime() + AREA_LIFETIME));
    }

    public void removeOxygenArea(BlockPosition source) {
        oxygenAreas.remove(source);
    }

    private record ProtectionArea(Set<BlockPosition> blocks, AtmosphericEffect effect, int level, long expires) {}
    private record OxygenArea(Set<BlockPosition> blocks, long expires) {}
}
