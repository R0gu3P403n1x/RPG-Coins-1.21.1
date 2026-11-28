package com.phoenixalexander.rpgcoins.block;

import com.mojang.serialization.MapCodec;
import com.phoenixalexander.rpgcoins.registry.ModDataComponents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.neoforged.neoforge.common.Tags;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class StrataOreBlock extends BaseEntityBlock {
    public static final MapCodec<StrataOreBlock> CODEC = simpleCodec(StrataOreBlock::new);

    public StrataOreBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    @Override
    protected @NotNull MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    public @NotNull RenderShape getRenderShape(@NotNull BlockState state) {
        return RenderShape.MODEL;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(@NotNull BlockPos pos, @NotNull BlockState state) {
        return new StrataOreBlockEntity(pos, state);
    }

    @SuppressWarnings("deprecation")
    @Override
    protected void onPlace(
            @NotNull BlockState state,
            @NotNull Level level,
            @NotNull BlockPos pos,
            @NotNull BlockState oldState,
            boolean movedByPiston) {
        super.onPlace(state, level, pos, oldState, movedByPiston);
        if (!level.isClientSide && !oldState.is(state.getBlock()) && level.getBlockEntity(pos) instanceof StrataOreBlockEntity oreBe) {
            BlockState detected = detectSurroundingStrata(level, pos);
            oreBe.setStrataState(detected);
        }
    }

    @Override
    public void setPlacedBy(
            @NotNull Level level,
            @NotNull BlockPos pos,
            @NotNull BlockState state,
            @Nullable LivingEntity placer,
            @NotNull ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof StrataOreBlockEntity oreBe) {
            BlockState saved = stack.get(ModDataComponents.STRATA_STATE.get());
            oreBe.setStrataState(saved != null && !saved.isAir() ? saved : Blocks.STONE.defaultBlockState());
        }
    }

    @SuppressWarnings("deprecation")
    @Override
    protected @NotNull List<ItemStack> getDrops(@NotNull BlockState state, @NotNull LootParams.Builder builder) {
        List<ItemStack> drops = super.getDrops(state, builder);
        ItemStack tool = builder.getOptionalParameter(LootContextParams.TOOL);
        BlockEntity be = builder.getOptionalParameter(LootContextParams.BLOCK_ENTITY);

        if (tool != null && be instanceof StrataOreBlockEntity oreBe && hasSilkTouch(builder, tool)) {
            BlockState strata = oreBe.getStrataState();
            if (strata != null && !strata.isAir()) {
                for (ItemStack drop : drops) {
                    if (drop.is(this.asItem())) {
                        drop.set(ModDataComponents.STRATA_STATE.get(), strata);
                    }
                }
            }
        }
        return drops;
    }

    private static BlockState detectSurroundingStrata(Level level, BlockPos pos) {
        Direction[] checkOrder = {
                Direction.DOWN,
                Direction.NORTH,
                Direction.SOUTH,
                Direction.EAST,
                Direction.WEST,
                Direction.UP
        };
        for (Direction dir : checkOrder) {
            BlockPos neighborPos = pos.relative(dir);
            BlockState neighbor = level.getBlockState(neighborPos);
            if (isValidStrataRock(level, neighborPos, neighbor)) {
                return neighbor;
            }
        }
        return Blocks.STONE.defaultBlockState();
    }

    private static boolean isValidStrataRock(Level level, BlockPos pos, BlockState state) {
        if (state.isAir() || !state.getFluidState().isEmpty() || state.getBlock() instanceof StrataOreBlock) {
            return false;
        }
        if (!state.isCollisionShapeFullBlock(level, pos)) {
            return false;
        }
        if (state.is(Tags.Blocks.ORES)) {
            return false;
        }
        return state.is(BlockTags.BASE_STONE_OVERWORLD)
                || state.is(BlockTags.BASE_STONE_NETHER)
                || state.is(Tags.Blocks.STONES)
                || state.is(Tags.Blocks.COBBLESTONES)
                || state.is(Tags.Blocks.END_STONES);
    }

    private static boolean hasSilkTouch(LootParams.Builder builder, ItemStack tool) {
        Holder<Enchantment> silkTouch = builder.getLevel()
                .registryAccess()
                .lookupOrThrow(Registries.ENCHANTMENT)
                .getOrThrow(Enchantments.SILK_TOUCH);
        return EnchantmentHelper.getItemEnchantmentLevel(silkTouch, tool) > 0;
    }
}