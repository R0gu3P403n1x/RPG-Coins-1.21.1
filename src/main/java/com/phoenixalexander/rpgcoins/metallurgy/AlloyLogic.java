package com.phoenixalexander.rpgcoins.metallurgy;

public final class AlloyLogic {
    public static final int ADAMANTINE_DUST_PER_ALLOY = 5;
    public static final int MITHRAL_DUST_PER_ALLOY = 4;
    public static final int ALLOY_DUST_OUTPUT_COUNT = 1;
    public static final int NUGGETS_PER_INGOT = 9;
    public static final int DUSTS_PER_NUGGET = 1;

    private AlloyLogic() {}

    public static boolean canCraftOrichalcumAlloyDust(int adamantineDustCount, int mithralDustCount) {
        return adamantineDustCount >= ADAMANTINE_DUST_PER_ALLOY
                && mithralDustCount >= MITHRAL_DUST_PER_ALLOY;
    }

    public static int maxAlloyDustCrafts(int adamantineDustCount, int mithralDustCount) {
        int fromAdamantine = adamantineDustCount / ADAMANTINE_DUST_PER_ALLOY;
        int fromMithral = mithralDustCount / MITHRAL_DUST_PER_ALLOY;
        return Math.max(0, Math.min(fromAdamantine, fromMithral));
    }

    public static int nuggetsFromIngots(int ingotCount) {
        return Math.max(0, ingotCount) * NUGGETS_PER_INGOT;
    }

    public static int dustFromNuggets(int nuggetCount) {
        return Math.max(0, nuggetCount) * DUSTS_PER_NUGGET;
    }
}