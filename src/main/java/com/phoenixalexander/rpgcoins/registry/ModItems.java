package com.phoenixalexander.rpgcoins.registry;

import com.phoenixalexander.rpgcoins.RPGCoins;
import com.phoenixalexander.rpgcoins.metallurgy.CoinTier;
import com.phoenixalexander.rpgcoins.metallurgy.DustItem;
import com.phoenixalexander.rpgcoins.metallurgy.IngotItem;
import com.phoenixalexander.rpgcoins.metallurgy.MetalType;
import com.phoenixalexander.rpgcoins.metallurgy.NuggetItem;
import com.phoenixalexander.rpgcoins.metallurgy.OreType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.EnumMap;
import java.util.Map;

public final class ModItems {
    private ModItems() {}

    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(RPGCoins.MODID);
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, RPGCoins.MODID);

    public static final Map<CoinTier, DeferredItem<Item>> COINS = new EnumMap<>(CoinTier.class);
    public static final Map<MetalType, DeferredItem<IngotItem>> INGOTS = new EnumMap<>(MetalType.class);
    public static final Map<MetalType, DeferredItem<NuggetItem>> NUGGETS = new EnumMap<>(MetalType.class);
    public static final Map<MetalType, DeferredItem<DustItem>> DUSTS = new EnumMap<>(MetalType.class);

    public static final DeferredItem<DustItem> ORICHALCUM_ALLOY_DUST = ITEMS.register("orichalcum_alloy_dust",
            () -> new DustItem(MetalType.ORICHALCUM, true, new Item.Properties()));

    public static final DeferredItem<BlockItem> CURRENCY_EXCHANGE_ITEM =
            registerBlockItem(ModBlocks.CURRENCY_EXCHANGE);
    public static final DeferredItem<BlockItem> COIN_MINT_CC_ITEM = registerBlockItem(ModBlocks.COIN_MINT_CC);
    public static final DeferredItem<BlockItem> COIN_MINT_SC_ITEM = registerBlockItem(ModBlocks.COIN_MINT_SC);
    public static final DeferredItem<BlockItem> COIN_MINT_GC_ITEM = registerBlockItem(ModBlocks.COIN_MINT_GC);
    public static final DeferredItem<BlockItem> COIN_MINT_PC_ITEM = registerBlockItem(ModBlocks.COIN_MINT_PC);
    public static final DeferredItem<BlockItem> COIN_MINT_MC_ITEM = registerBlockItem(ModBlocks.COIN_MINT_MC);
    public static final DeferredItem<BlockItem> COIN_MINT_EC_ITEM = registerBlockItem(ModBlocks.COIN_MINT_EC);
    public static final DeferredItem<BlockItem> COIN_MINT_AC_ITEM = registerBlockItem(ModBlocks.COIN_MINT_AC);
    public static final DeferredItem<BlockItem> COIN_MINT_OC_ITEM = registerBlockItem(ModBlocks.COIN_MINT_OC);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> RPGCOINS_TAB =
            CREATIVE_MODE_TABS.register("rpgcoins_tab", () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup." + RPGCoins.MODID))
                    .icon(() -> new ItemStack(COINS.get(CoinTier.GC).get()))
                    .displayItems((parameters, output) -> {
                        COINS.values().forEach(item -> output.accept(item.get()));
                        INGOTS.values().forEach(item -> output.accept(item.get()));
                        NUGGETS.values().forEach(item -> output.accept(item.get()));
                        DUSTS.values().forEach(item -> output.accept(item.get()));
                        output.accept(ORICHALCUM_ALLOY_DUST.get());
                        output.accept(CURRENCY_EXCHANGE_ITEM.get());
                        output.accept(COIN_MINT_CC_ITEM.get());
                        output.accept(COIN_MINT_SC_ITEM.get());
                        output.accept(COIN_MINT_GC_ITEM.get());
                        output.accept(COIN_MINT_PC_ITEM.get());
                        output.accept(COIN_MINT_MC_ITEM.get());
                        output.accept(COIN_MINT_EC_ITEM.get());
                        output.accept(COIN_MINT_AC_ITEM.get());
                        output.accept(COIN_MINT_OC_ITEM.get());
                        ModBlocks.ORES.values().forEach(block -> output.accept(block.get()));
                        ModBlocks.METAL_BLOCKS.values().forEach(block -> output.accept(block.get()));
                    })
                    .build());

    static {
        for (CoinTier tier : CoinTier.values()) {
            DeferredItem<Item> coinItem = ITEMS.register(tier.getId() + "_coin",
                    () -> new Item(new Item.Properties()));
            COINS.put(tier, coinItem);
            tier.bindItem(coinItem);
        }

        for (MetalType metal : MetalType.values()) {
            INGOTS.put(metal, ITEMS.register(metal.getId() + "_ingot",
                    () -> new IngotItem(metal, new Item.Properties())));
            NUGGETS.put(metal, ITEMS.register(metal.getId() + "_nugget",
                    () -> new NuggetItem(metal, new Item.Properties())));
            DUSTS.put(metal, ITEMS.register(metal.getId() + "_dust",
                    () -> new DustItem(metal, false, new Item.Properties())));
        }

        for (OreType ore : OreType.values()) {
            ITEMS.register(ore.getId() + "_ore",
                    () -> new BlockItem(ModBlocks.ORES.get(ore).get(), new Item.Properties()));
        }

        for (MetalType metal : MetalType.values()) {
            ITEMS.register(metal.getId() + "_block",
                    () -> new BlockItem(ModBlocks.METAL_BLOCKS.get(metal).get(), new Item.Properties()));
        }
    }

    private static DeferredItem<BlockItem> registerBlockItem(DeferredBlock<Block> block) {
        return ITEMS.register(block.getId().getPath(), () -> new BlockItem(block.get(), new Item.Properties()));
    }
}