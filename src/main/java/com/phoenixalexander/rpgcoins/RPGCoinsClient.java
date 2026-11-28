package com.phoenixalexander.rpgcoins;

import com.phoenixalexander.rpgcoins.client.StrataOreBakedModel;
import com.phoenixalexander.rpgcoins.client.TintHandlers;
import com.phoenixalexander.rpgcoins.metallurgy.OreType;
import com.phoenixalexander.rpgcoins.registry.ModBlocks;
import com.phoenixalexander.rpgcoins.registry.ModMenus;
import com.phoenixalexander.rpgcoins.screen.CurrencyExchangeScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.BlockModelShaper;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;

import java.util.Map;

@EventBusSubscriber(modid = RPGCoins.MODID, value = Dist.CLIENT)
public class RPGCoinsClient {

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            RPGCoins.LOGGER.info("Initialized {} client setup", RPGCoins.MODID);
        });
    }

    @SubscribeEvent
    public static void onRegisterMenuScreens(RegisterMenuScreensEvent event) {
        event.register(ModMenus.CURRENCY_EXCHANGE_MENU.get(), CurrencyExchangeScreen::new);
    }

    @SubscribeEvent
    public static void onRegisterItemColors(RegisterColorHandlersEvent.Item event) {
        TintHandlers.registerItemColors(event);
    }

    @SubscribeEvent
    public static void onRegisterBlockColors(RegisterColorHandlersEvent.Block event) {
        TintHandlers.registerBlockColors(event);
    }

    @SubscribeEvent
    public static void onModifyBakingResult(ModelEvent.ModifyBakingResult event) {
        Map<ModelResourceLocation, BakedModel> models = event.getModels();
        for (OreType ore : OreType.values()) {
            Block oreBlock = ModBlocks.ORES.get(ore).get();
            for (BlockState state : oreBlock.getStateDefinition().getPossibleStates()) {
                ModelResourceLocation mrl = BlockModelShaper.stateToModelLocation(state);
                BakedModel existing = models.get(mrl);
                if (existing != null) {
                    models.put(mrl, new StrataOreBakedModel(existing));
                }
            }

            ResourceLocation blockKey = BuiltInRegistries.BLOCK.getKey(oreBlock);
            if (blockKey != null) {
                int wrappedItems = 0;
                for (Map.Entry<ModelResourceLocation, BakedModel> entry : models.entrySet()) {
                    ModelResourceLocation key = entry.getKey();
                    if (blockKey.equals(key.id()) && "inventory".equals(key.variant()) && entry.getValue() != null) {
                        BakedModel wrapped = new StrataOreBakedModel(entry.getValue());
                        entry.setValue(wrapped);
                        wrappedItems++;
                        RPGCoins.LOGGER.info(
                                "[DIAG] Wrapped inventory key={} originalClass={}",
                                key, entry.getValue().getClass().getName()
                        );
                    }
                }
                RPGCoins.LOGGER.info("Wrapped {} inventory model(s) for {}", wrappedItems, blockKey);
            }
        }
    }

    public static void logRuntimeItemModel(Block oreBlock) {
        BakedModel rendererModel = Minecraft.getInstance()
                .getItemRenderer()
                .getModel(new ItemStack(oreBlock.asItem()), null, null, 0);
        RPGCoins.LOGGER.info(
                "[DIAG] Runtime ItemRenderer model for {} is {} (isStrataOreBakedModel={})",
                BuiltInRegistries.BLOCK.getKey(oreBlock),
                rendererModel.getClass().getName(),
                rendererModel instanceof StrataOreBakedModel
        );
    }
}