package com.phoenixalexander.rpgcoins.metallurgy;

public final class AlloyLogic {
    public static final int ADAMANTINE_DUST_PER_ALLOY = 5;
    public static final int MITHRIL_DUST_PER_ALLOY = 4;
    public static final int ALLOY_DUST_OUTPUT_COUNT = 1;
    public static final int NUGGETS_PER_INGOT = 9;
    public static final int DUSTS_PER_NUGGET = 1;
    public static final int DUSTS_PER_INGOT = 1;

    private AlloyLogic() {}

    public static boolean canCraftOrichalcumAlloyDust(int adamantineDustCount, int mithrilDustCount) {
        return adamantineDustCount >= ADAMANTINE_DUST_PER_ALLOY
                && mithrilDustCount >= MITHRIL_DUST_PER_ALLOY;
    }

    public static int maxAlloyDustCrafts(int adamantineDustCount, int mithrilDustCount) {
        int fromAdamantine = adamantineDustCount / ADAMANTINE_DUST_PER_ALLOY;
        int fromMithril = mithrilDustCount / MITHRIL_DUST_PER_ALLOY;
        return Math.max(0, Math.min(fromAdamantine, fromMithril));
    }

    public static int nuggetsFromIngots(int ingotCount) {
        return Math.max(0, ingotCount) * NUGGETS_PER_INGOT;
    }

    public static int dustFromNuggets(int nuggetCount) {
        return Math.max(0, nuggetCount) * DUSTS_PER_NUGGET;
    }

    public static int ingotsFromDust(int dustCount) {
        return Math.max(0, dustCount) * DUSTS_PER_INGOT;
    }
}