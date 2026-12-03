package com.phoenixalexander.rpgcoins.registry;

import com.mojang.serialization.MapCodec;
import com.phoenixalexander.rpgcoins.RPGCoins;
import com.phoenixalexander.rpgcoins.recipe.MetallurgyEnabledCondition;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.neoforge.common.conditions.ICondition;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

public final class ModRecipes {
    private ModRecipes() {}

    public static final DeferredRegister<RecipeSerializer<?>> RECIPE_SERIALIZERS =
            DeferredRegister.create(Registries.RECIPE_SERIALIZER, RPGCoins.MODID);

    public static final DeferredRegister<RecipeType<?>> RECIPE_TYPES =
            DeferredRegister.create(Registries.RECIPE_TYPE, RPGCoins.MODID);

    public static final DeferredRegister<MapCodec<? extends ICondition>> CONDITION_CODECS =
            DeferredRegister.create(NeoForgeRegistries.CONDITION_SERIALIZERS, RPGCoins.MODID);

    public static final DeferredHolder<MapCodec<? extends ICondition>, MapCodec<MetallurgyEnabledCondition>> METALLURGY_ENABLED =
            CONDITION_CODECS.register("metallurgy_enabled", () -> MetallurgyEnabledCondition.CODEC);
}