package com.phoenixalexander.rpgcoins.metallurgy;

public enum MetalType {
    COPPER("copper", 0xFFC87544, SmeltingTier.FURNACE, true, false),
    SILVER("silver", 0xFFD8DEE9, SmeltingTier.FURNACE, true, false),
    GOLD("gold", 0xFFFAD02C, SmeltingTier.FURNACE, true, false),
    PLATINUM("platinum", 0xFFE5E4E2, SmeltingTier.BLAST_FURNACE, true, false),
    MITHRIL("mithril", 0xFF7FD8FF, SmeltingTier.NETHER_TIER, true, false),
    ADAMANTINE("adamantine", 0xFF6B425E, SmeltingTier.BLAST_FURNACE, true, false),
    VERIDIUM_ALLOY("veridium_alloy", 0xFF17DD62, SmeltingTier.BLAST_FURNACE, false, true),
    ORICHALCUM_ALLOY("orichalcum_alloy", 0xFF2E6B3E, SmeltingTier.BLAST_FURNACE, false, true);

    private final String id;
    private final int tintColor;
    private final SmeltingTier smeltingTier;
    private final boolean hasNaturalOre;
    private final boolean alloyOnly;

    MetalType(String id, int tintColor, SmeltingTier smeltingTier, boolean hasNaturalOre, boolean alloyOnly) {
        this.id = id;
        this.tintColor = tintColor;
        this.smeltingTier = smeltingTier;
        this.hasNaturalOre = hasNaturalOre;
        this.alloyOnly = alloyOnly;
    }

    public String getId() {
        return id;
    }

    public int getTintColor() {
        return tintColor;
    }

    public SmeltingTier getSmeltingTier() {
        return smeltingTier;
    }

    public boolean hasNaturalOre() {
        return hasNaturalOre;
    }

    public boolean isAlloyOnly() {
        return alloyOnly;
    }

    public enum SmeltingTier {
        FURNACE,
        NETHER_TIER,
        BLAST_FURNACE
    }
}