package com.phoenixalexander.rpgcoins.client;

import com.phoenixalexander.rpgcoins.RPGCoins;
import com.phoenixalexander.rpgcoins.block.StrataOreBlockEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.ChunkRenderTypeSet;
import net.neoforged.neoforge.client.model.BakedModelWrapper;
import net.neoforged.neoforge.client.model.data.ModelData;
import net.neoforged.neoforge.client.model.data.ModelProperty;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public class StrataOreBakedModel extends BakedModelWrapper<BakedModel> {
    public static final ModelProperty<BlockState> STRATA_PROPERTY = new ModelProperty<>();

    public StrataOreBakedModel(BakedModel originalModel) {
        super(originalModel);
        RPGCoins.LOGGER.info(
                "[DIAG] Constructed StrataOreBakedModel wrapping {}",
                originalModel.getClass().getName()
        );
    }

    @Override
    public @NotNull ModelData getModelData(
            @NotNull BlockAndTintGetter level,
            @NotNull BlockPos pos,
            @NotNull BlockState state,
            @NotNull ModelData modelData) {
        if (level.getBlockEntity(pos) instanceof StrataOreBlockEntity oreBe) {
            BlockState strata = oreBe.getStrataState();
            if (strata != null && !strata.isAir()) {
                return modelData.derive().with(STRATA_PROPERTY, strata).build();
            }
        }
        return modelData;
    }

    @Override
    public @NotNull ChunkRenderTypeSet getRenderTypes(
            @NotNull BlockState state,
            @NotNull RandomSource rand,
            @NotNull ModelData data) {
        return ChunkRenderTypeSet.of(RenderType.cutoutMipped());
    }

    @Override
    public List<RenderType> getRenderTypes(@NotNull ItemStack itemStack, boolean fabulous) {
        RPGCoins.LOGGER.info(
                "[DIAG] Item getRenderTypes called for {} fabulous={}",
                itemStack.getItem(), fabulous
        );
        return super.getRenderTypes(itemStack, fabulous);
    }

    @Override
    public @NotNull List<BakedQuad> getQuads(
            @Nullable BlockState state,
            @Nullable Direction side,
            @NotNull RandomSource rand,
            @NotNull ModelData extraData,
            @Nullable RenderType renderType) {
        boolean isItem = state == null;
        if (isItem) {
            RPGCoins.LOGGER.info(
                    "[DIAG] getQuads ENTERED with state==null side={} renderType={}",
                    side, renderType
            );
        }

        BlockState strataState;
        if (isItem) {
            strataState = Blocks.STONE.defaultBlockState();
        } else {
            strataState = extraData.get(STRATA_PROPERTY);
            if (strataState == null || strataState.isAir()) {
                strataState = Blocks.STONE.defaultBlockState();
            }
        }

        List<BakedQuad> combined = new ArrayList<>();

        // Layer 1: Untinted stratum rock quads (tintIndex = -1 so rock never gets ore-tinted)
        BakedModel rockModel = Minecraft.getInstance().getBlockRenderer().getBlockModel(strataState);
        for (BakedQuad quad : rockModel.getQuads(strataState, side, rand, ModelData.EMPTY, renderType)) {
            combined.add(new BakedQuad(
                    quad.getVertices(),
                    -1,
                    quad.getDirection(),
                    quad.getSprite(),
                    quad.isShade(),
                    quad.hasAmbientOcclusion()
            ));
        }

        // Layer 2: Tinted ore vein overlay quads from the ore model (tintIndex = 0)
        combined.addAll(originalModel.getQuads(state, side, rand, extraData, renderType));

        if (isItem) {
            RPGCoins.LOGGER.info(
                    "[DIAG] getQuads EXIT state==null side={} totalQuads={}",
                    side, combined.size()
            );
        }

        return combined;
    }
}