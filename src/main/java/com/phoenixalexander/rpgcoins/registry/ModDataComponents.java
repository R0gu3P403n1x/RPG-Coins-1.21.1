package com.phoenixalexander.rpgcoins.registry;

import com.mojang.serialization.Codec;
import com.phoenixalexander.rpgcoins.RPGCoins;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModDataComponents {
    private ModDataComponents() {}

    public static final DeferredRegister.DataComponents DATA_COMPONENTS =
            DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, RPGCoins.MODID);

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<BlockState>> STRATA_STATE =
            DATA_COMPONENTS.registerComponentType("strata_state", builder -> builder
                    .persistent(BlockState.CODEC)
                    .networkSynchronized(ByteBufCodecs.idMapper(Block.BLOCK_STATE_REGISTRY)));

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Boolean>> WOODEN_NICKEL_CLEANSED =
            DATA_COMPONENTS.registerComponentType("wooden_nickel_cleansed", builder -> builder
                    .persistent(Codec.BOOL)
                    .networkSynchronized(ByteBufCodecs.BOOL));
}