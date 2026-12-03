package com.phoenixalexander.rpgcoins.menu;

import com.phoenixalexander.rpgcoins.metallurgy.CoinTier;
import com.phoenixalexander.rpgcoins.registry.ModMenus;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

public class SchematicMenu extends AbstractContainerMenu {
    private final CoinTier tier;
    private final boolean starForgeSchematic;
    private final SimpleContainer displayContainer = new SimpleContainer(9);

    public SchematicMenu(int windowId, Inventory playerInv, CoinTier tier) {
        this(windowId, playerInv, tier, false);
    }

    public SchematicMenu(int windowId, Inventory playerInv, CoinTier tier, boolean starForgeSchematic) {
        super(ModMenus.SCHEMATIC_MENU.get(), windowId);
        this.tier = tier != null ? tier : CoinTier.CC;
        this.starForgeSchematic = starForgeSchematic;
    }

    public CoinTier getTier() {
        return tier;
    }

    public boolean isStarForgeSchematic() {
        return starForgeSchematic;
    }

    public SimpleContainer getDisplayContainer() {
        return displayContainer;
    }

    @Override
    public @NotNull ItemStack quickMoveStack(@NotNull Player player, int index) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean stillValid(@NotNull Player player) {
        return true;
    }
}