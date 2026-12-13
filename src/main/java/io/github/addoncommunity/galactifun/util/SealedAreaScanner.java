package io.github.addoncommunity.galactifun.util;

import io.github.addoncommunity.galactifun.Galactifun;
import io.github.thebusybiscuit.slimefun4.libraries.dough.blocks.BlockPosition;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.CompletableFuture;

/** Breadth-first sealing checks with block reads dispatched to their owning chunks. */
public final class SealedAreaScanner {
    private static final BlockFace[] FACES = {
            BlockFace.UP, BlockFace.DOWN, BlockFace.NORTH, BlockFace.SOUTH, BlockFace.EAST, BlockFace.WEST
    };

    private SealedAreaScanner() {}

    public static CompletableFuture<Optional<Set<BlockPosition>>> scanWithFans(Location start, int maximum) {
        List<CompletableFuture<Boolean>> fans = new ArrayList<>();
        for (BlockFace face : Util.SURROUNDING_FACES) {
            Location neighbor = start.clone().add(face.getModX(), face.getModY(), face.getModZ());
            CompletableFuture<Boolean> fan = new CompletableFuture<>();
            fans.add(fan);
            FoliaScheduler.runAtLocation(Galactifun.getInstance(), neighbor, () -> {
                try {
                    fan.complete(start.getWorld().isChunkLoaded(neighbor.getBlockX() >> 4,
                            neighbor.getBlockZ() >> 4)
                            && me.mrCookieSlime.Slimefun.api.BlockStorage.check(neighbor,
                                io.github.addoncommunity.galactifun.base.BaseItems.SUPER_FAN.getItemId()));
                } catch (Throwable error) {
                    fan.completeExceptionally(error);
                }
            });
        }
        return CompletableFuture.allOf(fans.toArray(CompletableFuture[]::new)).thenCompose(ignored -> {
            int capacity = capacityForScan(maximum, fans);
            // Non-Folia flood fill must also execute on the server thread.
            CompletableFuture<Optional<Set<BlockPosition>>> result = new CompletableFuture<>();
            FoliaScheduler.runAtLocation(Galactifun.getInstance(), start, () ->
                    scan(start, capacity).whenComplete((area, error) -> {
                        if (error != null) result.completeExceptionally(error);
                        else result.complete(area);
                    }));
            return result;
        });
    }

    private static int capacityForScan(int maximum, List<CompletableFuture<Boolean>> fans) {
        int capacity = maximum;
        for (CompletableFuture<Boolean> fan : fans) {
            if (fan.join()) capacity += (int) (capacity * 0.15);
        }
        return capacity;
    }

    public static CompletableFuture<Optional<Set<BlockPosition>>> scan(Location start, int maximum) {
        if (!FoliaScheduler.isFolia()) return CompletableFuture.completedFuture(Util.floodFill(start, maximum));
        if (maximum <= 0) return CompletableFuture.completedFuture(Optional.empty());
        Scan scan = new Scan(start.getWorld(), maximum);
        Position origin = new Position(start.getBlockX(), start.getBlockY(), start.getBlockZ());
        scan.visited.add(origin);
        scan.area.add(new BlockPosition(start));
        scan.advance(neighbors(origin));
        return scan.result;
    }

    private static List<Position> neighbors(Position position) {
        List<Position> result = new ArrayList<>(6);
        for (BlockFace face : FACES) {
            result.add(new Position(position.x + face.getModX(), position.y + face.getModY(),
                    position.z + face.getModZ()));
        }
        return result;
    }

    private record Position(int x, int y, int z) {}
    private record Chunk(int x, int z) {}

    private static final class Scan {
        private final World world;
        private final int maximum;
        private final Set<Position> visited = new HashSet<>();
        private final Set<BlockPosition> area = new HashSet<>();
        private final CompletableFuture<Optional<Set<BlockPosition>>> result = new CompletableFuture<>();

        private Scan(World world, int maximum) {
            this.world = world;
            this.maximum = maximum;
        }

        private void advance(List<Position> frontier) {
            Map<Chunk, List<Position>> chunks = new HashMap<>();
            for (Position position : frontier) {
                if (visited.add(position)) {
                    chunks.computeIfAbsent(new Chunk(position.x >> 4, position.z >> 4),
                            key -> new ArrayList<>()).add(position);
                }
            }
            if (chunks.isEmpty()) {
                result.complete(Optional.of(Set.copyOf(area)));
                return;
            }
            List<CompletableFuture<List<Position>>> tasks = new ArrayList<>();
            for (Map.Entry<Chunk, List<Position>> entry : chunks.entrySet()) {
                CompletableFuture<List<Position>> task = new CompletableFuture<>();
                tasks.add(task);
                Chunk chunk = entry.getKey();
                try {
                    FoliaScheduler.runAtLocation(Galactifun.getInstance(),
                            new Location(world, chunk.x << 4, 0, chunk.z << 4), () -> {
                        try {
                            if (!world.isChunkLoaded(chunk.x, chunk.z)) {
                                result.complete(Optional.empty());
                                task.complete(List.of());
                                return;
                            }
                            List<Position> open = new ArrayList<>();
                            for (Position position : entry.getValue()) {
                                if (position.y < world.getMinHeight() || position.y >= world.getMaxHeight()) {
                                    result.complete(Optional.empty());
                                    break;
                                }
                                Block block = world.getBlockAt(position.x, position.y, position.z);
                                if (!Util.IMPERMEABLE_BLOCKS.contains(block.getType())) open.add(position);
                            }
                            task.complete(open);
                        } catch (Throwable error) {
                            task.completeExceptionally(error);
                        }
                    });
                } catch (Throwable error) {
                    task.completeExceptionally(error);
                }
            }
            CompletableFuture.allOf(tasks.toArray(CompletableFuture[]::new)).whenComplete((ignored, error) -> {
                if (result.isDone()) return;
                if (error != null) {
                    result.completeExceptionally(error);
                    return;
                }
                List<Position> next = new ArrayList<>();
                for (CompletableFuture<List<Position>> task : tasks) {
                    for (Position position : task.join()) {
                        area.add(new BlockPosition(new Location(world, position.x, position.y, position.z)));
                        if (area.size() > maximum) {
                            result.complete(Optional.empty());
                            return;
                        }
                        next.addAll(neighbors(position));
                    }
                }
                advance(next);
            });
        }
    }
}
