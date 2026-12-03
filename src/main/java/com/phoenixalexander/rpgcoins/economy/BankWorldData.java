package com.phoenixalexander.rpgcoins.economy;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;
import org.jetbrains.annotations.NotNull;

import java.util.HashSet;
import java.util.Set;

public class BankWorldData extends SavedData {
    private static final String DATA_NAME = "rpgcoins_village_banks";
    private final Set<Long> evaluatedVillageChunks = new HashSet<>();

    public static BankWorldData get(ServerLevel level) {
        ServerLevel overworld = level.getServer().overworld();
        return overworld.getDataStorage().computeIfAbsent(
                new Factory<>(BankWorldData::new, BankWorldData::load),
                DATA_NAME
        );
    }

    public boolean hasEvaluatedVillage(long villageKey) {
        return evaluatedVillageChunks.contains(villageKey);
    }

    public void markVillageEvaluated(long villageKey) {
        if (evaluatedVillageChunks.add(villageKey)) {
            setDirty();
        }
    }

    @Override
    public @NotNull CompoundTag save(@NotNull CompoundTag tag, @NotNull HolderLookup.Provider registries) {
        long[] arr = evaluatedVillageChunks.stream().mapToLong(Long::longValue).toArray();
        tag.putLongArray("EvaluatedVillages", arr);
        return tag;
    }

    public static BankWorldData load(CompoundTag tag, HolderLookup.Provider registries) {
        BankWorldData data = new BankWorldData();
        if (tag.contains("EvaluatedVillages")) {
            for (long key : tag.getLongArray("EvaluatedVillages")) {
                data.evaluatedVillageChunks.add(key);
            }
        }
        return data;
    }
}