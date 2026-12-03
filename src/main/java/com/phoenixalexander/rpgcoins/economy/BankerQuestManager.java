package com.phoenixalexander.rpgcoins.economy;

import com.phoenixalexander.rpgcoins.RPGCoins;
import com.phoenixalexander.rpgcoins.RPGCoinsConfig;
import com.phoenixalexander.rpgcoins.economy.BankerQuestSavedData.PlayerQuestProgress;
import com.phoenixalexander.rpgcoins.economy.BankerQuestSavedData.QuestState;
import com.phoenixalexander.rpgcoins.item.CoinPouchItem;
import com.phoenixalexander.rpgcoins.item.WoodenNickelItem;
import com.phoenixalexander.rpgcoins.metallurgy.CoinTier;
import com.phoenixalexander.rpgcoins.registry.ModBlocks;
import com.phoenixalexander.rpgcoins.registry.ModItems;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.ItemEntityPickupEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.level.BlockEvent;

import java.util.List;

@EventBusSubscriber(modid = RPGCoins.MODID)
public final class BankerQuestManager {
    private BankerQuestManager() {}

    public static void onItemAcquired(ServerPlayer player, ItemStack stack) {
        if (stack.isEmpty() || !(player.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        BankerQuestSavedData data = BankerQuestSavedData.get(serverLevel);
        PlayerQuestProgress progress = data.getOrCreate(player.getUUID());
        boolean dirty = false;

        if (stack.getItem() instanceof WoodenNickelItem) {
            if (progress.getState(BankerQuest.CURSE_OF_WOODEN_NICKEL) == QuestState.LOCKED) {
                progress.setState(BankerQuest.CURSE_OF_WOODEN_NICKEL, QuestState.ACTIVE);
                dirty = true;
            }
        }

        if (CoinTier.fromItem(stack.getItem()) != null && progress.getState(BankerQuest.POCKET_FOR_COIN) == QuestState.LOCKED) {
            progress.setState(BankerQuest.POCKET_FOR_COIN, QuestState.UNLOCKED);
            dirty = true;
        }

        if (stack.getItem() instanceof CoinPouchItem) {
            QuestState pouchState = progress.getState(BankerQuest.POCKET_FOR_COIN);
            if (pouchState == QuestState.LOCKED || pouchState == QuestState.UNLOCKED || pouchState == QuestState.ACTIVE) {
                progress.setState(BankerQuest.POCKET_FOR_COIN, QuestState.READY_TO_TURN_IN);
                dirty = true;
            }
        }

        if (stack.is(ModItems.COIN_MINT_ITEM.get())) {
            QuestState mintState = progress.getState(BankerQuest.MINTERS_TRUST);
            if (mintState == QuestState.ACTIVE) {
                progress.setState(BankerQuest.MINTERS_TRUST, QuestState.READY_TO_TURN_IN);
                dirty = true;
            }
        }

        if (dirty) {
            data.setDirty();
        }
    }

    public static void onSchematicFound(ServerPlayer player, CoinTier tier) {
        if (!(player.level() instanceof ServerLevel serverLevel) || tier == CoinTier.OC) {
            return;
        }
        BankerQuest quest = questForCoinTier(tier);
        if (quest == null) {
            return;
        }
        BankerQuestSavedData data = BankerQuestSavedData.get(serverLevel);
        PlayerQuestProgress progress = data.getOrCreate(player.getUUID());
        if (!progress.hasFoundSchematic(quest)) {
            progress.setFoundSchematic(quest, true);
            data.setDirty();
        }
    }

    public static void onPlateInstalled(ServerPlayer player, CoinTier tier) {
        if (!(player.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        BankerQuest quest = questForCoinTier(tier);
        if (quest == null) {
            return;
        }
        BankerQuestSavedData data = BankerQuestSavedData.get(serverLevel);
        PlayerQuestProgress progress = data.getOrCreate(player.getUUID());
        if (!progress.hasInstalledPlate(quest)) {
            progress.setInstalledPlate(quest, true);
            refreshPlateQuestCompletion(progress, quest);
            data.setDirty();
        }
    }

    public static void onCoinMinted(ServerPlayer player, CoinTier tier) {
        if (!(player.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        BankerQuest quest = questForCoinTier(tier);
        if (quest == null) {
            return;
        }
        BankerQuestSavedData data = BankerQuestSavedData.get(serverLevel);
        PlayerQuestProgress progress = data.getOrCreate(player.getUUID());
        if (!progress.hasMintedCoin(quest)) {
            progress.setMintedCoin(quest, true);
            refreshPlateQuestCompletion(progress, quest);
            data.setDirty();
        }
    }

    private static void refreshPlateQuestCompletion(PlayerQuestProgress progress, BankerQuest quest) {
        if (progress.getState(quest) == QuestState.ACTIVE
                && progress.hasInstalledPlate(quest)
                && progress.hasMintedCoin(quest)) {
            progress.setState(quest, QuestState.READY_TO_TURN_IN);
        }
    }

    public static void syncOnBankerTalk(ServerPlayer player, Villager banker) {
        if (!(player.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        BankerQuestSavedData data = BankerQuestSavedData.get(serverLevel);
        PlayerQuestProgress progress = data.getOrCreate(player.getUUID());
        boolean dirty = false;

        if (progress.getState(BankerQuest.POCKET_FOR_COIN) == QuestState.LOCKED) {
            progress.setState(BankerQuest.POCKET_FOR_COIN, QuestState.UNLOCKED);
            dirty = true;
        }
        if (hasItemInInventory(player, CoinPouchItem.class)
                && (progress.getState(BankerQuest.POCKET_FOR_COIN) == QuestState.UNLOCKED
                || progress.getState(BankerQuest.POCKET_FOR_COIN) == QuestState.ACTIVE)) {
            progress.setState(BankerQuest.POCKET_FOR_COIN, QuestState.READY_TO_TURN_IN);
            dirty = true;
        }

        if (WoodenNickelItem.hasVisibleWoodenNickel(player)) {
            QuestState nickState = progress.getState(BankerQuest.CURSE_OF_WOODEN_NICKEL);
            if (nickState == QuestState.LOCKED || nickState == QuestState.UNLOCKED || nickState == QuestState.ACTIVE) {
                progress.setState(BankerQuest.CURSE_OF_WOODEN_NICKEL, QuestState.READY_TO_TURN_IN);
                dirty = true;
            }
        }

        int rep = banker.getPlayerReputation(player);
        if (rep > 0 && progress.getState(BankerQuest.MINTERS_TRUST) == QuestState.LOCKED) {
            progress.setState(BankerQuest.MINTERS_TRUST, QuestState.UNLOCKED);
            dirty = true;
        }
        if (progress.getState(BankerQuest.MINTERS_TRUST) == QuestState.ACTIVE
                && player.getInventory().contains(new ItemStack(ModItems.COIN_MINT_ITEM.get()))) {
            progress.setState(BankerQuest.MINTERS_TRUST, QuestState.READY_TO_TURN_IN);
            dirty = true;
        }

        if (dirty) {
            data.setDirty();
        }
    }

    public static boolean acceptQuest(ServerPlayer player, BankerQuest quest) {
        if (!(player.level() instanceof ServerLevel serverLevel)) {
            return false;
        }
        BankerQuestSavedData data = BankerQuestSavedData.get(serverLevel);
        PlayerQuestProgress progress = data.getOrCreate(player.getUUID());
        if (progress.getState(quest) != QuestState.UNLOCKED) {
            return false;
        }
        progress.setState(quest, QuestState.ACTIVE);
        if (quest == BankerQuest.PLATE_OC) {
            ItemStack ocSchematic = new ItemStack(ModItems.MINTING_PLATE_SCHEMATICS.get(CoinTier.OC).get());
            if (!player.getInventory().contains(ocSchematic) && !player.getInventory().add(ocSchematic)) {
                player.drop(ocSchematic, false);
            }
            progress.setFoundSchematic(quest, true);
        }
        if (quest == BankerQuest.POCKET_FOR_COIN && hasItemInInventory(player, CoinPouchItem.class)) {
            progress.setState(quest, QuestState.READY_TO_TURN_IN);
        }
        if (quest == BankerQuest.MINTERS_TRUST && player.getInventory().contains(new ItemStack(ModItems.COIN_MINT_ITEM.get()))) {
            progress.setState(quest, QuestState.READY_TO_TURN_IN);
        }
        refreshPlateQuestCompletion(progress, quest);
        data.setDirty();
        return true;
    }

    public static boolean completeQuest(ServerPlayer player, BankerQuest quest) {
        if (!(player.level() instanceof ServerLevel serverLevel)) {
            return false;
        }
        BankerQuestSavedData data = BankerQuestSavedData.get(serverLevel);
        PlayerQuestProgress progress = data.getOrCreate(player.getUUID());
        if (progress.getState(quest) != QuestState.READY_TO_TURN_IN) {
            return false;
        }
        progress.setState(quest, QuestState.COMPLETED);

        BankerQuest next = quest.next();
        if (next != null && next != BankerQuest.CURSE_OF_WOODEN_NICKEL && next != BankerQuest.MINTERS_TRUST) {
            if (progress.getState(next) == QuestState.LOCKED) {
                progress.setState(next, QuestState.UNLOCKED);
            }
        }

        grantPufferfishXp(player, quest.getAwardedXp(RPGCoinsConfig.QUEST_XP_MULTIPLIER.get()));
        data.setDirty();
        return true;
    }

    private static void grantPufferfishXp(ServerPlayer player, int amount) {
        if (!ModList.get().isLoaded("puffish_skills")) {
            return;
        }
        MinecraftServer server = player.getServer();
        if (server == null || amount <= 0) {
            return;
        }
        List<? extends String> categories = RPGCoinsConfig.QUEST_SKILL_CATEGORIES.get();
        if (categories == null || categories.isEmpty()) {
            return;
        }

        CommandSourceStack source = server.createCommandSourceStack().withSuppressedOutput().withPermission(2);
        String playerName = player.getGameProfile().getName();

        for (String category : categories) {
            if (category == null || category.isBlank()) {
                continue;
            }
            String trimmedCategory = category.trim();
            String cmd = "puffish_skills experience add " + playerName + " " + trimmedCategory + " " + amount;
            server.getCommands().performPrefixedCommand(source, cmd);
            player.sendSystemMessage(Component.literal("Awarded " + amount + " Skill XP (" + trimmedCategory + ")"));
            return;
        }
    }

    private static boolean hasItemInInventory(ServerPlayer player, Class<?> itemClass) {
        Inventory inv = player.getInventory();
        for (int i = 0; i < inv.getContainerSize(); i++) {
            if (itemClass.isInstance(inv.getItem(i).getItem())) {
                return true;
            }
        }
        return false;
    }

    public static BankerQuest questForCoinTier(CoinTier tier) {
        return switch (tier) {
            case CC -> BankerQuest.PLATE_CC;
            case SC -> BankerQuest.PLATE_SC;
            case GC -> BankerQuest.PLATE_GC;
            case PC -> BankerQuest.PLATE_PC;
            case MC -> BankerQuest.PLATE_MC;
            case VC -> BankerQuest.PLATE_VC;
            case AC -> BankerQuest.PLATE_AC;
            case OC -> BankerQuest.PLATE_OC;
        };
    }

    @SubscribeEvent
    public static void onItemPickup(ItemEntityPickupEvent.Post event) {
        if (event.getPlayer() instanceof ServerPlayer serverPlayer) {
            onItemAcquired(serverPlayer, event.getOriginalStack());
        }
    }

    @SubscribeEvent
    public static void onItemCrafted(PlayerEvent.ItemCraftedEvent event) {
        if (event.getEntity() instanceof ServerPlayer serverPlayer) {
            onItemAcquired(serverPlayer, event.getCrafting());
        }
    }

    @SubscribeEvent
    public static void onBlockPlaced(BlockEvent.EntityPlaceEvent event) {
        if (event.getEntity() instanceof ServerPlayer serverPlayer
                && event.getPlacedBlock().is(ModBlocks.COIN_MINT.get())
                && serverPlayer.level() instanceof ServerLevel serverLevel) {
            BankerQuestSavedData data = BankerQuestSavedData.get(serverLevel);
            PlayerQuestProgress progress = data.getOrCreate(serverPlayer.getUUID());
            if (progress.getState(BankerQuest.MINTERS_TRUST) == QuestState.ACTIVE) {
                progress.setState(BankerQuest.MINTERS_TRUST, QuestState.READY_TO_TURN_IN);
                data.setDirty();
            }
        }
    }
}