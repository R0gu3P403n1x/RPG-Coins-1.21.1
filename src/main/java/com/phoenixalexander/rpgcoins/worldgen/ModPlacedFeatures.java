package com.phoenixalexander.rpgcoins.worldgen;

import com.phoenixalexander.rpgcoins.RPGCoins;
import com.phoenixalexander.rpgcoins.metallurgy.OreType;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;

import java.util.EnumMap;
import java.util.Map;

public final class ModPlacedFeatures {
    private ModPlacedFeatures() {}

    public static final Map<OreType, ResourceKey<PlacedFeature>> ORE_PLACED_FEATURES =
            new EnumMap<>(OreType.class);

    static {
        for (OreType ore : OreType.values()) {
            ORE_PLACED_FEATURES.put(ore, createKey(ore.getId() + "_ore"));
        }
    }

    public static ResourceKey<PlacedFeature> createKey(String name) {
        return ResourceKey.create(
                Registries.PLACED_FEATURE,
                ResourceLocation.fromNamespaceAndPath(RPGCoins.MODID, name)
        );
    }
}