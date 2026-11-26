package com.phoenixalexander.rpgcoins.economy;

import com.phoenixalexander.rpgcoins.metallurgy.CoinTier;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public final class ChangeCalculator {
    private ChangeCalculator() {}

    public static boolean isValidVillagerPayment(CoinTier tier) {
        return tier != null && tier.isAllowedInVillagerTrades() && !tier.isPrestigeOnly();
    }

    public static long toCcValue(Map<CoinTier, Integer> coins) {
        long total = 0L;
        for (Map.Entry<CoinTier, Integer> entry : coins.entrySet()) {
            if (entry.getKey() != null && entry.getValue() != null && entry.getValue() > 0) {
                total += entry.getKey().getCcValue() * entry.getValue();
            }
        }
        return total;
    }

    public static Map<CoinTier, Integer> breakdownLowestDenominations(long ccAmount, boolean includePrestige) {
        Map<CoinTier, Integer> result = new EnumMap<>(CoinTier.class);
        if (ccAmount <= 0L) {
            return result;
        }

        long remaining = ccAmount;
        CoinTier[] tiers = CoinTier.values();
        for (int i = tiers.length - 1; i >= 0; i--) {
            CoinTier tier = tiers[i];
            if (!includePrestige && tier.isPrestigeOnly()) {
                continue;
            }
            long unitValue = tier.getCcValue();
            if (unitValue > 0L && remaining >= unitValue) {
                int count = (int) Math.min(Integer.MAX_VALUE, remaining / unitValue);
                result.put(tier, count);
                remaining -= (long) count * unitValue;
            }
        }
        return result;
    }

    public static List<ItemStack> toItemStacks(Map<CoinTier, Integer> breakdown) {
        List<ItemStack> stacks = new ArrayList<>();
        for (CoinTier tier : CoinTier.values()) {
            int remaining = breakdown.getOrDefault(tier, 0);
            if (remaining <= 0) {
                continue;
            }
            int maxStack = new ItemStack(tier.getItem()).getMaxStackSize();
            while (remaining > 0) {
                int batch = Math.min(remaining, maxStack);
                stacks.add(new ItemStack(tier.getItem(), batch));
                remaining -= batch;
            }
        }
        return stacks;
    }

    public static List<ItemStack> calculateVillagerChange(Map<CoinTier, Integer> paidCoins, long costInCc) {
        for (CoinTier tier : paidCoins.keySet()) {
            if (!isValidVillagerPayment(tier)) {
                throw new IllegalArgumentException("Coin tier not accepted in normal villager trades: " + tier);
            }
        }
        long paidCc = toCcValue(paidCoins);
        if (paidCc < costInCc) {
            throw new IllegalArgumentException("Insufficient coin payment: paid " + paidCc + " CC, cost " + costInCc + " CC");
        }
        long changeCc = paidCc - costInCc;
        return toItemStacks(breakdownLowestDenominations(changeCc, false));
    }
}