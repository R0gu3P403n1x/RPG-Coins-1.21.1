package com.phoenixalexander.rpgcoins.screen;

import com.phoenixalexander.rpgcoins.menu.SchematicMenu;
import com.phoenixalexander.rpgcoins.metallurgy.CoinTier;
import com.phoenixalexander.rpgcoins.metallurgy.MetalType;
import com.phoenixalexander.rpgcoins.registry.ModItems;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public class SchematicScreen extends AbstractContainerScreen<SchematicMenu> {
    private static final int PARCHMENT_BG = 0xFFE6D5B8;
    private static final int PARCHMENT_BORDER = 0xFF5C442A;
    private static final int PARCHMENT_INNER = 0xFFCDB693;
    private static final int GRID_SLOT_BG = 0xFFD5C1A0;
    private static final int GRID_SLOT_SHADOW = 0xFF8C7355;

    private static final int INK_DARK = 0x3B2816;
    private static final int INK_HEADER = 0x4A341E;
    private static final int INK_ACCENT = 0x6E3B14;
    private static final int INK_MUTED = 0x5C442A;

    private final CoinTier tier;
    private final boolean isStarForgeSchematic;
    private final ItemStack[] gridStacks = new ItemStack[9];
    private ItemStack hoveredRecipeStack = ItemStack.EMPTY;

    public SchematicScreen(SchematicMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
        this.tier = menu.getTier();
        this.isStarForgeSchematic = menu.isStarForgeSchematic();
        this.imageWidth = 256;
        this.imageHeight = 152;
        this.inventoryLabelY = 30;
        populateRecipePreview();
    }

    private void populateRecipePreview() {
        for (int i = 0; i < 9; i++) {
            gridStacks[i] = ItemStack.EMPTY;
        }

        if (isStarForgeSchematic) {
            // Matches star_forge.json pattern: ENE / SHS / ESE
            gridStacks[0] = new ItemStack(Items.ECHO_SHARD);
            gridStacks[1] = new ItemStack(Items.NETHER_STAR);
            gridStacks[2] = new ItemStack(Items.ECHO_SHARD);
            gridStacks[3] = new ItemStack(Items.SHULKER_SHELL);
            gridStacks[4] = new ItemStack(Items.HEAVY_CORE);
            gridStacks[5] = new ItemStack(Items.SHULKER_SHELL);
            gridStacks[6] = new ItemStack(Items.ECHO_SHARD);
            gridStacks[7] = new ItemStack(Items.NETHER_STAR);
            gridStacks[8] = new ItemStack(Items.ECHO_SHARD);
            return;
        }

        Item corner = getTierCornerItem(tier);
        Item ingot = getTierIngot(tier);
        Item core = getTierCoreItem(tier);

        // Matches <tier>_minting_plate.json pattern: CIC / IMI / CIC
        gridStacks[0] = new ItemStack(corner);
        gridStacks[1] = new ItemStack(ingot);
        gridStacks[2] = new ItemStack(corner);
        gridStacks[3] = new ItemStack(ingot);
        gridStacks[4] = new ItemStack(core);
        gridStacks[5] = new ItemStack(ingot);
        gridStacks[6] = new ItemStack(corner);
        gridStacks[7] = new ItemStack(ingot);
        gridStacks[8] = new ItemStack(corner);
    }

    @Override
    protected void init() {
        super.init();
        addRenderableWidget(Button.builder(Component.literal("Close"), btn -> onClose())
                .bounds(this.leftPos + this.imageWidth - 52, this.topPos + this.imageHeight - 22, 44, 16)
                .build());
    }

    @Override
    protected void renderBg(@NotNull GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        int left = this.leftPos;
        int top = this.topPos;

        graphics.fill(left, top, left + this.imageWidth, top + this.imageHeight, PARCHMENT_BORDER);
        graphics.fill(left + 2, top + 2, left + this.imageWidth - 2, top + this.imageHeight - 2, PARCHMENT_BG);
        graphics.fill(left + 6, top + 6, left + this.imageWidth - 6, top + 22, PARCHMENT_INNER);

        int gridX = left + 14;
        int gridY = top + 34;
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 3; col++) {
                int sx = gridX + col * 22;
                int sy = gridY + row * 22;

                graphics.fill(sx - 1, sy - 1, sx + 17, sy + 17, GRID_SLOT_SHADOW);
                graphics.fill(sx, sy, sx + 16, sy + 16, GRID_SLOT_BG);
            }
        }

        int dividerX = left + 86;
        graphics.fill(dividerX, top + 28, dividerX + 1, top + this.imageHeight - 10, PARCHMENT_INNER);
    }

    @Override
    protected void renderLabels(@NotNull GuiGraphics graphics, int mouseX, int mouseY) {
        Component headerTitle = isStarForgeSchematic
                ? Component.literal("Star Forge Schematic")
                : Component.literal(tier.name() + " Minting Plate Schematic");
        graphics.drawString(this.font, headerTitle, 10, 10, INK_DARK, false);

        int gridX = 14;
        int gridY = 34;
        graphics.drawString(this.font, Component.literal("Plate Recipe"), gridX, gridY - 10, INK_HEADER, false);

        this.hoveredRecipeStack = ItemStack.EMPTY;
        int relMouseX = mouseX - this.leftPos;
        int relMouseY = mouseY - this.topPos;

        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 3; col++) {
                int idx = col + row * 3;
                int sx = gridX + col * 22;
                int sy = gridY + row * 22;
                ItemStack stack = gridStacks[idx];
                if (!stack.isEmpty()) {
                    graphics.renderFakeItem(stack, sx, sy);
                    if (relMouseX >= sx && relMouseX < sx + 16 && relMouseY >= sy && relMouseY < sy + 16) {
                        this.hoveredRecipeStack = stack;
                    }
                }
            }
        }

        graphics.drawString(this.font, Component.literal("+ Schematic"), gridX, gridY + 70, INK_MUTED, false);

        int textX = 92;
        int textWidth = this.imageWidth - 104;
        graphics.drawString(this.font, Component.literal("Core Component:"), textX, this.inventoryLabelY, INK_DARK, false);
        graphics.drawString(this.font, getCoreTitle(), textX, this.inventoryLabelY + 11, INK_ACCENT, false);

        List<FormattedCharSequence> lines = this.font.split(Component.literal(getCoreDetails()), textWidth);
        int lineY = this.inventoryLabelY + 26;
        for (FormattedCharSequence line : lines) {
            if (lineY > this.imageHeight - 28) {
                break;
            }
            graphics.drawString(this.font, line, textX, lineY, INK_DARK, false);
            lineY += 10;
        }
    }

    @Override
    public void render(@NotNull GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        if (!this.hoveredRecipeStack.isEmpty()) {
            graphics.renderTooltip(this.font, this.hoveredRecipeStack, mouseX, mouseY);
        }
        this.renderTooltip(graphics, mouseX, mouseY);
    }

    private static Item getTierIngot(CoinTier tier) {
        return ModItems.INGOTS.get(metalForCoin(tier)).get();
    }

    private static MetalType metalForCoin(CoinTier tier) {
        return switch (tier) {
            case CC -> MetalType.COPPER;
            case SC -> MetalType.SILVER;
            case GC -> MetalType.GOLD;
            case PC -> MetalType.PLATINUM;
            case MC -> MetalType.MITHRIL;
            case VC -> MetalType.VERIDIUM_ALLOY;
            case AC -> MetalType.ADAMANTINE;
            case OC -> MetalType.ORICHALCUM_ALLOY;
        };
    }

    private static Item getTierCornerItem(CoinTier tier) {
        return switch (tier) {
            case CC -> Items.AMETHYST_SHARD;
            case SC -> Items.QUARTZ;
            case GC -> Items.PRISMARINE_CRYSTALS;
            case PC -> Items.DIAMOND;
            case MC -> Items.EMERALD;
            case VC -> Items.ECHO_SHARD;
            case AC -> Items.CRYING_OBSIDIAN;
            case OC -> Items.NETHER_STAR;
        };
    }

    private static Item getTierCoreItem(CoinTier tier) {
        return switch (tier) {
            case CC -> Items.HEART_OF_THE_SEA;
            case SC -> Items.MUSIC_DISC_5;
            case GC -> Items.SHULKER_SHELL;
            case PC -> Items.ECHO_SHARD;
            case MC -> Items.HEAVY_CORE;
            case VC -> Items.NETHER_STAR;
            case AC -> Items.DRAGON_EGG;
            case OC -> ModItems.STAR_FORGE.get();
        };
    }

    private Component getCoreTitle() {
        if (isStarForgeSchematic) {
            return Component.literal("Heavy Core");
        }
        return switch (tier) {
            case CC -> Component.literal("Heart of the Sea");
            case SC -> Component.literal("Music Disc 5");
            case GC -> Component.literal("Shulker Shell");
            case PC -> Component.literal("Echo Shard");
            case MC -> Component.literal("Heavy Core");
            case VC -> Component.literal("Nether Star");
            case AC -> Component.literal("Dragon Egg");
            case OC -> Component.literal("Star Forge");
        };
    }

    private String getCoreDetails() {
        if (isStarForgeSchematic) {
            return "Pulled from Ominous Vaults inside Trial Chambers using an Ominous Trial Key, flanked by Echo Shards, Nether Stars, and Shulker Shells.";
        }
        return switch (tier) {
            case CC -> "Typically tucked inside buried treasure chests found with explorer maps from shipwrecks or ocean ruins.";
            case SC -> "Assembled from 9 Disc Fragments usually recovered from chests inside Deep Dark Ancient Cities.";
            case GC -> "Dropped by Shulkers guarding End Cities and End Ships across the outer End islands.";
            case PC -> "Commonly discovered in chests deep within Ancient Cities.";
            case MC -> "Pulled from Ominous Vaults inside Trial Chambers using an Ominous Trial Key.";
            case VC -> "Claimed by defeating the Wither boss (summoned with 4 Soul Sand/Soil and 3 Wither Skeleton Skulls).";
            case AC -> "Appears atop the exit portal fountain in the End once the Ender Dragon falls.";
            case OC -> "Forged on a crafting table using End Stone, Nether Stars, Shulker Shells, Heavy Core, and a Dragon Egg.";
        };
    }
}