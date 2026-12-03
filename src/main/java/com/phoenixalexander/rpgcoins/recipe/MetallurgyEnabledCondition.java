package com.phoenixalexander.rpgcoins.recipe;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.phoenixalexander.rpgcoins.RPGCoinsConfig;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.common.conditions.ICondition;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Locale;

public record MetallurgyEnabledCondition(boolean orichalcumAlloy) implements ICondition {
    public static final MapCodec<MetallurgyEnabledCondition> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Codec.BOOL.optionalFieldOf("orichalcum_alloy", false).forGetter(MetallurgyEnabledCondition::orichalcumAlloy)
    ).apply(instance, MetallurgyEnabledCondition::new));

    @Override
    public boolean test(@NotNull IContext context) {
        if (RPGCoinsConfig.COMMON_SPEC.isLoaded() && !RPGCoinsConfig.ENABLE_METALLURGY_RECIPES.get()) {
            return false;
        }

        List<? extends String> entries = RPGCoinsConfig.COMMON_SPEC.isLoaded()
                ? RPGCoinsConfig.METALLURGY_OVERRIDE_MODS.get()
                : List.of("overgeared", "basemetals");
        boolean globalIncludeOrichalcumAlloy = RPGCoinsConfig.COMMON_SPEC.isLoaded()
                && RPGCoinsConfig.INCLUDE_ORICHALCUM_ALLOY_IN_OVERRIDE.get();

        for (String rawEntry : entries) {
            if (rawEntry == null || rawEntry.isBlank()) {
                continue;
            }
            String trimmed = rawEntry.trim().toLowerCase(Locale.ROOT);
            boolean entryIncludesOrichalcumAlloy = false;
            String modId = trimmed;

            int colonIdx = trimmed.indexOf(':');
            if (colonIdx > 0) {
                modId = trimmed.substring(0, colonIdx).trim();
                String suffix = trimmed.substring(colonIdx + 1).trim();
                entryIncludesOrichalcumAlloy = suffix.equals("orichalcum_alloy") || suffix.equals("all") || suffix.equals("true");
            }

            if (!modId.isEmpty() && ModList.get().isLoaded(modId)) {
                if (!this.orichalcumAlloy || globalIncludeOrichalcumAlloy || entryIncludesOrichalcumAlloy) {
                    return false;
                }
            }
        }

        return true;
    }

    @Override
    public @NotNull MapCodec<? extends ICondition> codec() {
        return CODEC;
    }
}