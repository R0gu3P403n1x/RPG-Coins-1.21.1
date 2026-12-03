package com.phoenixalexander.rpgcoins.economy;

import com.phoenixalexander.rpgcoins.block.CurrencyExchangeBlock;
import com.phoenixalexander.rpgcoins.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoorHingeSide;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.storage.loot.LootTable;

public final class BankStructureBuilder {
    private BankStructureBuilder() {}

    public record StylePalette(
            BlockState floor,
            BlockState wall,
            BlockState accentWall,
            BlockState trim,
            BlockState roof,
            BlockState roofCap,
            Block doorBlock,
            ResourceKey<LootTable> chestLootTable
    ) {}

    private static ResourceKey<LootTable> vanillaLoot(String path) {
        return ResourceKey.create(Registries.LOOT_TABLE, ResourceLocation.withDefaultNamespace(path));
    }

    public static StylePalette resolvePalette(ServerLevel level, BlockPos pos) {
        Holder<Biome> biome = level.getBiome(pos);
        String biomePath = biome.unwrapKey()
                .map(key -> key.location().getPath())
                .orElse("");

        if (biome.is(BiomeTags.IS_SAVANNA) || biomePath.contains("savanna")) {
            return new StylePalette(
                    Blocks.COBBLESTONE.defaultBlockState(),
                    Blocks.ACACIA_PLANKS.defaultBlockState(),
                    Blocks.STONE_BRICKS.defaultBlockState(),
                    Blocks.ACACIA_LOG.defaultBlockState(),
                    Blocks.ACACIA_SLAB.defaultBlockState(),
                    Blocks.ACACIA_PLANKS.defaultBlockState(),
                    Blocks.ACACIA_DOOR,
                    vanillaLoot("chests/village/village_savanna_house")
            );
        }
        if (biome.is(BiomeTags.IS_TAIGA)
                || biomePath.contains("taiga")
                || biomePath.contains("snow")
                || biomePath.contains("ice")
                || biomePath.contains("frozen")
                || biomePath.contains("coniferous")) {
            return new StylePalette(
                    Blocks.COBBLESTONE.defaultBlockState(),
                    Blocks.SPRUCE_PLANKS.defaultBlockState(),
                    Blocks.STONE_BRICKS.defaultBlockState(),
                    Blocks.SPRUCE_LOG.defaultBlockState(),
                    Blocks.SPRUCE_SLAB.defaultBlockState(),
                    Blocks.SPRUCE_LOG.defaultBlockState(),
                    Blocks.SPRUCE_DOOR,
                    vanillaLoot("chests/village/village_taiga_house")
            );
        }
        if (biomePath.contains("desert") || biomePath.contains("badlands") || biomePath.contains("mesa")) {
            return new StylePalette(
                    Blocks.SMOOTH_SANDSTONE.defaultBlockState(),
                    Blocks.SANDSTONE.defaultBlockState(),
                    Blocks.CHISELED_SANDSTONE.defaultBlockState(),
                    Blocks.CUT_SANDSTONE.defaultBlockState(),
                    Blocks.SANDSTONE_SLAB.defaultBlockState(),
                    Blocks.SMOOTH_SANDSTONE.defaultBlockState(),
                    Blocks.OAK_DOOR,
                    vanillaLoot("chests/village/village_desert_house")
            );
        }
        if (biomePath.contains("jungle") || biomePath.contains("swamp") || biomePath.contains("mangrove")) {
            return new StylePalette(
                    Blocks.MOSSY_COBBLESTONE.defaultBlockState(),
                    Blocks.DARK_OAK_PLANKS.defaultBlockState(),
                    Blocks.MOSSY_STONE_BRICKS.defaultBlockState(),
                    Blocks.DARK_OAK_LOG.defaultBlockState(),
                    Blocks.DARK_OAK_SLAB.defaultBlockState(),
                    Blocks.DARK_OAK_LOG.defaultBlockState(),
                    Blocks.DARK_OAK_DOOR,
                    vanillaLoot("chests/village/village_plains_house")
            );
        }
        return new StylePalette(
                Blocks.STONE_BRICKS.defaultBlockState(),
                Blocks.COBBLESTONE.defaultBlockState(),
                Blocks.OAK_PLANKS.defaultBlockState(),
                Blocks.OAK_LOG.defaultBlockState(),
                Blocks.OAK_SLAB.defaultBlockState(),
                Blocks.SPRUCE_PLANKS.defaultBlockState(),
                Blocks.OAK_DOOR,
                vanillaLoot("chests/village/village_plains_house")
        );
    }

    public static void placeBank(ServerLevel level, BlockPos cornerPos, Direction facing) {
        placeBank(level, cornerPos, facing, 0);
    }

    public static void placeBank(ServerLevel level, BlockPos cornerPos, Direction facing, int variant) {
        if (level.isClientSide) {
            return;
        }

        int width = 7;
        int depth = 7;
        int height = (variant == 1) ? 6 : 5;

        int surfaceY = findMedianSurfaceY(level, cornerPos.getX(), cornerPos.getZ(), width, depth);
        BlockPos origin = new BlockPos(cornerPos.getX(), surfaceY - 1, cornerPos.getZ());
        StylePalette palette = resolvePalette(level, origin);

        // Foundation skirt down to solid terrain (capped at 6 blocks deep)
        for (int x = -1; x <= width; x++) {
            for (int z = -1; z <= depth; z++) {
                int colSurface = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, origin.getX() + x, origin.getZ() + z);
                int startDy = Math.max(-6, Math.min(-2, (colSurface - 1) - origin.getY()));
                for (int dy = startDy; dy < 0; dy++) {
                    BlockPos sub = origin.offset(x, dy, z);
                    if (level.getBlockState(sub).canBeReplaced() || dy >= -4) {
                        level.setBlock(sub, palette.floor(), 3);
                    }
                }
            }
        }

        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                for (int z = 0; z < depth; z++) {
                    BlockPos target = transform(origin, width, depth, x, y, z, facing);
                    boolean edgeX = (x == 0 || x == width - 1);
                    boolean edgeZ = (z == 0 || z == depth - 1);
                    boolean corner = edgeX && edgeZ;

                    if (y == 0) {
                        boolean borderTile = edgeX || edgeZ;
                        level.setBlock(target, borderTile ? palette.floor() : palette.accentWall(), 3);
                    } else if (y == height - 1) {
                        if (variant == 1) {
                            // Stone Vault: crenellated roof trim with central lantern skylight
                            boolean parapet = edgeX || edgeZ;
                            if (x == 3 && z == 3) {
                                level.setBlock(target, Blocks.GLASS.defaultBlockState(), 3);
                            } else if (parapet && ((x + z) % 2 == 0)) {
                                level.setBlock(target, palette.trim(), 3);
                            } else {
                                level.setBlock(target, palette.roofCap(), 3);
                            }
                        } else if (variant == 2) {
                            // Timber Counting House: stepped/raised roof ridge along X
                            boolean ridge = (z == 2 || z == 3 || z == 4) && !edgeX;
                            level.setBlock(target, ridge ? palette.roofCap() : palette.roof(), 3);
                        } else {
                            // Guildhall (variant 0): bordered slab roof with center ridge
                            boolean innerRoof = (x >= 1 && x <= 5 && z >= 1 && z <= 5);
                            level.setBlock(target, innerRoof ? palette.roofCap() : palette.roof(), 3);
                        }
                    } else if (edgeX || edgeZ) {
                        // Front door centered on local z = 0, x = 3 (faces outward along local NORTH)
                        if (z == 0 && x == 3 && y == 1) {
                            level.setBlock(target, palette.doorBlock().defaultBlockState()
                                    .setValue(DoorBlock.FACING, resolveDoorFacing(facing))
                                    .setValue(DoorBlock.HALF, DoubleBlockHalf.LOWER)
                                    .setValue(DoorBlock.HINGE, DoorHingeSide.LEFT), 3);
                        } else if (z == 0 && x == 3 && y == 2) {
                            level.setBlock(target, palette.doorBlock().defaultBlockState()
                                    .setValue(DoorBlock.FACING, resolveDoorFacing(facing))
                                    .setValue(DoorBlock.HALF, DoubleBlockHalf.UPPER)
                                    .setValue(DoorBlock.HINGE, DoorHingeSide.LEFT), 3);
                        } else if (corner) {
                            level.setBlock(target, palette.trim(), 3);
                        } else if (y == 2 && isWindowSlot(variant, x, z, width, depth)) {
                            level.setBlock(target, Blocks.GLASS_PANE.defaultBlockState(), 3);
                        } else {
                            BlockState wallChoice = (variant == 2 && y >= 3) ? palette.accentWall() : palette.wall();
                            level.setBlock(target, wallChoice, 3);
                        }
                    } else {
                        level.setBlock(target, Blocks.AIR.defaultBlockState(), 3);
                    }
                }
            }
        }

        // Clear a 3x3x3 walkable entrance apron in front of the door (local z = -1, -2)
        for (int dx = 2; dx <= 4; dx++) {
            for (int dz = -2; dz <= -1; dz++) {
                BlockPos apronFloor = transform(origin, width, depth, dx, 0, dz, facing);
                level.setBlock(apronFloor, palette.floor(), 3);
                for (int dy = 1; dy <= 3; dy++) {
                    level.setBlock(transform(origin, width, depth, dx, dy, dz, facing), Blocks.AIR.defaultBlockState(), 3);
                }
            }
        }

        // Teller counter + Currency Exchange + Bank chest (with village loot table) + Lantern
        level.setBlock(transform(origin, width, depth, 2, 1, 4, facing), palette.trim(), 3);
        level.setBlock(transform(origin, width, depth, 4, 1, 4, facing), palette.trim(), 3);
        level.setBlock(transform(origin, width, depth, 3, 1, 4, facing),
                ModBlocks.CURRENCY_EXCHANGE.get().defaultBlockState()
                        .setValue(CurrencyExchangeBlock.FACING, facing), 3);

        BlockPos chestPos = transform(origin, width, depth, 3, 1, 5, facing);
        level.setBlock(chestPos, Blocks.CHEST.defaultBlockState(), 3);
        if (level.getBlockEntity(chestPos) instanceof RandomizableContainerBlockEntity chestBe) {
            chestBe.setLootTable(palette.chestLootTable(), level.getRandom().nextLong());
        }

        level.setBlock(transform(origin, width, depth, 3, height - 2, 3, facing), Blocks.LANTERN.defaultBlockState(), 3);

        // Spawn an initial Banker villager inside the teller floor
        BlockPos bankerPos = transform(origin, width, depth, 3, 1, 2, facing);
        net.minecraft.world.entity.npc.Villager banker = net.minecraft.world.entity.EntityType.VILLAGER.create(level);
        if (banker != null) {
            banker.moveTo(bankerPos.getX() + 0.5, bankerPos.getY(), bankerPos.getZ() + 0.5, facing.toYRot(), 0.0F);
            banker.setVillagerData(banker.getVillagerData()
                    .setProfession(com.phoenixalexander.rpgcoins.registry.ModProfessions.BANKER.get())
                    .setLevel(1));
            banker.setPersistenceRequired();
            level.addFreshEntity(banker);
        }
    }

    private static boolean isWindowSlot(int variant, int x, int z, int width, int depth) {
        if (variant == 1) {
            return (x == 0 || x == width - 1) && z == 3;
        }
        if (variant == 2) {
            return ((x == 1 || x == 5) && z == 0) || ((x == 0 || x == width - 1) && (z == 2 || z == 4));
        }
        return ((x == 2 || x == 4) && (z == 0 || z == depth - 1))
                || ((x == 0 || x == width - 1) && z == 3);
    }

    private static int findMedianSurfaceY(ServerLevel level, int x, int z, int width, int depth) {
        int[] heights = new int[width * depth];
        int idx = 0;
        for (int ox = 0; ox < width; ox++) {
            for (int oz = 0; oz < depth; oz++) {
                heights[idx++] = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x + ox, z + oz);
            }
        }
        java.util.Arrays.sort(heights);
        return heights[heights.length / 2];
    }

    private static Direction resolveDoorFacing(Direction bankFacing) {
        return switch (bankFacing) {
            case NORTH -> Direction.SOUTH;
            case SOUTH -> Direction.NORTH;
            case EAST -> Direction.WEST;
            case WEST -> Direction.EAST;
            default -> Direction.SOUTH;
        };
    }

    private static BlockPos transform(BlockPos origin, int width, int depth, int lx, int ly, int lz, Direction facing) {
        return switch (facing) {
            case SOUTH -> origin.offset(width - 1 - lx, ly, depth - 1 - lz);
            case EAST -> origin.offset(depth - 1 - lz, ly, lx);
            case WEST -> origin.offset(lz, ly, width - 1 - lx);
            case NORTH -> origin.offset(lx, ly, lz);
            default -> origin.offset(lx, ly, lz);
        };
    }
}