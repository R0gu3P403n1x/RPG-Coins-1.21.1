package com.phoenixalexander.rpgcoins.client;

import com.phoenixalexander.rpgcoins.block.CoinMintBlock;
import com.phoenixalexander.rpgcoins.metallurgy.CoinTier;
import com.phoenixalexander.rpgcoins.metallurgy.MetalType;
import com.phoenixalexander.rpgcoins.metallurgy.OreType;
import com.phoenixalexander.rpgcoins.registry.ModBlocks;
import com.phoenixalexander.rpgcoins.registry.ModItems;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;

import java.util.Map;

public final class TintHandlers {
    private TintHandlers() {}

    private static final Map<String, Integer> PLATE_TRIM_COLORS = Map.of(
            "cc", MetalType.COPPER.getTintColor(),
            "sc", MetalType.SILVER.getTintColor(),
            "gc", MetalType.GOLD.getTintColor(),
            "pc", MetalType.PLATINUM.getTintColor(),
            "mc", MetalType.MITHRIL.getTintColor(),
            "vc", MetalType.VERIDIUM_ALLOY.getTintColor(),
            "ac", MetalType.ADAMANTINE.getTintColor(),
            "oc", MetalType.ORICHALCUM_ALLOY.getTintColor()
    );

    private static final Map<String, Integer> PLATE_GEM_COLORS = Map.of(
            "cc", 0xFF9B5DE5, // Amethyst Shard
            "sc", 0xFFEDE4D3, // Quartz
            "gc", 0xFF7AE7D6, // Prismarine Crystals
            "pc", 0xFF4CE0F0, // Diamond
            "mc", 0xFF17DD62, // Emerald
            "vc", 0xFF164E63, // Echo Shard
            "ac", 0xFF7B2CBF, // Crying Obsidian
            "oc", 0xFFFFF3B0  // Nether Star
    );

    public static void registerItemColors(RegisterColorHandlersEvent.Item event) {
        for (MetalType metal : MetalType.values()) {
            int color = metal.getTintColor();
            event.register((stack, tintIndex) -> tintIndex == 0 ? color : -1, ModItems.INGOTS.get(metal).get());
            event.register((stack, tintIndex) -> tintIndex == 0 ? color : -1, ModItems.NUGGETS.get(metal).get());
            event.register((stack, tintIndex) -> tintIndex == 0 ? color : -1, ModItems.DUSTS.get(metal).get());
            event.register((stack, tintIndex) -> tintIndex == 0 ? color : -1, ModBlocks.METAL_BLOCKS.get(metal).get().asItem());
        }

        for (OreType ore : OreType.values()) {
            int color = ore.getMetalType().getTintColor();
            event.register((stack, tintIndex) -> tintIndex == 0 ? color : -1, ModBlocks.ORES.get(ore).get().asItem());
        }

        for (CoinTier tier : CoinTier.values()) {
            int color = getCoinTintColor(tier);
            event.register((stack, tintIndex) -> tintIndex == 0 ? color : -1, ModItems.COINS.get(tier).get());
        }

        ModItems.MINTING_PLATES.forEach((tierId, plateItem) -> {
            int trimColor = PLATE_TRIM_COLORS.getOrDefault(tierId, -1);
            int gemColor = PLATE_GEM_COLORS.getOrDefault(tierId, -1);
            event.register((stack, tintIndex) -> switch (tintIndex) {
                case 1 -> trimColor;
                case 2 -> gemColor;
                default -> -1;
            }, plateItem.get());
        });
    }

    public static void registerBlockColors(RegisterColorHandlersEvent.Block event) {
        for (OreType ore : OreType.values()) {
            int color = ore.getMetalType().getTintColor();
            event.register((state, level, pos, tintIndex) -> tintIndex == 0 ? color : -1, ModBlocks.ORES.get(ore).get());
        }

        for (MetalType metal : MetalType.values()) {
            int color = metal.getTintColor();
            event.register((state, level, pos, tintIndex) -> tintIndex == 0 ? color : -1, ModBlocks.METAL_BLOCKS.get(metal).get());
        }

        event.register((state, level, pos, tintIndex) -> {
            if (tintIndex != 0) {
                return -1;
            }
            CoinTier tier = CoinMintBlock.getTierFromState(state);
            return tier != null ? getCoinTintColor(tier) : -1;
        }, ModBlocks.COIN_MINT.get());
    }

    public static int getCoinTintColor(CoinTier tier) {
        return switch (tier) {
            case CC -> MetalType.COPPER.getTintColor();
            case SC -> MetalType.SILVER.getTintColor();
            case GC -> MetalType.GOLD.getTintColor();
            case PC -> MetalType.PLATINUM.getTintColor();
            case MC -> MetalType.MITHRIL.getTintColor();
            case VC -> MetalType.VERIDIUM_ALLOY.getTintColor();
            case AC -> MetalType.ADAMANTINE.getTintColor();
            case OC -> MetalType.ORICHALCUM_ALLOY.getTintColor();
        };
    }
}