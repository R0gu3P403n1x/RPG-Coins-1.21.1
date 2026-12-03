package com.phoenixalexander.rpgcoins.screen;

import com.mojang.blaze3d.systems.RenderSystem;
import com.phoenixalexander.rpgcoins.RPGCoins;
import com.phoenixalexander.rpgcoins.block.CoinMintBlockEntity;
import com.phoenixalexander.rpgcoins.client.TintHandlers;
import com.phoenixalexander.rpgcoins.menu.CoinMintMenu;
import com.phoenixalexander.rpgcoins.metallurgy.CoinTier;
import com.phoenixalexander.rpgcoins.network.MintCoinPayload;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.NotNull;

import java.util.Optional;

public class CoinMintScreen extends AbstractContainerScreen<CoinMintMenu> {
    private static final ResourceLocation BASE_TEXTURE =
            ResourceLocation.fromNamespaceAndPath(RPGCoins.MODID, "textures/gui/coin_mint.png");
    private static final ResourceLocation TRIM_TEXTURE =
            ResourceLocation.fromNamespaceAndPath(RPGCoins.MODID, "textures/gui/coin_mint_trim.png");
    private static final ResourceLocation BUTTON_TEXTURE =
            ResourceLocation.fromNamespaceAndPath(RPGCoins.MODID, "textures/gui/coin_mint_btn.png");

    private Button mintButton;

    public CoinMintScreen(CoinMintMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
        this.imageWidth = 176;
        this.imageHeight = CoinMintMenu.MAIN_PANEL_HEIGHT + CoinMintMenu.LOWER_PANEL_HEIGHT;
        this.inventoryLabelY = 84;
    }

    private final class TierMintButton extends Button {
        private TierMintButton(int x, int y, int width, int height, Component message, OnPress onPress) {
            super(x, y, width, height, message, onPress, DEFAULT_NARRATION);
        }

        @Override
        protected void renderWidget(@NotNull GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
            int tierColor = getMintTierColor();
            float shade = this.active ? (this.isHoveredOrFocused() ? 1.0F : 0.88F) : 0.45F;
            int tinted = applyShade(tierColor, shade);
            float r = ((tinted >> 16) & 0xFF) / 255.0F;
            float g = ((tinted >> 8) & 0xFF) / 255.0F;
            float b = (tinted & 0xFF) / 255.0F;

            RenderSystem.enableBlend();
            RenderSystem.setShaderColor(r, g, b, 1.0F);
            graphics.blit(BUTTON_TEXTURE, this.getX(), this.getY(), 0, 0, this.width, this.height, this.width, this.height);
            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
            RenderSystem.disableBlend();
        }
    }

    @Override
    protected void init() {
        super.init();
        int btnW = 64;
        int btnH = 16;
        int btnCenterX = (int) Math.round((760.0 / CoinMintMenu.TEXTURE_PX) * this.imageWidth);
        int btnCenterY = (int) Math.round((370.0 / CoinMintMenu.TEXTURE_PX) * CoinMintMenu.MAIN_PANEL_HEIGHT);
        int btnX = this.leftPos + btnCenterX - (btnW / 2);
        int btnY = this.topPos + btnCenterY - (btnH / 2);

        this.mintButton = new TierMintButton(btnX, btnY, btnW, btnH, Component.literal("MINT COINS"), btn ->
                PacketDistributor.sendToServer(new MintCoinPayload()));
        addRenderableWidget(this.mintButton);
        refreshMintButton();
    }

    @Override
    protected void containerTick() {
        super.containerTick();
        refreshMintButton();
    }

    private void refreshMintButton() {
        if (this.mintButton == null) {
            return;
        }
        CoinMintBlockEntity be = menu.getBlockEntity();
        Optional<CoinMintBlockEntity.MintMatch> match = be != null ? be.findValidMintMatch() : Optional.empty();
        boolean active = menu.isMintingActive();
        this.mintButton.active = !active && match.isPresent();

        if (active) {
            int max = Math.max(1, menu.getMintMaxTime());
            int pct = Math.min(100, Math.round((menu.getMintProgress() * 100.0F) / max));
            this.mintButton.setTooltip(Tooltip.create(Component.literal("Minting in progress (" + pct + "%)")));
        } else if (match.isPresent()) {
            CoinMintBlockEntity.MintMatch m = match.get();
            double seconds = m.craftTicks() / 20.0;
            this.mintButton.setTooltip(Tooltip.create(Component.literal(
                    "Mint up to " + m.maxCrafts() + "x " + m.tier().getDisplayName()
                            + " (" + seconds + "s, " + m.fuelPerCoin() + " fuel each)"
            )));
        } else {
            this.mintButton.setTooltip(Tooltip.create(Component.literal(
                    "Requires matching ingot + 8 nuggets, installed plate, and fuel"
            )));
        }
    }

    private int getMintTierColor() {
        CoinMintBlockEntity be = menu.getBlockEntity();
        CoinTier tier = be != null ? be.getHighestInstalledTier() : null;
        return tier != null ? TintHandlers.getCoinTintColor(tier) : 0xFF8A8A8A;
    }

    private static int applyShade(int argb, float factor) {
        int r = Math.clamp(Math.round(((argb >> 16) & 0xFF) * factor), 0, 255);
        int g = Math.clamp(Math.round(((argb >> 8) & 0xFF) * factor), 0, 255);
        int b = Math.clamp(Math.round((argb & 0xFF) * factor), 0, 255);
        return 0xFF000000 | (r << 16) | (g << 8) | b;
    }

    @Override
    protected void renderBg(@NotNull GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        int mainH = CoinMintMenu.MAIN_PANEL_HEIGHT;
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        graphics.blit(BASE_TEXTURE, this.leftPos, this.topPos, 0, 0, this.imageWidth, mainH, this.imageWidth, mainH);

        int tint = getMintTierColor();
        float r = ((tint >> 16) & 0xFF) / 255.0F;
        float g = ((tint >> 8) & 0xFF) / 255.0F;
        float b = (tint & 0xFF) / 255.0F;

        RenderSystem.enableBlend();
        RenderSystem.setShaderColor(r, g, b, 1.0F);
        graphics.blit(TRIM_TEXTURE, this.leftPos, this.topPos, 0, 0, this.imageWidth, mainH, this.imageWidth, mainH);
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        RenderSystem.disableBlend();

        int barX = this.leftPos + 98;
        int barY = this.topPos + 74;
        int barW = 64;
        int barH = 4;
        graphics.fill(barX, barY, barX + barW, barY + barH, 0xFF1B1C1A);
        int maxTime = menu.getMintMaxTime();
        if (maxTime > 0 && menu.getMintProgress() > 0) {
            int filled = Math.min(barW, Math.round((menu.getMintProgress() * (float) barW) / maxTime));
            graphics.fill(barX, barY, barX + filled, barY + barH, tint);
        }

        int lowerX = this.leftPos;
        int lowerY = this.topPos + CoinMintMenu.LOWER_PANEL_Y;
        int lowerW = this.imageWidth;
        int lowerH = CoinMintMenu.LOWER_PANEL_HEIGHT;

        graphics.fill(lowerX, lowerY, lowerX + lowerW, lowerY + lowerH, 0xFF2A2B28);
        graphics.fill(lowerX, lowerY, lowerX + lowerW, lowerY + 2, 0xFF181917);
        graphics.fill(lowerX + 1, lowerY + 2, lowerX + lowerW - 1, lowerY + lowerH - 1, 0xFF343632);

        CoinTier[] tiers = CoinTier.values();
        for (int i = 0; i < CoinMintBlockEntity.PLATE_SLOT_COUNT; i++) {
            int col = i % 4;
            int row = i / 4;
            int frameX = this.leftPos + CoinMintMenu.PLATE_FRAME_X + col * CoinMintMenu.PLATE_STEP;
            int frameY = this.topPos + CoinMintMenu.PLATE_FRAME_Y + row * CoinMintMenu.PLATE_STEP;
            int tierColor = TintHandlers.getCoinTintColor(tiers[i]);
            drawPlateSlotFrame(graphics, frameX, frameY, tierColor);
        }

        int fuelFrameX = this.leftPos + CoinMintMenu.FUEL_FRAME_X;
        int fuelFrameY = this.topPos + CoinMintMenu.FUEL_FRAME_Y;
        drawPlateSlotFrame(graphics, fuelFrameX, fuelFrameY, 0xFFD97724);

        int meterX = fuelFrameX - 9;
        int meterY = fuelFrameY;
        int meterW = 5;
        int meterH = 26;
        graphics.fill(meterX, meterY, meterX + meterW, meterY + meterH, 0xFF1B1C1A);
        int burnTotal = menu.getBurnTimeTotal();
        int burnRem = menu.getBurnTimeRemaining();
        if (burnTotal > 0 && burnRem > 0) {
            int burnFill = Math.min(meterH, Math.round((burnRem * (float) meterH) / burnTotal));
            graphics.fill(meterX, meterY + (meterH - burnFill), meterX + meterW, meterY + meterH, 0xFFFF8C24);
        }
    }

    private static void drawPlateSlotFrame(GuiGraphics graphics, int x, int y, int borderColor) {
        graphics.fill(x, y, x + 26, y + 26, borderColor);
        graphics.fill(x + 2, y + 2, x + 24, y + 24, 0xFF1F201D);
        graphics.fill(x + 3, y + 3, x + 23, y + 23, 0xFFB8A47F);
    }

    @Override
    protected void renderSlot(@NotNull GuiGraphics graphics, @NotNull Slot slot) {
        int index = slot.index;
        if (index >= CoinMintBlockEntity.PLATE_SLOT_START && index <= CoinMintBlockEntity.FUEL_SLOT) {
            ItemStack stack = slot.getItem();
            if (!stack.isEmpty()) {
                graphics.pose().pushPose();
                graphics.pose().translate(slot.x - 4, slot.y - 4, 0.0F);
                graphics.pose().scale(1.5F, 1.5F, 1.0F);
                graphics.renderItem(stack, 0, 0);
                graphics.renderItemDecorations(this.font, stack, 0, 0);
                graphics.pose().popPose();
            }
            return;
        }
        super.renderSlot(graphics, slot);
    }

    @Override
    public void render(@NotNull GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(graphics, mouseX, mouseY, partialTick);
        super.render(graphics, mouseX, mouseY, partialTick);
        this.renderTooltip(graphics, mouseX, mouseY);
    }

    @Override
    protected void renderLabels(@NotNull GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawString(this.font, this.title, 8, 6, 0x404040, false);
        graphics.drawString(this.font, this.playerInventoryTitle, 8, this.inventoryLabelY, 0x404040, false);
        graphics.drawString(this.font, Component.literal("Plates"), 10, CoinMintMenu.LOWER_PANEL_Y + 4, 0xE0D6C3, false);
        graphics.drawString(this.font, Component.literal("Fuel"), 142, CoinMintMenu.LOWER_PANEL_Y + 17, 0xE0D6C3, false);
    }
}