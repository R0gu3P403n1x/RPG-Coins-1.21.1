package com.phoenixalexander.rpgcoins.block;

import com.phoenixalexander.rpgcoins.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class StrataOreBlockEntity extends BlockEntity {
    public static final String TAG_STRATA_STATE = "StrataState";

    private BlockState strataState = Blocks.STONE.defaultBlockState();

    public StrataOreBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.STRATA_ORE_BE.get(), pos, state);
    }

    public BlockState getStrataState() {
        return strataState;
    }

    public void setStrataState(BlockState strataState) {
        if (strataState == null || strataState.isAir()) {
            this.strataState = Blocks.STONE.defaultBlockState();
        } else {
            this.strataState = strataState;
        }
        setChanged();
        if (level != null && !level.isClientSide) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
        }
    }

    @Override
    protected void saveAdditional(@NotNull CompoundTag tag, @NotNull HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put(TAG_STRATA_STATE, NbtUtils.writeBlockState(strataState));
    }

    @Override
    protected void loadAdditional(@NotNull CompoundTag tag, @NotNull HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.contains(TAG_STRATA_STATE)) {
            BlockState loaded = NbtUtils.readBlockState(BuiltInRegistries.BLOCK.asLookup(), tag.getCompound(TAG_STRATA_STATE));
            this.strataState = loaded.isAir() ? Blocks.STONE.defaultBlockState() : loaded;
        } else {
            this.strataState = Blocks.STONE.defaultBlockState();
        }
        if (level != null && level.isClientSide) {
            requestModelDataUpdate();
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
        }
    }

    @Override
    public @NotNull CompoundTag getUpdateTag(@NotNull HolderLookup.Provider registries) {
        CompoundTag tag = new CompoundTag();
        saveAdditional(tag, registries);
        return tag;
    }

    @Nullable
    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}