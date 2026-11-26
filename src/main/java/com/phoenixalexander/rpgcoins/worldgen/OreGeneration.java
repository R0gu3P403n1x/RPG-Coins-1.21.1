package com.phoenixalexander.rpgcoins.worldgen;

import com.phoenixalexander.rpgcoins.metallurgy.OreType;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;

public final class OreGeneration {
    private OreGeneration() {}

    public static boolean generatesNaturally(OreType ore) {
        return ore != null;
    }

    public static OreType.DimensionAffinity getTargetDimension(OreType ore) {
        return ore.getDimensionAffinity();
    }

    public static ResourceKey<ConfiguredFeature<?, ?>> getConfiguredFeatureKey(OreType ore) {
        return ModConfiguredFeatures.ORE_CONFIGURED_FEATURES.get(ore);
    }

    public static ResourceKey<PlacedFeature> getPlacedFeatureKey(OreType ore) {
        return ModPlacedFeatures.ORE_PLACED_FEATURES.get(ore);
    }
}