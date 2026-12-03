package com.phoenixalexander.rpgcoins.menu;

import com.phoenixalexander.rpgcoins.block.CurrencyExchangeBlockEntity;
import com.phoenixalexander.rpgcoins.item.CoinPouchItem;
import com.phoenixalexander.rpgcoins.metallurgy.CoinTier;
import com.phoenixalexander.rpgcoins.registry.ModMenus;
import net.minecraft.core.BlockPos;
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
import org.jetbrains.annotations.Nullable;

public class PouchExchangeMenu extends AbstractContainerMenu {
    public static final int POUCH_ROWS = 2;
    public static final int POUCH_COLS = 4;
    public static final int POUCH_SLOTS = CoinPouchItem.POUCH_SLOTS;
    public static final int EXCHANGE_SLOTS = 2;

    public static final int POUCH_START_X = 8;
    public static final int POUCH_START_Y = 18;
    public static final int EXCHANGE_INPUT_X = 98;
    public static final int EXCHANGE_INPUT_Y = 27;
    public static final int EXCHANGE_OUTPUT_X = 152;
    public static final int EXCHANGE_OUTPUT_Y = 27;

    public static final int PLAYER_INV_Y = 66;
    public static final int HOTBAR_Y = 124;

    private final int pouchSlotIndex;
    private final SimpleContainer pouchContainer;
    private final SimpleContainer exchangeContainer;
    private final @Nullable CurrencyExchangeBlockEntity referenceBe;

    public PouchExchangeMenu(int windowId, Inventory playerInv, int pouchSlotIndex) {
        this(windowId, playerInv, pouchSlotIndex, BlockPos.ZERO);
    }

    public PouchExchangeMenu(int windowId, Inventory playerInv, int pouchSlotIndex, BlockPos exchangePos) {
        super(ModMenus.POUCH_EXCHANGE_MENU.get(), windowId);
        this.pouchSlotIndex = pouchSlotIndex;
        this.referenceBe = (!exchangePos.equals(BlockPos.ZERO)
                && playerInv.player.level().getBlockEntity(exchangePos) instanceof CurrencyExchangeBlockEntity be)
                ? be
                : null;

        this.pouchContainer = new SimpleContainer(POUCH_SLOTS) {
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

        this.exchangeContainer = new SimpleContainer(EXCHANGE_SLOTS) {
            @Override
            public boolean canPlaceItem(int index, @NotNull ItemStack stack) {
                return index == 0 && CoinPouchItem.isValidCoin(stack);
            }
        };

        loadFromPouch(playerInv);

        // Slots 0..7: 4x2 Coin Pouch
        for (int row = 0; row < POUCH_ROWS; row++) {
            for (int col = 0; col < POUCH_COLS; col++) {
                int idx = col + row * POUCH_COLS;
                addSlot(new CoinSlot(pouchContainer, idx, POUCH_START_X + col * 18, POUCH_START_Y + row * 18));
            }
        }

        // Slot 8: Exchange Input; Slot 9: Exchange Output
        addSlot(new CoinSlot(exchangeContainer, 0, EXCHANGE_INPUT_X, EXCHANGE_INPUT_Y));
        addSlot(new Slot(exchangeContainer, 1, EXCHANGE_OUTPUT_X, EXCHANGE_OUTPUT_Y) {
            @Override
            public boolean mayPlace(@NotNull ItemStack stack) {
                return false;
            }
        });

        // Slots 10..36: Player Inventory
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                int invIdx = col + row * 9 + 9;
                addSlot(new LockedPouchSlot(playerInv, invIdx, 8 + col * 18, PLAYER_INV_Y + row * 18, invIdx == pouchSlotIndex));
            }
        }

        // Slots 37..45: Player Hotbar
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
        NonNullList<ItemStack> items = NonNullList.withSize(POUCH_SLOTS, ItemStack.EMPTY);
        contents.copyInto(items);
        for (int i = 0; i < POUCH_SLOTS; i++) {
            pouchContainer.setItem(i, items.get(i));
        }
    }

    private void saveToPouch(Inventory playerInv) {
        ItemStack pouch = getPouchStack(playerInv);
        if (pouch.isEmpty() || !(pouch.getItem() instanceof CoinPouchItem)) {
            return;
        }
        NonNullList<ItemStack> items = NonNullList.withSize(POUCH_SLOTS, ItemStack.EMPTY);
        for (int i = 0; i < POUCH_SLOTS; i++) {
            items.set(i, pouchContainer.getItem(i).copy());
        }
        pouch.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(items));
    }

    public ItemStack getExchangeInput() {
        return exchangeContainer.getItem(0);
    }

    public ItemStack getExchangeOutput() {
        return exchangeContainer.getItem(1);
    }

    public int getUpwardInputCost(CoinTier tier) {
        if (referenceBe != null) {
            return referenceBe.getUpwardInputCost(tier);
        }
        CoinTier next = tier.nextHigher();
        if (next == null || !tier.canExchangeUpward()) {
            return -1;
        }
        long baseRatio = next.getCcValue() / tier.getCcValue();
        return (int) Math.min(Integer.MAX_VALUE, baseRatio);
    }

    public int getDownwardOutputCount(CoinTier tier) {
        if (referenceBe != null) {
            return referenceBe.getDownwardOutputCount(tier);
        }
        CoinTier lower = tier.nextLower();
        if (lower == null) {
            return 0;
        }
        return (int) Math.min(Integer.MAX_VALUE, tier.getCcValue() / lower.getCcValue());
    }

    public void convertExchange(boolean up) {
        ItemStack input = exchangeContainer.getItem(0);
        ItemStack output = exchangeContainer.getItem(1);
        if (input.isEmpty()) {
            return;
        }
        CoinTier tier = CoinTier.fromItem(input.getItem());
        if (tier == null) {
            return;
        }
        if (up) {
            CoinTier next = tier.nextHigher();
            int cost = getUpwardInputCost(tier);
            if (next == null || cost <= 0 || input.getCount() < cost) {
                return;
            }
            int maxStack = new ItemStack(next.getItem()).getMaxStackSize();
            int canFit = output.isEmpty() ? maxStack : (output.is(next.getItem()) ? maxStack - output.getCount() : 0);
            int actual = Math.min(input.getCount() / cost, canFit);
            if (actual <= 0) {
                return;
            }
            input.shrink(actual * cost);
            if (output.isEmpty()) {
                exchangeContainer.setItem(1, new ItemStack(next.getItem(), actual));
            } else {
                output.grow(actual);
            }
        } else {
            CoinTier lower = tier.nextLower();
            int ratio = getDownwardOutputCount(tier);
            if (lower == null || ratio <= 0) {
                return;
            }
            int maxStack = new ItemStack(lower.getItem()).getMaxStackSize();
            int canFit = output.isEmpty() ? maxStack : (output.is(lower.getItem()) ? maxStack - output.getCount() : 0);
            int maxInputsBySpace = canFit / ratio;
            int actualInputs = Math.min(input.getCount(), maxInputsBySpace);
            if (actualInputs <= 0) {
                return;
            }
            int totalOut = actualInputs * ratio;
            input.shrink(actualInputs);
            if (output.isEmpty()) {
                exchangeContainer.setItem(1, new ItemStack(lower.getItem(), totalOut));
            } else {
                output.grow(totalOut);
            }
        }
        exchangeContainer.setChanged();
    }

    @Override
    public void removed(@NotNull Player player) {
        super.removed(player);
        saveToPouch(player.getInventory());
        for (int i = 0; i < EXCHANGE_SLOTS; i++) {
            ItemStack leftover = exchangeContainer.removeItemNoUpdate(i);
            if (!leftover.isEmpty()) {
                if (CoinPouchItem.isValidCoin(leftover)) {
                    for (int p = 0; p < POUCH_SLOTS && !leftover.isEmpty(); p++) {
                        ItemStack pStack = pouchContainer.getItem(p);
                        int max = 64 * CoinPouchItem.SLOT_MULTIPLIER;
                        if (pStack.isEmpty()) {
                            int move = Math.min(leftover.getCount(), max);
                            pouchContainer.setItem(p, leftover.split(move));
                        } else if (ItemStack.isSameItemSameComponents(pStack, leftover) && pStack.getCount() < max) {
                            int move = Math.min(leftover.getCount(), max - pStack.getCount());
                            pStack.grow(move);
                            leftover.shrink(move);
                        }
                    }
                    saveToPouch(player.getInventory());
                }
                if (!leftover.isEmpty()) {
                    player.getInventory().placeItemBackInInventory(leftover);
                }
            }
        }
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

        int containerEnd = POUCH_SLOTS + EXCHANGE_SLOTS; // 10
        if (index < containerEnd) {
            if (!moveItemStackTo(stack, containerEnd, slots.size(), true)) {
                return ItemStack.EMPTY;
            }
        } else {
            if (!CoinPouchItem.isValidCoin(stack)) {
                return ItemStack.EMPTY;
            }
            if (!moveItemStackTo(stack, 0, POUCH_SLOTS, false)) {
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