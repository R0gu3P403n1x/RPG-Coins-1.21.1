package com.phoenixalexander.rpgcoins.network;

import com.phoenixalexander.rpgcoins.RPGCoins;
import com.phoenixalexander.rpgcoins.RPGCoinsConfig;
import com.phoenixalexander.rpgcoins.economy.BankerQuest;
import com.phoenixalexander.rpgcoins.economy.BankerQuestManager;
import com.phoenixalexander.rpgcoins.economy.BankerQuestSavedData;
import com.phoenixalexander.rpgcoins.economy.BankerQuestSavedData.QuestState;
import com.phoenixalexander.rpgcoins.item.WoodenNickelItem;
import com.phoenixalexander.rpgcoins.screen.BankerDialogueScreen.QuestView;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.npc.Villager;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.jetbrains.annotations.NotNull;

import java.util.function.BiConsumer;

public record OpenBankerDialoguePayload(
        int bankerEntityId,
        int questOrdinal,
        int stateOrdinal,
        int awardedXp,
        int reputation,
        boolean hasNickelGreeting
) implements CustomPacketPayload {
    public static final Type<OpenBankerDialoguePayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(RPGCoins.MODID, "open_banker_dialogue"));

    public static final StreamCodec<ByteBuf, OpenBankerDialoguePayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT,
            OpenBankerDialoguePayload::bankerEntityId,
            ByteBufCodecs.VAR_INT,
            OpenBankerDialoguePayload::questOrdinal,
            ByteBufCodecs.VAR_INT,
            OpenBankerDialoguePayload::stateOrdinal,
            ByteBufCodecs.VAR_INT,
            OpenBankerDialoguePayload::awardedXp,
            ByteBufCodecs.VAR_INT,
            OpenBankerDialoguePayload::reputation,
            ByteBufCodecs.BOOL,
            OpenBankerDialoguePayload::hasNickelGreeting,
            OpenBankerDialoguePayload::new
    );

    private static BiConsumer<Integer, QuestView> clientOpenHandler = (entityId, view) -> {};

    public static void setClientOpenHandler(BiConsumer<Integer, QuestView> handler) {
        clientOpenHandler = handler != null ? handler : (entityId, view) -> {};
    }

    public static OpenBankerDialoguePayload createFor(ServerPlayer player, Villager banker) {
        BankerQuestManager.syncOnBankerTalk(player, banker);
        var progress = BankerQuestSavedData.get((ServerLevel) player.level()).getOrCreate(player.getUUID());

        BankerQuest target = progress.getActiveQuest();
        if (target == null) {
            for (BankerQuest q : BankerQuest.values()) {
                if (q == BankerQuest.CURSE_OF_WOODEN_NICKEL) {
                    continue;
                }
                if (progress.getState(q) == QuestState.UNLOCKED) {
                    target = q;
                    break;
                }
            }
        }

        QuestState state = target != null ? progress.getState(target) : QuestState.LOCKED;
        int xp = target != null ? target.getAwardedXp(RPGCoinsConfig.QUEST_XP_MULTIPLIER.get()) : 0;
        int rep = banker.getPlayerReputation(player);
        boolean nickelGreeting = WoodenNickelItem.hasVisibleWoodenNickel(player);

        return new OpenBankerDialoguePayload(
                banker.getId(),
                target != null ? target.ordinal() : -1,
                state.ordinal(),
                xp,
                rep,
                nickelGreeting
        );
    }

    @Override
    public @NotNull Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handleOnClient(OpenBankerDialoguePayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            BankerQuest[] quests = BankerQuest.values();
            BankerQuest quest = (payload.questOrdinal() >= 0 && payload.questOrdinal() < quests.length)
                    ? quests[payload.questOrdinal()]
                    : null;
            QuestState[] states = QuestState.values();
            QuestState state = (payload.stateOrdinal() >= 0 && payload.stateOrdinal() < states.length)
                    ? states[payload.stateOrdinal()]
                    : QuestState.LOCKED;

            QuestView view = new QuestView(
                    quest,
                    state,
                    payload.awardedXp(),
                    payload.reputation(),
                    payload.hasNickelGreeting()
            );
            clientOpenHandler.accept(payload.bankerEntityId(), view);
        });
    }
}