package com.phoenixalexander.rpgcoins.registry;

import com.phoenixalexander.rpgcoins.RPGCoins;
import com.phoenixalexander.rpgcoins.menu.*;
import com.phoenixalexander.rpgcoins.metallurgy.CoinTier;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModMenus {
    private ModMenus() {}

    public static final DeferredRegister<MenuType<?>> MENUS =
            DeferredRegister.create(Registries.MENU, RPGCoins.MODID);

    public static final DeferredHolder<MenuType<?>, MenuType<CurrencyExchangeMenu>> CURRENCY_EXCHANGE_MENU =
            MENUS.register("currency_exchange_menu",
                    () -> IMenuTypeExtension.create((windowId, inv, buf) ->
                            new CurrencyExchangeMenu(windowId, inv, buf.readBlockPos())));

    public static final DeferredHolder<MenuType<?>, MenuType<CoinMintMenu>> COIN_MINT_MENU =
            MENUS.register("coin_mint_menu",
                    () -> IMenuTypeExtension.create((windowId, inv, buf) ->
                            new CoinMintMenu(windowId, inv, buf.readBlockPos())));

    public static final DeferredHolder<MenuType<?>, MenuType<SafeDepositMenu>> SAFE_DEPOSIT_MENU =
            MENUS.register("safe_deposit_menu",
                    () -> IMenuTypeExtension.create((windowId, inv, buf) ->
                            new SafeDepositMenu(windowId, inv)));

    public static final DeferredHolder<MenuType<?>, MenuType<CoinPouchMenu>> COIN_POUCH_MENU =
            MENUS.register("coin_pouch_menu",
                    () -> IMenuTypeExtension.create((windowId, inv, buf) ->
                            new CoinPouchMenu(windowId, inv, buf.readVarInt())));

    public static final DeferredHolder<MenuType<?>, MenuType<PouchExchangeMenu>> POUCH_EXCHANGE_MENU =
            MENUS.register("pouch_exchange_menu",
                    () -> IMenuTypeExtension.create((windowId, inv, buf) ->
                            new PouchExchangeMenu(windowId, inv, buf.readVarInt(), buf.readBlockPos())));

    public static final DeferredHolder<MenuType<?>, MenuType<SchematicMenu>> SCHEMATIC_MENU =
            MENUS.register("schematic_menu",
                    () -> IMenuTypeExtension.create((windowId, inv, buf) -> {
                        int ordinal = buf.readVarInt();
                        boolean starForge = buf.readBoolean();
                        CoinTier[] tiers = CoinTier.values();
                        CoinTier tier = (ordinal >= 0 && ordinal < tiers.length) ? tiers[ordinal] : CoinTier.CC;
                        return new SchematicMenu(windowId, inv, tier, starForge);
                    }));
}