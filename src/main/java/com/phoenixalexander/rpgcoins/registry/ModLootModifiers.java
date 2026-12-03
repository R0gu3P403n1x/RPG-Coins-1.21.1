package com.phoenixalexander.rpgcoins.registry;

import com.mojang.serialization.MapCodec;
import com.phoenixalexander.rpgcoins.RPGCoins;
import com.phoenixalexander.rpgcoins.loot.AddCoinsLootModifier;
import com.phoenixalexander.rpgcoins.loot.SchematicLootModifier;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

public final class ModLootModifiers {
    private ModLootModifiers() {}

    public static final DeferredRegister<MapCodec<? extends IGlobalLootModifier>> LOOT_MODIFIERS =
            DeferredRegister.create(NeoForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS, RPGCoins.MODID);

    public static final DeferredHolder<MapCodec<? extends IGlobalLootModifier>, MapCodec<AddCoinsLootModifier>> ADD_COINS =
            LOOT_MODIFIERS.register("add_coins", () -> AddCoinsLootModifier.CODEC);

    public static final DeferredHolder<MapCodec<? extends IGlobalLootModifier>, MapCodec<SchematicLootModifier>> ADD_SCHEMATIC =
            LOOT_MODIFIERS.register("add_schematic", () -> SchematicLootModifier.CODEC);
}