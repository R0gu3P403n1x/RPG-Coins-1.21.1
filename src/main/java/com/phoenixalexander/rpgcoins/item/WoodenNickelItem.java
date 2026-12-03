package com.phoenixalexander.rpgcoins.item;

import com.phoenixalexander.rpgcoins.RPGCoins;
import com.phoenixalexander.rpgcoins.registry.ModDataComponents;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.items.IItemHandler;
import org.jetbrains.annotations.NotNull;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

@EventBusSubscriber(modid = RPGCoins.MODID)
public class WoodenNickelItem extends Item {
    private static final ResourceLocation LUCK_MODIFIER_ID =
            ResourceLocation.fromNamespaceAndPath(RPGCoins.MODID, "wooden_nickel_luck");

    public WoodenNickelItem(Properties properties) {
        super(properties.stacksTo(1));
    }

    public static boolean isCleansed(ItemStack stack) {
        return stack.getOrDefault(ModDataComponents.WOODEN_NICKEL_CLEANSED.get(), false);
    }

    public static void setCleansed(ItemStack stack, boolean cleansed) {
        stack.set(ModDataComponents.WOODEN_NICKEL_CLEANSED.get(), cleansed);
    }

    public static boolean hasVisibleWoodenNickel(Player player) {
        Inventory inv = player.getInventory();
        for (int slot = 0; slot < Inventory.getSelectionSize(); slot++) {
            if (inv.items.get(slot).getItem() instanceof WoodenNickelItem) {
                return true;
            }
        }
        for (ItemStack stack : inv.offhand) {
            if (stack.getItem() instanceof WoodenNickelItem) {
                return true;
            }
        }
        List<Double> curioCheck = new ArrayList<>();
        collectCuriosNickels(player, curioCheck);
        return !curioCheck.isEmpty();
    }

    @Override
    public boolean isFoil(@NotNull ItemStack stack) {
        return isCleansed(stack) || super.isFoil(stack);
    }

    @Override
    public void appendHoverText(@NotNull ItemStack stack, @NotNull TooltipContext context, @NotNull List<Component> tooltip, @NotNull TooltipFlag flag) {
        boolean cleansed = isCleansed(stack);
        if (cleansed) {
            tooltip.add(Component.literal("Cleansed").withStyle(ChatFormatting.AQUA));
            tooltip.add(Component.literal("+1.0 Luck in inventory/charm slot").withStyle(ChatFormatting.GREEN));
            tooltip.add(Component.literal("+2.0 Luck when held in hotbar").withStyle(ChatFormatting.GREEN));
        } else {
            tooltip.add(Component.literal("Cursed").withStyle(ChatFormatting.DARK_PURPLE));
            tooltip.add(Component.literal("+0.5 Luck in inventory/charm slot").withStyle(ChatFormatting.YELLOW));
            tooltip.add(Component.literal("+1.0 Luck when held in hotbar").withStyle(ChatFormatting.YELLOW));
            tooltip.add(Component.literal("Cleanse at a Banker or Anvil to double power").withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC));
        }
        tooltip.add(Component.literal("Additional nickels stack with diminishing returns").withStyle(ChatFormatting.DARK_GRAY));
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        if (player.level().isClientSide || (player.tickCount % 10) != 0) {
            return;
        }

        AttributeInstance luckAttr = player.getAttribute(Attributes.LUCK);
        if (luckAttr == null) {
            return;
        }

        double totalBonus = computeTotalLuckBonus(player);
        AttributeModifier existing = luckAttr.getModifier(LUCK_MODIFIER_ID);
        if (totalBonus <= 0.0) {
            if (existing != null) {
                luckAttr.removeModifier(LUCK_MODIFIER_ID);
            }
            return;
        }

        if (existing == null || Math.abs(existing.amount() - totalBonus) > 1.0E-5) {
            luckAttr.removeModifier(LUCK_MODIFIER_ID);
            luckAttr.addTransientModifier(new AttributeModifier(
                    LUCK_MODIFIER_ID,
                    totalBonus,
                    AttributeModifier.Operation.ADD_VALUE
            ));
        }
    }

    private static double computeTotalLuckBonus(Player player) {
        List<Double> bonuses = new ArrayList<>();
        Inventory inv = player.getInventory();
        int selectedSlot = inv.selected;

        for (int slot = 0; slot < inv.items.size(); slot++) {
            ItemStack stack = inv.items.get(slot);
            if (stack.getItem() instanceof WoodenNickelItem) {
                boolean heldInHotbar = (slot == selectedSlot);
                double base = isCleansed(stack) ? 1.0 : 0.5;
                double effective = heldInHotbar ? (base * 2.0) : base;
                for (int c = 0; c < stack.getCount(); c++) {
                    bonuses.add(effective);
                }
            }
        }

        for (ItemStack stack : inv.offhand) {
            if (stack.getItem() instanceof WoodenNickelItem) {
                double effective = (isCleansed(stack) ? 1.0 : 0.5) * 2.0;
                for (int c = 0; c < stack.getCount(); c++) {
                    bonuses.add(effective);
                }
            }
        }

        collectCuriosNickels(player, bonuses);

        if (bonuses.isEmpty()) {
            return 0.0;
        }

        bonuses.sort(Comparator.reverseOrder());
        double total = 0.0;
        double weight = 1.0;
        for (double bonus : bonuses) {
            total += bonus * weight;
            weight *= 0.5;
        }
        return total;
    }

    private static void collectCuriosNickels(Player player, List<Double> bonuses) {
        try {
            Class<?> curiosApi = Class.forName("top.theillusivec4.curios.api.CuriosApi");
            Method getCuriosInventory = curiosApi.getMethod("getCuriosInventory", net.minecraft.world.entity.LivingEntity.class);
            Object optResult = getCuriosInventory.invoke(null, player);
            if (optResult instanceof Optional<?> opt && opt.isPresent()) {
                Object itemHandlerObj = opt.get();
                Method getEquippedCurios = itemHandlerObj.getClass().getMethod("getEquippedCurios");
                if (getEquippedCurios.invoke(itemHandlerObj) instanceof IItemHandler handler) {
                    for (int i = 0; i < handler.getSlots(); i++) {
                        ItemStack stack = handler.getStackInSlot(i);
                        if (stack.getItem() instanceof WoodenNickelItem) {
                            double base = isCleansed(stack) ? 1.0 : 0.5;
                            for (int c = 0; c < stack.getCount(); c++) {
                                bonuses.add(base);
                            }
                        }
                    }
                }
            }
        } catch (Throwable ignored) {
            // Curios not present or API signature differed; inventory/hotbar scanning still runs cleanly
        }
    }
}