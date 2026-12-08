package com.hamzazengin.shinobi.network.s2c;

import com.hamzazengin.shinobi.ShinobiMod;
import com.hamzazengin.shinobi.capabilities.NinjaData;
import com.hamzazengin.shinobi.capabilities.toggleabilitydata.ToggleAbilityData;
import com.hamzazengin.shinobi.network.sync.NinjaSyncFields;
import com.hamzazengin.shinobi.trackers.ToggleAbilityDataSyncTracker;
import io.netty.handler.codec.DecoderException;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

import javax.annotation.Nullable;

/**
 * Public/tracking visual synchronization payload for {@link NinjaData}.
 * <p>
 * Strictly excludes private player fields (chakra, stamina, clan, rank, loadout, missions, and raw jutsuMastery)
 * to prevent multiplayer PvP/ESP data leakage. Carries only visual state required to render remote players
 * (Susanoo, Byakugo, hand aura, active jutsu flags, and derived Sharingan/Sage eye stages).
 */
public final class ClientNinjaPublicSyncPacket implements CustomPacketPayload {

    public static final int MAX_HAND_JUTSU_LEN = 64;

    public static final CustomPacketPayload.Type<ClientNinjaPublicSyncPacket> TYPE =
            new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath(ShinobiMod.MOD_ID, "client_ninja_public_sync"));

    public static final StreamCodec<FriendlyByteBuf, ClientNinjaPublicSyncPacket> STREAM_CODEC =
            StreamCodec.ofMember(ClientNinjaPublicSyncPacket::encode, ClientNinjaPublicSyncPacket::decode);

    private final int entityId;
    private final byte mask;

    @Nullable
    private ToggleAbilityData toggleAbilityData;
    private String activeHandJutsu = "";
    private int activeJutsusFlag;
    private byte sharinganStage;
    private byte sageStage = 1;

    private ClientNinjaPublicSyncPacket(int entityId, byte mask) {
        if ((mask & ~NinjaSyncFields.ALL_PUBLIC_MASK) != 0) {
            throw new DecoderException("Invalid ClientNinjaPublicSyncPacket mask: 0x" + Integer.toHexString(mask & 0xFF));
        }
        this.entityId = entityId;
        this.mask = mask;
    }

    public static ClientNinjaPublicSyncPacket fromNinjaData(int entityId, NinjaData source, byte mask) {
        byte cleanMask = (byte) (mask & NinjaSyncFields.ALL_PUBLIC_MASK);
        ClientNinjaPublicSyncPacket pkt = new ClientNinjaPublicSyncPacket(entityId, cleanMask);
        if ((cleanMask & NinjaSyncFields.PUBLIC_TOGGLE_ABILITY_DATA) != 0) {
            pkt.toggleAbilityData = ToggleAbilityDataSyncTracker.INSTANCE.clone(source.getToggleAbilityData());
        }
        if ((cleanMask & NinjaSyncFields.PUBLIC_ACTIVE_HAND_JUTSU) != 0) {
            pkt.activeHandJutsu = source.getActiveHandJutsu();
        }
        if ((cleanMask & NinjaSyncFields.PUBLIC_ACTIVE_JUTSUS_FLAG) != 0) {
            pkt.activeJutsusFlag = source.getActiveJutsusFlag();
        }
        if ((cleanMask & NinjaSyncFields.PUBLIC_SHARINGAN_STAGE) != 0) {
            pkt.sharinganStage = source.getSyncedSharinganStageOrdinal();
        }
        if ((cleanMask & NinjaSyncFields.PUBLIC_SAGE_STAGE) != 0) {
            pkt.sageStage = source.getSyncedSageStageByte();
        }
        return pkt;
    }

    public int entityId() {
        return this.entityId;
    }

    public byte mask() {
        return this.mask;
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeVarInt(this.entityId);
        buf.writeByte(this.mask);
        if ((this.mask & NinjaSyncFields.PUBLIC_TOGGLE_ABILITY_DATA) != 0) {
            ToggleAbilityDataSyncTracker.STREAM_CODEC.encode(buf, this.toggleAbilityData);
        }
        if ((this.mask & NinjaSyncFields.PUBLIC_ACTIVE_HAND_JUTSU) != 0) {
            String safe = this.activeHandJutsu != null ? this.activeHandJutsu : "";
            if (safe.length() > MAX_HAND_JUTSU_LEN) {
                safe = safe.substring(0, MAX_HAND_JUTSU_LEN);
            }
            buf.writeUtf(safe, MAX_HAND_JUTSU_LEN);
        }
        if ((this.mask & NinjaSyncFields.PUBLIC_ACTIVE_JUTSUS_FLAG) != 0) {
            buf.writeInt(this.activeJutsusFlag);
        }
        if ((this.mask & NinjaSyncFields.PUBLIC_SHARINGAN_STAGE) != 0) {
            buf.writeByte(this.sharinganStage);
        }
        if ((this.mask & NinjaSyncFields.PUBLIC_SAGE_STAGE) != 0) {
            buf.writeByte(this.sageStage);
        }
    }

    public static ClientNinjaPublicSyncPacket decode(FriendlyByteBuf buf) {
        int entityId = buf.readVarInt();
        byte mask = buf.readByte();
        ClientNinjaPublicSyncPacket pkt = new ClientNinjaPublicSyncPacket(entityId, mask);
        if ((mask & NinjaSyncFields.PUBLIC_TOGGLE_ABILITY_DATA) != 0) {
            pkt.toggleAbilityData = ToggleAbilityDataSyncTracker.STREAM_CODEC.decode(buf);
        }
        if ((mask & NinjaSyncFields.PUBLIC_ACTIVE_HAND_JUTSU) != 0) {
            pkt.activeHandJutsu = buf.readUtf(MAX_HAND_JUTSU_LEN);
        }
        if ((mask & NinjaSyncFields.PUBLIC_ACTIVE_JUTSUS_FLAG) != 0) {
            pkt.activeJutsusFlag = buf.readInt();
        }
        if ((mask & NinjaSyncFields.PUBLIC_SHARINGAN_STAGE) != 0) {
            pkt.sharinganStage = buf.readByte();
        }
        if ((mask & NinjaSyncFields.PUBLIC_SAGE_STAGE) != 0) {
            pkt.sageStage = buf.readByte();
        }
        return pkt;
    }

    public void applyTo(NinjaData target) {
        if (target == null) {
            return;
        }
        target.runSyncApply(() -> {
            if ((this.mask & NinjaSyncFields.PUBLIC_TOGGLE_ABILITY_DATA) != 0) {
                target.getToggleAbilityData().replaceSyncedAbilities(
                        this.toggleAbilityData != null ? this.toggleAbilityData.getAbilitiesHashSet() : null);
            }
            if ((this.mask & NinjaSyncFields.PUBLIC_ACTIVE_HAND_JUTSU) != 0) {
                target.setRawActiveHandJutsu(this.activeHandJutsu);
            }
            if ((this.mask & NinjaSyncFields.PUBLIC_ACTIVE_JUTSUS_FLAG) != 0) {
                target.setActiveJutsusFlag(this.activeJutsusFlag);
            }
            if ((this.mask & NinjaSyncFields.PUBLIC_SHARINGAN_STAGE) != 0) {
                target.setRawSyncedSharinganStage(this.sharinganStage);
            }
            if ((this.mask & NinjaSyncFields.PUBLIC_SAGE_STAGE) != 0) {
                target.setRawSyncedSageStage(this.sageStage);
            }
        });
    }
}
