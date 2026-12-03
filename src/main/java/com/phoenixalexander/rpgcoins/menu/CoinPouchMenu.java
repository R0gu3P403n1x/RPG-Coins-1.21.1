package com.phoenixalexander.rpgcoins.menu;

import com.phoenixalexander.rpgcoins.item.CoinPouchItem;
import com.phoenixalexander.rpgcoins.registry.ModMenus;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import org.jetbrains.annotations.NotNull;

public class CoinPouchMenu extends AbstractContainerMenu {
    public static final int POUCH_ROWS = 2;
    public static final int POUCH_COLS = 4;
    public static final int POUCH_START_X = 53;
    public static final int POUCH_START_Y = 18;
    public static final int PLAYER_INV_Y = 66;
    public static final int HOTBAR_Y = 124;

    private final int pouchSlotIndex;
    private final SimpleContainer pouchContainer;

    public CoinPouchMenu(int windowId, Inventory playerInv, int pouchSlotIndex) {
        super(ModMenus.COIN_POUCH_MENU.get(), windowId);
        this.pouchSlotIndex = pouchSlotIndex;
        this.pouchContainer = new SimpleContainer(CoinPouchItem.POUCH_SLOTS) {
            @Override
            public int getMaxStackSize() {
                return 64 * CoinPouchItem.SLOT_MULTIPLIER;
            }

            @Override
            public boolean canPlaceItem(int index, @NotNull ItemStack stack) {
                return CoinPouchItem.isValidCoin(stack);
            }

            @Override
            public void setChanged() {
                super.setChanged();
                saveToPouch(playerInv);
            }
        };

        loadFromPouch(playerInv);

        for (int row = 0; row < POUCH_ROWS; row++) {
            for (int col = 0; col < POUCH_COLS; col++) {
                int slotIdx = col + row * POUCH_COLS;
                addSlot(new CoinSlot(pouchContainer, slotIdx, POUCH_START_X + col * 18, POUCH_START_Y + row * 18));
            }
        }

        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                int invIdx = col + row * 9 + 9;
                addSlot(new LockedPouchSlot(playerInv, invIdx, 8 + col * 18, PLAYER_INV_Y + row * 18, invIdx == pouchSlotIndex));
            }
        }

        for (int col = 0; col < 9; col++) {
            addSlot(new LockedPouchSlot(playerInv, col, 8 + col * 18, HOTBAR_Y, col == pouchSlotIndex));
        }
    }

    private ItemStack getPouchStack(Inventory playerInv) {
        if (pouchSlotIndex < 0 || pouchSlotIndex >= playerInv.getContainerSize()) {
            return ItemStack.EMPTY;
        }
        return playerInv.getItem(pouchSlotIndex);
    }

    private void loadFromPouch(Inventory playerInv) {
        ItemStack pouch = getPouchStack(playerInv);
        if (pouch.isEmpty()) {
            return;
        }
        ItemContainerContents contents = pouch.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY);
        NonNullList<ItemStack> items = NonNullList.withSize(CoinPouchItem.POUCH_SLOTS, ItemStack.EMPTY);
        contents.copyInto(items);
        for (int i = 0; i < CoinPouchItem.POUCH_SLOTS; i++) {
            pouchContainer.setItem(i, items.get(i));
        }
    }

    private void saveToPouch(Inventory playerInv) {
        ItemStack pouch = getPouchStack(playerInv);
        if (pouch.isEmpty() || !(pouch.getItem() instanceof CoinPouchItem)) {
            return;
        }
        NonNullList<ItemStack> items = NonNullList.withSize(CoinPouchItem.POUCH_SLOTS, ItemStack.EMPTY);
        for (int i = 0; i < CoinPouchItem.POUCH_SLOTS; i++) {
            items.set(i, pouchContainer.getItem(i).copy());
        }
        pouch.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(items));
    }

    @Override
    public void clicked(int slotId, int button, @NotNull ClickType clickType, @NotNull Player player) {
        if (clickType == ClickType.SWAP && button == pouchSlotIndex) {
            return;
        }
        super.clicked(slotId, button, clickType, player);
    }

    @Override
    public @NotNull ItemStack quickMoveStack(@NotNull Player player, int index) {
        Slot slot = slots.get(index);
        if (!slot.hasItem()) {
            return ItemStack.EMPTY;
        }
        ItemStack stack = slot.getItem();
        ItemStack original = stack.copy();

        int pouchSlots = CoinPouchItem.POUCH_SLOTS;
        if (index < pouchSlots) {
            if (!moveItemStackTo(stack, pouchSlots, slots.size(), true)) {
                return ItemStack.EMPTY;
            }
        } else {
            if (!CoinPouchItem.isValidCoin(stack)) {
                return ItemStack.EMPTY;
            }
            if (!moveItemStackTo(stack, 0, pouchSlots, false)) {
                return ItemStack.EMPTY;
            }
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
        ItemStack pouch = getPouchStack(player.getInventory());
        return !pouch.isEmpty() && pouch.getItem() instanceof CoinPouchItem;
    }

    private static final class CoinSlot extends Slot {
        private CoinSlot(Container container, int slot, int x, int y) {
            super(container, slot, x, y);
        }

        @Override
        public boolean mayPlace(@NotNull ItemStack stack) {
            return CoinPouchItem.isValidCoin(stack);
        }

        @Override
        public int getMaxStackSize() {
            return 64 * CoinPouchItem.SLOT_MULTIPLIER;
        }

        @Override
        public int getMaxStackSize(@NotNull ItemStack stack) {
            return 64 * CoinPouchItem.SLOT_MULTIPLIER;
        }
    }

    private static final class LockedPouchSlot extends Slot {
        private final boolean locked;

        private LockedPouchSlot(Container container, int slot, int x, int y, boolean locked) {
            super(container, slot, x, y);
            this.locked = locked;
        }

        @Override
        public boolean mayPickup(@NotNull Player player) {
            return !locked;
        }

        @Override
        public boolean mayPlace(@NotNull ItemStack stack) {
            return !locked;
        }
    }
}