package com.phoenixalexander.rpgcoins.network;

import com.phoenixalexander.rpgcoins.RPGCoins;
import com.phoenixalexander.rpgcoins.menu.CurrencyExchangeMenu;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.jetbrains.annotations.NotNull;

public record ConvertCurrencyPayload(boolean convertUp) implements CustomPacketPayload {
    public static final Type<ConvertCurrencyPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(RPGCoins.MODID, "convert_currency"));

    public static final StreamCodec<ByteBuf, ConvertCurrencyPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.BOOL,
            ConvertCurrencyPayload::convertUp,
            ConvertCurrencyPayload::new
    );

    @Override
    public @NotNull Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handleOnServer(ConvertCurrencyPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer serverPlayer
                    && serverPlayer.containerMenu instanceof CurrencyExchangeMenu exchangeMenu) {
                exchangeMenu.handleConversionRequest(payload.convertUp());
            }
        });
    }
}