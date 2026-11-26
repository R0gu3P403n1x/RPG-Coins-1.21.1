package com.phoenixalexander.rpgcoins.registry;

import com.phoenixalexander.rpgcoins.RPGCoins;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

public final class ModTags {
    private ModTags() {}

    public static void init() {
        // Forces static class initialization and tag key creation
    }

    public static final class Items {
        public static final TagKey<Item> COINS = modTag("coins");
        public static final TagKey<Item> VILLAGER_COINS = modTag("villager_coins");
        public static final TagKey<Item> PRESTIGE_COINS = modTag("prestige_coins");
        public static final TagKey<Item> COIN_MINT_BLOCKS = modTag("coin_mint_blocks");
        public static final TagKey<Item> DUSTS = commonTag("dusts");
        public static final TagKey<Item> ALLOY_DUSTS = modTag("alloy_dusts");
        public static final TagKey<Item> INGOTS = commonTag("ingots");
        public static final TagKey<Item> NUGGETS = commonTag("nuggets");
        public static final TagKey<Item> ORES = commonTag("ores");

        private static TagKey<Item> modTag(String path) {
            return TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath(RPGCoins.MODID, path));
        }

        private static TagKey<Item> commonTag(String path) {
            return TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("c", path));
        }
    }

    public static final class Blocks {
        public static final TagKey<Block> COIN_MINT_BLOCKS = modTag("coin_mint_blocks");
        public static final TagKey<Block> CURRENCY_EXCHANGE_BLOCKS = modTag("currency_exchange_blocks");
        public static final TagKey<Block> ORES = commonTag("ores");
        public static final TagKey<Block> STORAGE_BLOCKS = commonTag("storage_blocks");
        public static final TagKey<Block> MINEABLE_WITH_PICKAXE = BlockTags.MINEABLE_WITH_PICKAXE;
        public static final TagKey<Block> NEEDS_IRON_TOOL = BlockTags.NEEDS_IRON_TOOL;
        public static final TagKey<Block> NEEDS_DIAMOND_TOOL = BlockTags.NEEDS_DIAMOND_TOOL;

        private static TagKey<Block> modTag(String path) {
            return TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath(RPGCoins.MODID, path));
        }

        private static TagKey<Block> commonTag(String path) {
            return TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("c", path));
        }
    }
}