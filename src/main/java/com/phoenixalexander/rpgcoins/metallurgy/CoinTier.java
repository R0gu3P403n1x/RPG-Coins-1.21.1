package com.phoenixalexander.rpgcoins.metallurgy;

import net.minecraft.world.item.Item;
import org.jetbrains.annotations.Nullable;

import java.util.function.Supplier;

public enum CoinTier {
    CC("cc", "Copper Coin", 1, false, true),
    SC("sc", "Silver Coin", 10, false, true),
    GC("gc", "Gold Coin", 100, false, true),
    PC("pc", "Platinum Coin", 1_000, false, true),
    MC("mc", "Mithral Coin", 10_000, false, true),
    VC("vc", "Veridium Alloy Coin", 100_000, false, true),
    AC("ac", "Adamantine Coin", 1_000_000, false, true),
    OC("oc", "Orichalcum Alloy Coin", 10_000_000, true, false);

    private final String id;
    private final String displayName;
    private final long ccValue;
    private final boolean prestigeOnly;
    private final boolean allowedInVillagerTrades;
    private Supplier<? extends Item> itemSupplier;

    CoinTier(String id, String displayName, long ccValue, boolean prestigeOnly, boolean allowedInVillagerTrades) {
        this.id = id;
        this.displayName = displayName;
        this.ccValue = ccValue;
        this.prestigeOnly = prestigeOnly;
        this.allowedInVillagerTrades = allowedInVillagerTrades;
    }

    public String getId() {
        return id;
    }

    public String getDisplayName() {
        return displayName;
    }

    public long getCcValue() {
        return ccValue;
    }

    public boolean isPrestigeOnly() {
        return prestigeOnly;
    }

    public boolean isAllowedInVillagerTrades() {
        return allowedInVillagerTrades;
    }

    public void bindItem(Supplier<? extends Item> itemSupplier) {
        this.itemSupplier = itemSupplier;
    }

    public Item getItem() {
        return itemSupplier.get();
    }

    @Nullable
    public CoinTier nextHigher() {
        int nextOrdinal = this.ordinal() + 1;
        if (nextOrdinal >= values().length) {
            return null;
        }
        return values()[nextOrdinal];
    }

    public boolean canExchangeUpward() {
        return !prestigeOnly && nextHigher() != null && nextHigher() != OC;
    }

    @Nullable
    public CoinTier nextLower() {
        int prevOrdinal = this.ordinal() - 1;
        if (prevOrdinal < 0) {
            return null;
        }
        return values()[prevOrdinal];
    }

    @Nullable
    public static CoinTier fromItem(Item item) {
        for (CoinTier tier : values()) {
            if (tier.itemSupplier != null && tier.itemSupplier.get() == item) {
                return tier;
            }
        }
        return null;
    }
}