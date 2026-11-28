package com.phoenixalexander.rpgcoins.registry;

import com.phoenixalexander.rpgcoins.RPGCoins;
import com.phoenixalexander.rpgcoins.block.CoinMintBlockEntity;
import com.phoenixalexander.rpgcoins.block.CurrencyExchangeBlockEntity;
import com.phoenixalexander.rpgcoins.block.StrataOreBlockEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModBlockEntities {
    private ModBlockEntities() {}

    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, RPGCoins.MODID);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CoinMintBlockEntity>> COIN_MINT_BE =
            BLOCK_ENTITIES.register("coin_mint", () -> BlockEntityType.Builder.of(
                    CoinMintBlockEntity::new,
                    ModBlocks.COIN_MINT_SC.get(),
                    ModBlocks.COIN_MINT_GC.get(),
                    ModBlocks.COIN_MINT_PC.get(),
                    ModBlocks.COIN_MINT_MC.get(),
                    ModBlocks.COIN_MINT_EC.get(),
                    ModBlocks.COIN_MINT_AC.get(),
                    ModBlocks.COIN_MINT_OC.get()
            ).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CurrencyExchangeBlockEntity>> CURRENCY_EXCHANGE_BE =
            BLOCK_ENTITIES.register("currency_exchange", () -> BlockEntityType.Builder.of(
                    CurrencyExchangeBlockEntity::new,
                    ModBlocks.CURRENCY_EXCHANGE.get()
            ).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<StrataOreBlockEntity>> STRATA_ORE_BE =
            BLOCK_ENTITIES.register("strata_ore", () -> BlockEntityType.Builder.of(
                    StrataOreBlockEntity::new,
                    ModBlocks.ORES.values().stream().map(holder -> holder.get()).toArray(net.minecraft.world.level.block.Block[]::new)
            ).build(null));
}