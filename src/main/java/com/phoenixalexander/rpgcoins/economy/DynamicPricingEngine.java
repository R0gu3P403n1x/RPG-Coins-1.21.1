package com.phoenixalexander.rpgcoins.economy;

import com.phoenixalexander.rpgcoins.metallurgy.CoinTier;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TieredItem;
import org.jetbrains.annotations.Nullable;

import java.util.Map;

public final class DynamicPricingEngine {
    private DynamicPricingEngine() {}

    public record PricingContext(
            boolean hasMintingValue,
            boolean hasCoinRecipe,
            boolean isPlantableSeedOrSapling,
            double expectedYieldGc,
            double seedDiscountFactor,
            int recipeDepth,
            double renewabilityFactor,
            boolean inLootTables,
            @Nullable DimensionDifficulty dimensionDifficulty
    ) {
        public double clampedSeedDiscount() {
            return Math.max(0.1, Math.min(0.3, seedDiscountFactor));
        }
    }

    public static PricingCategory classify(ItemStack stack) {
        Item item = stack.getItem();
        ResourceLocation key = BuiltInRegistries.ITEM.getKey(item);
        String path = key != null ? key.getPath() : "";

        if (path.contains("seed") || path.contains("sapling") || path.contains("bulb") || path.contains("acorn")) {
            return PricingCategory.SEED_OR_SAPLING;
        }
        if (stack.has(DataComponents.FOOD)) {
            return PricingCategory.FOOD;
        }
        if (item instanceof ArmorItem) {
            return PricingCategory.ARMOR;
        }
        if (item instanceof TieredItem) {
            return path.contains("sword") || path.contains("axe") || path.contains("bow") || path.contains("dagger") || path.contains("spear")
                    ? PricingCategory.WEAPON
                    : PricingCategory.TOOL;
        }
        if (item instanceof BlockItem blockItem) {
            String blockPath = BuiltInRegistries.BLOCK.getKey(blockItem.getBlock()).getPath();
            if (blockPath.contains("banner") || blockPath.contains("carpet") || blockPath.contains("flower") || blockPath.contains("pot")) {
                return PricingCategory.DECORATIVE;
            }
            return PricingCategory.BLOCK;
        }
        if (path.contains("shard") || path.contains("essence") || path.contains("dust") || path.contains("reagent")) {
            return PricingCategory.REAGENT;
        }
        if (path.contains("scroll") || path.contains("wand") || path.contains("tome") || path.contains("amulet") || path.contains("ring")) {
            return PricingCategory.MAGICAL_ITEM;
        }
        if (path.contains("key") || path.contains("eye") || path.contains("heart") || path.contains("relic")) {
            return PricingCategory.PROGRESSION_ITEM;
        }
        return PricingCategory.MATERIAL;
    }

    public static double calculateGcValue(ItemStack stack, PricingContext context) {
        if (stack.isEmpty()) {
            return 0.0;
        }

        PricingCategory category = classify(stack);
        double value;

        if (category == PricingCategory.SEED_OR_SAPLING && context.isPlantableSeedOrSapling()) {
            value = context.expectedYieldGc() * context.clampedSeedDiscount();
        } else {
            value = category.getBaseGc();
        }

        Rarity rarity = stack.getRarity();
        double rarityMultiplier = switch (rarity) {
            case COMMON -> 1.0;
            case UNCOMMON -> 1.25;
            case RARE -> 1.6;
            case EPIC -> 2.2;
        };
        value *= rarityMultiplier;

        double depthBonus = 1.0 + Math.max(0, context.recipeDepth()) * 0.1;
        value *= depthBonus;

        double renewability = Math.max(0.25, Math.min(1.5, context.renewabilityFactor()));
        value *= renewability;

        int maxDamage = stack.getMaxDamage();
        if (maxDamage > 0 && (category == PricingCategory.TOOL || category == PricingCategory.WEAPON || category == PricingCategory.ARMOR)) {
            value *= (1.0 + Math.min(1.5, maxDamage / 2000.0));
        }

        if (context.inLootTables()) {
            value *= 1.1;
        }

        boolean eligibleForDimensionMultiplier = !context.hasMintingValue()
                && !context.hasCoinRecipe()
                && context.dimensionDifficulty() != null;
        if (eligibleForDimensionMultiplier) {
            value *= context.dimensionDifficulty().toMultiplier();
        }

        double clamped = Math.max(category.getMinGc(), Math.min(category.getMaxGc() * 4.0, value));
        return Math.round(clamped * 100.0) / 100.0;
    }

    public static Map<CoinTier, Integer> gcToVillagerCoins(double gcValue) {
        long ccAmount = Math.max(1L, Math.round(gcValue * CoinTier.GC.getCcValue()));
        return ChangeCalculator.breakdownLowestDenominations(ccAmount, false);
    }
}