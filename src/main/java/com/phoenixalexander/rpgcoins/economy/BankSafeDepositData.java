package com.phoenixalexander.rpgcoins.economy;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class BankSafeDepositData extends SavedData {
    public static final int VAULT_SLOTS = 18;
    private static final String DATA_NAME = "rpgcoins_safe_deposits";

    private final Map<UUID, ItemStackHandler> vaults = new HashMap<>();

    public static BankSafeDepositData get(ServerLevel level) {
        ServerLevel overworld = level.getServer().overworld();
        return overworld.getDataStorage().computeIfAbsent(
                new Factory<>(BankSafeDepositData::new, BankSafeDepositData::load),
                DATA_NAME
        );
    }

    public ItemStackHandler getVault(UUID playerUuid) {
        return vaults.computeIfAbsent(playerUuid, id -> createHandler());
    }

    private ItemStackHandler createHandler() {
        return new ItemStackHandler(VAULT_SLOTS) {
            @Override
            protected void onContentsChanged(int slot) {
                setDirty();
            }
        };
    }

    @Override
    public @NotNull CompoundTag save(@NotNull CompoundTag tag, @NotNull HolderLookup.Provider registries) {
        CompoundTag playersTag = new CompoundTag();
        for (Map.Entry<UUID, ItemStackHandler> entry : vaults.entrySet()) {
            playersTag.put(entry.getKey().toString(), entry.getValue().serializeNBT(registries));
        }
        tag.put("Vaults", playersTag);
        return tag;
    }

    public static BankSafeDepositData load(CompoundTag tag, HolderLookup.Provider registries) {
        BankSafeDepositData data = new BankSafeDepositData();
        if (tag.contains("Vaults")) {
            CompoundTag playersTag = tag.getCompound("Vaults");
            for (String key : playersTag.getAllKeys()) {
                try {
                    UUID uuid = UUID.fromString(key);
                    ItemStackHandler handler = data.createHandler();
                    handler.deserializeNBT(registries, playersTag.getCompound(key));
                    data.vaults.put(uuid, handler);
                } catch (IllegalArgumentException ignored) {
                }
            }
        }
        return data;
    }
}