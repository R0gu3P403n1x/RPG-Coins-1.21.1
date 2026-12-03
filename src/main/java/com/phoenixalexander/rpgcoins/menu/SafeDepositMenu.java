package com.phoenixalexander.rpgcoins.menu;

import com.phoenixalexander.rpgcoins.economy.BankSafeDepositData;
import com.phoenixalexander.rpgcoins.registry.ModMenus;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.items.SlotItemHandler;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class SafeDepositMenu extends AbstractContainerMenu {
    public static final int VAULT_ROWS = 2;
    public static final int VAULT_COLS = 9;
    public static final int PLAYER_INV_Y = 66;
    public static final int HOTBAR_Y = 124;

    private final @Nullable Villager banker;

    public SafeDepositMenu(int windowId, Inventory playerInv) {
        this(windowId, playerInv, new ItemStackHandler(BankSafeDepositData.VAULT_SLOTS), null);
    }

    public SafeDepositMenu(int windowId, Inventory playerInv, IItemHandler vaultHandler, @Nullable Villager banker) {
        super(ModMenus.SAFE_DEPOSIT_MENU.get(), windowId);
        this.banker = banker;

        for (int row = 0; row < VAULT_ROWS; row++) {
            for (int col = 0; col < VAULT_COLS; col++) {
                addSlot(new SlotItemHandler(vaultHandler, col + row * VAULT_COLS, 8 + col * 18, 18 + row * 18));
            }
        }

        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlot(new Slot(playerInv, col + row * 9 + 9, 8 + col * 18, PLAYER_INV_Y + row * 18));
            }
        }

        for (int col = 0; col < 9; col++) {
            addSlot(new Slot(playerInv, col, 8 + col * 18, HOTBAR_Y));
        }
    }

    @Override
    public @NotNull ItemStack quickMoveStack(@NotNull Player player, int index) {
        Slot slot = slots.get(index);
        if (!slot.hasItem()) {
            return ItemStack.EMPTY;
        }
        ItemStack stack = slot.getItem();
        ItemStack original = stack.copy();

        int vaultSlots = BankSafeDepositData.VAULT_SLOTS;
        if (index < vaultSlots) {
            if (!moveItemStackTo(stack, vaultSlots, slots.size(), true)) {
                return ItemStack.EMPTY;
            }
        } else if (!moveItemStackTo(stack, 0, vaultSlots, false)) {
            return ItemStack.EMPTY;
        }

        if (stack.isEmpty()) {
            slot.set(ItemStack.EMPTY);
        } else {
            slot.setChanged();
        }
        return original;
    }

    @Override
    public boolean stillValid(@NotNull Player player) {
        if (banker == null) {
            return true;
        }
        return banker.isAlive() && player.distanceToSqr(banker) <= 64.0;
    }
}