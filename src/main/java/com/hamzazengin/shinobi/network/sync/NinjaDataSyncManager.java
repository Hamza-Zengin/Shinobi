package com.hamzazengin.shinobi.network.sync;

import com.hamzazengin.shinobi.capabilities.INinjaData;
import com.hamzazengin.shinobi.capabilities.NinjaCapabilityHandler;
import com.hamzazengin.shinobi.capabilities.NinjaChannelAndEquipmentHelper;
import com.hamzazengin.shinobi.capabilities.NinjaData;
import com.hamzazengin.shinobi.capabilities.SageModeHelper;
import com.hamzazengin.shinobi.network.PacketHandler;
import com.hamzazengin.shinobi.network.s2c.ClientNinjaDataSyncPacket;
import com.hamzazengin.shinobi.network.s2c.ClientNinjaPublicSyncPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

/**
 * Coordinates dirty-bitmask throttling, critical-threshold bypasses, lifecycle full snapshots,
 * and ghost-toggle reconciliation for {@link NinjaData}.
 */
public final class NinjaDataSyncManager {

    public static final long RESOURCE_THROTTLE_TICKS = 2L;
    public static final long COUNTER_THROTTLE_TICKS = 10L;
    public static final float RESOURCE_BYPASS_DELTA = 5.0F;
    public static final int HAND_TICKS_BYPASS_DELTA = 15;
    private static final float BOUNDARY_EPSILON = 0.0001F;

    private NinjaDataSyncManager() {}

    /**
     * Computes which dirty self bits in {@code data} are eligible to be flushed at {@code currentTick}
     * according to tiered throttling and critical-threshold bypass rules.
     * Bits deferred by throttling remain marked in {@code data.getDirtySelfMask()} for subsequent ticks.
     */
    public static long computeEligibleSelfMask(NinjaData data, long currentTick) {
        if (data == null) {
            return 0L;
        }
        long eligible = data.getDirtySelfMask();
        if (eligible == 0L) {
            return 0L;
        }

        if ((eligible & NinjaSyncFields.SELF_CHAKRA) != 0 && !isResourceEligible(
                data.getChakra(), data.getMaxChakra(), data.getLastSyncedChakra(),
                currentTick, data.getLastChakraSyncTick())) {
            eligible &= ~NinjaSyncFields.SELF_CHAKRA;
        }

        if ((eligible & NinjaSyncFields.SELF_STAMINA) != 0 && !isResourceEligible(
                data.getStamina(), data.getMaxStamina(), data.getLastSyncedStamina(),
                currentTick, data.getLastStaminaSyncTick())) {
            eligible &= ~NinjaSyncFields.SELF_STAMINA;
        }

        if ((eligible & NinjaSyncFields.SELF_TICKS_CHANNELED) != 0
                && data.getCurrentlyChanneledTicks() > 1
                && elapsed(currentTick, data.getLastTicksChanneledSyncTick()) < RESOURCE_THROTTLE_TICKS) {
            eligible &= ~NinjaSyncFields.SELF_TICKS_CHANNELED;
        }

        if ((eligible & NinjaSyncFields.SELF_CHAKRA_EXP) != 0
                && data.getChakraExp() > 0.0F
                && elapsed(currentTick, data.getLastChakraExpSyncTick()) < COUNTER_THROTTLE_TICKS) {
            eligible &= ~NinjaSyncFields.SELF_CHAKRA_EXP;
        }

        if ((eligible & NinjaSyncFields.SELF_STAMINA_EXP) != 0
                && data.getStaminaExp() > 0.0F
                && elapsed(currentTick, data.getLastStaminaExpSyncTick()) < COUNTER_THROTTLE_TICKS) {
            eligible &= ~NinjaSyncFields.SELF_STAMINA_EXP;
        }

        if ((eligible & NinjaSyncFields.SELF_ACTIVE_HAND_TICKS) != 0
                && data.getActiveHandJutsuTicks() > 0
                && Math.abs(data.getActiveHandJutsuTicks() - data.getLastSyncedHandTicks()) < HAND_TICKS_BYPASS_DELTA
                && elapsed(currentTick, data.getLastHandTicksSyncTick()) < COUNTER_THROTTLE_TICKS) {
            eligible &= ~NinjaSyncFields.SELF_ACTIVE_HAND_TICKS;
        }

        return eligible;
    }

    private static boolean isResourceEligible(float current, float max, float lastSynced,
                                              long currentTick, long lastSyncTick) {
        if (elapsed(currentTick, lastSyncTick) >= RESOURCE_THROTTLE_TICKS) {
            return true;
        }
        if (current <= BOUNDARY_EPSILON || current >= max - BOUNDARY_EPSILON) {
            return true;
        }
        return Math.abs(current - lastSynced) >= RESOURCE_BYPASS_DELTA;
    }

    private static long elapsed(long currentTick, long lastSyncTick) {
        if (lastSyncTick == Long.MIN_VALUE || currentTick < lastSyncTick) {
            return Long.MAX_VALUE;
        }
        return currentTick - lastSyncTick;
    }

    /**
     * Flushes any eligible dirty self fields to {@code player} and any dirty public visual fields
     * to players currently tracking {@code player}.
     */
    public static void flushDirty(ServerPlayer player, NinjaData data) {
        if (player == null || data == null) {
            return;
        }
        long currentTick = player.level().getGameTime();
        long eligibleSelf = computeEligibleSelfMask(data, currentTick);
        if (eligibleSelf != 0L) {
            ClientNinjaDataSyncPacket selfPacket = ClientNinjaDataSyncPacket.fromNinjaData(data, eligibleSelf);
            data.recordSelfSyncSent(eligibleSelf, currentTick);
            data.clearSelfDirtyBits(eligibleSelf);
            PacketHandler.sendToPlayer(selfPacket, player);
        }

        byte publicMask = data.getDirtyPublicMask();
        if (publicMask != 0) {
            ClientNinjaPublicSyncPacket publicPacket =
                    ClientNinjaPublicSyncPacket.fromNinjaData(player.getId(), data, publicMask);
            data.clearPublicDirtyBits(publicMask);
            PacketHandler.sentToTracking(publicPacket, player);
        }
    }

    /**
     * Sends a complete 33-field self snapshot to {@code player} and broadcasts a complete 5-field
     * public visual snapshot to any peers tracking {@code player}.
     */
    public static void sendFullSync(ServerPlayer player) {
        if (player == null) {
            return;
        }
        NinjaData data = player.getData(NinjaCapabilityHandler.NINJA_DATA);
        data.recomputeDerivedVisualStages(false);
        long currentTick = player.level().getGameTime();

        ClientNinjaDataSyncPacket selfPacket =
                ClientNinjaDataSyncPacket.fromNinjaData(data, NinjaSyncFields.ALL_SELF_MASK);
        ClientNinjaPublicSyncPacket publicPacket =
                ClientNinjaPublicSyncPacket.fromNinjaData(player.getId(), data, NinjaSyncFields.ALL_PUBLIC_MASK);

        data.recordSelfSyncSent(NinjaSyncFields.ALL_SELF_MASK, currentTick);
        data.clearAllDirty();

        PacketHandler.sendToPlayer(selfPacket, player);
        PacketHandler.sentToTracking(publicPacket, player);
    }

    /**
     * Sends {@code targetPlayer}'s public visual snapshot exclusively to {@code observerPlayer}
     * when {@code observerPlayer} begins tracking {@code targetPlayer}.
     */
    public static void sendPublicSnapshotToObserver(ServerPlayer targetPlayer, ServerPlayer observerPlayer) {
        if (targetPlayer == null || observerPlayer == null || targetPlayer == observerPlayer) {
            return;
        }
        NinjaData targetData = targetPlayer.getData(NinjaCapabilityHandler.NINJA_DATA);
        targetData.recomputeDerivedVisualStages(false);
        ClientNinjaPublicSyncPacket publicPacket =
                ClientNinjaPublicSyncPacket.fromNinjaData(targetPlayer.getId(), targetData, NinjaSyncFields.ALL_PUBLIC_MASK);
        PacketHandler.sendToPlayer(publicPacket, observerPlayer);
    }

    /**
     * Reconciles transient combat/toggle flags on login so persisted NBT {@code activeJutsusFlag}
     * cannot leave ghost visual/ability flags without a backing active {@code ToggleAbilityData}.
     */
    public static void reconcileTransientStateOnLogin(Player player, NinjaData data) {
        if (data == null) {
            return;
        }
        int validFlags = NinjaChannelAndEquipmentHelper.computeActiveJutsusFlag(data.getRawToggleAbilityData());
        if (player != null && SageModeHelper.isSageModeActive(player)) {
            validFlags |= INinjaData.JUTSU_FLAG_SAGE_MODE;
        }
        data.setActiveJutsusFlag(validFlags);

        if (data.getActiveHandJutsuTicks() <= 0 && !data.getActiveHandJutsu().isEmpty()) {
            data.clearActiveHandJutsu();
        }
        if (data.getCurrentlyChanneledAbility() != null || data.getCurrentlyChanneledTicks() != 0) {
            data.setRawCurrentlyChanneled(null);
            data.setRawTicksChanneled(0);
        }
        data.recomputeDerivedVisualStages(false);
    }
}
