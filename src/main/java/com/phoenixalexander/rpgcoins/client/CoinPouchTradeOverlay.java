package com.phoenixalexander.rpgcoins.client;

import com.phoenixalexander.rpgcoins.RPGCoins;
import com.phoenixalexander.rpgcoins.item.CoinPouchItem;
import com.phoenixalexander.rpgcoins.metallurgy.CoinTier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ScreenEvent;

import java.util.Locale;

@EventBusSubscriber(modid = RPGCoins.MODID, value = Dist.CLIENT)
public final class CoinPouchTradeOverlay {
    private static final int COLS = 4;
    private static final int ROWS = 2;
    private static final int SLOT_SIZE = 18;
    private static final int PANEL_WIDTH = 104;
    private static final int PANEL_HEIGHT = 68;

    private static final int PANEL_BG = 0xE62A2B28;
    private static final int PANEL_BORDER = 0xFF141513;
    private static final int PANEL_HIGHLIGHT = 0xFF454742;
    private static final int SLOT_BG = 0xFFB8A47F;
    private static final int SLOT_SHADOW = 0xFF7D6E53;
    private static final int SLOT_LIGHT = 0xFFD6C5A5;

    private CoinPouchTradeOverlay() {}

    @SubscribeEvent
    public static void onScreenRenderPost(ScreenEvent.Render.Post event) {
        Screen screen = event.getScreen();
        if (!isTradeScreen(screen)) {
            return;
        }

        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) {
            return;
        }

        ItemStack pouchStack = findFirstPouch(mc.player.getInventory());
        if (pouchStack.isEmpty()) {
            return;
        }

        GuiGraphics graphics = event.getGuiGraphics();
        Font font = mc.font;

        int x = Math.max(6, (screen.width / 2) - PANEL_WIDTH - 48);
        int y = Math.max(6, (screen.height - PANEL_HEIGHT) / 2);

        graphics.pose().pushPose();
        graphics.pose().translate(0.0F, 0.0F, 300.0F);

        graphics.fill(x, y, x + PANEL_WIDTH, y + PANEL_HEIGHT, PANEL_BORDER);
        graphics.fill(x + 1, y + 1, x + PANEL_WIDTH - 1, y + PANEL_HEIGHT - 1, PANEL_BG);
        graphics.fill(x + 2, y + 2, x + PANEL_WIDTH - 2, y + 3, PANEL_HIGHLIGHT);

        graphics.drawString(font, Component.literal("Coin Pouch"), x + 6, y + 5, 0xE0D6C3, false);

        NonNullList<ItemStack> items = NonNullList.withSize(CoinPouchItem.POUCH_SLOTS, ItemStack.EMPTY);
        pouchStack.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY).copyInto(items);

        int gridStartX = x + 16;
        int gridStartY = y + 17;
        long totalCc = 0L;

        for (int row = 0; row < ROWS; row++) {
            for (int col = 0; col < COLS; col++) {
                int idx = col + row * COLS;
                int sx = gridStartX + col * SLOT_SIZE;
                int sy = gridStartY + row * SLOT_SIZE;

                graphics.fill(sx - 1, sy - 1, sx + 17, sy + 17, SLOT_SHADOW);
                graphics.fill(sx, sy, sx + 17, sy + 17, SLOT_LIGHT);
                graphics.fill(sx, sy, sx + 16, sy + 16, SLOT_BG);

                ItemStack coinStack = idx < items.size() ? items.get(idx) : ItemStack.EMPTY;
                if (!coinStack.isEmpty()) {
                    CoinTier tier = CoinTier.fromItem(coinStack.getItem());
                    if (tier != null) {
                        totalCc += tier.getCcValue() * (long) coinStack.getCount();
                    }
                    graphics.renderFakeItem(coinStack, sx, sy);
                    graphics.renderItemDecorations(font, coinStack, sx, sy);
                }
            }
        }

        graphics.drawString(font, Component.literal("Value: " + totalCc + " CC"), x + 6, y + PANEL_HEIGHT - 11, 0xD6C5A5, false);
        graphics.pose().popPose();
    }

    private static boolean isTradeScreen(Screen screen) {
        if (screen == null) {
            return false;
        }
        String className = screen.getClass().getName().toLowerCase(Locale.ROOT);
        String title = screen.getTitle().getString().toLowerCase(Locale.ROOT);
        return className.contains("merchant")
                || className.contains("trade")
                || className.contains("nomad")
                || title.contains("nomad wares")
                || title.contains("trade");
    }

    private static ItemStack findFirstPouch(Inventory inv) {
        for (int i = 0; i < inv.getContainerSize(); i++) {
            ItemStack stack = inv.getItem(i);
            if (!stack.isEmpty() && stack.getItem() instanceof CoinPouchItem) {
                return stack;
            }
        }
        return ItemStack.EMPTY;
    }
}