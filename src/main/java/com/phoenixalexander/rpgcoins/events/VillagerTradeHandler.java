package com.phoenixalexander.rpgcoins.events;

import com.phoenixalexander.rpgcoins.RPGCoins;
import com.phoenixalexander.rpgcoins.RPGCoinsConfig;
import com.phoenixalexander.rpgcoins.economy.BankerExchangeService;
import com.phoenixalexander.rpgcoins.economy.ChangeCalculator;
import com.phoenixalexander.rpgcoins.metallurgy.CoinTier;
import com.phoenixalexander.rpgcoins.registry.ModProfessions;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.npc.VillagerTrades;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.village.VillagerTradesEvent;
import net.neoforged.neoforge.event.village.WandererTradesEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@EventBusSubscriber(modid = RPGCoins.MODID)
public final class VillagerTradeHandler {
    private static final double GEM_RANDOMIZATION = 0.20;
    private static final long BASE_GEM_CC_VALUE = CoinTier.GC.getCcValue();

    private VillagerTradeHandler() {}

    @SubscribeEvent
    public static void onVillagerTrades(VillagerTradesEvent event) {
        if (event.getType() == ModProfessions.BANKER.get()) {
            populateBankerTrades(event);
            return;
        }

        if (!RPGCoinsConfig.ENABLE_COIN_TRADES.get()) {
            return;
        }

        for (List<VillagerTrades.ItemListing> listings : event.getTrades().values()) {
            rewriteTradeList(listings);
        }
    }

    @SubscribeEvent
    public static void onWandererTrades(WandererTradesEvent event) {
        if (!RPGCoinsConfig.ENABLE_COIN_TRADES.get()) {
            return;
        }

        rewriteTradeList(event.getGenericTrades());
        rewriteTradeList(event.getRareTrades());
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onVillagerInteract(PlayerInteractEvent.EntityInteract event) {
        if (!RPGCoinsConfig.ENABLE_COIN_TRADES.get() || event.getLevel().isClientSide()) {
            return;
        }
        if (!(event.getTarget() instanceof net.minecraft.world.item.trading.Merchant trader)) {
            return;
        }
        if (trader instanceof Villager villager
                && villager.getVillagerData().getProfession() == ModProfessions.BANKER.get()) {
            return;
        }

        MerchantOffers offers = trader.getOffers();
        if (offers.isEmpty()) {
            return;
        }

        RandomSource random = event.getLevel().getRandom();
        for (int i = 0; i < offers.size(); i++) {
            MerchantOffer existing = offers.get(i);
            MerchantOffer rewritten = rewriteOffer(existing, random);
            if (rewritten != existing) {
                offers.set(i, rewritten);
            }
        }
    }

    private static void populateBankerTrades(VillagerTradesEvent event) {
        if (!RPGCoinsConfig.ENABLE_BANKER.get()) {
            return;
        }

        for (int level = 1; level <= BankerExchangeService.MASTER_LEVEL; level++) {
            List<VillagerTrades.ItemListing> levelTrades = event.getTrades().get(level);
            if (levelTrades == null) {
                continue;
            }

            List<VillagerTrades.ItemListing> generated = buildBankerListingsForLevel(level);
            levelTrades.addAll(generated);
        }
    }

    private static List<VillagerTrades.ItemListing> buildBankerListingsForLevel(int level) {
        List<VillagerTrades.ItemListing> listings = new ArrayList<>();
        int prevMaxOrdinal = level <= 1 ? 0 : BankerExchangeService.maxUnlockedTierOrdinal(level - 1);
        int currMaxOrdinal = BankerExchangeService.maxUnlockedTierOrdinal(level);

        CoinTier[] tiers = CoinTier.values();
        for (int ord = prevMaxOrdinal + 1; ord <= currMaxOrdinal && ord < tiers.length; ord++) {
            CoinTier highTier = tiers[ord];
            CoinTier lowTier = highTier.nextLower();
            if (lowTier == null) {
                continue;
            }

            // Downward exchange: 1 highTier -> 10 lowTier (no commission; OC allowed at Master level 5)
            if (BankerExchangeService.canExchangeDownward(highTier, level)) {
                int downCount = (int) Math.min(64L, highTier.getCcValue() / lowTier.getCcValue());
                if (downCount > 0) {
                    listings.add((entity, random) -> new MerchantOffer(
                            new ItemCost(highTier.getItem(), 1),
                            Optional.empty(),
                            new ItemStack(lowTier.getItem(), downCount),
                            32,
                            level * 2,
                            0.0F
                    ));
                }
            }

            // Upward exchange: (10 + 3% commission) lowTier -> 1 highTier (never into OC)
            if (BankerExchangeService.canExchangeUpward(lowTier, level)) {
                int upCost = BankerExchangeService.getUpwardInputCost(lowTier);
                if (upCost > 0 && upCost <= 64) {
                    listings.add((entity, random) -> new MerchantOffer(
                            new ItemCost(lowTier.getItem(), upCost),
                            Optional.empty(),
                            new ItemStack(highTier.getItem(), 1),
                            32,
                            level * 2,
                            0.0F
                    ));
                }
            }
        }

        return listings;
    }

    private static void rewriteTradeList(List<VillagerTrades.ItemListing> listings) {
        for (int i = 0; i < listings.size(); i++) {
            VillagerTrades.ItemListing original = listings.get(i);

            listings.set(i, (entity, random) -> {
                MerchantOffer offer = original.getOffer(entity, random);
                if (offer == null) {
                    return null;
                }
                return rewriteOffer(offer, random);
            });
        }
    }

    private static MerchantOffer rewriteOffer(MerchantOffer offer, RandomSource random) {
        ItemStack baseA = offer.getBaseCostA();
        ItemStack baseB = offer.getCostB();
        ItemStack result = offer.getResult();

        boolean touchesVanillaGems =
                baseA.is(Items.EMERALD)
                        || baseB.is(Items.EMERALD)
                        || result.is(Items.EMERALD);

        if (!touchesVanillaGems) {
            return offer;
        }

        ItemCost costA = offer.getItemCostA();
        Optional<ItemCost> costB = offer.getItemCostB();
        ItemStack out = result;

        // Case 1: A vanilla gem is the primary cost and the secondary cost is empty -> can split across two coin tiers if needed
        if (baseA.is(Items.EMERALD) && baseB.isEmpty()) {
            List<ItemStack> coinStacks = gemsToCoinStacks(baseA.getCount(), random);
            if (!coinStacks.isEmpty()) {
                ItemStack first = coinStacks.get(0);
                costA = new ItemCost(first.getItem(), first.getCount());
                if (coinStacks.size() > 1) {
                    ItemStack second = coinStacks.get(1);
                    costB = Optional.of(new ItemCost(second.getItem(), second.getCount()));
                }
            }
        } else {
            if (baseA.is(Items.EMERALD)) {
                ItemStack convertedA = gemsToPrimaryCoinStack(baseA.getCount(), random);
                if (!convertedA.isEmpty()) {
                    costA = new ItemCost(convertedA.getItem(), convertedA.getCount());
                }
            }
            if (baseB.is(Items.EMERALD)) {
                ItemStack convertedB = gemsToPrimaryCoinStack(baseB.getCount(), random);
                if (!convertedB.isEmpty()) {
                    costB = Optional.of(new ItemCost(convertedB.getItem(), convertedB.getCount()));
                }
            }
        }

        if (out.is(Items.EMERALD)) {
            ItemStack convertedOut = gemsToPrimaryCoinStack(out.getCount(), random);
            if (!convertedOut.isEmpty()) {
                out = convertedOut;
            }
        }

        return new MerchantOffer(
                costA,
                costB,
                out,
                offer.getUses(),
                offer.getMaxUses(),
                offer.getXp(),
                offer.getPriceMultiplier(),
                offer.getDemand()
        );
    }

    private static long rollGemCcValue(int gemCount, RandomSource random) {
        double totalCc = 0.0;
        for (int i = 0; i < gemCount; i++) {
            double factor = 1.0 + (random.nextDouble() * 2.0 * GEM_RANDOMIZATION - GEM_RANDOMIZATION);
            totalCc += BASE_GEM_CC_VALUE * factor;
        }
        // Round to nearest SC (10 CC) so trades stay clean and avoid noisy single-CC tails
        long roundedTenCc = Math.max(10L, Math.round(totalCc / 10.0) * 10L);
        return roundedTenCc;
    }

    private static List<ItemStack> gemsToCoinStacks(int gemCount, RandomSource random) {
        if (gemCount <= 0) {
            return List.of();
        }
        long ccAmount = rollGemCcValue(gemCount, random);
        List<ItemStack> breakdown = ChangeCalculator.toItemStacks(
                ChangeCalculator.breakdownLowestDenominations(ccAmount, false)
        );
        // Sort highest denomination first so costA holds the primary coin and costB holds any smaller coin
        breakdown.sort((a, b) -> {
            CoinTier tierA = CoinTier.fromItem(a.getItem());
            CoinTier tierB = CoinTier.fromItem(b.getItem());
            int ordA = tierA != null ? tierA.ordinal() : -1;
            int ordB = tierB != null ? tierB.ordinal() : -1;
            return Integer.compare(ordB, ordA);
        });
        return breakdown;
    }

    private static ItemStack gemsToPrimaryCoinStack(int gemCount, RandomSource random) {
        List<ItemStack> stacks = gemsToCoinStacks(gemCount, random);
        return stacks.isEmpty() ? ItemStack.EMPTY : stacks.get(0);
    }
}