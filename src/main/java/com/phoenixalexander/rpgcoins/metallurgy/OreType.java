package com.phoenixalexander.rpgcoins.metallurgy;

public enum OreType {
    SILVER("silver", MetalType.SILVER, DimensionAffinity.OVERWORLD),
    PLATINUM("platinum", MetalType.PLATINUM, DimensionAffinity.OVERWORLD),
    MITHRAL("mithral", MetalType.MITHRAL, DimensionAffinity.NETHER),
    ADAMANTINE("adamantine", MetalType.ADAMANTINE, DimensionAffinity.END);

    private final String id;
    private final MetalType metalType;
    private final DimensionAffinity dimensionAffinity;

    OreType(String id, MetalType metalType, DimensionAffinity dimensionAffinity) {
        this.id = id;
        this.metalType = metalType;
        this.dimensionAffinity = dimensionAffinity;
    }

    public String getId() {
        return id;
    }

    public MetalType getMetalType() {
        return metalType;
    }

    public DimensionAffinity getDimensionAffinity() {
        return dimensionAffinity;
    }

    public enum DimensionAffinity {
        OVERWORLD,
        NETHER,
        END
    }
}