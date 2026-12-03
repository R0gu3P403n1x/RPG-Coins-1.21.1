package com.phoenixalexander.rpgcoins;

import com.mojang.logging.LogUtils;
import com.phoenixalexander.rpgcoins.RPGCoinsConfig;
import com.phoenixalexander.rpgcoins.registry.ModBlockEntities;
import com.phoenixalexander.rpgcoins.registry.ModBlocks;
import com.phoenixalexander.rpgcoins.registry.ModDataComponents;
import com.phoenixalexander.rpgcoins.registry.ModItems;
import com.phoenixalexander.rpgcoins.registry.ModLootModifiers;
import com.phoenixalexander.rpgcoins.registry.ModMenus;
import com.phoenixalexander.rpgcoins.registry.ModProfessions;
import com.phoenixalexander.rpgcoins.registry.ModRecipes;
import com.phoenixalexander.rpgcoins.registry.ModTags;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import org.slf4j.Logger;

@Mod(RPGCoins.MODID)
public class RPGCoins {
    public static final String MODID = "rpgcoins";
    public static final Logger LOGGER = LogUtils.getLogger();

    public RPGCoins(IEventBus modEventBus, ModContainer modContainer) {
        ModTags.init();
        ModDataComponents.DATA_COMPONENTS.register(modEventBus);
        ModBlocks.BLOCKS.register(modEventBus);
        ModItems.ITEMS.register(modEventBus);
        ModItems.CREATIVE_MODE_TABS.register(modEventBus);
        ModBlockEntities.BLOCK_ENTITIES.register(modEventBus);
        ModMenus.MENUS.register(modEventBus);
        ModProfessions.POI_TYPES.register(modEventBus);
        ModProfessions.PROFESSIONS.register(modEventBus);
        ModRecipes.RECIPE_SERIALIZERS.register(modEventBus);
        ModRecipes.RECIPE_TYPES.register(modEventBus);
        ModLootModifiers.LOOT_MODIFIERS.register(modEventBus);

        modContainer.registerConfig(ModConfig.Type.COMMON, RPGCoinsConfig.COMMON_SPEC);

        modEventBus.addListener(this::commonSetup);
    }

    private void commonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> LOGGER.info("Initialized {} common setup", MODID));
    }
}