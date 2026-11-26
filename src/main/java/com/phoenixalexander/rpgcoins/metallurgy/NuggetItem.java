package com.phoenixalexander.rpgcoins.metallurgy;

import net.minecraft.world.item.Item;

public class NuggetItem extends Item {
    private final MetalType metalType;

    public NuggetItem(MetalType metalType, Properties properties) {
        super(properties);
        this.metalType = metalType;
    }

    public MetalType getMetalType() {
        return metalType;
    }
}