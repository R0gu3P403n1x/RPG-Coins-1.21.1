package com.phoenixalexander.rpgcoins.screen;

import com.mojang.blaze3d.systems.RenderSystem;
import com.phoenixalexander.rpgcoins.RPGCoins;
import com.phoenixalexander.rpgcoins.block.CurrencyExchangeBlockEntity;
import com.phoenixalexander.rpgcoins.menu.CurrencyExchangeMenu;
import com.phoenixalexander.rpgcoins.metallurgy.CoinTier;
import com.phoenixalexander.rpgcoins.network.ConvertCurrencyPayload;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.NotNull;

public class CurrencyExchangeScreen extends AbstractContainerScreen<CurrencyExchangeMenu> {
    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath(RPGCoins.MODID, "textures/gui/currency_exchange.png");

    private Button upButton;
    private Button downButton;

    public CurrencyExchangeScreen(CurrencyExchangeMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
        this.imageWidth = 176;
        this.imageHeight = 166;
    }

    @Override
    protected void init() {
        super.init();
        int centerX = this.leftPos + 79;

        this.upButton = Button.builder(Component.literal("▲"), btn ->
                        PacketDistributor.sendToServer(new ConvertCurrencyPayload(true)))
                .bounds(centerX, this.topPos + 20, 20, 18)
                .build();
        addRenderableWidget(this.upButton);

        this.downButton = Button.builder(Component.literal("▼"), btn ->
                        PacketDistributor.sendToServer(new ConvertCurrencyPayload(false)))
                .bounds(centerX, this.topPos + 46, 20, 18)
                .build();
        addRenderableWidget(this.downButton);
    }

    @Override
    protected void containerTick() {
        super.containerTick();
        if (this.upButton != null) {
            this.upButton.active = canConvertUp();
        }
        if (this.downButton != null) {
            this.downButton.active = canConvertDown();
        }
    }

    private boolean canConvertUp() {
        CurrencyExchangeBlockEntity be = menu.getBlockEntity();
        ItemStack input = menu.getInputStack();
        if (be == null || input.isEmpty()) {
            return false;
        }
        CoinTier tier = CoinTier.fromItem(input.getItem());
        if (tier == null || !tier.canExchangeUpward()) {
            return false;
        }
        int cost = be.getUpwardInputCost(tier);
        return cost > 0 && input.getCount() >= cost;
    }

    private boolean canConvertDown() {
        CurrencyExchangeBlockEntity be = menu.getBlockEntity();
        ItemStack input = menu.getInputStack();
        if (be == null || input.isEmpty()) {
            return false;
        }
        CoinTier tier = CoinTier.fromItem(input.getItem());
        return tier != null && tier.nextLower() != null && be.getDownwardOutputCount(tier) > 0;
    }

    @Override
    protected void renderBg(@NotNull GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        RenderSystem.setShaderTexture(0, TEXTURE);
        graphics.blit(TEXTURE, this.leftPos, this.topPos, 0, 0, this.imageWidth, this.imageHeight);
    }

    @Override
    public void render(@NotNull GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        this.renderTooltip(graphics, mouseX, mouseY);
    }

    @Override
    protected void renderLabels(@NotNull GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawString(this.font, this.title, 8, 6, 0x404040, false);
        graphics.drawString(this.font, this.playerInventoryTitle, 8, 72, 0x404040, false);
    }
}