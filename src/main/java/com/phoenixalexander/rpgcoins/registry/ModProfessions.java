package com.phoenixalexander.rpgcoins.registry;

import com.google.common.collect.ImmutableSet;
import com.phoenixalexander.rpgcoins.RPGCoins;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.Set;

public final class ModProfessions {
    private ModProfessions() {}

    public static final DeferredRegister<PoiType> POI_TYPES =
            DeferredRegister.create(Registries.POINT_OF_INTEREST_TYPE, RPGCoins.MODID);

    public static final DeferredRegister<VillagerProfession> PROFESSIONS =
            DeferredRegister.create(Registries.VILLAGER_PROFESSION, RPGCoins.MODID);

    public static final DeferredHolder<PoiType, PoiType> BANKER_POI = POI_TYPES.register("banker_poi",
            () -> new PoiType(getAllStates(ModBlocks.CURRENCY_EXCHANGE.get()), 1, 1));

    public static final DeferredHolder<VillagerProfession, VillagerProfession> BANKER = PROFESSIONS.register("banker",
            () -> new VillagerProfession(
                    "banker",
                    holder -> holder.is(BANKER_POI.getKey()),
                    holder -> holder.is(BANKER_POI.getKey()),
                    ImmutableSet.of(),
                    ImmutableSet.of(),
                    SoundEvents.VILLAGER_WORK_LIBRARIAN
            ));

    private static Set<BlockState> getAllStates(net.minecraft.world.level.block.Block block) {
        return ImmutableSet.copyOf(block.getStateDefinition().getPossibleStates());
    }

    public static Component getBankerTitle(int level) {
        return Component.translatable("profession.rpgcoins.banker.level." + Math.max(1, Math.min(5, level)));
    }
}