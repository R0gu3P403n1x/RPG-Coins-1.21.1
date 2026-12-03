package com.phoenixalexander.rpgcoins;

import com.phoenixalexander.rpgcoins.client.StrataOreBakedModel;
import com.phoenixalexander.rpgcoins.client.TintHandlers;
import com.phoenixalexander.rpgcoins.economy.BankerQuest;
import com.phoenixalexander.rpgcoins.metallurgy.CoinTier;
import com.phoenixalexander.rpgcoins.metallurgy.MetalType;
import com.phoenixalexander.rpgcoins.metallurgy.OreType;
import com.phoenixalexander.rpgcoins.network.BankerActionPayload;
import com.phoenixalexander.rpgcoins.network.OpenBankerDialoguePayload;
import com.phoenixalexander.rpgcoins.registry.ModBlocks;
import com.phoenixalexander.rpgcoins.registry.ModItems;
import com.phoenixalexander.rpgcoins.registry.ModMenus;
import com.phoenixalexander.rpgcoins.screen.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.BlockModelShaper;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.LinkedHashMap;
import java.util.Map;

@EventBusSubscriber(modid = RPGCoins.MODID, value = Dist.CLIENT)
public class RPGCoinsClient {
    private static int activeBankerEntityId = -1;
    private static BankerQuest activeDialogueQuest = null;

    public RPGCoinsClient(ModContainer container) {
        container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
    }

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            OpenBankerDialoguePayload.setClientOpenHandler((entityId, view) -> {
                Minecraft mc = Minecraft.getInstance();
                if (mc.level == null) {
                    return;
                }
                Entity ent = mc.level.getEntity(entityId);
                if (ent instanceof Villager banker) {
                    activeBankerEntityId = entityId;
                    activeDialogueQuest = view.quest();
                    mc.setScreen(new BankerDialogueScreen(banker, view));
                }
            });

            BankerDialogueScreen.setClientActionHandler(action -> {
                if (activeBankerEntityId < 0) {
                    return;
                }
                int questOrd = activeDialogueQuest != null ? activeDialogueQuest.ordinal() : -1;
                PacketDistributor.sendToServer(new BankerActionPayload(activeBankerEntityId, action.ordinal(), questOrd));
            });

            RPGCoins.LOGGER.info("Initialized {} client setup", RPGCoins.MODID);
        });
    }

    @SubscribeEvent
    public static void onRegisterMenuScreens(RegisterMenuScreensEvent event) {
        event.register(ModMenus.CURRENCY_EXCHANGE_MENU.get(), CurrencyExchangeScreen::new);
        event.register(ModMenus.COIN_MINT_MENU.get(), CoinMintScreen::new);
        event.register(ModMenus.SAFE_DEPOSIT_MENU.get(), SafeDepositScreen::new);
        event.register(ModMenus.COIN_POUCH_MENU.get(), CoinPouchScreen::new);
        event.register(ModMenus.POUCH_EXCHANGE_MENU.get(), PouchExchangeScreen::new);
        event.register(ModMenus.SCHEMATIC_MENU.get(), SchematicScreen::new);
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
    public static void onRegisterAdditionalModels(ModelEvent.RegisterAdditional event) {
        getSubfolderItemModels().values().forEach(event::register);
    }

    @SubscribeEvent
    public static void onModifyBakingResult(ModelEvent.ModifyBakingResult event) {
        Map<ModelResourceLocation, BakedModel> models = event.getModels();

        getSubfolderItemModels().forEach((itemId, subfolderMrl) -> {
            ModelResourceLocation inventoryMrl = ModelResourceLocation.inventory(itemId);
            BakedModel subfolderModel = models.get(subfolderMrl);
            if (subfolderModel != null) {
                models.put(inventoryMrl, subfolderModel);
            }
        });

        for (OreType ore : OreType.values()) {
            Block oreBlock = ModBlocks.ORES.get(ore).get();
            for (BlockState state : oreBlock.getStateDefinition().getPossibleStates()) {
                ModelResourceLocation mrl = BlockModelShaper.stateToModelLocation(state);
                BakedModel existing = models.get(mrl);
                if (existing != null && !(existing instanceof StrataOreBakedModel)) {
                    models.put(mrl, new StrataOreBakedModel(existing));
                }
            }
        }
    }

    private static Map<ResourceLocation, ModelResourceLocation> getSubfolderItemModels() {
        Map<ResourceLocation, ModelResourceLocation> map = new LinkedHashMap<>();

        // coins/
        for (CoinTier tier : CoinTier.values()) {
            addItemSubfolder(map, ModItems.COINS.get(tier).get(), "coins");
        }
        addItemSubfolder(map, ModItems.WOODEN_NICKEL.get(), "coins");

        // machines/
        ModItems.MINTING_PLATES.values().forEach(plate -> addItemSubfolder(map, plate.get(), "machines"));
        addItemSubfolder(map, ModItems.STAR_FORGE.get(), "machines");
        addItemSubfolder(map, ModItems.CURRENCY_EXCHANGE_ITEM.get(), "machines");
        addItemSubfolder(map, ModItems.COIN_MINT_ITEM.get(), "machines");

        // metallurgy/
        for (MetalType metal : MetalType.values()) {
            addItemSubfolder(map, ModItems.INGOTS.get(metal).get(), "metallurgy");
            addItemSubfolder(map, ModItems.NUGGETS.get(metal).get(), "metallurgy");
            addItemSubfolder(map, ModItems.DUSTS.get(metal).get(), "metallurgy");
            addItemSubfolder(map, ModBlocks.METAL_BLOCKS.get(metal).get().asItem(), "metallurgy");
        }
        for (OreType ore : OreType.values()) {
            addItemSubfolder(map, ModBlocks.ORES.get(ore).get().asItem(), "metallurgy");
        }

        return map;
    }

    private static void addItemSubfolder(Map<ResourceLocation, ModelResourceLocation> map, Item item, String folder) {
        ResourceLocation id = BuiltInRegistries.ITEM.getKey(item);
        ResourceLocation modelPath = ResourceLocation.fromNamespaceAndPath(
                id.getNamespace(), "item/" + folder + "/" + id.getPath());
        map.put(id, ModelResourceLocation.standalone(modelPath));
    }
}