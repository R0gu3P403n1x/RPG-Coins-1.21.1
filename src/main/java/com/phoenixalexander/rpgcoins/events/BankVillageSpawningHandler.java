package com.phoenixalexander.rpgcoins.events;

import com.phoenixalexander.rpgcoins.RPGCoins;
import com.phoenixalexander.rpgcoins.RPGCoinsConfig;
import com.phoenixalexander.rpgcoins.economy.BankStructureBuilder;
import com.phoenixalexander.rpgcoins.economy.BankWorldData;
import it.unimi.dsi.fastutil.longs.LongSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.SectionPos;
import net.minecraft.core.Vec3i;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.StructureTags;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.level.ChunkEvent;
import net.neoforged.neoforge.event.server.ServerStartingEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import java.util.Arrays;
import java.util.Iterator;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@EventBusSubscriber(modid = RPGCoins.MODID)
public final class BankVillageSpawningHandler {
    private static final Set<Long> SESSION_EVALUATED_VILLAGES = ConcurrentHashMap.newKeySet();
    private static final Map<Long, PendingVillage> PENDING_VILLAGES = new ConcurrentHashMap<>();

    private record PendingVillage(
            ResourceKey<Level> dimension,
            ResourceLocation structureId,
            int centerX,
            int centerZ,
            int minY,
            int maxY,
            int attempts
    ) {}

    private BankVillageSpawningHandler() {}

    @SubscribeEvent
    public static void onServerStarting(ServerStartingEvent event) {
        SESSION_EVALUATED_VILLAGES.clear();
        PENDING_VILLAGES.clear();
    }

    @SubscribeEvent
    public static void onServerStopped(ServerStoppedEvent event) {
        SESSION_EVALUATED_VILLAGES.clear();
        PENDING_VILLAGES.clear();
    }

    @SubscribeEvent
    public static void onChunkLoad(ChunkEvent.Load event) {
        if (!RPGCoinsConfig.ENABLE_BANKER.get()) {
            return;
        }
        if (event.getLevel().isClientSide() || !(event.getLevel() instanceof ServerLevel level)) {
            return;
        }

        ChunkAccess chunk = event.getChunk();
        Map<Structure, LongSet> references = chunk.getAllReferences();
        if (references.isEmpty()) {
            return;
        }

        BankWorldData worldData = BankWorldData.get(level);
        var structureRegistry = level.registryAccess().registryOrThrow(Registries.STRUCTURE);

        for (Map.Entry<Structure, LongSet> entry : references.entrySet()) {
            Structure structure = entry.getKey();
            LongSet refs = entry.getValue();
            if (refs == null || refs.isEmpty()) {
                continue;
            }

            ResourceLocation id = structureRegistry.getKey(structure);
            int rawId = structureRegistry.getId(structure);
            boolean taggedVillage = rawId >= 0 && structureRegistry.getHolder(rawId)
                    .map(holder -> holder.is(StructureTags.VILLAGE))
                    .orElse(false);

            String namespace = id != null ? id.getNamespace() : "";
            String path = id != null ? id.getPath() : "";
            boolean excluded = path.contains("villager")
                    || path.contains("grave")
                    || path.contains("pixie")
                    || path.contains("pillager")
                    || path.contains("outpost")
                    || path.contains("fountain")
                    || path.contains("well");
            boolean namedVillage = !excluded && (
                    path.contains("village")
                            || namespace.equals("ctov")
                            || namespace.equals("bettervillage")
                            || (namespace.equals("towns_and_towers") && (path.startsWith("village") || path.contains("town")))
            );

            if (!taggedVillage && !namedVillage) {
                continue;
            }

            for (long startChunkLong : refs) {
                ChunkPos startChunkPos = new ChunkPos(startChunkLong);
                SectionPos sectionPos = SectionPos.of(startChunkPos, level.getMinSection());
                StructureStart start = level.structureManager().getStartForStructure(sectionPos, structure, chunk);
                if (start == null || !start.isValid()) {
                    LevelChunk startChunk = level.getChunkSource().getChunkNow(startChunkPos.x, startChunkPos.z);
                    if (startChunk == null) {
                        continue;
                    }
                    start = level.structureManager().getStartForStructure(sectionPos, structure, startChunk);
                }
                if (start == null || !start.isValid()) {
                    continue;
                }

                BoundingBox box = start.getBoundingBox();
                Vec3i center = box.getCenter();
                long villageKey = ChunkPos.asLong(center.getX(), center.getZ());
                if (SESSION_EVALUATED_VILLAGES.contains(villageKey) || worldData.hasEvaluatedVillage(villageKey)) {
                    continue;
                }

                PENDING_VILLAGES.putIfAbsent(villageKey, new PendingVillage(
                        level.dimension(),
                        id,
                        center.getX(),
                        center.getZ(),
                        box.minY(),
                        box.maxY(),
                        0
                ));
            }
        }
    }

    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        if (PENDING_VILLAGES.isEmpty() || !RPGCoinsConfig.ENABLE_BANKER.get()) {
            return;
        }
        if ((event.getServer().getTickCount() % 10) != 0) {
            return;
        }

        var entryIterator = PENDING_VILLAGES.entrySet().iterator();
        while (entryIterator.hasNext()) {
            var entry = entryIterator.next();
            long villageKey = entry.getKey();
            PendingVillage pending = entry.getValue();

            ServerLevel level = event.getServer().getLevel(pending.dimension());
            if (level == null) {
                entryIterator.remove();
                continue;
            }

            BankWorldData worldData = BankWorldData.get(level);
            if (SESSION_EVALUATED_VILLAGES.contains(villageKey) || worldData.hasEvaluatedVillage(villageKey)) {
                entryIterator.remove();
                continue;
            }

            double chance = RPGCoinsConfig.BANK_SPAWN_CHANCE.get();
            double roll = new Random(villageKey ^ level.getSeed()).nextDouble();
            if (roll >= chance) {
                SESSION_EVALUATED_VILLAGES.add(villageKey);
                worldData.markVillageEvaluated(villageKey);
                entryIterator.remove();
                RPGCoins.LOGGER.info("[BANK-SPAWN] Skipped {} at ({}, {}) by chance ({} >= {})",
                        pending.structureId(), pending.centerX(), pending.centerZ(), roll, chance);
                continue;
            }

            PlotSearchResult result = findWalkablePlot(level, pending.centerX(), pending.centerZ(), pending.minY(), pending.maxY());
            if (result.buildPos() != null) {
                SESSION_EVALUATED_VILLAGES.add(villageKey);
                worldData.markVillageEvaluated(villageKey);
                entryIterator.remove();
                Direction facing = resolveFacingTowardCenter(result.buildPos(), pending.centerX(), pending.centerZ());
                int variant = Math.floorMod(pending.centerX() * 31 + pending.centerZ() * 17, 3);
                BankStructureBuilder.placeBank(level, result.buildPos(), facing, variant);
                RPGCoins.LOGGER.info("[BANK-SPAWN] Placed village Bank (variant {}) for {} at {} (y={}) facing {}",
                        variant, pending.structureId(), result.buildPos(), result.buildPos().getY(), facing);
            } else if (!result.waitingForChunks() || pending.attempts() >= 20) {
                SESSION_EVALUATED_VILLAGES.add(villageKey);
                worldData.markVillageEvaluated(villageKey);
                entryIterator.remove();
                RPGCoins.LOGGER.info("[BANK-SPAWN] No valid plot for {} at ({}, {}) [minY={}, maxY={}, waitingForChunks={}]",
                        pending.structureId(), pending.centerX(), pending.centerZ(),
                        pending.minY(), pending.maxY(), result.waitingForChunks());
            } else {
                entry.setValue(new PendingVillage(
                        pending.dimension(),
                        pending.structureId(),
                        pending.centerX(),
                        pending.centerZ(),
                        pending.minY(),
                        pending.maxY(),
                        pending.attempts() + 1
                ));
            }
        }
    }

    private static Direction resolveFacingTowardCenter(BlockPos buildPos, int centerX, int centerZ) {
        int dx = centerX - (buildPos.getX() + 3);
        int dz = centerZ - (buildPos.getZ() + 3);
        if (Math.abs(dx) > Math.abs(dz)) {
            return dx >= 0 ? Direction.EAST : Direction.WEST;
        }
        return dz >= 0 ? Direction.SOUTH : Direction.NORTH;
    }

    private record PlotSearchResult(BlockPos buildPos, boolean waitingForChunks) {}

    private static PlotSearchResult findWalkablePlot(ServerLevel level, int centerX, int centerZ, int minY, int maxY) {
        int[] offsets = {14, -14, 20, -20, 26, -26, 32, -32, 38, -38, 46, -46};
        boolean sawUnloadedChunk = false;

        for (int maxDeltaY : new int[]{2, 4, 6}) {
            for (int dx : offsets) {
                for (int dz : offsets) {
                    int x = centerX + dx;
                    int z = centerZ + dz;
                    int status = getValidatedPlotSurfaceY(level, x, z, maxDeltaY, minY, maxY);
                    if (status == Integer.MIN_VALUE + 1) {
                        sawUnloadedChunk = true;
                    } else if (status != Integer.MIN_VALUE) {
                        return new PlotSearchResult(new BlockPos(x, status, z), false);
                    }
                }
            }
        }
        return new PlotSearchResult(null, sawUnloadedChunk);
    }

    private static int getValidatedPlotSurfaceY(ServerLevel level, int x, int z, int maxDeltaY, int minY, int maxY) {
        int minSurface = Integer.MAX_VALUE;
        int maxSurface = Integer.MIN_VALUE;
        int[] heights = new int[49];
        int idx = 0;

        for (int ox = -1; ox <= 7; ox++) {
            for (int oz = -1; oz <= 7; oz++) {
                int wx = x + ox;
                int wz = z + oz;
                if (level.getChunkSource().getChunkNow(wx >> 4, wz >> 4) == null) {
                    return Integer.MIN_VALUE + 1;
                }
            }
        }

        for (int ox = 0; ox < 7; ox++) {
            for (int oz = 0; oz < 7; oz++) {
                int wx = x + ox;
                int wz = z + oz;
                int surfaceY = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, wx, wz);
                if (surfaceY <= level.getMinBuildHeight() + 2 || surfaceY >= level.getMaxBuildHeight() - 10) {
                    return Integer.MIN_VALUE;
                }
                if (surfaceY < (minY - 6) || surfaceY > (maxY + 4)) {
                    return Integer.MIN_VALUE;
                }
                BlockPos ground = new BlockPos(wx, surfaceY - 1, wz);
                var groundState = level.getBlockState(ground);
                if (!level.getFluidState(ground).isEmpty()
                        || groundState.is(Blocks.WATER)
                        || groundState.is(Blocks.LAVA)
                        || !level.getFluidState(ground.above()).isEmpty()
                        || !isNaturalTerrainGround(groundState)) {
                    return Integer.MIN_VALUE;
                }
                if (!level.getBlockState(ground.above()).canBeReplaced()
                        || !level.getBlockState(ground.above(2)).canBeReplaced()) {
                    return Integer.MIN_VALUE;
                }
                heights[idx++] = surfaceY;
                if (surfaceY < minSurface) {
                    minSurface = surfaceY;
                }
                if (surfaceY > maxSurface) {
                    maxSurface = surfaceY;
                }
            }
        }

        if ((maxSurface - minSurface) > maxDeltaY) {
            return Integer.MIN_VALUE;
        }
        Arrays.sort(heights);
        return heights[heights.length / 2];
    }

    private static boolean isNaturalTerrainGround(net.minecraft.world.level.block.state.BlockState state) {
        return state.is(net.minecraft.tags.BlockTags.DIRT)
                || state.is(net.minecraft.tags.BlockTags.SAND)
                || state.is(net.minecraft.tags.BlockTags.BASE_STONE_OVERWORLD)
                || state.is(net.minecraft.tags.BlockTags.TERRACOTTA)
                || state.is(net.minecraft.tags.BlockTags.SNOW)
                || state.is(Blocks.GRAVEL)
                || state.is(Blocks.CLAY)
                || state.is(Blocks.SANDSTONE)
                || state.is(Blocks.RED_SANDSTONE)
                || state.is(Blocks.MYCELIUM)
                || state.is(Blocks.PODZOL);
    }
}