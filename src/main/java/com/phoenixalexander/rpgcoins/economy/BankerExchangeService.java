package com.phoenixalexander.rpgcoins.economy;

import com.phoenixalexander.rpgcoins.RPGCoinsConfig;
import com.phoenixalexander.rpgcoins.metallurgy.CoinTier;
import net.minecraft.world.item.ItemStack;

import java.util.List;
import java.util.Map;

public final class BankerExchangeService {
    public static final int MASTER_LEVEL = 5;

    private BankerExchangeService() {}

    public static double getBankerUpwardCommission() {
        return RPGCoinsConfig.BANKER_COMMISSION_RATE.get();
    }

    public static int maxUnlockedTierOrdinal(int villagerLevel) {
        return switch (Math.max(1, Math.min(MASTER_LEVEL, villagerLevel))) {
            case 1 -> CoinTier.SC.ordinal();
            case 2 -> CoinTier.GC.ordinal();
            case 3 -> CoinTier.PC.ordinal();
            case 4 -> CoinTier.AC.ordinal();
            default -> CoinTier.OC.ordinal();
        };
    }

    public static boolean canExchangeDownward(CoinTier sourceTier, int villagerLevel) {
        if (!RPGCoinsConfig.ENABLE_BANKER.get() || sourceTier == null || sourceTier.nextLower() == null) {
            return false;
        }
        if (sourceTier == CoinTier.OC) {
            return villagerLevel >= MASTER_LEVEL;
        }
        return sourceTier.ordinal() <= maxUnlockedTierOrdinal(villagerLevel);
    }

    public static boolean canExchangeUpward(CoinTier sourceTier, int villagerLevel) {
        if (!RPGCoinsConfig.ENABLE_BANKER.get() || sourceTier == null || !sourceTier.canExchangeUpward()) {
            return false;
        }
        CoinTier targetTier = sourceTier.nextHigher();
        if (targetTier == null || targetTier == CoinTier.OC) {
            return false;
        }
        return targetTier.ordinal() <= maxUnlockedTierOrdinal(villagerLevel);
    }

    public static int getUpwardInputCost(CoinTier sourceTier) {
        CoinTier targetTier = sourceTier.nextHigher();
        if (targetTier == null || !sourceTier.canExchangeUpward()) {
            return -1;
        }
        long baseRatio = targetTier.getCcValue() / sourceTier.getCcValue();
        long costWithCommission = (long) Math.ceil(baseRatio * (1.0 + getBankerUpwardCommission()));
        return (int) Math.min(Integer.MAX_VALUE, costWithCommission);
    }

    public static List<ItemStack> exchangeDownward(CoinTier sourceTier, int inputCount, int villagerLevel) {
        if (!canExchangeDownward(sourceTier, villagerLevel) || inputCount <= 0) {
            return List.of();
        }
        long totalCc = sourceTier.getCcValue() * (long) inputCount;
        boolean includePrestige = sourceTier == CoinTier.OC && villagerLevel >= MASTER_LEVEL;
        Map<CoinTier, Integer> breakdown = ChangeCalculator.breakdownLowestDenominations(totalCc, includePrestige);
        return ChangeCalculator.toItemStacks(breakdown);
    }
}