package com.phoenixalexander.rpgcoins.client;

import com.phoenixalexander.rpgcoins.metallurgy.CoinTier;
import com.phoenixalexander.rpgcoins.metallurgy.MetalType;
import com.phoenixalexander.rpgcoins.metallurgy.OreType;
import com.phoenixalexander.rpgcoins.registry.ModBlocks;
import com.phoenixalexander.rpgcoins.registry.ModItems;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;

public final class TintHandlers {
    private TintHandlers() {}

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

        event.register(
                (stack, tintIndex) -> tintIndex == 0 ? MetalType.ORICHALCUM.getTintColor() : -1,
                ModItems.ORICHALCUM_ALLOY_DUST.get()
        );

        for (CoinTier tier : CoinTier.values()) {
            int color = getCoinTintColor(tier);
            event.register((stack, tintIndex) -> tintIndex == 0 ? color : -1, ModItems.COINS.get(tier).get());
        }

        event.register((stack, tintIndex) -> tintIndex == 0 ? MetalType.COPPER.getTintColor() : -1, ModBlocks.COIN_MINT_CC.get().asItem());
        event.register((stack, tintIndex) -> tintIndex == 0 ? MetalType.SILVER.getTintColor() : -1, ModBlocks.COIN_MINT_SC.get().asItem());
        event.register((stack, tintIndex) -> tintIndex == 0 ? MetalType.GOLD.getTintColor() : -1, ModBlocks.COIN_MINT_GC.get().asItem());
        event.register((stack, tintIndex) -> tintIndex == 0 ? MetalType.PLATINUM.getTintColor() : -1, ModBlocks.COIN_MINT_PC.get().asItem());
        event.register((stack, tintIndex) -> tintIndex == 0 ? MetalType.MITHRAL.getTintColor() : -1, ModBlocks.COIN_MINT_MC.get().asItem());
        event.register((stack, tintIndex) -> tintIndex == 0 ? 0xFF17DD62 : -1, ModBlocks.COIN_MINT_EC.get().asItem());
        event.register((stack, tintIndex) -> tintIndex == 0 ? MetalType.ADAMANTINE.getTintColor() : -1, ModBlocks.COIN_MINT_AC.get().asItem());
        event.register((stack, tintIndex) -> tintIndex == 0 ? MetalType.ORICHALCUM.getTintColor() : -1, ModBlocks.COIN_MINT_OC.get().asItem());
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

        event.register((state, level, pos, tintIndex) -> tintIndex == 0 ? MetalType.COPPER.getTintColor() : -1, ModBlocks.COIN_MINT_CC.get());
        event.register((state, level, pos, tintIndex) -> tintIndex == 0 ? MetalType.SILVER.getTintColor() : -1, ModBlocks.COIN_MINT_SC.get());
        event.register((state, level, pos, tintIndex) -> tintIndex == 0 ? MetalType.GOLD.getTintColor() : -1, ModBlocks.COIN_MINT_GC.get());
        event.register((state, level, pos, tintIndex) -> tintIndex == 0 ? MetalType.PLATINUM.getTintColor() : -1, ModBlocks.COIN_MINT_PC.get());
        event.register((state, level, pos, tintIndex) -> tintIndex == 0 ? MetalType.MITHRAL.getTintColor() : -1, ModBlocks.COIN_MINT_MC.get());
        event.register((state, level, pos, tintIndex) -> tintIndex == 0 ? 0xFF17DD62 : -1, ModBlocks.COIN_MINT_EC.get());
        event.register((state, level, pos, tintIndex) -> tintIndex == 0 ? MetalType.ADAMANTINE.getTintColor() : -1, ModBlocks.COIN_MINT_AC.get());
        event.register((state, level, pos, tintIndex) -> tintIndex == 0 ? MetalType.ORICHALCUM.getTintColor() : -1, ModBlocks.COIN_MINT_OC.get());
    }

    private static int getCoinTintColor(CoinTier tier) {
        return switch (tier) {
            case CC -> MetalType.COPPER.getTintColor();
            case SC -> MetalType.SILVER.getTintColor();
            case GC -> MetalType.GOLD.getTintColor();
            case PC -> MetalType.PLATINUM.getTintColor();
            case MC -> MetalType.MITHRAL.getTintColor();
            case EC -> 0xFF17DD62;
            case AC -> MetalType.ADAMANTINE.getTintColor();
            case OC -> MetalType.ORICHALCUM.getTintColor();
        };
    }
}