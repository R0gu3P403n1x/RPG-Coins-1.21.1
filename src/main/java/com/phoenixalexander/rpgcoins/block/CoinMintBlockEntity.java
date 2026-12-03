package com.phoenixalexander.rpgcoins.block;

import com.phoenixalexander.rpgcoins.RPGCoinsConfig;
import com.phoenixalexander.rpgcoins.economy.BankerQuestManager;
import com.phoenixalexander.rpgcoins.economy.ChangeCalculator;
import com.phoenixalexander.rpgcoins.item.StarForgeItem;
import com.phoenixalexander.rpgcoins.menu.CoinMintMenu;
import com.phoenixalexander.rpgcoins.metallurgy.CoinTier;
import com.phoenixalexander.rpgcoins.metallurgy.DustItem;
import com.phoenixalexander.rpgcoins.metallurgy.IngotItem;
import com.phoenixalexander.rpgcoins.metallurgy.MetalType;
import com.phoenixalexander.rpgcoins.metallurgy.NuggetItem;
import com.phoenixalexander.rpgcoins.registry.ModBlockEntities;
import com.phoenixalexander.rpgcoins.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Optional;

public class CoinMintBlockEntity extends BlockEntity implements MenuProvider {
    public static final int GRID_SLOTS = 9;
    public static final int OUTPUT_SLOT = 9;
    public static final int PLATE_SLOT_START = 10;
    public static final int PLATE_SLOT_COUNT = 8;
    public static final int FUEL_SLOT = 18;
    public static final int TOTAL_SLOTS = 19;
    private static final int CENTER_SLOT = 4;

    private int burnTimeRemaining = 0;
    private int burnTimeTotal = 0;
    private int mintProgress = 0;
    private int mintMaxTime = 0;
    private boolean mintingActive = false;

    private final ContainerData dataAccess = new ContainerData() {
        @Override
        public int get(int index) {
            return switch (index) {
                case 0 -> burnTimeRemaining;
                case 1 -> burnTimeTotal;
                case 2 -> mintProgress;
                case 3 -> mintMaxTime;
                case 4 -> mintingActive ? 1 : 0;
                default -> 0;
            };
        }

        @Override
        public void set(int index, int value) {
            switch (index) {
                case 0 -> burnTimeRemaining = value;
                case 1 -> burnTimeTotal = value;
                case 2 -> mintProgress = value;
                case 3 -> mintMaxTime = value;
                case 4 -> mintingActive = value != 0;
            }
        }

        @Override
        public int getCount() {
            return 5;
        }
    };

    private final ItemStackHandler inventory = new ItemStackHandler(TOTAL_SLOTS) {
        @Override
        public int getSlotLimit(int slot) {
            if (slot >= PLATE_SLOT_START && slot < PLATE_SLOT_START + PLATE_SLOT_COUNT) {
                return 1;
            }
            return super.getSlotLimit(slot);
        }

        @Override
        public boolean isItemValid(int slot, @NotNull ItemStack stack) {
            if (slot == CENTER_SLOT) {
                return stack.getItem() instanceof IngotItem;
            }
            if (slot < GRID_SLOTS) {
                return stack.getItem() instanceof NuggetItem;
            }
            if (slot == OUTPUT_SLOT) {
                return false;
            }
            if (slot >= PLATE_SLOT_START && slot < PLATE_SLOT_START + PLATE_SLOT_COUNT) {
                CoinTier tier = CoinTier.values()[slot - PLATE_SLOT_START];
                var plateHolder = ModItems.MINTING_PLATES.get(tier.getId());
                return plateHolder != null && stack.is(plateHolder.get()) && canInstallTier(tier);
            }
            if (slot == FUEL_SLOT) {
                return isValidFuel(stack);
            }
            return false;
        }

        @Override
        public @NotNull ItemStack extractItem(int slot, int amount, boolean simulate) {
            if (slot >= PLATE_SLOT_START && slot < PLATE_SLOT_START + PLATE_SLOT_COUNT) {
                CoinTier tier = CoinTier.values()[slot - PLATE_SLOT_START];
                if (!canRemovePlate(tier)) {
                    return ItemStack.EMPTY;
                }
            }
            return super.extractItem(slot, amount, simulate);
        }

        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
            if (level != null && !level.isClientSide) {
                if (slot >= PLATE_SLOT_START && slot < PLATE_SLOT_START + PLATE_SLOT_COUNT) {
                    CoinTier tier = CoinTier.values()[slot - PLATE_SLOT_START];
                    if (hasTierUnlocked(tier)) {
                        notifyNearbyPlayersPlateInstalled(tier);
                    }
                    syncBlockTierState();
                }
                level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
            }
        }
    };

    public CoinMintBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.COIN_MINT_BE.get(), pos, state);
    }

    public ItemStackHandler getInventory() {
        return inventory;
    }

    public ContainerData getDataAccess() {
        return dataAccess;
    }

    private void notifyNearbyPlayersPlateInstalled(CoinTier tier) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }
        List<ServerPlayer> players = serverLevel.getEntitiesOfClass(
                ServerPlayer.class,
                new AABB(worldPosition).inflate(12.0)
        );
        for (ServerPlayer player : players) {
            BankerQuestManager.onPlateInstalled(player, tier);
        }
    }

    private void notifyNearbyPlayersCoinMinted(CoinTier tier) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }
        List<ServerPlayer> players = serverLevel.getEntitiesOfClass(
                ServerPlayer.class,
                new AABB(worldPosition).inflate(12.0)
        );
        for (ServerPlayer player : players) {
            BankerQuestManager.onCoinMinted(player, tier);
        }
    }

    public boolean hasStarForgeFuel() {
        ItemStack fuelStack = inventory.getStackInSlot(FUEL_SLOT);
        return !fuelStack.isEmpty() && (fuelStack.getItem() instanceof StarForgeItem || fuelStack.is(ModItems.STAR_FORGE.get()));
    }

    public int getEffectiveCraftTicksForTier(CoinTier tier) {
        int base = 20 * (1 << tier.ordinal());
        return hasStarForgeFuel() ? Math.max(1, base / 2) : base;
    }

    public static int getCraftTicksForTier(CoinTier tier) {
        return 20 * (1 << tier.ordinal());
    }

    public static int getFuelCostForTier(CoinTier tier) {
        return 200 * (1 << tier.ordinal());
    }

    public static boolean isValidFuel(ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        if (stack.getItem() instanceof StarForgeItem || stack.is(ModItems.STAR_FORGE.get())) {
            return true;
        }
        return stack.getBurnTime(RecipeType.SMELTING) > 0;
    }

    public int getAvailableFuelTicks() {
        if (hasStarForgeFuel()) {
            return Integer.MAX_VALUE;
        }
        int total = burnTimeRemaining;
        ItemStack fuelStack = inventory.getStackInSlot(FUEL_SLOT);
        if (!fuelStack.isEmpty()) {
            int perItem = fuelStack.getBurnTime(RecipeType.SMELTING);
            if (perItem > 0) {
                total += perItem * fuelStack.getCount();
            }
        }
        return total;
    }

    public boolean hasTierUnlocked(CoinTier tier) {
        int plateSlot = PLATE_SLOT_START + tier.ordinal();
        var plateHolder = ModItems.MINTING_PLATES.get(tier.getId());
        if (plateHolder == null) {
            return false;
        }
        return inventory.getStackInSlot(plateSlot).is(plateHolder.get());
    }

    public boolean canInstallTier(CoinTier tier) {
        CoinTier[] tiers = CoinTier.values();
        for (int i = 0; i < tier.ordinal(); i++) {
            if (!hasTierUnlocked(tiers[i])) {
                return false;
            }
        }
        return true;
    }

    public boolean canRemovePlate(CoinTier tier) {
        CoinTier[] tiers = CoinTier.values();
        for (int i = tier.ordinal() + 1; i < tiers.length; i++) {
            if (hasTierUnlocked(tiers[i])) {
                return false;
            }
        }
        return true;
    }

    @Nullable
    public CoinTier getHighestInstalledTier() {
        CoinTier[] tiers = CoinTier.values();
        for (int i = tiers.length - 1; i >= 0; i--) {
            if (hasTierUnlocked(tiers[i])) {
                return tiers[i];
            }
        }
        return null;
    }

    private void syncBlockTierState() {
        if (level == null || level.isClientSide) {
            return;
        }
        BlockState state = getBlockState();
        if (state.hasProperty(CoinMintBlock.TIER)) {
            CoinTier highest = getHighestInstalledTier();
            int targetVal = highest != null ? highest.ordinal() + 1 : 0;
            if (state.getValue(CoinMintBlock.TIER) != targetVal) {
                level.setBlock(worldPosition, state.setValue(CoinMintBlock.TIER, targetVal), 3);
            }
        }
    }

    @Override
    protected void saveAdditional(@NotNull CompoundTag tag, @NotNull HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("Inventory", inventory.serializeNBT(registries));
        tag.putInt("BurnTimeRemaining", burnTimeRemaining);
        tag.putInt("BurnTimeTotal", burnTimeTotal);
        tag.putInt("MintProgress", mintProgress);
        tag.putInt("MintMaxTime", mintMaxTime);
        tag.putBoolean("MintingActive", mintingActive);
    }

    @Override
    protected void loadAdditional(@NotNull CompoundTag tag, @NotNull HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.contains("Inventory")) {
            inventory.deserializeNBT(registries, tag.getCompound("Inventory"));
        }
        burnTimeRemaining = tag.getInt("BurnTimeRemaining");
        burnTimeTotal = tag.getInt("BurnTimeTotal");
        mintProgress = tag.getInt("MintProgress");
        mintMaxTime = tag.getInt("MintMaxTime");
        mintingActive = tag.getBoolean("MintingActive");
    }

    @Override
    public CompoundTag getUpdateTag(@NotNull HolderLookup.Provider registries) {
        CompoundTag tag = new CompoundTag();
        saveAdditional(tag, registries);
        return tag;
    }

    @Nullable
    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public @NotNull Component getDisplayName() {
        CoinTier highest = getHighestInstalledTier();
        if (highest != null) {
            return Component.literal("Coin Mint (" + highest.getId().toUpperCase() + ")");
        }
        return getBlockState().getBlock().getName();
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int containerId, @NotNull Inventory playerInventory, @NotNull Player player) {
        return new CoinMintMenu(containerId, playerInventory, this);
    }

    @Nullable
    public CoinMintBlock getMintBlock() {
        return getBlockState().getBlock() instanceof CoinMintBlock mintBlock ? mintBlock : null;
    }

    public record MintMatch(CoinTier tier, MetalType metal, int maxCrafts, int craftTicks, int fuelPerCoin) {}

    public Optional<MintMatch> findValidMintMatch() {
        if (!RPGCoinsConfig.ENABLE_COIN_MINTS.get()) {
            return Optional.empty();
        }
        if (getMintBlock() == null) {
            return Optional.empty();
        }

        ItemStack center = inventory.getStackInSlot(CENTER_SLOT);
        if (center.isEmpty() || !(center.getItem() instanceof IngotItem ingotItem)) {
            return Optional.empty();
        }

        MetalType metal = ingotItem.getMetalType();
        Optional<CoinTier> tierOpt = tierForMetal(metal);
        if (tierOpt.isEmpty()) {
            return Optional.empty();
        }

        CoinTier targetTier = tierOpt.get();
        if (!hasTierUnlocked(targetTier)) {
            return Optional.empty();
        }

        int minNuggets = center.getCount();
        for (int slot = 0; slot < GRID_SLOTS; slot++) {
            if (slot == CENTER_SLOT) {
                continue;
            }
            ItemStack stack = inventory.getStackInSlot(slot);
            if (stack.isEmpty() || stack.getItem() instanceof DustItem) {
                return Optional.empty();
            }
            if (!(stack.getItem() instanceof NuggetItem nuggetItem) || nuggetItem.getMetalType() != metal) {
                return Optional.empty();
            }
            if (stack.getCount() < minNuggets) {
                minNuggets = stack.getCount();
            }
        }

        if (minNuggets <= 0) {
            return Optional.empty();
        }

        Item outputItem = targetTier.getItem();
        if (outputItem == null || (!ChangeCalculator.isValidVillagerPayment(targetTier) && targetTier != CoinTier.OC)) {
            return Optional.empty();
        }

        ItemStack currentOut = inventory.getStackInSlot(OUTPUT_SLOT);
        int maxStack = new ItemStack(outputItem).getMaxStackSize();
        int space = currentOut.isEmpty()
                ? maxStack
                : (currentOut.is(outputItem) ? maxStack - currentOut.getCount() : 0);
        if (space <= 0) {
            return Optional.empty();
        }

        int fuelPerCoin = getFuelCostForTier(targetTier);
        int fuelLimitedCrafts = hasStarForgeFuel()
                ? space
                : (getAvailableFuelTicks() / fuelPerCoin);
        int crafts = Math.min(Math.min(minNuggets, space), fuelLimitedCrafts);
        if (crafts <= 0) {
            return Optional.empty();
        }

        return Optional.of(new MintMatch(targetTier, metal, crafts, getEffectiveCraftTicksForTier(targetTier), fuelPerCoin));
    }

    public boolean startMinting() {
        if (level == null || level.isClientSide) {
            return false;
        }
        Optional<MintMatch> matchOpt = findValidMintMatch();
        if (matchOpt.isEmpty()) {
            return false;
        }
        mintingActive = true;
        if (mintMaxTime <= 0) {
            mintMaxTime = matchOpt.get().craftTicks();
        }
        setChanged();
        return true;
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, CoinMintBlockEntity be) {
        if (!be.mintingActive) {
            return;
        }

        Optional<MintMatch> matchOpt = be.findValidMintMatch();
        if (matchOpt.isEmpty()) {
            be.mintingActive = false;
            be.mintProgress = 0;
            be.mintMaxTime = 0;
            be.setChanged();
            return;
        }

        MintMatch match = matchOpt.get();
        if (be.mintMaxTime != match.craftTicks()) {
            be.mintMaxTime = match.craftTicks();
            if (be.mintProgress > be.mintMaxTime) {
                be.mintProgress = 0;
            }
        }

        int fuelPerTick = Math.max(1, match.fuelPerCoin() / match.craftTicks());
        if (!be.consumeFuelTicks(fuelPerTick)) {
            be.mintingActive = false;
            be.mintProgress = 0;
            be.mintMaxTime = 0;
            be.setChanged();
            return;
        }

        be.mintProgress++;
        if (be.mintProgress >= be.mintMaxTime) {
            be.completeSingleMint(match.tier());
            be.mintProgress = 0;
            if (be.findValidMintMatch().isEmpty()) {
                be.mintingActive = false;
                be.mintMaxTime = 0;
            }
        }
        be.setChanged();
    }

    private boolean consumeFuelTicks(int needed) {
        if (hasStarForgeFuel()) {
            burnTimeRemaining = StarForgeItem.BURN_TIME_TICKS;
            burnTimeTotal = StarForgeItem.BURN_TIME_TICKS;
            return true;
        }
        while (burnTimeRemaining < needed) {
            ItemStack fuelStack = inventory.getStackInSlot(FUEL_SLOT);
            if (fuelStack.isEmpty()) {
                return false;
            }
            int burnValue = fuelStack.getBurnTime(RecipeType.SMELTING);
            if (burnValue <= 0) {
                return false;
            }
            ItemStack remainder = fuelStack.getCraftingRemainingItem();
            fuelStack.shrink(1);
            if (fuelStack.isEmpty() && !remainder.isEmpty()) {
                inventory.setStackInSlot(FUEL_SLOT, remainder);
            }
            burnTimeRemaining += burnValue;
            burnTimeTotal = burnValue;
        }
        burnTimeRemaining -= needed;
        return true;
    }

    private void completeSingleMint(CoinTier tier) {
        for (int slot = 0; slot < GRID_SLOTS; slot++) {
            inventory.getStackInSlot(slot).shrink(1);
        }

        Item coinItem = tier.getItem();
        ItemStack output = inventory.getStackInSlot(OUTPUT_SLOT);
        if (output.isEmpty()) {
            inventory.setStackInSlot(OUTPUT_SLOT, new ItemStack(coinItem, 1));
        } else {
            output.grow(1);
        }

        notifyNearbyPlayersCoinMinted(tier);
    }

    private static Optional<CoinTier> tierForMetal(MetalType metal) {
        return switch (metal) {
            case COPPER -> Optional.of(CoinTier.CC);
            case SILVER -> Optional.of(CoinTier.SC);
            case GOLD -> Optional.of(CoinTier.GC);
            case PLATINUM -> Optional.of(CoinTier.PC);
            case MITHRIL -> Optional.of(CoinTier.MC);
            case VERIDIUM_ALLOY -> Optional.of(CoinTier.VC);
            case ADAMANTINE -> Optional.of(CoinTier.AC);
            case ORICHALCUM_ALLOY -> Optional.of(CoinTier.OC);
        };
    }
}