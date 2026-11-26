package com.phoenixalexander.rpgcoins.metallurgy;

import net.minecraft.world.item.Item;

public class DustItem extends Item {
    private final MetalType metalType;
    private final boolean alloyDust;

    public DustItem(MetalType metalType, boolean alloyDust, Properties properties) {
        super(properties);
        this.metalType = metalType;
        this.alloyDust = alloyDust;
    }

    public MetalType getMetalType() {
        return metalType;
    }

    public boolean isAlloyDust() {
        return alloyDust;
    }
}