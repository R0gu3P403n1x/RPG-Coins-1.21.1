package com.phoenixalexander.rpgcoins;

import com.phoenixalexander.rpgcoins.client.TintHandlers;
import com.phoenixalexander.rpgcoins.registry.ModMenus;
import com.phoenixalexander.rpgcoins.screen.CurrencyExchangeScreen;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;

@EventBusSubscriber(modid = RPGCoins.MODID, value = Dist.CLIENT)
public class RPGCoinsClient {

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            RPGCoins.LOGGER.info("Initialized {} client setup", RPGCoins.MODID);
        });
    }

    @SubscribeEvent
    public static void onRegisterMenuScreens(RegisterMenuScreensEvent event) {
        event.register(ModMenus.CURRENCY_EXCHANGE_MENU.get(), CurrencyExchangeScreen::new);
    }

    @SubscribeEvent
    public static void onRegisterItemColors(RegisterColorHandlersEvent.Item event) {
        TintHandlers.registerItemColors(event);
    }

    @SubscribeEvent
    public static void onRegisterBlockColors(RegisterColorHandlersEvent.Block event) {
        TintHandlers.registerBlockColors(event);
    }
}