package com.phoenixalexander.rpgcoins.economy;

public enum PricingCategory {
    FOOD(2.0, 1.0, 6.0),
    TOOL(8.0, 4.0, 24.0),
    WEAPON(10.0, 5.0, 30.0),
    ARMOR(10.0, 5.0, 35.0),
    REAGENT(5.0, 2.0, 20.0),
    MATERIAL(4.0, 1.0, 18.0),
    BLOCK(3.0, 1.0, 14.0),
    DECORATIVE(1.5, 0.5, 5.0),
    PROGRESSION_ITEM(25.0, 10.0, 100.0),
    TRADE_GOOD(6.0, 2.0, 25.0),
    MAGICAL_ITEM(20.0, 8.0, 80.0),
    UTILITY_ITEM(7.0, 2.5, 24.0),
    JUNK(0.25, 0.1, 1.0),
    SEED_OR_SAPLING(2.0, 0.5, 12.0);

    private final double baseGc;
    private final double minGc;
    private final double maxGc;

    PricingCategory(double baseGc, double minGc, double maxGc) {
        this.baseGc = baseGc;
        this.minGc = minGc;
        this.maxGc = maxGc;
    }

    public double getBaseGc() {
        return baseGc;
    }

    public double getMinGc() {
        return minGc;
    }

    public double getMaxGc() {
        return maxGc;
    }
}