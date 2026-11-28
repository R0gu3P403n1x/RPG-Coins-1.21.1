package com.phoenixalexander.rpgcoins.registry;

import com.phoenixalexander.rpgcoins.RPGCoins;
import com.phoenixalexander.rpgcoins.block.CoinMintBlock;
import com.phoenixalexander.rpgcoins.block.CurrencyExchangeBlock;
import com.phoenixalexander.rpgcoins.block.StrataOreBlock;
import com.phoenixalexander.rpgcoins.metallurgy.CoinTier;
import com.phoenixalexander.rpgcoins.metallurgy.MetalType;
import com.phoenixalexander.rpgcoins.metallurgy.OreType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.EnumMap;
import java.util.Map;

public final class ModBlocks {
    private ModBlocks() {}

    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(RPGCoins.MODID);

    public static final Map<OreType, DeferredBlock<Block>> ORES = new EnumMap<>(OreType.class);
    public static final Map<MetalType, DeferredBlock<Block>> METAL_BLOCKS = new EnumMap<>(MetalType.class);

    public static final DeferredBlock<Block> CURRENCY_EXCHANGE = BLOCKS.register("currency_exchange",
            () -> new CurrencyExchangeBlock(BlockBehaviour.Properties.of()
                    .strength(3.5F, 6.0F)
                    .sound(SoundType.METAL)
                    .requiresCorrectToolForDrops()));

    public static final DeferredBlock<Block> COIN_MINT_CC = registerMintBlock("coin_mint_cc", CoinTier.CC);
    public static final DeferredBlock<Block> COIN_MINT_SC = registerMintBlock("coin_mint_sc", CoinTier.SC);
    public static final DeferredBlock<Block> COIN_MINT_GC = registerMintBlock("coin_mint_gc", CoinTier.GC);
    public static final DeferredBlock<Block> COIN_MINT_PC = registerMintBlock("coin_mint_pc", CoinTier.PC);
    public static final DeferredBlock<Block> COIN_MINT_MC = registerMintBlock("coin_mint_mc", CoinTier.MC);
    public static final DeferredBlock<Block> COIN_MINT_EC = registerMintBlock("coin_mint_ec", CoinTier.EC);
    public static final DeferredBlock<Block> COIN_MINT_AC = registerMintBlock("coin_mint_ac", CoinTier.AC);
    public static final DeferredBlock<Block> COIN_MINT_OC = registerMintBlock("coin_mint_oc", CoinTier.OC);

    static {
        for (OreType ore : OreType.values()) {
            float hardness = ore.getDimensionAffinity() == OreType.DimensionAffinity.END ? 4.5F : 3.0F;
            float resistance = ore.getDimensionAffinity() == OreType.DimensionAffinity.END ? 9.0F : 3.0F;
            DeferredBlock<Block> oreBlock = BLOCKS.register(ore.getId() + "_ore",
                    () -> new StrataOreBlock(BlockBehaviour.Properties.of()
                            .strength(hardness, resistance)
                            .sound(SoundType.STONE)
                            .requiresCorrectToolForDrops()));
            ORES.put(ore, oreBlock);
        }

        for (MetalType metal : MetalType.values()) {
            DeferredBlock<Block> storageBlock = BLOCKS.register(metal.getId() + "_block",
                    () -> new Block(BlockBehaviour.Properties.of()
                            .strength(5.0F, 6.0F)
                            .sound(SoundType.METAL)
                            .requiresCorrectToolForDrops()));
            METAL_BLOCKS.put(metal, storageBlock);
        }
    }

    private static DeferredBlock<Block> registerMintBlock(String name, CoinTier mintedTier) {
        return BLOCKS.register(name, () -> new CoinMintBlock(BlockBehaviour.Properties.of()
                .strength(4.0F, 6.0F)
                .sound(SoundType.METAL)
                .requiresCorrectToolForDrops(), mintedTier));
    }
}