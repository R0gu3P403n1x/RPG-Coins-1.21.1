package com.phoenixalexander.rpgcoins.client;

import com.phoenixalexander.rpgcoins.metallurgy.MetalType;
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
        }

        event.register(
                (stack, tintIndex) -> tintIndex == 0 ? MetalType.ORICHALCUM.getTintColor() : -1,
                ModItems.ORICHALCUM_ALLOY_DUST.get()
        );
    }

    public static void registerBlockColors(RegisterColorHandlersEvent.Block event) {
        for (MetalType metal : MetalType.values()) {
            int color = metal.getTintColor();
            event.register((state, level, pos, tintIndex) -> tintIndex == 0 ? color : -1, ModBlocks.METAL_BLOCKS.get(metal).get());
        }
    }
}