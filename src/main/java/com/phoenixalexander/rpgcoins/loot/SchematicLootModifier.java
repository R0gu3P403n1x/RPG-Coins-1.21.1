package com.phoenixalexander.rpgcoins.loot;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.phoenixalexander.rpgcoins.metallurgy.CoinTier;
import com.phoenixalexander.rpgcoins.registry.ModItems;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.common.loot.LootModifier;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Locale;
import java.util.Optional;

public class SchematicLootModifier extends LootModifier {
    private static final Codec<CoinTier> COIN_TIER_CODEC = Codec.STRING.xmap(
            id -> CoinTier.valueOf(id.toUpperCase(Locale.ROOT)),
            tier -> tier.name().toLowerCase(Locale.ROOT)
    );

    public static final MapCodec<SchematicLootModifier> CODEC = RecordCodecBuilder.mapCodec(inst ->
            LootModifier.codecStart(inst).and(
                    inst.group(
                            COIN_TIER_CODEC.optionalFieldOf("tier").forGetter(m -> m.tier),
                            ResourceLocation.CODEC.optionalFieldOf("item").forGetter(m -> m.itemId),
                            ResourceLocation.CODEC.listOf().fieldOf("loot_tables").forGetter(m -> m.lootTables),
                            Codec.DOUBLE.optionalFieldOf("chance", 0.35).forGetter(m -> m.chance)
                    )
            ).apply(inst, SchematicLootModifier::new)
    );

    private final Optional<CoinTier> tier;
    private final Optional<ResourceLocation> itemId;
    private final List<ResourceLocation> lootTables;
    private final double chance;

    public SchematicLootModifier(
            LootItemCondition[] conditionsIn,
            Optional<CoinTier> tier,
            Optional<ResourceLocation> itemId,
            List<ResourceLocation> lootTables,
            double chance
    ) {
        super(conditionsIn);
        this.tier = tier;
        this.itemId = itemId;
        this.lootTables = lootTables;
        this.chance = chance;
    }

    @Override
    public @NotNull MapCodec<? extends IGlobalLootModifier> codec() {
        return CODEC;
    }

    private ItemStack resolveSchematicStack() {
        if (itemId.isPresent()) {
            Item item = BuiltInRegistries.ITEM.get(itemId.get());
            if (item != Items.AIR) {
                return new ItemStack(item);
            }
        }
        if (tier.isPresent()) {
            var schematicHolder = ModItems.MINTING_PLATE_SCHEMATICS.get(tier.get());
            if (schematicHolder != null) {
                return new ItemStack(schematicHolder.get());
            }
        }
        return ItemStack.EMPTY;
    }

    @Override
    protected @NotNull ObjectArrayList<ItemStack> doApply(
            @NotNull ObjectArrayList<ItemStack> generatedLoot,
            @NotNull LootContext context
    ) {
        ResourceLocation tableId = context.getQueriedLootTableId();
        if (!lootTables.contains(tableId)) {
            return generatedLoot;
        }

        if (context.getRandom().nextDouble() < chance) {
            ItemStack drop = resolveSchematicStack();
            if (!drop.isEmpty()) {
                generatedLoot.add(drop);
            }
        }

        return generatedLoot;
    }
}