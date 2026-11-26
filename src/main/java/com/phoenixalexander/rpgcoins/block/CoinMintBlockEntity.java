package com.phoenixalexander.rpgcoins.block;

import com.phoenixalexander.rpgcoins.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class CoinMintBlockEntity extends BlockEntity {
    public CoinMintBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.COIN_MINT_BE.get(), pos, state);
    }
}