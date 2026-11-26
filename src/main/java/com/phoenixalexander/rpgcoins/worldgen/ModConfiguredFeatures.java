package com.phoenixalexander.rpgcoins.worldgen;

import com.phoenixalexander.rpgcoins.RPGCoins;
import com.phoenixalexander.rpgcoins.metallurgy.OreType;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;

import java.util.EnumMap;
import java.util.Map;

public final class ModConfiguredFeatures {
    private ModConfiguredFeatures() {}

    public static final Map<OreType, ResourceKey<ConfiguredFeature<?, ?>>> ORE_CONFIGURED_FEATURES =
            new EnumMap<>(OreType.class);

    static {
        for (OreType ore : OreType.values()) {
            ORE_CONFIGURED_FEATURES.put(ore, createKey(ore.getId() + "_ore"));
        }
    }

    public static ResourceKey<ConfiguredFeature<?, ?>> createKey(String name) {
        return ResourceKey.create(
                Registries.CONFIGURED_FEATURE,
                ResourceLocation.fromNamespaceAndPath(RPGCoins.MODID, name)
        );
    }
}