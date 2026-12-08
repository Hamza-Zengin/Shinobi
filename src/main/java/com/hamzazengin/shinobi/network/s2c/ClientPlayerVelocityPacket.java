package com.hamzazengin.shinobi.network.s2c;

import com.hamzazengin.shinobi.ShinobiMod;
import io.netty.handler.codec.DecoderException;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;

/**
 * Server-to-client packet applying authoritative movement velocity and ground-detachment
 * to the local player (used by Leap, Chidori lunge, Rasengan knockback, and AOE jutsus).
 */
public record ClientPlayerVelocityPacket(
        double vx,
        double vy,
        double vz,
        boolean ignoreGround
) implements CustomPacketPayload {

    public static final double MAX_VELOCITY_COMPONENT = 16.0D;

    public static final CustomPacketPayload.Type<ClientPlayerVelocityPacket> TYPE =
            new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath(ShinobiMod.MOD_ID, "client_player_velocity"));

    public static final StreamCodec<FriendlyByteBuf, ClientPlayerVelocityPacket> STREAM_CODEC =
            StreamCodec.ofMember(ClientPlayerVelocityPacket::encode, ClientPlayerVelocityPacket::decode);

    public ClientPlayerVelocityPacket {
        vx = sanitizeAndClamp(vx);
        vy = sanitizeAndClamp(vy);
        vz = sanitizeAndClamp(vz);
    }

    private static double sanitizeAndClamp(double value) {
        if (!Double.isFinite(value)) {
            return 0.0D;
        }
        if (value > MAX_VELOCITY_COMPONENT) {
            return MAX_VELOCITY_COMPONENT;
        }
        if (value < -MAX_VELOCITY_COMPONENT) {
            return -MAX_VELOCITY_COMPONENT;
        }
        return value;
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeDouble(this.vx);
        buf.writeDouble(this.vy);
        buf.writeDouble(this.vz);
        buf.writeBoolean(this.ignoreGround);
    }

    public static ClientPlayerVelocityPacket decode(FriendlyByteBuf buf) {
        double vx = buf.readDouble();
        double vy = buf.readDouble();
        double vz = buf.readDouble();
        if (!Double.isFinite(vx) || !Double.isFinite(vy) || !Double.isFinite(vz)) {
            throw new DecoderException("Non-finite velocity component in ClientPlayerVelocityPacket");
        }
        boolean ignoreGround = buf.readBoolean();
        return new ClientPlayerVelocityPacket(vx, vy, vz, ignoreGround);
    }

    public void applyTo(Player player) {
        if (player == null) {
            return;
        }
        if (this.ignoreGround) {
            player.setOnGround(false);
        }
        player.setDeltaMovement(this.vx, this.vy, this.vz);
        player.needsSync = true;
    }
}
