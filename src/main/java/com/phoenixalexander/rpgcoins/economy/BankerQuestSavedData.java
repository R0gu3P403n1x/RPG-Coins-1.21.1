package com.phoenixalexander.rpgcoins.economy;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class BankerQuestSavedData extends SavedData {
    private static final String DATA_NAME = "rpgcoins_banker_quests";

    public enum QuestState {
        LOCKED,
        UNLOCKED,
        ACTIVE,
        READY_TO_TURN_IN,
        COMPLETED
    }

    public static final class PlayerQuestProgress {
        private final EnumMap<BankerQuest, QuestState> states = new EnumMap<>(BankerQuest.class);
        private final EnumMap<BankerQuest, Boolean> foundSchematic = new EnumMap<>(BankerQuest.class);
        private final EnumMap<BankerQuest, Boolean> installedPlate = new EnumMap<>(BankerQuest.class);
        private final EnumMap<BankerQuest, Boolean> mintedCoin = new EnumMap<>(BankerQuest.class);

        public QuestState getState(BankerQuest quest) {
            return states.getOrDefault(quest, QuestState.LOCKED);
        }

        public void setState(BankerQuest quest, QuestState state) {
            states.put(quest, state);
        }

        public boolean hasFoundSchematic(BankerQuest quest) {
            return foundSchematic.getOrDefault(quest, false);
        }

        public void setFoundSchematic(BankerQuest quest, boolean val) {
            foundSchematic.put(quest, val);
        }

        public boolean hasInstalledPlate(BankerQuest quest) {
            return installedPlate.getOrDefault(quest, false);
        }

        public void setInstalledPlate(BankerQuest quest, boolean val) {
            installedPlate.put(quest, val);
        }

        public boolean hasMintedCoin(BankerQuest quest) {
            return mintedCoin.getOrDefault(quest, false);
        }

        public void setMintedCoin(BankerQuest quest, boolean val) {
            mintedCoin.put(quest, val);
        }

        public @Nullable BankerQuest getActiveQuest() {
            for (BankerQuest q : BankerQuest.values()) {
                if (q == BankerQuest.CURSE_OF_WOODEN_NICKEL) {
                    continue;
                }
                QuestState st = getState(q);
                if (st == QuestState.ACTIVE || st == QuestState.READY_TO_TURN_IN) {
                    return q;
                }
            }
            return null;
        }
    }

    private final Map<UUID, PlayerQuestProgress> players = new HashMap<>();

    public static BankerQuestSavedData get(ServerLevel level) {
        ServerLevel overworld = level.getServer().overworld();
        return overworld.getDataStorage().computeIfAbsent(
                new Factory<>(BankerQuestSavedData::new, BankerQuestSavedData::load),
                DATA_NAME
        );
    }

    public PlayerQuestProgress getOrCreate(UUID playerId) {
        return players.computeIfAbsent(playerId, id -> new PlayerQuestProgress());
    }

    public static BankerQuestSavedData load(CompoundTag tag, HolderLookup.Provider registries) {
        BankerQuestSavedData data = new BankerQuestSavedData();
        CompoundTag playersTag = tag.getCompound("Players");
        for (String key : playersTag.getAllKeys()) {
            UUID uuid = UUID.fromString(key);
            CompoundTag pTag = playersTag.getCompound(key);
            PlayerQuestProgress progress = new PlayerQuestProgress();
            for (BankerQuest q : BankerQuest.values()) {
                if (pTag.contains(q.name() + "_state")) {
                    progress.setState(q, QuestState.valueOf(pTag.getString(q.name() + "_state")));
                }
                progress.setFoundSchematic(q, pTag.getBoolean(q.name() + "_schematic"));
                progress.setInstalledPlate(q, pTag.getBoolean(q.name() + "_plate"));
                progress.setMintedCoin(q, pTag.getBoolean(q.name() + "_minted"));
            }
            data.players.put(uuid, progress);
        }
        return data;
    }

    @Override
    public @NotNull CompoundTag save(@NotNull CompoundTag tag, @NotNull HolderLookup.Provider registries) {
        CompoundTag playersTag = new CompoundTag();
        for (Map.Entry<UUID, PlayerQuestProgress> entry : players.entrySet()) {
            CompoundTag pTag = new CompoundTag();
            PlayerQuestProgress progress = entry.getValue();
            for (BankerQuest q : BankerQuest.values()) {
                pTag.putString(q.name() + "_state", progress.getState(q).name());
                pTag.putBoolean(q.name() + "_schematic", progress.hasFoundSchematic(q));
                pTag.putBoolean(q.name() + "_plate", progress.hasInstalledPlate(q));
                pTag.putBoolean(q.name() + "_minted", progress.hasMintedCoin(q));
            }
            playersTag.put(entry.getKey().toString(), pTag);
        }
        tag.put("Players", playersTag);
        return tag;
    }
}