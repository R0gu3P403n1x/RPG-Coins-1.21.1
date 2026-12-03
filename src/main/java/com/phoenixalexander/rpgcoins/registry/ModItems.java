package com.phoenixalexander.rpgcoins.registry;

import com.phoenixalexander.rpgcoins.RPGCoins;
import com.phoenixalexander.rpgcoins.item.CoinPouchItem;
import com.phoenixalexander.rpgcoins.item.MintingPlateSchematicItem;
import com.phoenixalexander.rpgcoins.item.StarForgeItem;
import com.phoenixalexander.rpgcoins.item.WoodenNickelItem;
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
import java.util.LinkedHashMap;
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
    public static final Map<String, DeferredItem<Item>> MINTING_PLATES = new LinkedHashMap<>();
    public static final Map<CoinTier, DeferredItem<MintingPlateSchematicItem>> MINTING_PLATE_SCHEMATICS =
            new EnumMap<>(CoinTier.class);

    public static final DeferredItem<WoodenNickelItem> WOODEN_NICKEL = ITEMS.register("wooden_nickel",
            () -> new WoodenNickelItem(new Item.Properties()));

    public static final DeferredItem<StarForgeItem> STAR_FORGE = ITEMS.register("star_forge",
            () -> new StarForgeItem(new Item.Properties()));

    public static final DeferredItem<MintingPlateSchematicItem> STAR_FORGE_SCHEMATIC = ITEMS.register("star_forge_schematic",
            () -> new MintingPlateSchematicItem(CoinTier.OC, new Item.Properties()));

    public static final DeferredItem<CoinPouchItem> COIN_POUCH = ITEMS.register("coin_pouch",
            () -> new CoinPouchItem(new Item.Properties()));

    public static final DeferredItem<BlockItem> CURRENCY_EXCHANGE_ITEM =
            registerBlockItem(ModBlocks.CURRENCY_EXCHANGE);
    public static final DeferredItem<BlockItem> COIN_MINT_ITEM =
            registerBlockItem(ModBlocks.COIN_MINT);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> RPGCOINS_TAB =
            CREATIVE_MODE_TABS.register("rpgcoins_tab", () -> CreativeModeTab.builder()
                    .title(Component.literal("RPG Mods"))
                    .icon(() -> new ItemStack(COINS.get(CoinTier.GC).get()))
                    .displayItems((parameters, output) -> {
                        COINS.values().forEach(item -> output.accept(item.get()));
                        output.accept(WOODEN_NICKEL.get());
                        output.accept(COIN_POUCH.get());
                        INGOTS.values().forEach(item -> output.accept(item.get()));
                        NUGGETS.values().forEach(item -> output.accept(item.get()));
                        DUSTS.values().forEach(item -> output.accept(item.get()));
                        MINTING_PLATES.values().forEach(item -> output.accept(item.get()));
                        MINTING_PLATE_SCHEMATICS.values().forEach(item -> output.accept(item.get()));
                        output.accept(STAR_FORGE_SCHEMATIC.get());
                        output.accept(STAR_FORGE.get());
                        output.accept(CURRENCY_EXCHANGE_ITEM.get());
                        output.accept(COIN_MINT_ITEM.get());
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

        for (CoinTier tier : CoinTier.values()) {
            String plateId = tier.getId() + "_minting_plate";
            DeferredItem<Item> plateItem = ITEMS.register(plateId,
                    () -> new Item(new Item.Properties()));
            MINTING_PLATES.put(tier.getId(), plateItem);

            String schematicId = tier.getId() + "_minting_plate_schematic";
            DeferredItem<MintingPlateSchematicItem> schematicItem = ITEMS.register(schematicId,
                    () -> new MintingPlateSchematicItem(tier, new Item.Properties()));
            MINTING_PLATE_SCHEMATICS.put(tier, schematicItem);
        }

        for (MetalType metal : MetalType.values()) {
            INGOTS.put(metal, ITEMS.register(metal.getId() + "_ingot",
                    () -> new IngotItem(metal, new Item.Properties())));
            NUGGETS.put(metal, ITEMS.register(metal.getId() + "_nugget",
                    () -> new NuggetItem(metal, new Item.Properties())));
            DUSTS.put(metal, ITEMS.register(metal.getId() + "_dust",
                    () -> new DustItem(metal, metal == MetalType.ORICHALCUM_ALLOY, new Item.Properties())));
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