package com.phoenixalexander.rpgcoins.item;

import com.phoenixalexander.rpgcoins.economy.BankerQuestManager;
import com.phoenixalexander.rpgcoins.menu.SchematicMenu;
import com.phoenixalexander.rpgcoins.metallurgy.CoinTier;
import com.phoenixalexander.rpgcoins.registry.ModItems;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public class MintingPlateSchematicItem extends Item {
    private final CoinTier tier;

    public MintingPlateSchematicItem(CoinTier tier, Properties properties) {
        super(properties.stacksTo(1));
        this.tier = tier;
    }

    public CoinTier getTier() {
        return tier;
    }

    public boolean isStarForgeSchematic(ItemStack stack) {
        return stack.is(ModItems.STAR_FORGE_SCHEMATIC.get());
    }

    @Override
    public void inventoryTick(@NotNull ItemStack stack, @NotNull Level level, @NotNull Entity entity, int slotId, boolean isSelected) {
        if (!level.isClientSide && entity instanceof ServerPlayer serverPlayer && (serverPlayer.tickCount % 20) == 0 && !isStarForgeSchematic(stack)) {
            BankerQuestManager.onSchematicFound(serverPlayer, tier);
        }
    }

    @Override
    public @NotNull InteractionResultHolder<ItemStack> use(@NotNull Level level, @NotNull Player player, @NotNull InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        boolean starForge = isStarForgeSchematic(stack);
        if (!level.isClientSide && player instanceof ServerPlayer serverPlayer) {
            if (!starForge) {
                BankerQuestManager.onSchematicFound(serverPlayer, tier);
            }
            player.openMenu(
                    new SimpleMenuProvider(
                            (windowId, playerInv, p) -> new SchematicMenu(windowId, playerInv, tier, starForge),
                            stack.getHoverName()
                    ),
                    buf -> {
                        buf.writeVarInt(tier.ordinal());
                        buf.writeBoolean(starForge);
                    }
            );
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public void appendHoverText(@NotNull ItemStack stack, @NotNull TooltipContext context, @NotNull List<Component> tooltip, @NotNull TooltipFlag flag) {
        if (isStarForgeSchematic(stack)) {
            tooltip.add(Component.literal("Endgame Star Forge Blueprint").withStyle(ChatFormatting.GOLD));
            tooltip.add(Component.literal("Right-click to inspect Star Forge recipe & core notes").withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC));
        } else {
            tooltip.add(Component.literal("Tier " + (tier.ordinal() + 1) + " Minting Blueprint").withStyle(ChatFormatting.GOLD));
            tooltip.add(Component.literal("Right-click to inspect schematic & core notes").withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC));
        }
    }
}