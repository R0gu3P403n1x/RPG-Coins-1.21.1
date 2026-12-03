package com.phoenixalexander.rpgcoins;

import net.neoforged.neoforge.common.ModConfigSpec;

import java.util.List;

public final class RPGCoinsConfig {
    public static final ModConfigSpec COMMON_SPEC;

    public static final ModConfigSpec.BooleanValue ENABLE_COIN_TRADES;
    public static final ModConfigSpec.BooleanValue ENABLE_COIN_MINTS;
    public static final ModConfigSpec.BooleanValue ENABLE_BANKER;
    public static final ModConfigSpec.BooleanValue ENABLE_LOOT_COINS;
    public static final ModConfigSpec.BooleanValue ENABLE_METALLURGY_RECIPES;

    public static final ModConfigSpec.DoubleValue LOOT_REPLACEMENT_CHANCE;
    public static final ModConfigSpec.DoubleValue COMMISSION_RATE;
    public static final ModConfigSpec.DoubleValue BANKER_COMMISSION_RATE;

    public static final ModConfigSpec.ConfigValue<List<? extends String>> METALLURGY_OVERRIDE_MODS;
    public static final ModConfigSpec.BooleanValue INCLUDE_ORICHALCUM_ALLOY_IN_OVERRIDE;

    public static final ModConfigSpec.DoubleValue BANK_SPAWN_CHANCE;

    public static final ModConfigSpec.ConfigValue<List<? extends String>> QUEST_SKILL_CATEGORIES;
    public static final ModConfigSpec.DoubleValue QUEST_XP_MULTIPLIER;

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();

        builder.push("features");
        ENABLE_COIN_TRADES = builder
                .comment("Replace vanilla gem costs and payouts in villager and wandering trader offers with RPG Coins.")
                .translation("rpgcoins.configuration.coin_trades")
                .define("coin_trades", true);
        ENABLE_COIN_MINTS = builder
                .comment("Enable Coin Mint blocks for minting tiered coins.")
                .translation("rpgcoins.configuration.coin_mints")
                .define("coin_mints", true);
        ENABLE_BANKER = builder
                .comment("Enable Banker villager profession trades and currency exchange.")
                .translation("rpgcoins.configuration.banker")
                .define("banker", true);
        ENABLE_LOOT_COINS = builder
                .comment("Replace a percentage of vanilla gem and diamond chest loot drops with RPG Coins.")
                .translation("rpgcoins.configuration.loot_coins")
                .define("loot_coins", true);
        ENABLE_METALLURGY_RECIPES = builder
                .comment("Enable built-in RPG Coins metallurgy recipes (dust, nuggets, ingots, blocks) when no override mod is loaded.")
                .translation("rpgcoins.configuration.metallurgy_recipes")
                .define("metallurgy_recipes", true);
        builder.pop();

        builder.push("loot_settings");
        LOOT_REPLACEMENT_CHANCE = builder
                .comment("Probability (0.0 to 1.0) that a generated vanilla gem or diamond in loot is replaced with coins.")
                .translation("rpgcoins.configuration.replacement_chance")
                .defineInRange("replacement_chance", 0.80, 0.0, 1.0);
        builder.pop();

        builder.push("exchange_settings");
        COMMISSION_RATE = builder
                .comment("Upward conversion commission rate charged by the Currency Exchange block (default 6%).")
                .translation("rpgcoins.configuration.commission_rate")
                .defineInRange("commission_rate", 0.06, 0.0, 1.0);
        builder.pop();

        builder.push("banker_settings");
        BANKER_COMMISSION_RATE = builder
                .comment("Upward conversion commission rate charged by Banker villagers (default 3%).")
                .translation("rpgcoins.configuration.banker_commission_rate")
                .defineInRange("banker_commission_rate", 0.03, 0.0, 1.0);
        builder.pop();

        builder.push("metallurgy_settings");
        METALLURGY_OVERRIDE_MODS = builder
                .comment("Mod IDs that override standard RPG Coins metallurgy recipes when installed (e.g. \"overgeared\", \"basemetals\"). Append \":orichalcum_alloy\" to also override Orichalcum Alloy for that mod.")
                .translation("rpgcoins.configuration.override_mods")
                .defineListAllowEmpty("override_mods", List.of("overgeared", "basemetals"), () -> "", entry -> entry instanceof String s && !s.isBlank());
        INCLUDE_ORICHALCUM_ALLOY_IN_OVERRIDE = builder
                .comment("If checked, any loaded mod in override_mods will also disable RPG Coins's built-in Orichalcum Alloy recipes.")
                .translation("rpgcoins.configuration.include_orichalcum_alloy")
                .define("include_orichalcum_alloy", false);
        builder.pop();

        builder.push("bank_settings");
        BANK_SPAWN_CHANCE = builder
                .comment("Chance (0.0 to 1.0) that a newly generated village receives a Bank structure (default 1.0 for testing; set around 0.5 or lower for normal play).")
                .translation("rpgcoins.configuration.bank_spawn_chance")
                .defineInRange("bank_spawn_chance", 1.0, 0.0, 1.0);
        builder.pop();

        builder.push("quest_settings");
        QUEST_SKILL_CATEGORIES = builder
                .comment("Priority list of Pufferfish's Skills category IDs for Banker quest XP (first available category wins).")
                .translation("rpgcoins.configuration.quest_skill_categories")
                .defineListAllowEmpty(
                        "quest_skill_categories",
                        List.of(
                                "skill_tree_for_pufferfishs_skills:exploration",
                                "skill_tree_for_pufferfishs_skills:crafting",
                                "skill_tree_for_pufferfishs_skills:mining",
                                "skill_tree_for_pufferfishs_skills:building"
                        ),
                        () -> "",
                        entry -> entry instanceof String s && !s.isBlank()
                );
        QUEST_XP_MULTIPLIER = builder
                .comment("Multiplier applied to Banker quest XP formula (10 + tier^2 * 10) * multiplier.")
                .translation("rpgcoins.configuration.quest_xp_multiplier")
                .defineInRange("quest_xp_multiplier", 1.0, 0.01, 100.0);
        builder.pop();

        COMMON_SPEC = builder.build();
    }

    private RPGCoinsConfig() {}
}