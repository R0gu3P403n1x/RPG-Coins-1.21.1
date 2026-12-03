package com.phoenixalexander.rpgcoins.events;

import com.phoenixalexander.rpgcoins.RPGCoins;
import com.phoenixalexander.rpgcoins.RPGCoinsConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.gossip.GossipType;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

import java.util.List;
import java.util.Map;

@EventBusSubscriber(modid = RPGCoins.MODID)
public final class BankTheftHandler {
    private static final ResourceLocation BANK_STRUCTURE_ID =
            ResourceLocation.fromNamespaceAndPath(RPGCoins.MODID, "village/bank");

    private BankTheftHandler() {}

    @SubscribeEvent
    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        if (!RPGCoinsConfig.ENABLE_BANKER.get()) {
            return;
        }
        Level level = event.getLevel();
        if (level.isClientSide || !(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        if (player.isCreative() || player.isSpectator()) {
            return;
        }

        BlockPos pos = event.getPos();
        BlockState state = level.getBlockState(pos);
        if (!state.is(Blocks.CHEST) && !state.is(Blocks.BARREL)) {
            return;
        }

        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }

        if (!isInsideBankStructure(serverLevel, pos)) {
            return;
        }

        List<Villager> witnesses = serverLevel.getEntitiesOfClass(
                Villager.class,
                player.getBoundingBox().inflate(16.0),
                v -> v.isAlive() && v.hasLineOfSight(player)
        );

        List<IronGolem> guards = serverLevel.getEntitiesOfClass(
                IronGolem.class,
                player.getBoundingBox().inflate(20.0),
                g -> g.isAlive() && g.hasLineOfSight(player)
        );

        if (witnesses.isEmpty() && guards.isEmpty()) {
            return;
        }

        for (Villager villager : witnesses) {
            villager.getGossips().add(player.getUUID(), GossipType.MAJOR_NEGATIVE, 5);
        }

        for (IronGolem golem : guards) {
            golem.setTarget(player);
            golem.setPersistentAngerTarget(player.getUUID());
            golem.setRemainingPersistentAngerTime(600);
        }
    }

    private static boolean isInsideBankStructure(ServerLevel level, BlockPos pos) {
        var structureRegistry = level.registryAccess().registryOrThrow(Registries.STRUCTURE);
        Structure bankStructure = structureRegistry.get(BANK_STRUCTURE_ID);
        if (bankStructure == null) {
            return false;
        }
        var structuresAt = level.structureManager().getAllStructuresAt(pos);
        for (Map.Entry<Structure, ?> entry : structuresAt.entrySet()) {
            if (entry.getKey() == bankStructure) {
                return true;
            }
        }
        return false;
    }
}