package com.phoenixalexander.rpgcoins.registry;

import com.phoenixalexander.rpgcoins.RPGCoins;
import com.phoenixalexander.rpgcoins.block.CoinMintBlock;
import com.phoenixalexander.rpgcoins.block.CurrencyExchangeBlock;
import com.phoenixalexander.rpgcoins.block.StrataOreBlock;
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
                    .strength(-1.0F, 3600000.0F)
                    .sound(SoundType.METAL)
                    .noLootTable()));

    public static final DeferredBlock<Block> COIN_MINT = BLOCKS.register("coin_mint",
            () -> new CoinMintBlock(BlockBehaviour.Properties.of()
                    .strength(4.0F, 6.0F)
                    .sound(SoundType.METAL)
                    .requiresCorrectToolForDrops()));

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
}