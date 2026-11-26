package com.phoenixalexander.rpgcoins.registry;

import com.phoenixalexander.rpgcoins.screen.CurrencyExchangeScreen;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;

public final class ModScreens {
    private ModScreens() {}

    public static void register(RegisterMenuScreensEvent event) {
        event.register(ModMenus.CURRENCY_EXCHANGE_MENU.get(), CurrencyExchangeScreen::new);
    }
}