package com.phoenixalexander.rpgcoins.network;

import com.phoenixalexander.rpgcoins.RPGCoins;
import com.phoenixalexander.rpgcoins.menu.CoinMintMenu;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.jetbrains.annotations.NotNull;

public record MintCoinPayload() implements CustomPacketPayload {
    public static final Type<MintCoinPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(RPGCoins.MODID, "mint_coin"));

    public static final StreamCodec<ByteBuf, MintCoinPayload> STREAM_CODEC =
            StreamCodec.unit(new MintCoinPayload());

    @Override
    public @NotNull Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handleOnServer(MintCoinPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer serverPlayer
                    && serverPlayer.containerMenu instanceof CoinMintMenu mintMenu) {
                mintMenu.handleMintRequest();
            }
        });
    }
}