package com.phoenixalexander.rpgcoins.events;

import com.phoenixalexander.rpgcoins.RPGCoins;
import com.phoenixalexander.rpgcoins.RPGCoinsConfig;
import com.phoenixalexander.rpgcoins.economy.ChangeCalculator;
import com.phoenixalexander.rpgcoins.metallurgy.CoinTier;
import com.phoenixalexander.rpgcoins.registry.ModProfessions;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerListener;
import net.minecraft.world.inventory.MerchantContainer;
import net.minecraft.world.inventory.MerchantMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.Merchant;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerContainerEvent;
import net.neoforged.neoforge.event.entity.player.TradeWithVillagerEvent;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.lang.reflect.Field;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@EventBusSubscriber(modid = RPGCoins.MODID)
public final class VillagerChangeHandler {
    private static final Field TRADER_FIELD = resolveField(MerchantMenu.class, "trader", "f_40027_");
    private static final Field TRADE_CONTAINER_FIELD = resolveField(MerchantMenu.class, "tradeContainer", "f_40028_");
    private static final Field SELECTION_HINT_FIELD = resolveField(MerchantMenu.class, "selectionHint", "f_40029_");
    private static final Field ACTIVE_OFFER_FIELD = resolveField(MerchantContainer.class, "activeOffer", "f_40000_");

    private VillagerChangeHandler() {}

    @SubscribeEvent
    public static void onContainerOpen(PlayerContainerEvent.Open event) {
        if (!RPGCoinsConfig.ENABLE_COIN_TRADES.get()) {
            return;
        }
        if (!(event.getEntity() instanceof ServerPlayer serverPlayer)) {
            return;
        }
        if (!(event.getContainer() instanceof MerchantMenu merchantMenu)) {
            return;
        }

        Merchant trader = getTrader(merchantMenu);
        if (trader instanceof Villager villager
                && villager.getVillagerData().getProfession() == ModProfessions.BANKER.get()) {
            return;
        }

        merchantMenu.addSlotListener(new ContainerListener() {
            @Override
            public void slotChanged(@NotNull AbstractContainerMenu menu, int slotId, @NotNull ItemStack stack) {
                if (slotId == 0 || slotId == 1) {
                    evaluateOverpaymentOffer(merchantMenu);
                }
            }

            @Override
            public void dataChanged(@NotNull AbstractContainerMenu menu, int dataSlotIndex, int value) {
            }
        });
    }

    @SubscribeEvent
    public static void onTradeWithVillager(TradeWithVillagerEvent event) {
        if (!RPGCoinsConfig.ENABLE_COIN_TRADES.get()) {
            return;
        }
        Player player = event.getEntity();
        if (player.level().isClientSide) {
            return;
        }
        if (event.getAbstractVillager() instanceof Villager villager
                && villager.getVillagerData().getProfession() == ModProfessions.BANKER.get()) {
            return;
        }

        MerchantOffer completedOffer = event.getMerchantOffer();
        if (!(player.containerMenu instanceof MerchantMenu merchantMenu)) {
            return;
        }

        MerchantOffers realOffers = merchantMenu.getOffers();
        int selectedIndex = getSelectionHint(merchantMenu);
        if (selectedIndex < 0 || selectedIndex >= realOffers.size()) {
            return;
        }

        MerchantOffer realOffer = realOffers.get(selectedIndex);
        if (realOffer == completedOffer || realOffer.isOutOfStock()) {
            return;
        }

        // Verify this completed offer was our synthetic overpayment wrapper for realOffer
        if (!ItemStack.isSameItemSameComponents(realOffer.getResult(), completedOffer.getResult())) {
            return;
        }

        long requiredCc = getOfferCoinCostCc(realOffer);
        if (requiredCc <= 0L) {
            return;
        }

        Map<CoinTier, Integer> paidCoins = extractPaidCoins(completedOffer);
        long paidCc = ChangeCalculator.toCcValue(paidCoins);
        if (paidCc < requiredCc) {
            return;
        }

        // Sync usage & XP onto the real offer so stock limits and villager leveling behave normally
        realOffer.increaseUses();
        if (event.getAbstractVillager() instanceof Villager villager && completedOffer.shouldRewardExp()) {
            int xp = completedOffer.getXp();
            if (xp > 0) {
                villager.setVillagerXp(villager.getVillagerXp() + xp);
            }
        }

        if (paidCc > requiredCc) {
            List<ItemStack> changeStacks = ChangeCalculator.calculateVillagerChange(paidCoins, requiredCc);
            for (ItemStack change : changeStacks) {
                if (!change.isEmpty()) {
                    player.getInventory().placeItemBackInInventory(change);
                }
            }
        }
    }

    private static void evaluateOverpaymentOffer(MerchantMenu menu) {
        MerchantContainer tradeContainer = getTradeContainer(menu);
        if (tradeContainer == null) {
            return;
        }

        MerchantOffers offers = menu.getOffers();
        int selectedIndex = getSelectionHint(menu);
        if (selectedIndex < 0 || selectedIndex >= offers.size()) {
            return;
        }

        MerchantOffer realOffer = offers.get(selectedIndex);
        if (realOffer.isOutOfStock()) {
            return;
        }

        long requiredCoinCc = getOfferCoinCostCc(realOffer);
        if (requiredCoinCc <= 0L) {
            return;
        }

        ItemStack slot0 = tradeContainer.getItem(0);
        ItemStack slot1 = tradeContainer.getItem(1);
        if (slot0.isEmpty()) {
            return;
        }

        // If vanilla already matches this exact offer, let vanilla handle it untouched
        if (realOffer.satisfiedBy(slot0, slot1)) {
            return;
        }

        ItemStack nonCoinRequirement = getNonCoinRequirement(realOffer);
        Map<CoinTier, Integer> insertedCoins = new EnumMap<>(CoinTier.class);

        if (!nonCoinRequirement.isEmpty()) {
            // Mixed trade (e.g., Coin + Book): slot0 must be valid villager coin, slot1 must satisfy non-coin item
            CoinTier tier0 = CoinTier.fromItem(slot0.getItem());
            if (!ChangeCalculator.isValidVillagerPayment(tier0)) {
                return;
            }
            if (slot1.isEmpty()
                    || !ItemStack.isSameItemSameComponents(slot1, nonCoinRequirement)
                    || slot1.getCount() < nonCoinRequirement.getCount()) {
                return;
            }

            long unitCc = tier0.getCcValue();
            int coinsNeeded = (int) Math.min(slot0.getMaxStackSize(), (requiredCoinCc + unitCc - 1L) / unitCc);
            if (coinsNeeded <= 0 || slot0.getCount() < coinsNeeded) {
                return;
            }

            insertedCoins.put(tier0, coinsNeeded);
            MerchantOffer synthetic = new MerchantOffer(
                    new ItemCost(slot0.getItem(), coinsNeeded),
                    Optional.of(new ItemCost(nonCoinRequirement.getItem(), nonCoinRequirement.getCount())),
                    realOffer.getResult().copy(),
                    0,
                    1,
                    realOffer.getXp(),
                    0.0F,
                    0
            );
            applySyntheticOffer(tradeContainer, synthetic);
        } else {
            // Pure coin trade: allow coins in slot0 (and optionally slot1)
            CoinTier tier0 = CoinTier.fromItem(slot0.getItem());
            if (!ChangeCalculator.isValidVillagerPayment(tier0)) {
                return;
            }

            CoinTier tier1 = slot1.isEmpty() ? null : CoinTier.fromItem(slot1.getItem());
            if (!slot1.isEmpty() && !ChangeCalculator.isValidVillagerPayment(tier1)) {
                return;
            }

            long unit0 = tier0.getCcValue();
            int used0 = (int) Math.min(slot0.getCount(), (requiredCoinCc + unit0 - 1L) / unit0);
            long coveredCc = used0 * unit0;
            insertedCoins.put(tier0, used0);

            Optional<ItemCost> costB = Optional.empty();
            if (coveredCc < requiredCoinCc && tier1 != null) {
                long remainingCc = requiredCoinCc - coveredCc;
                long unit1 = tier1.getCcValue();
                int used1 = (int) Math.min(slot1.getCount(), (remainingCc + unit1 - 1L) / unit1);
                coveredCc += used1 * unit1;
                if (used1 > 0) {
                    insertedCoins.put(tier1, insertedCoins.getOrDefault(tier1, 0) + used1);
                    costB = Optional.of(new ItemCost(slot1.getItem(), used1));
                }
            }

            if (coveredCc < requiredCoinCc) {
                return;
            }

            MerchantOffer synthetic = new MerchantOffer(
                    new ItemCost(slot0.getItem(), used0),
                    costB,
                    realOffer.getResult().copy(),
                    0,
                    1,
                    realOffer.getXp(),
                    0.0F,
                    0
            );
            applySyntheticOffer(tradeContainer, synthetic);
        }
    }

    private static void applySyntheticOffer(MerchantContainer container, MerchantOffer synthetic) {
        if (ACTIVE_OFFER_FIELD != null) {
            try {
                ACTIVE_OFFER_FIELD.set(container, synthetic);
            } catch (IllegalAccessException ignored) {
            }
        }
        container.setItem(2, synthetic.assemble());
    }

    private static long getOfferCoinCostCc(MerchantOffer offer) {
        long total = 0L;
        ItemStack costA = offer.getBaseCostA();
        CoinTier tierA = CoinTier.fromItem(costA.getItem());
        if (tierA != null) {
            total += tierA.getCcValue() * costA.getCount();
        }

        ItemStack costB = offer.getCostB();
        CoinTier tierB = CoinTier.fromItem(costB.getItem());
        if (tierB != null) {
            total += tierB.getCcValue() * costB.getCount();
        }
        return total;
    }

    private static ItemStack getNonCoinRequirement(MerchantOffer offer) {
        ItemStack costA = offer.getBaseCostA();
        ItemStack costB = offer.getCostB();
        boolean aIsCoin = CoinTier.fromItem(costA.getItem()) != null;
        boolean bIsCoin = !costB.isEmpty() && CoinTier.fromItem(costB.getItem()) != null;

        if (aIsCoin && !costB.isEmpty() && !bIsCoin) {
            return costB;
        }
        if (!aIsCoin && bIsCoin) {
            return costA;
        }
        return ItemStack.EMPTY;
    }

    private static Map<CoinTier, Integer> extractPaidCoins(MerchantOffer offer) {
        Map<CoinTier, Integer> coins = new EnumMap<>(CoinTier.class);
        ItemStack a = offer.getBaseCostA();
        CoinTier tierA = CoinTier.fromItem(a.getItem());
        if (tierA != null && a.getCount() > 0) {
            coins.put(tierA, coins.getOrDefault(tierA, 0) + a.getCount());
        }

        ItemStack b = offer.getCostB();
        CoinTier tierB = CoinTier.fromItem(b.getItem());
        if (tierB != null && b.getCount() > 0) {
            coins.put(tierB, coins.getOrDefault(tierB, 0) + b.getCount());
        }
        return coins;
    }

    @Nullable
    private static Merchant getTrader(MerchantMenu menu) {
        if (TRADER_FIELD == null) {
            return null;
        }
        try {
            return (Merchant) TRADER_FIELD.get(menu);
        } catch (IllegalAccessException e) {
            return null;
        }
    }

    @Nullable
    private static MerchantContainer getTradeContainer(MerchantMenu menu) {
        if (TRADE_CONTAINER_FIELD == null) {
            return null;
        }
        try {
            Container c = (Container) TRADE_CONTAINER_FIELD.get(menu);
            return c instanceof MerchantContainer mc ? mc : null;
        } catch (IllegalAccessException e) {
            return null;
        }
    }

    private static int getSelectionHint(MerchantMenu menu) {
        if (SELECTION_HINT_FIELD == null) {
            return -1;
        }
        try {
            return SELECTION_HINT_FIELD.getInt(menu);
        } catch (IllegalAccessException e) {
            return -1;
        }
    }

    @Nullable
    private static Field resolveField(Class<?> owner, String... names) {
        for (String name : names) {
            try {
                Field f = owner.getDeclaredField(name);
                f.setAccessible(true);
                return f;
            } catch (NoSuchFieldException ignored) {
            }
        }
        return null;
    }
}