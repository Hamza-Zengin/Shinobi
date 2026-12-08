package com.hamzazengin.shinobi.network;

import com.hamzazengin.shinobi.ShinobiMod;
import com.hamzazengin.shinobi.abilities.jutsus.SharinganAbility.SharinganStage;
import com.hamzazengin.shinobi.capabilities.INinjaData;
import com.hamzazengin.shinobi.capabilities.NinjaData;
import com.hamzazengin.shinobi.capabilities.SageModeHelper;
import com.hamzazengin.shinobi.capabilities.toggleabilitydata.ToggleAbilityData;
import com.hamzazengin.shinobi.client.util.RenderMathUtil;
import com.hamzazengin.shinobi.network.s2c.ClientNinjaDataSyncPacket;
import com.hamzazengin.shinobi.network.s2c.ClientNinjaPublicSyncPacket;
import com.hamzazengin.shinobi.network.s2c.ClientPlayerVelocityPacket;
import com.hamzazengin.shinobi.network.sync.NinjaDataSyncManager;
import com.hamzazengin.shinobi.network.sync.NinjaSyncFields;
import com.hamzazengin.shinobi.util.ColorUtil;
import io.netty.buffer.Unpooled;
import io.netty.handler.codec.DecoderException;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.Identifier;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * End-to-end unit tests for the native NeoForge 26.3 2-channel dirty-bitmask synchronization engine,
 * multiplayer privacy boundaries, tiered throttling, lifecycle ghost-flag reconciliation,
 * velocity packet codecs, and clean-room math/color utilities.
 */
public class NinjaDataSyncAndPacketTest {

    @Test
    @DisplayName("ClientNinjaDataSyncPacket full 33-bit snapshot round-trips all fields without marking client dirty")
    void testFullSelfSyncRoundTrip() {
        NinjaData serverData = new NinjaData(true);
        serverData.forceSetClan(Identifier.fromNamespaceAndPath(ShinobiMod.MOD_ID, "uchiha"));
        serverData.setRank("ANBU");
        serverData.setBaseMaxChakra(450.0f);
        serverData.setBaseMaxStamina(320.0f);
        serverData.setChakra(312.5f);
        serverData.setStamina(210.25f);
        serverData.setChakraExp(44.5f);
        serverData.setStaminaExp(29.0f);
        serverData.setEnemiesDefeated(140);
        serverData.setRogueNinjasDefeated(33);
        serverData.setAkatsukiNinjasDefeated(7);
        serverData.setJutsusCastCount(512);
        serverData.setUnlockedJutsusString("shinobi:fireball,shinobi:sharingan");
        serverData.setEquippedJutsusString("shinobi:fireball;shinobi:sharingan;;;;;;");
        serverData.setSelectedJutsuSlot(1);
        serverData.setActiveMissionId("anbu_hunt");
        serverData.setRawMissionProgress(4);
        serverData.setCompletedMissionsCount(22);
        serverData.setMissionStatus("IN_PROGRESS");
        serverData.setRawCurrentlyChanneled(Identifier.fromNamespaceAndPath(ShinobiMod.MOD_ID, "fireball"));
        serverData.setRawTicksChanneled(14);
        serverData.getToggleAbilityData().addAbility(Identifier.fromNamespaceAndPath(ShinobiMod.MOD_ID, "sharingan"));
        serverData.setActiveHandJutsu("chidori", 65);
        serverData.setActiveJutsusFlag(INinjaData.JUTSU_FLAG_SHARINGAN | INinjaData.JUTSU_FLAG_WATER_WALK);
        serverData.setKageHatEquipped(true);
        serverData.setSummoningContract("toad");
        serverData.setBossesDefeated(5);
        serverData.setSRankMissionsCompleted(3);
        serverData.setChakraNature("LIGHTNING");
        serverData.setChakraNatureDiscovered(true);
        serverData.setMastery(Identifier.fromNamespaceAndPath(ShinobiMod.MOD_ID, "sharingan"), 5000);

        ClientNinjaDataSyncPacket outgoing =
                ClientNinjaDataSyncPacket.fromNinjaData(serverData, NinjaSyncFields.ALL_SELF_MASK);

        FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.buffer());
        ClientNinjaDataSyncPacket.STREAM_CODEC.encode(buf, outgoing);
        ClientNinjaDataSyncPacket decoded = ClientNinjaDataSyncPacket.STREAM_CODEC.decode(buf);
        assertEquals(0, buf.readableBytes(), "Expected stream to be completely consumed");

        NinjaData clientData = new NinjaData(false);
        decoded.applyTo(clientData);

        assertEquals(0L, clientData.getDirtySelfMask(), "Applying incoming sync on client must not set dirty bits");
        assertEquals(0, clientData.getDirtyPublicMask());
        assertEquals(Identifier.fromNamespaceAndPath(ShinobiMod.MOD_ID, "uchiha"), clientData.getClan());
        assertTrue(clientData.isClanLocked());
        assertEquals("ANBU", clientData.getRank());
        assertEquals(450.0f, clientData.getBaseMaxChakra(), 0.001f);
        assertEquals(320.0f, clientData.getBaseMaxStamina(), 0.001f);
        assertEquals(312.5f, clientData.getChakra(), 0.001f);
        assertEquals(210.25f, clientData.getStamina(), 0.001f);
        assertEquals(44.5f, clientData.getChakraExp(), 0.001f);
        assertEquals(29.0f, clientData.getStaminaExp(), 0.001f);
        assertEquals(140, clientData.getEnemiesDefeated());
        assertEquals(33, clientData.getRogueNinjasDefeated());
        assertEquals(7, clientData.getAkatsukiNinjasDefeated());
        assertEquals(512, clientData.getJutsusCastCount());
        assertEquals("shinobi:fireball,shinobi:sharingan", clientData.getUnlockedJutsusString());
        assertEquals("shinobi:fireball;shinobi:sharingan;;;;;;", clientData.getEquippedJutsusString());
        assertEquals(1, clientData.getSelectedJutsuSlot());
        assertEquals("anbu_hunt", clientData.getActiveMissionId());
        assertEquals(4, clientData.getMissionProgress());
        assertEquals(22, clientData.getCompletedMissionsCount());
        assertEquals("IN_PROGRESS", clientData.getMissionStatus());
        assertEquals(Identifier.fromNamespaceAndPath(ShinobiMod.MOD_ID, "fireball"), clientData.getCurrentlyChanneledAbility());
        assertEquals(14, clientData.getCurrentlyChanneledTicks());
        assertTrue(clientData.getToggleAbilityData().hasToggleAbility(Identifier.fromNamespaceAndPath(ShinobiMod.MOD_ID, "sharingan")));
        assertEquals("chidori", clientData.getActiveHandJutsu());
        assertEquals(65, clientData.getActiveHandJutsuTicks());
        assertTrue(clientData.isSharinganActive());
        assertTrue(clientData.isWaterWalkActive());
        assertTrue(clientData.isKageHatEquipped());
        assertEquals("toad", clientData.getSummoningContract());
        assertEquals(5, clientData.getBossesDefeated());
        assertEquals(3, clientData.getSRankMissionsCompleted());
        assertEquals("LIGHTNING", clientData.getChakraNature());
        assertTrue(clientData.isChakraNatureDiscovered());
        assertEquals(5000, clientData.getMastery(Identifier.fromNamespaceAndPath(ShinobiMod.MOD_ID, "sharingan")));
        assertEquals(SharinganStage.MANGEKYOU, clientData.getSyncedSharinganStage());
    }

    @Test
    @DisplayName("Delta self sync encodes only changed bits and preserves unrelated client fields")
    void testDeltaSelfSyncCompactnessAndIsolation() {
        NinjaData serverData = new NinjaData(true);
        assertEquals(0L, serverData.getDirtySelfMask(), "Fresh NinjaData must start with zero dirty mask");

        serverData.setChakra(77.5f);
        assertEquals(NinjaSyncFields.SELF_CHAKRA, serverData.getDirtySelfMask());

        ClientNinjaDataSyncPacket deltaPkt =
                ClientNinjaDataSyncPacket.fromNinjaData(serverData, serverData.getDirtySelfMask());
        FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.buffer());
        ClientNinjaDataSyncPacket.STREAM_CODEC.encode(buf, deltaPkt);

        // 8-byte mask + 4-byte float = 12 bytes exact wire payload!
        assertEquals(12, buf.readableBytes(), "Single float delta packet must be exactly 12 bytes");

        NinjaData clientData = new NinjaData(false);
        clientData.runSyncApply(() -> clientData.setRawRank("KAGE"));

        ClientNinjaDataSyncPacket.STREAM_CODEC.decode(buf).applyTo(clientData);
        assertEquals(77.5f, clientData.getChakra(), 0.001f);
        assertEquals("KAGE", clientData.getRank(), "Unselected fields must remain untouched on delta apply");
    }

    @Test
    @DisplayName("ClientNinjaPublicSyncPacket syncs visual layers and derived eye stages while leaking zero private stats")
    void testMultiplayerPublicSyncPrivacyBoundary() {
        NinjaData casterServerData = new NinjaData(true);
        casterServerData.forceSetClan(Identifier.fromNamespaceAndPath(ShinobiMod.MOD_ID, "uchiha"));
        casterServerData.setRank("KAGE");
        casterServerData.setBaseMaxChakra(950.0f);
        casterServerData.setChakra(812.0f);
        casterServerData.setUnlockedJutsusString("shinobi:kirin,shinobi:amaterasu");
        casterServerData.setEquippedJutsusString("shinobi:kirin;shinobi:amaterasu;;;;;;");

        Identifier sharinganId = Identifier.fromNamespaceAndPath(ShinobiMod.MOD_ID, "sharingan");
        Identifier susanooId = Identifier.fromNamespaceAndPath(ShinobiMod.MOD_ID, "susanoo_ribcage");

        // Direct in-place collection mutations must mark both self and public bits!
        casterServerData.getJutsuMasteryMap().put(sharinganId, SharinganStage.MANGEKYOU.getMinMastery() + 123);
        casterServerData.getJutsuMasteryMap().put(SageModeHelper.SAGE_MODE_ID, SageModeHelper.STAGE_3_MASTERY_THRESHOLD + 45);
        casterServerData.getToggleAbilityData().getAbilitiesHashSet().add(susanooId);
        casterServerData.setActiveHandJutsu("rasengan", 80);
        casterServerData.setActiveJutsusFlag(INinjaData.JUTSU_FLAG_SHARINGAN | INinjaData.JUTSU_FLAG_SAGE_MODE);

        assertEquals(NinjaSyncFields.ALL_PUBLIC_MASK, casterServerData.getDirtyPublicMask(),
                "Expected all 5 public visual bits to be marked dirty");

        ClientNinjaPublicSyncPacket publicPkt =
                ClientNinjaPublicSyncPacket.fromNinjaData(42, casterServerData, NinjaSyncFields.ALL_PUBLIC_MASK);

        FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.buffer());
        ClientNinjaPublicSyncPacket.STREAM_CODEC.encode(buf, publicPkt);
        ClientNinjaPublicSyncPacket decoded = ClientNinjaPublicSyncPacket.STREAM_CODEC.decode(buf);
        assertEquals(42, decoded.entityId());

        // Remote observer client representation of player #42
        NinjaData remotePeerView = new NinjaData(false);
        decoded.applyTo(remotePeerView);

        // Visual state IS synced for accurate rendering:
        assertTrue(remotePeerView.getToggleAbilityData().hasToggleAbility(susanooId));
        assertEquals("rasengan", remotePeerView.getActiveHandJutsu());
        assertTrue(remotePeerView.isSharinganActive());
        assertTrue(remotePeerView.isSageModeActive());
        assertEquals(SharinganStage.MANGEKYOU, remotePeerView.getSyncedSharinganStage());
        assertEquals(3, remotePeerView.getSyncedSageStage());

        // Private state is NEVER leaked to tracking peers:
        assertEquals(0.0f, remotePeerView.getChakra(), 0.001f);
        assertEquals(0.0f, remotePeerView.getBaseMaxChakra(), 0.001f);
        assertNull(remotePeerView.getClan());
        assertEquals("ACADEMY_STUDENT", remotePeerView.getRank());
        assertEquals("", remotePeerView.getUnlockedJutsusString());
        assertEquals(";;;;;;;", remotePeerView.getEquippedJutsusString());
        assertTrue(remotePeerView.getJutsuMasteryMap().isEmpty(),
                "Raw jutsuMastery points must never be present on remote peer client data");
    }

    @Test
    @DisplayName("Tiered throttling defers minor ticks, retains deferred bits, and bypasses on 0/max/>=5.0 jumps")
    void testTieredThrottlingAndCriticalBypass() {
        NinjaData data = new NinjaData(true);
        // Simulate baseline full sync at tick 100
        data.recordSelfSyncSent(NinjaSyncFields.ALL_SELF_MASK, 100L);
        data.clearAllDirty();

        // 1) Minor chakra drain (-0.5f) + sprint staminaExp (+0.03f) + rank change at tick 101 (elapsed = 1)
        data.setChakra(99.5f);
        data.setStaminaExp(0.03f);
        data.setRank("GENIN");

        long mask101 = NinjaDataSyncManager.computeEligibleSelfMask(data, 101L);
        assertEquals(NinjaSyncFields.SELF_RANK, mask101,
                "At tick+1, immediate state (rank) flushes while 2t chakra and 10t staminaExp wait");
        data.recordSelfSyncSent(mask101, 101L);
        data.clearSelfDirtyBits(mask101);

        // Deferred bits must still be dirty even with zero new mutations at tick 102!
        long mask102 = NinjaDataSyncManager.computeEligibleSelfMask(data, 102L);
        assertEquals(NinjaSyncFields.SELF_CHAKRA, mask102,
                "At tick+2, deferred chakra becomes eligible while 10t staminaExp still waits");
        data.recordSelfSyncSent(mask102, 102L);
        data.clearSelfDirtyBits(mask102);

        // 2) Critical threshold bypass (>= 5.0f jutsu cast) at tick 103 (elapsed = 1 since tick 102!)
        data.setChakra(70.0f);
        long mask103 = NinjaDataSyncManager.computeEligibleSelfMask(data, 103L);
        assertEquals(NinjaSyncFields.SELF_CHAKRA, mask103,
                "Abrupt >= 5.0f chakra expenditure must bypass 2-tick throttle immediately");
        data.recordSelfSyncSent(mask103, 103L);
        data.clearSelfDirtyBits(mask103);

        // 3) Critical boundary bypass (hitting 0 chakra) at tick 104 (elapsed = 1, delta = 1.0f < 5.0f)
        data.setChakra(1.0f);
        data.recordSelfSyncSent(NinjaSyncFields.SELF_CHAKRA, 104L);
        data.clearSelfDirtyBits(NinjaSyncFields.SELF_CHAKRA);
        data.setChakra(0.0f);
        long mask105 = NinjaDataSyncManager.computeEligibleSelfMask(data, 105L);
        assertEquals(NinjaSyncFields.SELF_CHAKRA, mask105,
                "Reaching 0 chakra must bypass 2-tick throttle immediately");
        data.recordSelfSyncSent(mask105, 105L);
        data.clearSelfDirtyBits(mask105);

        // 4) At tick 110 (elapsed = 10 since tick 100), deferred staminaExp flushes!
        long mask110 = NinjaDataSyncManager.computeEligibleSelfMask(data, 110L);
        assertEquals(NinjaSyncFields.SELF_STAMINA_EXP, mask110);
    }

    @Test
    @DisplayName("Lifecycle edge cases: death clears all ghost flags, dimension clone preserves toggles, login reconciles flags")
    void testDeathCloneAndLoginGhostFlagReconciliation() {
        Identifier sharinganId = Identifier.fromNamespaceAndPath(ShinobiMod.MOD_ID, "sharingan");

        // 1) Death penalty must wipe ALL activeJutsusFlag bits (Sharingan, WaterWalk, SageMode, EightGates)
        NinjaData dying = new NinjaData(true);
        dying.getToggleAbilityData().addAbility(sharinganId);
        dying.setActiveJutsusFlag(INinjaData.JUTSU_FLAG_SHARINGAN
                | INinjaData.JUTSU_FLAG_WATER_WALK
                | INinjaData.JUTSU_FLAG_SAGE_MODE);
        dying.setActiveHandJutsu("chidori", 40);
        dying.setRawCurrentlyChanneled(Identifier.fromNamespaceAndPath(ShinobiMod.MOD_ID, "fireball"));
        dying.setRawTicksChanneled(10);

        NinjaData respawned = new NinjaData(true);
        respawned.setActiveJutsusFlag(dying.getActiveJutsusFlag()); // simulated copyOnDeath NBT
        NinjaData.applyDeathPenalty(dying, respawned, false);

        assertEquals(0, respawned.getActiveJutsusFlag(), "Respawned player must have zero ghost activeJutsusFlag bits");
        assertTrue(respawned.getToggleAbilityData().getAbilitiesHashSet().isEmpty());
        assertEquals("", respawned.getActiveHandJutsu());
        assertNull(respawned.getCurrentlyChanneledAbility());

        // 2) Non-death dimension clone (End exit portal) preserves ToggleAbilityData
        ToggleAbilityData activeToggles = new ToggleAbilityData();
        activeToggles.addAbility(sharinganId);
        activeToggles.incrementAbilityTicks(sharinganId);

        ToggleAbilityData clonedToggles = new ToggleAbilityData();
        clonedToggles.copyFrom(activeToggles);
        assertTrue(clonedToggles.hasToggleAbility(sharinganId));
        assertEquals(1, clonedToggles.getActiveTicks(sharinganId));

        // 3) Login reconciliation clears unbacked persisted activeJutsusFlag bits
        NinjaData freshlyLoaded = new NinjaData(true);
        freshlyLoaded.setActiveJutsusFlag(INinjaData.JUTSU_FLAG_SHARINGAN | INinjaData.JUTSU_FLAG_BYAKUGAN);
        NinjaDataSyncManager.reconcileTransientStateOnLogin(null, freshlyLoaded);
        assertEquals(0, freshlyLoaded.getActiveJutsusFlag(),
                "Persisted activeJutsusFlag without backing ToggleAbilityData must be cleared on login");
    }

    @Test
    @DisplayName("ClientPlayerVelocityPacket round-trips, clamps extreme magnitudes, and rejects NaN/Infinity")
    void testClientPlayerVelocityPacketCodecAndValidation() {
        ClientPlayerVelocityPacket pkt = new ClientPlayerVelocityPacket(2.4D, 0.22D, -25.0D, true);
        assertEquals(-ClientPlayerVelocityPacket.MAX_VELOCITY_COMPONENT, pkt.vz(), 0.0001D);

        FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.buffer());
        ClientPlayerVelocityPacket.STREAM_CODEC.encode(buf, pkt);
        ClientPlayerVelocityPacket decoded = ClientPlayerVelocityPacket.STREAM_CODEC.decode(buf);

        assertEquals(2.4D, decoded.vx(), 0.0001D);
        assertEquals(0.22D, decoded.vy(), 0.0001D);
        assertEquals(-ClientPlayerVelocityPacket.MAX_VELOCITY_COMPONENT, decoded.vz(), 0.0001D);
        assertTrue(decoded.ignoreGround());

        FriendlyByteBuf nanBuf = new FriendlyByteBuf(Unpooled.buffer());
        nanBuf.writeDouble(Double.NaN);
        nanBuf.writeDouble(0.0D);
        nanBuf.writeDouble(0.0D);
        nanBuf.writeBoolean(true);
        assertThrows(DecoderException.class, () -> ClientPlayerVelocityPacket.STREAM_CODEC.decode(nanBuf));
    }

    @Test
    @DisplayName("Invalid bitmasks in sync packets throw DecoderException")
    void testInvalidBitmaskRejected() {
        FriendlyByteBuf badSelfBuf = new FriendlyByteBuf(Unpooled.buffer());
        badSelfBuf.writeLong(1L << 40);
        assertThrows(DecoderException.class, () -> ClientNinjaDataSyncPacket.STREAM_CODEC.decode(badSelfBuf));

        FriendlyByteBuf badPubBuf = new FriendlyByteBuf(Unpooled.buffer());
        badPubBuf.writeVarInt(1);
        badPubBuf.writeByte(0x40);
        assertThrows(DecoderException.class, () -> ClientNinjaPublicSyncPacket.STREAM_CODEC.decode(badPubBuf));
    }

    @Test
    @DisplayName("Clean-room ColorUtil and RenderMathUtil match expected rendering contracts")
    void testCleanRoomColorAndRenderMathUtils() {
        assertEquals(0xFFFFFFFF, ColorUtil.argb(1.0F, 1.0F, 1.0F, 1.0F));
        assertEquals(0x00000000, ColorUtil.argb(-0.5F, Float.NaN, 0.0F, 0.0F));
        assertEquals(0x80FF0080, ColorUtil.argb(128 / 255.0F, 1.5F, 0.0F, 128 / 255.0F));

        assertEquals(1.0F, RenderMathUtil.fadeOut(0.50F, 0.80F), 0.0001F);
        assertEquals(0.5F, RenderMathUtil.fadeOut(0.90F, 0.80F), 0.0001F);
        assertEquals(0.0F, RenderMathUtil.fadeOut(1.00F, 0.80F), 0.0001F);

        int darkLight = 0;
        int clamped = RenderMathUtil.clampMinLight(darkLight, RenderMathUtil.MIN_AMBIENT_LIGHT);
        assertEquals(RenderMathUtil.MIN_AMBIENT_LIGHT, clamped);
        assertEquals(RenderMathUtil.FULL_BRIGHT,
                RenderMathUtil.clampMinLight(RenderMathUtil.FULL_BRIGHT, RenderMathUtil.MIN_AMBIENT_LIGHT));
    }
}
