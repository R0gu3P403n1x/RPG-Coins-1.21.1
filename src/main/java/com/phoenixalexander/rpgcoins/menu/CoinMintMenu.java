package com.phoenixalexander.rpgcoins.menu;

import com.phoenixalexander.rpgcoins.block.CoinMintBlockEntity;
import com.phoenixalexander.rpgcoins.metallurgy.CoinTier;
import com.phoenixalexander.rpgcoins.metallurgy.IngotItem;
import com.phoenixalexander.rpgcoins.metallurgy.NuggetItem;
import com.phoenixalexander.rpgcoins.registry.ModItems;
import com.phoenixalexander.rpgcoins.registry.ModMenus;
import com.phoenixalexander.rpgcoins.registry.ModTags;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.SlotItemHandler;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class CoinMintMenu extends AbstractContainerMenu {
    public static final double TEXTURE_PX = 1024.0;
    public static final int MAIN_PANEL_HEIGHT = 178;
    public static final int LOWER_PANEL_Y = 178;
    public static final int LOWER_PANEL_HEIGHT = 72;
    public static final int RING_SLOTS = 8;

    public static final int CENTER_SLOT_X = (int) Math.round((285.0 / TEXTURE_PX) * 176.0) - 8;
    public static final int CENTER_SLOT_Y = (int) Math.round((285.0 / TEXTURE_PX) * 178.0) - 8;
    public static final int RING_RADIUS = 30;
    public static final int OUTPUT_SLOT_X = (int) Math.round((755.0 / TEXTURE_PX) * 176.0) - 8;
    public static final int OUTPUT_SLOT_Y = (int) Math.round((200.0 / TEXTURE_PX) * 178.0) - 8;

    // 26x26 framed lower slots (16x16 vanilla slot hitbox centered at +5,+5 inside each 26x26 frame)
    public static final int PLATE_FRAME_X = 10;
    public static final int PLATE_FRAME_Y = LOWER_PANEL_Y + 14;
    public static final int PLATE_STEP = 28;
    public static final int PLATE_SLOT_X = PLATE_FRAME_X + 5;
    public static final int PLATE_SLOT_Y = PLATE_FRAME_Y + 5;

    public static final int FUEL_FRAME_X = 140;
    public static final int FUEL_FRAME_Y = LOWER_PANEL_Y + 28;
    public static final int FUEL_SLOT_X = FUEL_FRAME_X + 5;
    public static final int FUEL_SLOT_Y = FUEL_FRAME_Y + 5;

    private final @Nullable CoinMintBlockEntity blockEntity;
    private final BlockPos pos;
    private final ContainerLevelAccess access;
    private final ContainerData data;

    public CoinMintMenu(int windowId, Inventory playerInv, CoinMintBlockEntity blockEntity) {
        this(windowId, playerInv, blockEntity, blockEntity.getDataAccess());
    }

    public CoinMintMenu(int windowId, Inventory playerInv, BlockPos pos) {
        this(
                windowId,
                playerInv,
                playerInv.player.level().getBlockEntity(pos) instanceof CoinMintBlockEntity be ? be : null,
                playerInv.player.level().getBlockEntity(pos) instanceof CoinMintBlockEntity be
                        ? be.getDataAccess()
                        : new SimpleContainerData(5)
        );
    }

    private CoinMintMenu(int windowId, Inventory playerInv, @Nullable CoinMintBlockEntity blockEntity, ContainerData data) {
        super(ModMenus.COIN_MINT_MENU.get(), windowId);
        this.blockEntity = blockEntity;
        this.pos = blockEntity != null ? blockEntity.getBlockPos() : BlockPos.ZERO;
        this.access = blockEntity != null
                ? ContainerLevelAccess.create(blockEntity.getLevel(), this.pos)
                : ContainerLevelAccess.NULL;
        this.data = data;
        setupSlots(playerInv);
        addDataSlots(data);
    }

    public static int[] getRingSlotCoords(int ringIndex, int centerX, int centerY, int radius, double rotationDeg) {
        double angleRad = Math.toRadians(-90.0 + ringIndex * 45.0 + rotationDeg);
        double dx = Math.cos(angleRad);
        double dy = Math.sin(angleRad);
        boolean isDiagonal = (ringIndex % 2) != 0;
        int radialAdjust = isDiagonal ? 1 : -2;
        int x = centerX + (int) Math.round(dx * (radius + radialAdjust));
        int y = centerY + (int) Math.round(dy * (radius + radialAdjust));
        return new int[]{x, y};
    }

    private void setupSlots(Inventory playerInv) {
        if (blockEntity != null) {
            var handler = blockEntity.getInventory();

            addSlot(new SlotItemHandler(handler, 4, CENTER_SLOT_X, CENTER_SLOT_Y) {
                @Override
                public boolean mayPlace(@NotNull ItemStack stack) {
                    return stack.getItem() instanceof IngotItem;
                }
            });

            int[] ringBeSlots = {1, 2, 5, 8, 7, 6, 3, 0};
            for (int i = 0; i < RING_SLOTS; i++) {
                int beSlot = ringBeSlots[i];
                int[] coords = getRingSlotCoords(i, CENTER_SLOT_X, CENTER_SLOT_Y, RING_RADIUS, 0.0);
                addSlot(new SlotItemHandler(handler, beSlot, coords[0], coords[1]) {
                    @Override
                    public boolean mayPlace(@NotNull ItemStack stack) {
                        return stack.getItem() instanceof NuggetItem;
                    }
                });
            }

            addSlot(new SlotItemHandler(handler, CoinMintBlockEntity.OUTPUT_SLOT, OUTPUT_SLOT_X, OUTPUT_SLOT_Y) {
                @Override
                public boolean mayPlace(@NotNull ItemStack stack) {
                    return false;
                }
            });

            CoinTier[] tiers = CoinTier.values();
            for (int i = 0; i < CoinMintBlockEntity.PLATE_SLOT_COUNT; i++) {
                CoinTier tier = tiers[i];
                int col = i % 4;
                int row = i / 4;
                int x = PLATE_SLOT_X + col * PLATE_STEP;
                int y = PLATE_SLOT_Y + row * PLATE_STEP;
                addSlot(new SlotItemHandler(handler, CoinMintBlockEntity.PLATE_SLOT_START + i, x, y) {
                    @Override
                    public boolean mayPlace(@NotNull ItemStack stack) {
                        var plateHolder = ModItems.MINTING_PLATES.get(tier.getId());
                        return plateHolder != null
                                && stack.is(plateHolder.get())
                                && blockEntity.canInstallTier(tier);
                    }

                    @Override
                    public boolean mayPickup(@NotNull Player playerIn) {
                        return blockEntity.canRemovePlate(tier) && super.mayPickup(playerIn);
                    }

                    @Override
                    public int getMaxStackSize() {
                        return 1;
                    }
                });
            }

            addSlot(new SlotItemHandler(handler, CoinMintBlockEntity.FUEL_SLOT, FUEL_SLOT_X, FUEL_SLOT_Y) {
                @Override
                public boolean mayPlace(@NotNull ItemStack stack) {
                    return CoinMintBlockEntity.isValidFuel(stack);
                }
            });
        }

        addPlayerInventory(playerInv);
        addPlayerHotbar(playerInv);
    }

    private void addPlayerInventory(Inventory playerInv) {
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlot(new Slot(playerInv, col + row * 9 + 9, 8 + col * 18, 96 + row * 18));
            }
        }
    }

    private void addPlayerHotbar(Inventory playerInv) {
        for (int col = 0; col < 9; col++) {
            addSlot(new Slot(playerInv, col, 8 + col * 18, 154));
        }
    }

    public void handleMintRequest() {
        if (blockEntity != null) {
            blockEntity.startMinting();
        }
    }

    public int getBurnTimeRemaining() {
        return data.get(0);
    }

    public int getBurnTimeTotal() {
        return data.get(1);
    }

    public int getMintProgress() {
        return data.get(2);
    }

    public int getMintMaxTime() {
        return data.get(3);
    }

    public boolean isMintingActive() {
        return data.get(4) != 0;
    }

    @Nullable
    public CoinMintBlockEntity getBlockEntity() {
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
        int machineSlotCount = CoinMintBlockEntity.TOTAL_SLOTS;

        if (index == CoinMintBlockEntity.OUTPUT_SLOT) {
            if (!moveItemStackTo(stack, machineSlotCount, slots.size(), true)) {
                return ItemStack.EMPTY;
            }
            slot.onQuickCraft(stack, original);
            return original;
        }

        if (index < machineSlotCount) {
            if (!slot.mayPickup(player)) {
                return ItemStack.EMPTY;
            }
            if (!moveItemStackTo(stack, machineSlotCount, slots.size(), true)) {
                return ItemStack.EMPTY;
            }
            return original;
        }

        if (stack.getItem() instanceof IngotItem) {
            if (!moveItemStackTo(stack, 0, 1, false)) {
                return ItemStack.EMPTY;
            }
            return original;
        }
        if (stack.getItem() instanceof NuggetItem) {
            if (!moveItemStackTo(stack, 1, 9, false)) {
                return ItemStack.EMPTY;
            }
            return original;
        }

        CoinTier[] tiers = CoinTier.values();
        for (int i = 0; i < tiers.length; i++) {
            var plateHolder = ModItems.MINTING_PLATES.get(tiers[i].getId());
            if (plateHolder != null && stack.is(plateHolder.get())) {
                if (blockEntity != null && !blockEntity.canInstallTier(tiers[i])) {
                    return ItemStack.EMPTY;
                }
                int plateMenuSlot = CoinMintBlockEntity.PLATE_SLOT_START + i;
                if (!moveItemStackTo(stack, plateMenuSlot, plateMenuSlot + 1, false)) {
                    return ItemStack.EMPTY;
                }
                return original;
            }
        }

        if (CoinMintBlockEntity.isValidFuel(stack)) {
            if (!moveItemStackTo(stack, CoinMintBlockEntity.FUEL_SLOT, CoinMintBlockEntity.FUEL_SLOT + 1, false)) {
                return ItemStack.EMPTY;
            }
            return original;
        }

        return ItemStack.EMPTY;
    }

    @Override
    public boolean stillValid(@NotNull Player player) {
        if (blockEntity == null || blockEntity.getMintBlock() == null) {
            return false;
        }
        return stillValid(access, player, blockEntity.getMintBlock());
    }

    public boolean usesCoinMintBlockTag() {
        return blockEntity != null
                && blockEntity.getMintBlock() != null
                && blockEntity.getMintBlock().defaultBlockState().is(ModTags.Blocks.COIN_MINT_BLOCKS);
    }
}