package com.hamzazengin.shinobi.network.s2c;

import com.hamzazengin.shinobi.ShinobiMod;
import com.hamzazengin.shinobi.capabilities.NinjaData;
import com.hamzazengin.shinobi.capabilities.toggleabilitydata.ToggleAbilityData;
import com.hamzazengin.shinobi.network.sync.NinjaSyncFields;
import com.hamzazengin.shinobi.trackers.IdentifierIntMapSyncTracker;
import com.hamzazengin.shinobi.trackers.ToggleAbilityDataSyncTracker;
import io.netty.handler.codec.DecoderException;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

import javax.annotation.Nullable;
import java.util.Map;

/**
 * Self-only delta/full synchronization payload for {@link NinjaData}.
 * <p>
 * Sent exclusively to the owning {@code ServerPlayer} via {@code PacketHandler.sendToPlayer};
 * never broadcast to tracking peers. Only fields whose bit is set in {@code mask} are encoded on the wire.
 */
public final class ClientNinjaDataSyncPacket implements CustomPacketPayload {

    public static final int MAX_SHORT_STRING_LEN = 64;
    public static final int MAX_MISSION_ID_LEN = 128;
    public static final int MAX_EQUIPPED_JUTSUS_LEN = 1024;
    public static final int MAX_UNLOCKED_JUTSUS_LEN = 16384;

    public static final CustomPacketPayload.Type<ClientNinjaDataSyncPacket> TYPE =
            new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath(ShinobiMod.MOD_ID, "client_ninja_data_sync"));

    public static final StreamCodec<FriendlyByteBuf, ClientNinjaDataSyncPacket> STREAM_CODEC =
            StreamCodec.ofMember(ClientNinjaDataSyncPacket::encode, ClientNinjaDataSyncPacket::decode);

    private final long mask;

    private float chakra;
    private float stamina;
    private float maxChakra;
    private float maxStamina;
    @Nullable
    private Identifier clan;
    private boolean clanLocked;
    private String rank = "ACADEMY_STUDENT";
    private float chakraExp;
    private float staminaExp;
    private int enemiesDefeated;
    private int rogueNinjasDefeated;
    private int akatsukiNinjasDefeated;
    private int jutsusCastCount;
    private String unlockedJutsus = "";
    @Nullable
    private Map<Identifier, Integer> jutsuMastery;
    private String activeMissionId = "";
    private int missionProgress;
    private int completedMissionsCount;
    private String missionStatus = "NONE";
    @Nullable
    private Identifier currentlyChanneled;
    private int ticksChanneled;
    @Nullable
    private ToggleAbilityData toggleAbilityData;
    private String activeHandJutsu = "";
    private int activeHandJutsuTicks;
    private int activeJutsusFlag;
    private boolean kageHatEquipped;
    private String equippedJutsus = ";;;;;;;";
    private int selectedJutsuSlot;
    private String summoningContract = "ninken";
    private int bossesDefeated;
    private int sRankMissionsCompleted;
    private String chakraNature = "";
    private boolean chakraNatureDiscovered;

    private ClientNinjaDataSyncPacket(long mask) {
        if ((mask & ~NinjaSyncFields.ALL_SELF_MASK) != 0L) {
            throw new DecoderException("Invalid ClientNinjaDataSyncPacket mask: 0x" + Long.toHexString(mask));
        }
        this.mask = mask;
    }

    public static ClientNinjaDataSyncPacket fromNinjaData(NinjaData source, long mask) {
        long cleanMask = mask & NinjaSyncFields.ALL_SELF_MASK;
        ClientNinjaDataSyncPacket pkt = new ClientNinjaDataSyncPacket(cleanMask);
        if ((cleanMask & NinjaSyncFields.SELF_CHAKRA) != 0) pkt.chakra = source.getChakra();
        if ((cleanMask & NinjaSyncFields.SELF_STAMINA) != 0) pkt.stamina = source.getStamina();
        if ((cleanMask & NinjaSyncFields.SELF_MAX_CHAKRA) != 0) pkt.maxChakra = source.getRawMaxChakra();
        if ((cleanMask & NinjaSyncFields.SELF_MAX_STAMINA) != 0) pkt.maxStamina = source.getRawMaxStamina();
        if ((cleanMask & NinjaSyncFields.SELF_CLAN) != 0) pkt.clan = source.getClan();
        if ((cleanMask & NinjaSyncFields.SELF_CLAN_LOCKED) != 0) pkt.clanLocked = source.isClanLocked();
        if ((cleanMask & NinjaSyncFields.SELF_RANK) != 0) pkt.rank = source.getRank();
        if ((cleanMask & NinjaSyncFields.SELF_CHAKRA_EXP) != 0) pkt.chakraExp = source.getChakraExp();
        if ((cleanMask & NinjaSyncFields.SELF_STAMINA_EXP) != 0) pkt.staminaExp = source.getStaminaExp();
        if ((cleanMask & NinjaSyncFields.SELF_ENEMIES_DEFEATED) != 0) pkt.enemiesDefeated = source.getRawEnemiesDefeated();
        if ((cleanMask & NinjaSyncFields.SELF_ROGUE_DEFEATED) != 0) pkt.rogueNinjasDefeated = source.getRogueNinjasDefeated();
        if ((cleanMask & NinjaSyncFields.SELF_AKATSUKI_DEFEATED) != 0) pkt.akatsukiNinjasDefeated = source.getAkatsukiNinjasDefeated();
        if ((cleanMask & NinjaSyncFields.SELF_JUTSUS_CAST) != 0) pkt.jutsusCastCount = source.getRawJutsusCastCount();
        if ((cleanMask & NinjaSyncFields.SELF_UNLOCKED_JUTSUS) != 0) pkt.unlockedJutsus = source.getUnlockedJutsusString();
        if ((cleanMask & NinjaSyncFields.SELF_JUTSU_MASTERY) != 0) {
            pkt.jutsuMastery = IdentifierIntMapSyncTracker.INSTANCE.clone(source.getJutsuMasteryMap());
        }
        if ((cleanMask & NinjaSyncFields.SELF_ACTIVE_MISSION_ID) != 0) pkt.activeMissionId = source.getActiveMissionId();
        if ((cleanMask & NinjaSyncFields.SELF_MISSION_PROGRESS) != 0) pkt.missionProgress = source.getMissionProgress();
        if ((cleanMask & NinjaSyncFields.SELF_COMPLETED_MISSIONS) != 0) pkt.completedMissionsCount = source.getCompletedMissionsCount();
        if ((cleanMask & NinjaSyncFields.SELF_MISSION_STATUS) != 0) pkt.missionStatus = source.getMissionStatus();
        if ((cleanMask & NinjaSyncFields.SELF_CURRENTLY_CHANNELED) != 0) pkt.currentlyChanneled = source.getCurrentlyChanneledAbility();
        if ((cleanMask & NinjaSyncFields.SELF_TICKS_CHANNELED) != 0) pkt.ticksChanneled = source.getCurrentlyChanneledTicks();
        if ((cleanMask & NinjaSyncFields.SELF_TOGGLE_ABILITY_DATA) != 0) {
            pkt.toggleAbilityData = ToggleAbilityDataSyncTracker.INSTANCE.clone(source.getToggleAbilityData());
        }
        if ((cleanMask & NinjaSyncFields.SELF_ACTIVE_HAND_JUTSU) != 0) pkt.activeHandJutsu = source.getActiveHandJutsu();
        if ((cleanMask & NinjaSyncFields.SELF_ACTIVE_HAND_TICKS) != 0) pkt.activeHandJutsuTicks = source.getActiveHandJutsuTicks();
        if ((cleanMask & NinjaSyncFields.SELF_ACTIVE_JUTSUS_FLAG) != 0) pkt.activeJutsusFlag = source.getActiveJutsusFlag();
        if ((cleanMask & NinjaSyncFields.SELF_KAGE_HAT_EQUIPPED) != 0) pkt.kageHatEquipped = source.isKageHatEquipped();
        if ((cleanMask & NinjaSyncFields.SELF_EQUIPPED_JUTSUS) != 0) pkt.equippedJutsus = source.getEquippedJutsusString();
        if ((cleanMask & NinjaSyncFields.SELF_SELECTED_JUTSU_SLOT) != 0) pkt.selectedJutsuSlot = source.getSelectedJutsuSlot();
        if ((cleanMask & NinjaSyncFields.SELF_SUMMONING_CONTRACT) != 0) pkt.summoningContract = source.getSummoningContract();
        if ((cleanMask & NinjaSyncFields.SELF_BOSSES_DEFEATED) != 0) pkt.bossesDefeated = source.getBossesDefeated();
        if ((cleanMask & NinjaSyncFields.SELF_S_RANK_MISSIONS) != 0) pkt.sRankMissionsCompleted = source.getSRankMissionsCompleted();
        if ((cleanMask & NinjaSyncFields.SELF_CHAKRA_NATURE) != 0) pkt.chakraNature = source.getChakraNature();
        if ((cleanMask & NinjaSyncFields.SELF_NATURE_DISCOVERED) != 0) pkt.chakraNatureDiscovered = source.isChakraNatureDiscovered();
        return pkt;
    }

    public long mask() {
        return this.mask;
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeLong(this.mask);
        if ((this.mask & NinjaSyncFields.SELF_CHAKRA) != 0) buf.writeFloat(this.chakra);
        if ((this.mask & NinjaSyncFields.SELF_STAMINA) != 0) buf.writeFloat(this.stamina);
        if ((this.mask & NinjaSyncFields.SELF_MAX_CHAKRA) != 0) buf.writeFloat(this.maxChakra);
        if ((this.mask & NinjaSyncFields.SELF_MAX_STAMINA) != 0) buf.writeFloat(this.maxStamina);
        if ((this.mask & NinjaSyncFields.SELF_CLAN) != 0) writeNullableIdentifier(buf, this.clan);
        if ((this.mask & NinjaSyncFields.SELF_CLAN_LOCKED) != 0) buf.writeBoolean(this.clanLocked);
        if ((this.mask & NinjaSyncFields.SELF_RANK) != 0) writeBoundedUtf(buf, this.rank, MAX_SHORT_STRING_LEN);
        if ((this.mask & NinjaSyncFields.SELF_CHAKRA_EXP) != 0) buf.writeFloat(this.chakraExp);
        if ((this.mask & NinjaSyncFields.SELF_STAMINA_EXP) != 0) buf.writeFloat(this.staminaExp);
        if ((this.mask & NinjaSyncFields.SELF_ENEMIES_DEFEATED) != 0) buf.writeVarInt(this.enemiesDefeated);
        if ((this.mask & NinjaSyncFields.SELF_ROGUE_DEFEATED) != 0) buf.writeVarInt(this.rogueNinjasDefeated);
        if ((this.mask & NinjaSyncFields.SELF_AKATSUKI_DEFEATED) != 0) buf.writeVarInt(this.akatsukiNinjasDefeated);
        if ((this.mask & NinjaSyncFields.SELF_JUTSUS_CAST) != 0) buf.writeVarInt(this.jutsusCastCount);
        if ((this.mask & NinjaSyncFields.SELF_UNLOCKED_JUTSUS) != 0) writeBoundedUtf(buf, this.unlockedJutsus, MAX_UNLOCKED_JUTSUS_LEN);
        if ((this.mask & NinjaSyncFields.SELF_JUTSU_MASTERY) != 0) {
            IdentifierIntMapSyncTracker.STREAM_CODEC.encode(buf, this.jutsuMastery);
        }
        if ((this.mask & NinjaSyncFields.SELF_ACTIVE_MISSION_ID) != 0) writeBoundedUtf(buf, this.activeMissionId, MAX_MISSION_ID_LEN);
        if ((this.mask & NinjaSyncFields.SELF_MISSION_PROGRESS) != 0) buf.writeVarInt(this.missionProgress);
        if ((this.mask & NinjaSyncFields.SELF_COMPLETED_MISSIONS) != 0) buf.writeVarInt(this.completedMissionsCount);
        if ((this.mask & NinjaSyncFields.SELF_MISSION_STATUS) != 0) writeBoundedUtf(buf, this.missionStatus, MAX_SHORT_STRING_LEN);
        if ((this.mask & NinjaSyncFields.SELF_CURRENTLY_CHANNELED) != 0) writeNullableIdentifier(buf, this.currentlyChanneled);
        if ((this.mask & NinjaSyncFields.SELF_TICKS_CHANNELED) != 0) buf.writeVarInt(this.ticksChanneled);
        if ((this.mask & NinjaSyncFields.SELF_TOGGLE_ABILITY_DATA) != 0) {
            ToggleAbilityDataSyncTracker.STREAM_CODEC.encode(buf, this.toggleAbilityData);
        }
        if ((this.mask & NinjaSyncFields.SELF_ACTIVE_HAND_JUTSU) != 0) writeBoundedUtf(buf, this.activeHandJutsu, MAX_SHORT_STRING_LEN);
        if ((this.mask & NinjaSyncFields.SELF_ACTIVE_HAND_TICKS) != 0) buf.writeVarInt(this.activeHandJutsuTicks);
        if ((this.mask & NinjaSyncFields.SELF_ACTIVE_JUTSUS_FLAG) != 0) buf.writeInt(this.activeJutsusFlag);
        if ((this.mask & NinjaSyncFields.SELF_KAGE_HAT_EQUIPPED) != 0) buf.writeBoolean(this.kageHatEquipped);
        if ((this.mask & NinjaSyncFields.SELF_EQUIPPED_JUTSUS) != 0) writeBoundedUtf(buf, this.equippedJutsus, MAX_EQUIPPED_JUTSUS_LEN);
        if ((this.mask & NinjaSyncFields.SELF_SELECTED_JUTSU_SLOT) != 0) buf.writeVarInt(this.selectedJutsuSlot);
        if ((this.mask & NinjaSyncFields.SELF_SUMMONING_CONTRACT) != 0) writeBoundedUtf(buf, this.summoningContract, MAX_SHORT_STRING_LEN);
        if ((this.mask & NinjaSyncFields.SELF_BOSSES_DEFEATED) != 0) buf.writeVarInt(this.bossesDefeated);
        if ((this.mask & NinjaSyncFields.SELF_S_RANK_MISSIONS) != 0) buf.writeVarInt(this.sRankMissionsCompleted);
        if ((this.mask & NinjaSyncFields.SELF_CHAKRA_NATURE) != 0) writeBoundedUtf(buf, this.chakraNature, MAX_SHORT_STRING_LEN);
        if ((this.mask & NinjaSyncFields.SELF_NATURE_DISCOVERED) != 0) buf.writeBoolean(this.chakraNatureDiscovered);
    }

    public static ClientNinjaDataSyncPacket decode(FriendlyByteBuf buf) {
        long mask = buf.readLong();
        ClientNinjaDataSyncPacket pkt = new ClientNinjaDataSyncPacket(mask);
        if ((mask & NinjaSyncFields.SELF_CHAKRA) != 0) pkt.chakra = readFiniteFloat(buf, "chakra");
        if ((mask & NinjaSyncFields.SELF_STAMINA) != 0) pkt.stamina = readFiniteFloat(buf, "stamina");
        if ((mask & NinjaSyncFields.SELF_MAX_CHAKRA) != 0) pkt.maxChakra = readFiniteFloat(buf, "maxChakra");
        if ((mask & NinjaSyncFields.SELF_MAX_STAMINA) != 0) pkt.maxStamina = readFiniteFloat(buf, "maxStamina");
        if ((mask & NinjaSyncFields.SELF_CLAN) != 0) pkt.clan = readNullableIdentifier(buf);
        if ((mask & NinjaSyncFields.SELF_CLAN_LOCKED) != 0) pkt.clanLocked = buf.readBoolean();
        if ((mask & NinjaSyncFields.SELF_RANK) != 0) pkt.rank = buf.readUtf(MAX_SHORT_STRING_LEN);
        if ((mask & NinjaSyncFields.SELF_CHAKRA_EXP) != 0) pkt.chakraExp = readFiniteFloat(buf, "chakraExp");
        if ((mask & NinjaSyncFields.SELF_STAMINA_EXP) != 0) pkt.staminaExp = readFiniteFloat(buf, "staminaExp");
        if ((mask & NinjaSyncFields.SELF_ENEMIES_DEFEATED) != 0) pkt.enemiesDefeated = buf.readVarInt();
        if ((mask & NinjaSyncFields.SELF_ROGUE_DEFEATED) != 0) pkt.rogueNinjasDefeated = buf.readVarInt();
        if ((mask & NinjaSyncFields.SELF_AKATSUKI_DEFEATED) != 0) pkt.akatsukiNinjasDefeated = buf.readVarInt();
        if ((mask & NinjaSyncFields.SELF_JUTSUS_CAST) != 0) pkt.jutsusCastCount = buf.readVarInt();
        if ((mask & NinjaSyncFields.SELF_UNLOCKED_JUTSUS) != 0) pkt.unlockedJutsus = buf.readUtf(MAX_UNLOCKED_JUTSUS_LEN);
        if ((mask & NinjaSyncFields.SELF_JUTSU_MASTERY) != 0) {
            pkt.jutsuMastery = IdentifierIntMapSyncTracker.STREAM_CODEC.decode(buf);
        }
        if ((mask & NinjaSyncFields.SELF_ACTIVE_MISSION_ID) != 0) pkt.activeMissionId = buf.readUtf(MAX_MISSION_ID_LEN);
        if ((mask & NinjaSyncFields.SELF_MISSION_PROGRESS) != 0) pkt.missionProgress = buf.readVarInt();
        if ((mask & NinjaSyncFields.SELF_COMPLETED_MISSIONS) != 0) pkt.completedMissionsCount = buf.readVarInt();
        if ((mask & NinjaSyncFields.SELF_MISSION_STATUS) != 0) pkt.missionStatus = buf.readUtf(MAX_SHORT_STRING_LEN);
        if ((mask & NinjaSyncFields.SELF_CURRENTLY_CHANNELED) != 0) pkt.currentlyChanneled = readNullableIdentifier(buf);
        if ((mask & NinjaSyncFields.SELF_TICKS_CHANNELED) != 0) pkt.ticksChanneled = buf.readVarInt();
        if ((mask & NinjaSyncFields.SELF_TOGGLE_ABILITY_DATA) != 0) {
            pkt.toggleAbilityData = ToggleAbilityDataSyncTracker.STREAM_CODEC.decode(buf);
        }
        if ((mask & NinjaSyncFields.SELF_ACTIVE_HAND_JUTSU) != 0) pkt.activeHandJutsu = buf.readUtf(MAX_SHORT_STRING_LEN);
        if ((mask & NinjaSyncFields.SELF_ACTIVE_HAND_TICKS) != 0) pkt.activeHandJutsuTicks = buf.readVarInt();
        if ((mask & NinjaSyncFields.SELF_ACTIVE_JUTSUS_FLAG) != 0) pkt.activeJutsusFlag = buf.readInt();
        if ((mask & NinjaSyncFields.SELF_KAGE_HAT_EQUIPPED) != 0) pkt.kageHatEquipped = buf.readBoolean();
        if ((mask & NinjaSyncFields.SELF_EQUIPPED_JUTSUS) != 0) pkt.equippedJutsus = buf.readUtf(MAX_EQUIPPED_JUTSUS_LEN);
        if ((mask & NinjaSyncFields.SELF_SELECTED_JUTSU_SLOT) != 0) pkt.selectedJutsuSlot = buf.readVarInt();
        if ((mask & NinjaSyncFields.SELF_SUMMONING_CONTRACT) != 0) pkt.summoningContract = buf.readUtf(MAX_SHORT_STRING_LEN);
        if ((mask & NinjaSyncFields.SELF_BOSSES_DEFEATED) != 0) pkt.bossesDefeated = buf.readVarInt();
        if ((mask & NinjaSyncFields.SELF_S_RANK_MISSIONS) != 0) pkt.sRankMissionsCompleted = buf.readVarInt();
        if ((mask & NinjaSyncFields.SELF_CHAKRA_NATURE) != 0) pkt.chakraNature = buf.readUtf(MAX_SHORT_STRING_LEN);
        if ((mask & NinjaSyncFields.SELF_NATURE_DISCOVERED) != 0) pkt.chakraNatureDiscovered = buf.readBoolean();
        return pkt;
    }

    public void applyTo(NinjaData target) {
        if (target == null) {
            return;
        }
        target.runSyncApply(() -> {
            if ((this.mask & NinjaSyncFields.SELF_CHAKRA) != 0) target.setRawChakra(this.chakra);
            if ((this.mask & NinjaSyncFields.SELF_STAMINA) != 0) target.setRawStamina(this.stamina);
            if ((this.mask & NinjaSyncFields.SELF_MAX_CHAKRA) != 0) target.setRawMaxChakra(this.maxChakra);
            if ((this.mask & NinjaSyncFields.SELF_MAX_STAMINA) != 0) target.setRawMaxStamina(this.maxStamina);
            if ((this.mask & NinjaSyncFields.SELF_CLAN) != 0) target.setRawClan(this.clan);
            if ((this.mask & NinjaSyncFields.SELF_CLAN_LOCKED) != 0) target.setClanLocked(this.clanLocked);
            if ((this.mask & NinjaSyncFields.SELF_RANK) != 0) target.setRawRank(this.rank);
            if ((this.mask & NinjaSyncFields.SELF_CHAKRA_EXP) != 0) target.setRawChakraExp(this.chakraExp);
            if ((this.mask & NinjaSyncFields.SELF_STAMINA_EXP) != 0) target.setRawStaminaExp(this.staminaExp);
            if ((this.mask & NinjaSyncFields.SELF_ENEMIES_DEFEATED) != 0) target.setEnemiesDefeated(this.enemiesDefeated);
            if ((this.mask & NinjaSyncFields.SELF_ROGUE_DEFEATED) != 0) target.setRogueNinjasDefeated(this.rogueNinjasDefeated);
            if ((this.mask & NinjaSyncFields.SELF_AKATSUKI_DEFEATED) != 0) target.setAkatsukiNinjasDefeated(this.akatsukiNinjasDefeated);
            if ((this.mask & NinjaSyncFields.SELF_JUTSUS_CAST) != 0) target.setJutsusCastCount(this.jutsusCastCount);
            if ((this.mask & NinjaSyncFields.SELF_UNLOCKED_JUTSUS) != 0) target.setRawUnlockedJutsus(this.unlockedJutsus);
            if ((this.mask & NinjaSyncFields.SELF_JUTSU_MASTERY) != 0) {
                target.replaceSyncedMasteryMap(this.jutsuMastery);
            }
            if ((this.mask & NinjaSyncFields.SELF_ACTIVE_MISSION_ID) != 0) target.setRawActiveMissionId(this.activeMissionId);
            if ((this.mask & NinjaSyncFields.SELF_MISSION_PROGRESS) != 0) target.setRawMissionProgress(this.missionProgress);
            if ((this.mask & NinjaSyncFields.SELF_COMPLETED_MISSIONS) != 0) target.setRawCompletedMissionsCount(this.completedMissionsCount);
            if ((this.mask & NinjaSyncFields.SELF_MISSION_STATUS) != 0) target.setRawMissionStatus(this.missionStatus);
            if ((this.mask & NinjaSyncFields.SELF_CURRENTLY_CHANNELED) != 0) target.setRawCurrentlyChanneled(this.currentlyChanneled);
            if ((this.mask & NinjaSyncFields.SELF_TICKS_CHANNELED) != 0) target.setRawTicksChanneled(this.ticksChanneled);
            if ((this.mask & NinjaSyncFields.SELF_TOGGLE_ABILITY_DATA) != 0) {
                target.getToggleAbilityData().replaceSyncedAbilities(
                        this.toggleAbilityData != null ? this.toggleAbilityData.getAbilitiesHashSet() : null);
            }
            if ((this.mask & NinjaSyncFields.SELF_ACTIVE_HAND_JUTSU) != 0) target.setRawActiveHandJutsu(this.activeHandJutsu);
            if ((this.mask & NinjaSyncFields.SELF_ACTIVE_HAND_TICKS) != 0) target.setRawActiveHandJutsuTicks(this.activeHandJutsuTicks);
            if ((this.mask & NinjaSyncFields.SELF_ACTIVE_JUTSUS_FLAG) != 0) target.setActiveJutsusFlag(this.activeJutsusFlag);
            if ((this.mask & NinjaSyncFields.SELF_KAGE_HAT_EQUIPPED) != 0) target.setRawKageHatEquipped(this.kageHatEquipped);
            if ((this.mask & NinjaSyncFields.SELF_EQUIPPED_JUTSUS) != 0) target.setRawEquippedJutsus(this.equippedJutsus);
            if ((this.mask & NinjaSyncFields.SELF_SELECTED_JUTSU_SLOT) != 0) target.setSelectedJutsuSlot(this.selectedJutsuSlot);
            if ((this.mask & NinjaSyncFields.SELF_SUMMONING_CONTRACT) != 0) target.setRawSummoningContract(this.summoningContract);
            if ((this.mask & NinjaSyncFields.SELF_BOSSES_DEFEATED) != 0) target.setRawBossesDefeated(this.bossesDefeated);
            if ((this.mask & NinjaSyncFields.SELF_S_RANK_MISSIONS) != 0) target.setRawSRankMissionsCompleted(this.sRankMissionsCompleted);
            if ((this.mask & NinjaSyncFields.SELF_CHAKRA_NATURE) != 0) target.setRawChakraNature(this.chakraNature);
            if ((this.mask & NinjaSyncFields.SELF_NATURE_DISCOVERED) != 0) target.setChakraNatureDiscovered(this.chakraNatureDiscovered);
        });
    }

    private static void writeNullableIdentifier(FriendlyByteBuf buf, @Nullable Identifier id) {
        buf.writeBoolean(id != null);
        if (id != null) {
            buf.writeIdentifier(id);
        }
    }

    @Nullable
    private static Identifier readNullableIdentifier(FriendlyByteBuf buf) {
        return buf.readBoolean() ? buf.readIdentifier() : null;
    }

    private static void writeBoundedUtf(FriendlyByteBuf buf, @Nullable String value, int maxLen) {
        String safe = value != null ? value : "";
        if (safe.length() > maxLen) {
            safe = safe.substring(0, maxLen);
        }
        buf.writeUtf(safe, maxLen);
    }

    private static float readFiniteFloat(FriendlyByteBuf buf, String fieldName) {
        float val = buf.readFloat();
        if (!Float.isFinite(val)) {
            throw new DecoderException("Non-finite float value for " + fieldName);
        }
        return val;
    }
}
