package com.phoenixalexander.rpgcoins.menu;

import com.phoenixalexander.rpgcoins.block.CurrencyExchangeBlockEntity;
import com.phoenixalexander.rpgcoins.metallurgy.CoinTier;
import com.phoenixalexander.rpgcoins.registry.ModMenus;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.SlotItemHandler;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class CurrencyExchangeMenu extends AbstractContainerMenu {
    private final @Nullable CurrencyExchangeBlockEntity blockEntity;
    private final BlockPos pos;
    private final ContainerLevelAccess access;

    public CurrencyExchangeMenu(int windowId, Inventory playerInv, CurrencyExchangeBlockEntity blockEntity) {
        super(ModMenus.CURRENCY_EXCHANGE_MENU.get(), windowId);
        this.blockEntity = blockEntity;
        this.pos = blockEntity.getBlockPos();
        this.access = ContainerLevelAccess.create(blockEntity.getLevel(), this.pos);
        setupSlots(playerInv);
    }

    public CurrencyExchangeMenu(int windowId, Inventory playerInv, BlockPos pos) {
        super(ModMenus.CURRENCY_EXCHANGE_MENU.get(), windowId);
        this.pos = pos;
        this.blockEntity = playerInv.player.level().getBlockEntity(pos) instanceof CurrencyExchangeBlockEntity be ? be : null;
        this.access = ContainerLevelAccess.create(playerInv.player.level(), pos);
        setupSlots(playerInv);
    }

    private void setupSlots(Inventory playerInv) {
        if (blockEntity != null) {
            var handler = blockEntity.getInventory();
            addSlot(new SlotItemHandler(handler, 0, 44, 35) {
                @Override
                public boolean mayPlace(@NotNull ItemStack stack) {
                    return CoinTier.fromItem(stack.getItem()) != null;
                }
            });
            addSlot(new SlotItemHandler(handler, 1, 116, 35) {
                @Override
                public boolean mayPlace(@NotNull ItemStack stack) {
                    return false;
                }
            });
        }

        addPlayerInventory(playerInv);
        addPlayerHotbar(playerInv);
    }

    private void addPlayerInventory(Inventory playerInv) {
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlot(new Slot(playerInv, col + row * 9 + 9, 8 + col * 18, 84 + row * 18));
            }
        }
    }

    private void addPlayerHotbar(Inventory playerInv) {
        for (int col = 0; col < 9; col++) {
            addSlot(new Slot(playerInv, col, 8 + col * 18, 142));
        }
    }

    public void handleConversionRequest(boolean convertUp) {
        if (blockEntity == null) {
            return;
        }
        if (convertUp) {
            blockEntity.convertUp();
        } else {
            blockEntity.convertDown();
        }
    }

    public ItemStack getInputStack() {
        return blockEntity != null ? blockEntity.getInventory().getStackInSlot(0) : ItemStack.EMPTY;
    }

    public ItemStack getOutputStack() {
        return blockEntity != null ? blockEntity.getInventory().getStackInSlot(1) : ItemStack.EMPTY;
    }

    @Nullable
    public CurrencyExchangeBlockEntity getBlockEntity() {
        return blockEntity;
    }

    @Override
    public @NotNull ItemStack quickMoveStack(@NotNull Player player, int index) {
        Slot slot = slots.get(index);
        if (!slot.hasItem()) {
            return ItemStack.EMPTY;
        }

        ItemStack stack = slot.getItem();
        ItemStack original = stack.copy();

        if (index == 1) {
            if (!moveItemStackTo(stack, 2, slots.size(), true)) {
                return ItemStack.EMPTY;
            }
            slot.onQuickCraft(stack, original);
            return original;
        }

        if (index == 0) {
            if (!moveItemStackTo(stack, 2, slots.size(), true)) {
                return ItemStack.EMPTY;
            }
            return original;
        }

        if (index >= 2 && CoinTier.fromItem(stack.getItem()) != null) {
            if (!moveItemStackTo(stack, 0, 1, false)) {
                return ItemStack.EMPTY;
            }
            return original;
        }

        return ItemStack.EMPTY;
    }

    @Override
    public boolean stillValid(@NotNull Player player) {
        return stillValid(access, player, com.phoenixalexander.rpgcoins.registry.ModBlocks.CURRENCY_EXCHANGE.get());
    }
}