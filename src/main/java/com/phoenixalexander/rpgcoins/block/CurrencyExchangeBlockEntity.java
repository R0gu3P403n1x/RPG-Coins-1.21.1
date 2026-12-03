package com.phoenixalexander.rpgcoins.block;

import com.phoenixalexander.rpgcoins.RPGCoinsConfig;
import com.phoenixalexander.rpgcoins.metallurgy.CoinTier;
import com.phoenixalexander.rpgcoins.menu.CurrencyExchangeMenu;
import com.phoenixalexander.rpgcoins.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class CurrencyExchangeBlockEntity extends BlockEntity implements MenuProvider {
    private final ItemStackHandler inventory = new ItemStackHandler(2) {
        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
            if (level != null && !level.isClientSide) {
                level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
            }
        }
    };

    public CurrencyExchangeBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.CURRENCY_EXCHANGE_BE.get(), pos, state);
    }

    public ItemStackHandler getInventory() {
        return inventory;
    }

    @Override
    protected void saveAdditional(@NotNull CompoundTag tag, @NotNull HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("Inventory", inventory.serializeNBT(registries));
    }

    @Override
    protected void loadAdditional(@NotNull CompoundTag tag, @NotNull HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.contains("Inventory")) {
            inventory.deserializeNBT(registries, tag.getCompound("Inventory"));
        }
    }

    @Override
    public CompoundTag getUpdateTag(@NotNull HolderLookup.Provider registries) {
        CompoundTag tag = new CompoundTag();
        saveAdditional(tag, registries);
        return tag;
    }

    @Nullable
    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public @NotNull Component getDisplayName() {
        return Component.translatable("container.rpgcoins.currency_exchange");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int containerId, @NotNull Inventory playerInventory, @NotNull Player player) {
        return new CurrencyExchangeMenu(containerId, playerInventory, this);
    }

    public double getUpwardCommissionRate() {
        return RPGCoinsConfig.COMMISSION_RATE.get();
    }

    public int getUpwardInputCost(CoinTier sourceTier) {
        CoinTier targetTier = sourceTier.nextHigher();
        if (targetTier == null || !sourceTier.canExchangeUpward()) {
            return -1;
        }
        long baseRatio = targetTier.getCcValue() / sourceTier.getCcValue();
        double commission = getUpwardCommissionRate();
        long withCommission = (long) Math.ceil(baseRatio * (1.0 + commission));
        return (int) Math.min(Integer.MAX_VALUE, withCommission);
    }

    public int getDownwardOutputCount(CoinTier sourceTier) {
        CoinTier lowerTier = sourceTier.nextLower();
        if (lowerTier == null) {
            return 0;
        }
        long ratio = sourceTier.getCcValue() / lowerTier.getCcValue();
        return (int) Math.min(Integer.MAX_VALUE, ratio);
    }

    public void convertUp() {
        if (level == null || level.isClientSide) {
            return;
        }

        ItemStack input = inventory.getStackInSlot(0);
        ItemStack output = inventory.getStackInSlot(1);
        if (input.isEmpty()) {
            return;
        }

        CoinTier sourceTier = CoinTier.fromItem(input.getItem());
        if (sourceTier == null || !sourceTier.canExchangeUpward()) {
            return;
        }

        CoinTier nextTier = sourceTier.nextHigher();
        if (nextTier == null) {
            return;
        }

        int costPerOutput = getUpwardInputCost(sourceTier);
        if (costPerOutput <= 0) {
            return;
        }

        int possibleOutputs = input.getCount() / costPerOutput;
        if (possibleOutputs <= 0) {
            return;
        }

        Item nextItem = nextTier.getItem();
        int maxStack = new ItemStack(nextItem).getMaxStackSize();
        int canFit = output.isEmpty()
                ? maxStack
                : (output.is(nextItem) ? maxStack - output.getCount() : 0);
        if (canFit <= 0) {
            return;
        }

        int actualOutputs = Math.min(possibleOutputs, canFit);
        input.shrink(actualOutputs * costPerOutput);

        if (output.isEmpty()) {
            inventory.setStackInSlot(1, new ItemStack(nextItem, actualOutputs));
        } else {
            output.grow(actualOutputs);
        }
    }

    public void convertDown() {
        if (level == null || level.isClientSide) {
            return;
        }

        ItemStack input = inventory.getStackInSlot(0);
        ItemStack output = inventory.getStackInSlot(1);
        if (input.isEmpty()) {
            return;
        }

        CoinTier sourceTier = CoinTier.fromItem(input.getItem());
        if (sourceTier == null) {
            return;
        }

        CoinTier lowerTier = sourceTier.nextLower();
        if (lowerTier == null) {
            return;
        }

        int perInput = getDownwardOutputCount(sourceTier);
        if (perInput <= 0) {
            return;
        }

        Item lowerItem = lowerTier.getItem();
        int maxStack = new ItemStack(lowerItem).getMaxStackSize();
        int availableSpace = output.isEmpty()
                ? maxStack
                : (output.is(lowerItem) ? maxStack - output.getCount() : 0);
        if (availableSpace <= 0) {
            return;
        }

        int maxInputsBySpace = availableSpace / perInput;
        int actualInputs = Math.min(input.getCount(), maxInputsBySpace);
        if (actualInputs <= 0) {
            return;
        }

        int produced = actualInputs * perInput;
        input.shrink(actualInputs);

        if (output.isEmpty()) {
            inventory.setStackInSlot(1, new ItemStack(lowerItem, produced));
        } else {
            output.grow(produced);
        }
    }
}