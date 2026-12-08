package com.hamzazengin.shinobi.util;

import com.hamzazengin.shinobi.network.PacketHandler;
import com.hamzazengin.shinobi.network.s2c.ClientPlayerVelocityPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

/**
 * Clean-room player movement velocity helper synchronizing impulses from server to target player client.
 */
public final class PlayerUtil {

    private PlayerUtil() {}

    public static void setVelocity(Player player, Vec3 velocity, boolean ignoreGround) {
        if (player == null || velocity == null) {
            return;
        }
        setVelocity(player, velocity.x, velocity.y, velocity.z, ignoreGround);
    }

    public static void setVelocity(Player player, double vx, double vy, double vz, boolean ignoreGround) {
        if (player == null) {
            return;
        }
        ClientPlayerVelocityPacket packet = new ClientPlayerVelocityPacket(vx, vy, vz, ignoreGround);
        packet.applyTo(player);
        if (player instanceof ServerPlayer serverPlayer) {
            PacketHandler.sendToPlayer(packet, serverPlayer);
        }
    }
}
