package com.phoenixalexander.rpgcoins.loot;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.phoenixalexander.rpgcoins.metallurgy.CoinTier;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.common.loot.LootModifier;
import org.jetbrains.annotations.NotNull;

public class AddCoinsLootModifier extends LootModifier {
    public static final MapCodec<AddCoinsLootModifier> CODEC = RecordCodecBuilder.mapCodec(inst ->
            LootModifier.codecStart(inst).apply(inst, AddCoinsLootModifier::new)
    );

    public static final double REPLACEMENT_CHANCE = 0.80;

    public AddCoinsLootModifier(LootItemCondition[] conditionsIn) {
        super(conditionsIn);
    }

    @Override
    public @NotNull MapCodec<? extends IGlobalLootModifier> codec() {
        return CODEC;
    }

    @Override
    protected @NotNull ObjectArrayList<ItemStack> doApply(
            @NotNull ObjectArrayList<ItemStack> generatedLoot,
            @NotNull LootContext context) {
        RandomSource random = context.getRandom();
        ObjectArrayList<ItemStack> updatedLoot = new ObjectArrayList<>();

        for (ItemStack stack : generatedLoot) {
            if (stack.isEmpty() || !isTargetGem(stack.getItem())) {
                updatedLoot.add(stack);
                continue;
            }

            boolean isDiamond = stack.is(Items.DIAMOND);
            int count = stack.getCount();

            for (int i = 0; i < count; i++) {
                if (random.nextDouble() < REPLACEMENT_CHANCE) {
                    ItemStack coinDrop = rollWeightedCoinStack(random, isDiamond);
                    if (!coinDrop.isEmpty()) {
                        updatedLoot.add(coinDrop);
                    } else {
                        updatedLoot.add(new ItemStack(stack.getItem()));
                    }
                } else {
                    updatedLoot.add(new ItemStack(stack.getItem()));
                }
            }
        }

        return updatedLoot;
    }

    private static boolean isTargetGem(Item item) {
        return item == Items.EMERALD || item == Items.DIAMOND;
    }

    private static ItemStack rollWeightedCoinStack(RandomSource random, boolean diamondSource) {
        // Weighted toward lower/mid tiers in loot drops; diamonds nudge slightly higher than emeralds
        CoinTier selectedTier = diamondSource
                ? pickWeightedTier(random, new int[]{5, 15, 25, 25, 18, 9, 3, 0})
                : pickWeightedTier(random, new int[]{12, 25, 30, 20, 9, 3, 1, 0});

        Item coinItem = selectedTier.getItem();
        if (coinItem == null) {
            return ItemStack.EMPTY;
        }

        int maxStack = new ItemStack(coinItem).getMaxStackSize();
        int amount = switch (selectedTier) {
            case CC, SC -> 1 + random.nextInt(5);
            case GC, PC -> 1 + random.nextInt(3);
            case MC, EC, AC, OC -> 1;
        };

        return new ItemStack(coinItem, Math.min(amount, maxStack));
    }

    private static CoinTier pickWeightedTier(RandomSource random, int[] weights) {
        CoinTier[] tiers = CoinTier.values();
        int totalWeight = 0;
        for (int w : weights) {
            totalWeight += Math.max(0, w);
        }
        if (totalWeight <= 0) {
            return CoinTier.GC;
        }

        int roll = random.nextInt(totalWeight);
        int running = 0;
        for (int i = 0; i < tiers.length && i < weights.length; i++) {
            running += Math.max(0, weights[i]);
            if (roll < running) {
                return tiers[i];
            }
        }
        return CoinTier.GC;
    }
}