package com.phoenixalexander.rpgcoins.network;

import com.phoenixalexander.rpgcoins.RPGCoins;
import com.phoenixalexander.rpgcoins.economy.BankSafeDepositData;
import com.phoenixalexander.rpgcoins.economy.BankerQuest;
import com.phoenixalexander.rpgcoins.economy.BankerQuestManager;
import com.phoenixalexander.rpgcoins.menu.SafeDepositMenu;
import com.phoenixalexander.rpgcoins.registry.ModProfessions;
import com.phoenixalexander.rpgcoins.screen.BankerDialogueScreen.ActionType;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.npc.Villager;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.jetbrains.annotations.NotNull;

public record BankerActionPayload(int bankerEntityId, int actionOrdinal, int questOrdinal) implements CustomPacketPayload {
    public static final Type<BankerActionPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(RPGCoins.MODID, "banker_action"));

    public static final StreamCodec<ByteBuf, BankerActionPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT,
            BankerActionPayload::bankerEntityId,
            ByteBufCodecs.VAR_INT,
            BankerActionPayload::actionOrdinal,
            ByteBufCodecs.VAR_INT,
            BankerActionPayload::questOrdinal,
            BankerActionPayload::new
    );

    @Override
    public @NotNull Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handleOnServer(BankerActionPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer player) || !(player.level() instanceof ServerLevel serverLevel)) {
                return;
            }
            if (!(serverLevel.getEntity(payload.bankerEntityId()) instanceof Villager banker)) {
                return;
            }
            if (banker.getVillagerData().getProfession() != ModProfessions.BANKER.get()) {
                return;
            }

            ActionType[] actions = ActionType.values();
            if (payload.actionOrdinal() < 0 || payload.actionOrdinal() >= actions.length) {
                return;
            }
            ActionType action = actions[payload.actionOrdinal()];

            BankerQuest[] quests = BankerQuest.values();
            BankerQuest quest = (payload.questOrdinal() >= 0 && payload.questOrdinal() < quests.length)
                    ? quests[payload.questOrdinal()]
                    : null;

            switch (action) {
                case OPEN_TRADES -> {
                    banker.setTradingPlayer(player);
                    banker.openTradingScreen(player, banker.getDisplayName(), banker.getVillagerData().getLevel());
                }
                case OPEN_VAULT -> {
                    var vault = BankSafeDepositData.get(serverLevel).getVault(player.getUUID());
                    player.openMenu(new SimpleMenuProvider(
                            (windowId, playerInv, p) -> new SafeDepositMenu(windowId, playerInv, vault, banker),
                            Component.translatable("container.rpgcoins.safe_deposit_box")
                    ));
                }
                case ACCEPT_QUEST -> {
                    if (quest != null) {
                        BankerQuestManager.acceptQuest(player, quest);
                    }
                }
                case CLAIM_QUEST -> {
                    if (quest != null) {
                        BankerQuestManager.completeQuest(player, quest);
                    }
                }
            }
        });
    }
}