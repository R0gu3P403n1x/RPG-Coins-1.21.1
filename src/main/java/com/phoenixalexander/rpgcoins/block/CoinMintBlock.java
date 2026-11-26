package com.phoenixalexander.rpgcoins.block;

import com.mojang.serialization.MapCodec;
import com.phoenixalexander.rpgcoins.metallurgy.CoinTier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class CoinMintBlock extends BaseEntityBlock {
    public static final MapCodec<CoinMintBlock> CODEC = simpleCodec(CoinMintBlock::new);
    public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;

    private final @Nullable CoinTier mintedCoinTier;

    public CoinMintBlock(BlockBehaviour.Properties properties) {
        this(properties, null);
    }

    public CoinMintBlock(BlockBehaviour.Properties properties, @Nullable CoinTier mintedCoinTier) {
        super(properties);
        this.mintedCoinTier = mintedCoinTier;
        this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    @Nullable
    public CoinTier getMintedCoinTier() {
        return mintedCoinTier;
    }

    public boolean canMintCoinTier(CoinTier targetTier) {
        if (this.mintedCoinTier == null || targetTier == null) {
            return false;
        }
        if (targetTier == CoinTier.OC) {
            return this.mintedCoinTier == CoinTier.OC;
        }
        return this.mintedCoinTier.ordinal() >= targetTier.ordinal();
    }

    @Override
    protected @NotNull MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    public @NotNull RenderShape getRenderShape(@NotNull BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public BlockState getStateForPlacement(@NotNull BlockPlaceContext context) {
        return this.defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(@NotNull BlockPos pos, @NotNull BlockState state) {
        return new CoinMintBlockEntity(pos, state);
    }
}