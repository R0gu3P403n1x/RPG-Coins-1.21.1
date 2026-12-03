package com.phoenixalexander.rpgcoins.metallurgy;

import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;

public final class SmeltingRules {
    private SmeltingRules() {}

    public static boolean requiresBlastFurnaceOrBetter(MetalType metal) {
        return metal == MetalType.PLATINUM
                || metal == MetalType.ADAMANTINE
                || metal == MetalType.ORICHALCUM_ALLOY
                || metal.getSmeltingTier() == MetalType.SmeltingTier.BLAST_FURNACE;
    }

    public static boolean requiresNetherTier(MetalType metal) {
        return metal == MetalType.MITHRIL
                || metal.getSmeltingTier() == MetalType.SmeltingTier.NETHER_TIER;
    }

    public static boolean canSmeltDustToNugget(DustItem dust) {
        return false;
    }

    public static RecipeType<?> getDustToIngotRecipeType(DustItem dust) {
        if (dust.isAlloyDust()) {
            return RecipeType.BLASTING;
        }
        return switch (dust.getMetalType().getSmeltingTier()) {
            case FURNACE -> RecipeType.SMELTING;
            case NETHER_TIER, BLAST_FURNACE -> RecipeType.BLASTING;
        };
    }

    public static RecipeSerializer<?> getDustToIngotSerializer(DustItem dust) {
        if (dust.isAlloyDust()) {
            return RecipeSerializer.BLASTING_RECIPE;
        }
        return switch (dust.getMetalType().getSmeltingTier()) {
            case FURNACE -> RecipeSerializer.SMELTING_RECIPE;
            case NETHER_TIER, BLAST_FURNACE -> RecipeSerializer.BLASTING_RECIPE;
        };
    }

    public static boolean canSmeltDustDirectlyToIngot(DustItem dust) {
        return dust != null;
    }
}