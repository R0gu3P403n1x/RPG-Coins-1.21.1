package com.phoenixalexander.rpgcoins.item;

import com.phoenixalexander.rpgcoins.menu.CoinPouchMenu;
import com.phoenixalexander.rpgcoins.menu.PouchExchangeMenu;
import com.phoenixalexander.rpgcoins.metallurgy.CoinTier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public class CoinPouchItem extends Item {
    public static final int POUCH_SLOTS = 8;
    public static final int SLOT_MULTIPLIER = 4;

    public CoinPouchItem(Properties properties) {
        super(properties.stacksTo(1));
    }

    public static boolean isValidCoin(ItemStack stack) {
        return !stack.isEmpty() && CoinTier.fromItem(stack.getItem()) != null;
    }

    @Override
    public void appendHoverText(@NotNull ItemStack stack, @NotNull TooltipContext context, @NotNull List<Component> tooltip, @NotNull TooltipFlag flag) {
        ItemContainerContents contents = stack.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY);
        long totalCc = 0L;
        int coinCount = 0;
        for (ItemStack item : contents.nonEmptyItems()) {
            CoinTier tier = CoinTier.fromItem(item.getItem());
            if (tier != null) {
                totalCc += tier.getCcValue() * item.getCount();
                coinCount += item.getCount();
            }
        }
        tooltip.add(Component.literal("Holds up to " + (64 * SLOT_MULTIPLIER) + " coins per slot (8 slots)"));
        tooltip.add(Component.literal("Stored: " + coinCount + " coins (" + totalCc + " CC value)"));
    }

    @Override
    public @NotNull InteractionResultHolder<ItemStack> use(@NotNull Level level, @NotNull Player player, @NotNull InteractionHand hand) {
        ItemStack pouchStack = player.getItemInHand(hand);
        if (!level.isClientSide) {
            int slotIndex = hand == InteractionHand.MAIN_HAND
                    ? player.getInventory().selected
                    : net.minecraft.world.entity.player.Inventory.SLOT_OFFHAND;
            if (player.isShiftKeyDown()) {
                BlockPos nearbyExchange = findNearbyExchangePos(level, player.blockPosition());
                player.openMenu(
                        new SimpleMenuProvider(
                                (windowId, playerInv, p) -> new PouchExchangeMenu(windowId, playerInv, slotIndex, nearbyExchange),
                                pouchStack.getHoverName()
                        ),
                        buf -> {
                            buf.writeVarInt(slotIndex);
                            buf.writeBlockPos(nearbyExchange);
                        }
                );
            } else {
                player.openMenu(
                        new SimpleMenuProvider(
                                (windowId, playerInv, p) -> new CoinPouchMenu(windowId, playerInv, slotIndex),
                                pouchStack.getHoverName()
                        ),
                        buf -> buf.writeVarInt(slotIndex)
                );
            }
        }
        return InteractionResultHolder.sidedSuccess(pouchStack, level.isClientSide);
    }

    private static BlockPos findNearbyExchangePos(Level level, BlockPos center) {
        for (int dx = -4; dx <= 4; dx++) {
            for (int dy = -2; dy <= 2; dy++) {
                for (int dz = -4; dz <= 4; dz++) {
                    BlockPos pos = center.offset(dx, dy, dz);
                    if (level.getBlockEntity(pos) instanceof com.phoenixalexander.rpgcoins.block.CurrencyExchangeBlockEntity) {
                        return pos;
                    }
                }
            }
        }
        return BlockPos.ZERO;
    }
}