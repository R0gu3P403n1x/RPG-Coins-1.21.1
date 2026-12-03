package com.phoenixalexander.rpgcoins.screen;

import com.mojang.blaze3d.systems.RenderSystem;
import com.phoenixalexander.rpgcoins.block.CurrencyExchangeBlockEntity;
import com.phoenixalexander.rpgcoins.menu.CurrencyExchangeMenu;
import com.phoenixalexander.rpgcoins.metallurgy.CoinTier;
import com.phoenixalexander.rpgcoins.network.ConvertCurrencyPayload;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public class CurrencyExchangeScreen extends AbstractContainerScreen<CurrencyExchangeMenu> {
    private static final int INPUT_SLOT_X = 44;
    private static final int INPUT_SLOT_Y = 35;
    private static final int OUTPUT_SLOT_X = 116;
    private static final int OUTPUT_SLOT_Y = 35;

    private static final int UI_BG_COLOR = 0xFF2A2B28;
    private static final int UI_BORDER_COLOR = 0xFF141513;
    private static final int SLOT_COLOR = 0xFFB8A47F;
    private static final int SLOT_SHADOW_COLOR = 0xFF7D6E53;
    private static final int SLOT_HIGHLIGHT_COLOR = 0xFFD6C5A5;

    private Button upButton;
    private Button downButton;
    private ItemStack previewOutput = ItemStack.EMPTY;

    public CurrencyExchangeScreen(CurrencyExchangeMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
        this.imageWidth = 176;
        this.imageHeight = 166;
    }

    private static final class ArrowButton extends Button {
        private final boolean pointingUp;

        private ArrowButton(int x, int y, int width, int height, boolean pointingUp, Component narration, OnPress onPress) {
            super(x, y, width, height, narration, onPress, DEFAULT_NARRATION);
            this.pointingUp = pointingUp;
        }

        @Override
        protected void renderWidget(@NotNull GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
            int bg = !this.active
                    ? 0xFF3A3B37
                    : (this.isHoveredOrFocused() ? 0xFF6B6352 : 0xFF4F4A3E);
            int topEdge = this.active ? 0xFF8C8470 : 0xFF4D4E4A;
            int bottomEdge = 0xFF1E1F1C;

            graphics.fill(this.getX(), this.getY(), this.getX() + this.width, this.getY() + this.height, bg);
            graphics.fill(this.getX(), this.getY(), this.getX() + this.width, this.getY() + 1, topEdge);
            graphics.fill(this.getX(), this.getY(), this.getX() + 1, this.getY() + this.height, topEdge);
            graphics.fill(this.getX(), this.getY() + this.height - 1, this.getX() + this.width, this.getY() + this.height, bottomEdge);
            graphics.fill(this.getX() + this.width - 1, this.getY(), this.getX() + this.width, this.getY() + this.height, bottomEdge);

            int arrowColor = !this.active
                    ? 0xFF787874
                    : (this.isHoveredOrFocused() ? 0xFFFFE58F : 0xFFE6DEC8);

            int cx = this.getX() + (this.width / 2);
            int cy = this.getY() + (this.height / 2);

            if (pointingUp) {
                // Symmetric 5-row upward chevron/triangle
                graphics.fill(cx - 1, cy - 3, cx + 1, cy - 2, arrowColor);
                graphics.fill(cx - 2, cy - 2, cx + 2, cy - 1, arrowColor);
                graphics.fill(cx - 3, cy - 1, cx + 3, cy, arrowColor);
                graphics.fill(cx - 4, cy, cx + 4, cy + 1, arrowColor);
                graphics.fill(cx - 5, cy + 1, cx + 5, cy + 2, arrowColor);
            } else {
                // Symmetric 5-row downward chevron/triangle
                graphics.fill(cx - 5, cy - 2, cx + 5, cy - 1, arrowColor);
                graphics.fill(cx - 4, cy - 1, cx + 4, cy, arrowColor);
                graphics.fill(cx - 3, cy, cx + 3, cy + 1, arrowColor);
                graphics.fill(cx - 2, cy + 1, cx + 2, cy + 2, arrowColor);
                graphics.fill(cx - 1, cy + 2, cx + 1, cy + 3, arrowColor);
            }
        }
    }

    @Override
    protected void init() {
        super.init();
        int centerX = this.leftPos + 79;

        this.upButton = new ArrowButton(centerX, this.topPos + 20, 20, 18, true, Component.literal("Convert Up"), btn ->
                PacketDistributor.sendToServer(new ConvertCurrencyPayload(true)));
        addRenderableWidget(this.upButton);

        this.downButton = new ArrowButton(centerX, this.topPos + 46, 20, 18, false, Component.literal("Convert Down"), btn ->
                PacketDistributor.sendToServer(new ConvertCurrencyPayload(false)));
        addRenderableWidget(this.downButton);

        refreshButtonStatesAndTooltips();
    }

    @Override
    protected void containerTick() {
        super.containerTick();
        refreshButtonStatesAndTooltips();
    }

    private void refreshButtonStatesAndTooltips() {
        if (this.upButton != null) {
            this.upButton.active = !calculatePreview(true).isEmpty();
            this.upButton.setTooltip(createTooltip(buildUpTooltipLines()));
        }
        if (this.downButton != null) {
            this.downButton.active = !calculatePreview(false).isEmpty();
            this.downButton.setTooltip(createTooltip(buildDownTooltipLines()));
        }
    }

    private static Tooltip createTooltip(List<Component> lines) {
        Component combined = Component.empty();
        for (int i = 0; i < lines.size(); i++) {
            if (i > 0) {
                combined = combined.copy().append(Component.literal("\n"));
            }
            combined = combined.copy().append(lines.get(i));
        }
        return Tooltip.create(combined);
    }

    private List<Component> buildUpTooltipLines() {
        CurrencyExchangeBlockEntity be = menu.getBlockEntity();
        ItemStack input = menu.getInputStack();
        if (be == null || input.isEmpty()) {
            return List.of(Component.literal("Insert a coin to convert"));
        }

        CoinTier tier = CoinTier.fromItem(input.getItem());
        if (tier == null) {
            return List.of(Component.literal("Invalid item"));
        }

        if (!tier.canExchangeUpward()) {
            return List.of(Component.literal("No higher tier available"));
        }

        CoinTier next = tier.nextHigher();
        if (next == null) {
            return List.of(Component.literal("No higher tier available"));
        }

        long baseRatio = next.getCcValue() / tier.getCcValue();
        int cost = be.getUpwardInputCost(tier);
        int commissionPct = (int) Math.round(be.getUpwardCommissionRate() * 100.0);
        int conversions = cost > 0 ? (input.getCount() / cost) : 0;

        return List.of(
                Component.literal("Convert " + tier.getDisplayName() + " -> " + next.getDisplayName()),
                Component.literal("Base rate: " + baseRatio),
                Component.literal("Commission: " + commissionPct + "%"),
                Component.literal("Total cost: " + cost),
                Component.literal("You can convert: " + conversions + " times")
        );
    }

    private List<Component> buildDownTooltipLines() {
        CurrencyExchangeBlockEntity be = menu.getBlockEntity();
        ItemStack input = menu.getInputStack();
        if (be == null || input.isEmpty()) {
            return List.of(Component.literal("Insert a coin to convert"));
        }

        CoinTier tier = CoinTier.fromItem(input.getItem());
        if (tier == null) {
            return List.of(Component.literal("Invalid item"));
        }

        CoinTier lower = tier.nextLower();
        int rate = be.getDownwardOutputCount(tier);
        if (lower == null || rate <= 0) {
            return List.of(Component.literal("No lower tier available"));
        }

        long produced = (long) input.getCount() * (long) rate;
        int maxStack = new ItemStack(lower.getItem()).getMaxStackSize();
        int cappedProduced = (int) Math.min(maxStack, produced);

        return List.of(
                Component.literal("Convert " + tier.getDisplayName() + " -> " + lower.getDisplayName()),
                Component.literal("Rate: " + rate),
                Component.literal("You will receive: " + cappedProduced)
        );
    }

    private ItemStack calculatePreview(boolean convertUp) {
        CurrencyExchangeBlockEntity be = menu.getBlockEntity();
        ItemStack input = menu.getInputStack();
        if (be == null || input.isEmpty()) {
            return ItemStack.EMPTY;
        }

        CoinTier sourceTier = CoinTier.fromItem(input.getItem());
        if (sourceTier == null) {
            return ItemStack.EMPTY;
        }

        CoinTier targetTier = convertUp ? sourceTier.nextHigher() : sourceTier.nextLower();
        if (targetTier == null) {
            return ItemStack.EMPTY;
        }

        if (convertUp && !sourceTier.canExchangeUpward()) {
            return ItemStack.EMPTY;
        }

        int idealProduced;
        if (convertUp) {
            int cost = be.getUpwardInputCost(sourceTier);
            if (cost <= 0) {
                return ItemStack.EMPTY;
            }
            idealProduced = input.getCount() / cost;
        } else {
            int rate = be.getDownwardOutputCount(sourceTier);
            if (rate <= 0) {
                return ItemStack.EMPTY;
            }
            long total = (long) input.getCount() * (long) rate;
            idealProduced = (int) Math.min(Integer.MAX_VALUE, total);
        }

        if (idealProduced <= 0) {
            return ItemStack.EMPTY;
        }

        Item targetItem = targetTier.getItem();
        ItemStack output = menu.getOutputStack();
        int maxStack = new ItemStack(targetItem).getMaxStackSize();
        int canFit = output.isEmpty()
                ? maxStack
                : (output.is(targetItem) ? maxStack - output.getCount() : 0);
        if (canFit <= 0) {
            return ItemStack.EMPTY;
        }

        int actualProduced = Math.min(idealProduced, canFit);
        if (actualProduced <= 0) {
            return ItemStack.EMPTY;
        }

        return new ItemStack(targetItem, actualProduced);
    }

    private void drawSlotBox(GuiGraphics graphics, int x, int y) {
        graphics.fill(x - 1, y - 1, x + 17, y + 17, SLOT_COLOR);
        graphics.fill(x - 1, y - 1, x + 17, y, SLOT_SHADOW_COLOR);
        graphics.fill(x - 1, y - 1, x, y + 17, SLOT_SHADOW_COLOR);
        graphics.fill(x, y + 16, x + 17, y + 17, SLOT_HIGHLIGHT_COLOR);
        graphics.fill(x + 16, y, x + 17, y + 17, SLOT_HIGHLIGHT_COLOR);
    }

    @Override
    protected void renderBg(@NotNull GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        int x0 = this.leftPos;
        int y0 = this.topPos;
        int x1 = x0 + this.imageWidth;
        int y1 = y0 + this.imageHeight;

        graphics.fill(x0, y0, x1, y1, UI_BG_COLOR);
        graphics.renderOutline(x0, y0, this.imageWidth, this.imageHeight, UI_BORDER_COLOR);

        drawSlotBox(graphics, x0 + INPUT_SLOT_X, y0 + INPUT_SLOT_Y);
        drawSlotBox(graphics, x0 + OUTPUT_SLOT_X, y0 + OUTPUT_SLOT_Y);

        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                drawSlotBox(graphics, x0 + 8 + col * 18, y0 + 84 + row * 18);
            }
        }
        for (int col = 0; col < 9; col++) {
            drawSlotBox(graphics, x0 + 8 + col * 18, y0 + 142);
        }
    }

    @Override
    public void render(@NotNull GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(graphics, mouseX, mouseY, partialTick);
        super.render(graphics, mouseX, mouseY, partialTick);

        if (this.upButton != null && this.upButton.isHovered()) {
            this.previewOutput = calculatePreview(true);
        } else if (this.downButton != null && this.downButton.isHovered()) {
            this.previewOutput = calculatePreview(false);
        } else {
            this.previewOutput = ItemStack.EMPTY;
        }

        if (!this.previewOutput.isEmpty()) {
            int drawX = this.leftPos + OUTPUT_SLOT_X;
            int drawY = this.topPos + OUTPUT_SLOT_Y;

            graphics.pose().pushPose();
            graphics.pose().translate(0.0F, 0.0F, 200.0F);
            RenderSystem.enableBlend();
            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 0.5F);

            graphics.renderFakeItem(this.previewOutput, drawX, drawY);
            graphics.renderItemDecorations(this.font, this.previewOutput, drawX, drawY);

            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
            RenderSystem.disableBlend();
            graphics.pose().popPose();
        }

        this.renderTooltip(graphics, mouseX, mouseY);
    }

    @Override
    protected void renderLabels(@NotNull GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawString(this.font, this.title, 8, 6, 0xE6DEC8, false);
        graphics.drawString(this.font, this.playerInventoryTitle, 8, 72, 0xE6DEC8, false);
    }
}