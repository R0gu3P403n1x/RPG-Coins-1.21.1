package com.phoenixalexander.rpgcoins.screen;

import com.phoenixalexander.rpgcoins.menu.CoinPouchMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import org.jetbrains.annotations.NotNull;

public class CoinPouchScreen extends AbstractContainerScreen<CoinPouchMenu> {
    private static final int UI_BG_COLOR = 0xFF2A2B28;
    private static final int UI_BORDER_COLOR = 0xFF141513;
    private static final int SLOT_COLOR = 0xFFB8A47F;
    private static final int SLOT_SHADOW_COLOR = 0xFF7D6E53;
    private static final int SLOT_HIGHLIGHT_COLOR = 0xFFD6C5A5;

    public CoinPouchScreen(CoinPouchMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
        this.imageWidth = 176;
        this.imageHeight = 148;
        this.inventoryLabelY = 54;
    }

    @Override
    protected void renderBg(@NotNull GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        int x = this.leftPos;
        int y = this.topPos;
        int w = this.imageWidth;
        int h = this.imageHeight;

        graphics.fill(x, y, x + w, y + h, UI_BORDER_COLOR);
        graphics.fill(x + 1, y + 1, x + w - 1, y + h - 1, UI_BG_COLOR);
        graphics.fill(x + 2, y + 2, x + w - 2, y + 3, 0xFF454742);

        for (int row = 0; row < CoinPouchMenu.POUCH_ROWS; row++) {
            for (int col = 0; col < CoinPouchMenu.POUCH_COLS; col++) {
                drawSlotBox(graphics, x + CoinPouchMenu.POUCH_START_X + col * 18, y + CoinPouchMenu.POUCH_START_Y + row * 18);
            }
        }
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                drawSlotBox(graphics, x + 8 + col * 18, y + CoinPouchMenu.PLAYER_INV_Y + row * 18);
            }
        }
        for (int col = 0; col < 9; col++) {
            drawSlotBox(graphics, x + 8 + col * 18, y + CoinPouchMenu.HOTBAR_Y);
        }
    }

    private static void drawSlotBox(GuiGraphics graphics, int slotX, int slotY) {
        int bx = slotX - 1;
        int by = slotY - 1;
        graphics.fill(bx, by, bx + 18, by + 18, SLOT_SHADOW_COLOR);
        graphics.fill(bx + 1, by + 1, bx + 18, by + 18, SLOT_HIGHLIGHT_COLOR);
        graphics.fill(bx + 1, by + 1, bx + 17, by + 17, SLOT_COLOR);
    }

    @Override
    public void render(@NotNull GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(graphics, mouseX, mouseY, partialTick);
        super.render(graphics, mouseX, mouseY, partialTick);
        this.renderTooltip(graphics, mouseX, mouseY);
    }

    @Override
    protected void renderLabels(@NotNull GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawString(this.font, this.title, 8, 6, 0xE0D6C3, false);
        graphics.drawString(this.font, this.playerInventoryTitle, 8, this.inventoryLabelY, 0xE0D6C3, false);
    }
}