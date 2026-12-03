package com.phoenixalexander.rpgcoins.network;

import com.phoenixalexander.rpgcoins.RPGCoins;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

@EventBusSubscriber(modid = RPGCoins.MODID)
public final class ModPayloadHandler {
    private ModPayloadHandler() {}

    @SubscribeEvent
    public static void registerPayloads(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar("1");
        registrar.playToServer(
                ConvertCurrencyPayload.TYPE,
                ConvertCurrencyPayload.STREAM_CODEC,
                ConvertCurrencyPayload::handleOnServer
        );
        registrar.playToServer(
                MintCoinPayload.TYPE,
                MintCoinPayload.STREAM_CODEC,
                MintCoinPayload::handleOnServer
        );
        registrar.playToServer(
                BankerActionPayload.TYPE,
                BankerActionPayload.STREAM_CODEC,
                BankerActionPayload::handleOnServer
        );
        registrar.playToClient(
                OpenBankerDialoguePayload.TYPE,
                OpenBankerDialoguePayload.STREAM_CODEC,
                OpenBankerDialoguePayload::handleOnClient
        );
    }
}