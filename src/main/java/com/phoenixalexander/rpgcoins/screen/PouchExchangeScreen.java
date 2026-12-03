package com.phoenixalexander.rpgcoins.screen;

import com.phoenixalexander.rpgcoins.menu.PouchExchangeMenu;
import com.phoenixalexander.rpgcoins.metallurgy.CoinTier;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

public class PouchExchangeScreen extends AbstractContainerScreen<PouchExchangeMenu> {
    private static final int UI_BG_COLOR = 0xFF2A2B28;
    private static final int UI_BORDER_COLOR = 0xFF141513;
    private static final int SLOT_COLOR = 0xFFB8A47F;
    private static final int SLOT_SHADOW_COLOR = 0xFF7D6E53;
    private static final int SLOT_HIGHLIGHT_COLOR = 0xFFD6C5A5;

    private Button upButton;
    private Button downButton;

    public PouchExchangeScreen(PouchExchangeMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
        this.imageWidth = 176;
        this.imageHeight = 148;
        this.inventoryLabelY = 54;
    }

    @Override
    protected void init() {
        super.init();
        int btnX = this.leftPos + 122;
        this.upButton = Button.builder(Component.literal("^"), btn -> {
            menu.convertExchange(true);
            refreshButtons();
        }).bounds(btnX, this.topPos + 16, 20, 14).build();
        addRenderableWidget(this.upButton);

        this.downButton = Button.builder(Component.literal("v"), btn -> {
            menu.convertExchange(false);
            refreshButtons();
        }).bounds(btnX, this.topPos + 36, 20, 14).build();
        addRenderableWidget(this.downButton);

        refreshButtons();
    }

    @Override
    protected void containerTick() {
        super.containerTick();
        refreshButtons();
    }

    private void refreshButtons() {
        ItemStack input = menu.getExchangeInput();
        CoinTier tier = input.isEmpty() ? null : CoinTier.fromItem(input.getItem());
        if (this.upButton != null) {
            int cost = tier != null ? menu.getUpwardInputCost(tier) : -1;
            this.upButton.active = tier != null && cost > 0 && input.getCount() >= cost;
            this.upButton.setTooltip(Tooltip.create(Component.literal(
                    cost > 0 ? "Convert up (needs " + cost + ")" : "Insert a convertible coin"
            )));
        }
        if (this.downButton != null) {
            int ratio = tier != null ? menu.getDownwardOutputCount(tier) : 0;
            this.downButton.active = tier != null && ratio > 0;
            this.downButton.setTooltip(Tooltip.create(Component.literal(
                    ratio > 0 ? "Convert down (1 -> " + ratio + ")" : "Insert a multi-tier coin"
            )));
        }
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

        for (int row = 0; row < PouchExchangeMenu.POUCH_ROWS; row++) {
            for (int col = 0; col < PouchExchangeMenu.POUCH_COLS; col++) {
                drawSlotBox(graphics, x + PouchExchangeMenu.POUCH_START_X + col * 18, y + PouchExchangeMenu.POUCH_START_Y + row * 18);
            }
        }
        drawSlotBox(graphics, x + PouchExchangeMenu.EXCHANGE_INPUT_X, y + PouchExchangeMenu.EXCHANGE_INPUT_Y);
        drawSlotBox(graphics, x + PouchExchangeMenu.EXCHANGE_OUTPUT_X, y + PouchExchangeMenu.EXCHANGE_OUTPUT_Y);

        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                drawSlotBox(graphics, x + 8 + col * 18, y + PouchExchangeMenu.PLAYER_INV_Y + row * 18);
            }
        }
        for (int col = 0; col < 9; col++) {
            drawSlotBox(graphics, x + 8 + col * 18, y + PouchExchangeMenu.HOTBAR_Y);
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
        long totalCc = 0L;
        for (int i = 0; i < PouchExchangeMenu.POUCH_SLOTS; i++) {
            Slot s = this.menu.slots.get(i);
            if (s.hasItem()) {
                CoinTier t = CoinTier.fromItem(s.getItem().getItem());
                if (t != null) {
                    totalCc += t.getCcValue() * s.getItem().getCount();
                }
            }
        }
        graphics.drawString(this.font, Component.literal("Pouch (" + totalCc + " CC)"), 8, 6, 0xE0D6C3, false);
        graphics.drawString(this.font, Component.literal("Exchange"), 98, 6, 0xE0D6C3, false);
        graphics.drawString(this.font, this.playerInventoryTitle, 8, this.inventoryLabelY, 0xE0D6C3, false);
    }
}