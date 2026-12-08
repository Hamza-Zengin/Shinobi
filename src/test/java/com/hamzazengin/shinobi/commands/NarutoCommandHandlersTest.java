package com.hamzazengin.shinobi.commands;

import com.hamzazengin.shinobi.ShinobiMod;
import com.hamzazengin.shinobi.clans.Clan;
import com.hamzazengin.shinobi.clans.NarutoClans;
import net.minecraft.SharedConstants;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.Bootstrap;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for input validation helpers in {@link NarutoCommandHandlers}.
 */
public class NarutoCommandHandlersTest {

    private static final Identifier TEMP_TEST_CLAN_ID =
            Identifier.fromNamespaceAndPath(ShinobiMod.MOD_ID, "unit_test_clan");

    @BeforeAll
    static void bootstrapRegistries() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    @AfterEach
    void cleanupTestClan() {
        NarutoClans.CLAN_MAP.remove(TEMP_TEST_CLAN_ID);
    }

    @Test
    @DisplayName("tryParseModId accepts valid lowercase identifiers and rejects invalid inputs")
    public void testTryParseModId() {
        Identifier valid = NarutoCommandHandlers.tryParseModId("uchiha");
        assertNotNull(valid);
        assertEquals(ShinobiMod.MOD_ID, valid.getNamespace());
        assertEquals("uchiha", valid.getPath());

        assertNotNull(NarutoCommandHandlers.tryParseModId("eight_gates"));
        assertNotNull(NarutoCommandHandlers.tryParseModId("shadow_clone"));

        // Invalid identifiers must return null instead of throwing
        assertNull(NarutoCommandHandlers.tryParseModId(null));
        assertNull(NarutoCommandHandlers.tryParseModId(""));
        assertNull(NarutoCommandHandlers.tryParseModId("   "));
        assertNull(NarutoCommandHandlers.tryParseModId(".."));
        assertNull(NarutoCommandHandlers.tryParseModId("../uchiha"));
        assertNull(NarutoCommandHandlers.tryParseModId("foo..bar"));
        assertNull(NarutoCommandHandlers.tryParseModId("Uchiha"));
        assertNull(NarutoCommandHandlers.tryParseModId("FIREBALL"));
        assertNull(NarutoCommandHandlers.tryParseModId("Shadow_Clone"));
        assertNull(NarutoCommandHandlers.tryParseModId("uchiha clan"));
        assertNull(NarutoCommandHandlers.tryParseModId(" fireball"));
        assertNull(NarutoCommandHandlers.tryParseModId("fire:ball"));
    }

    @Test
    @DisplayName("setClan validation helper rejects null and unknown clans while accepting registered clans")
    public void testClanValidationHelper() {
        assertFalse(NarutoCommandHandlers.isValidClan(null));
        assertFalse(NarutoCommandHandlers.isValidClan(
                NarutoCommandHandlers.tryParseModId("nonexistent_clan")));
        assertFalse(NarutoCommandHandlers.isValidClan(
                Identifier.fromNamespaceAndPath(ShinobiMod.MOD_ID, "unknown_clan_xyz")));

        NarutoClans.CLAN_MAP.put(TEMP_TEST_CLAN_ID,
                new Clan(Component.literal("Test Clan"), Component.literal("Test Description")));
        assertTrue(NarutoCommandHandlers.isValidClan(TEMP_TEST_CLAN_ID));
    }

    @Test
    @DisplayName("lockJutsu validation helper rejects null and unregistered jutsus")
    public void testJutsuValidationHelper() {
        assertFalse(NarutoCommandHandlers.isValidJutsu(null));
        assertFalse(NarutoCommandHandlers.isValidJutsu(
                NarutoCommandHandlers.tryParseModId("unregistered_jutsu_xyz")));
        assertFalse(NarutoCommandHandlers.isValidJutsu(
                Identifier.fromNamespaceAndPath(ShinobiMod.MOD_ID, "does_not_exist")));
    }

    @Test
    @DisplayName("resolveJutsuId defaults omitted or minecraft namespace to shinobi and preserves explicit namespaces")
    public void testResolveJutsuIdDefaultsToShinobiNamespace() {
        Identifier expected = Identifier.fromNamespaceAndPath(ShinobiMod.MOD_ID, "shinra_tensei");
        assertEquals(expected, NarutoCommandHandlers.resolveJutsuId("shinra_tensei"));
        assertEquals(expected, NarutoCommandHandlers.resolveJutsuId("shinobi:shinra_tensei"));
        assertEquals(expected, NarutoCommandHandlers.resolveJutsuId(Identifier.withDefaultNamespace("shinra_tensei")));
        assertEquals(expected, NarutoCommandHandlers.resolveJutsuId(expected));

        assertNull(NarutoCommandHandlers.resolveJutsuId((String) null));
        assertNull(NarutoCommandHandlers.resolveJutsuId((Identifier) null));
        assertNull(NarutoCommandHandlers.resolveJutsuId("   "));
        assertNull(NarutoCommandHandlers.resolveJutsuId("../shinra_tensei"));
        assertNull(NarutoCommandHandlers.resolveJutsuId("INVALID_UPPER"));
    }

    @Test
    @DisplayName("NinjaMasteryHelper clamps setMastery and addMastery to [0, MAX_MASTERY]")
    public void testMasteryCapClampAndOverflowProtection() {
        java.util.Map<Identifier, Integer> masteryMap = new java.util.HashMap<>();
        Identifier jutsuId = Identifier.fromNamespaceAndPath(ShinobiMod.MOD_ID, "shinra_tensei");

        com.hamzazengin.shinobi.capabilities.NinjaMasteryHelper.setMastery(masteryMap, jutsuId, 1_000_000_000);
        assertEquals(com.hamzazengin.shinobi.capabilities.NinjaMasteryHelper.MAX_MASTERY,
                com.hamzazengin.shinobi.capabilities.NinjaMasteryHelper.getMastery(masteryMap, jutsuId));

        com.hamzazengin.shinobi.capabilities.NinjaMasteryHelper.setMastery(masteryMap, jutsuId, -50);
        assertEquals(0, com.hamzazengin.shinobi.capabilities.NinjaMasteryHelper.getMastery(masteryMap, jutsuId));

        com.hamzazengin.shinobi.capabilities.NinjaMasteryHelper.setMastery(masteryMap, jutsuId, 9_500);
        com.hamzazengin.shinobi.capabilities.NinjaMasteryHelper.addMastery(masteryMap, jutsuId, Integer.MAX_VALUE);
        assertEquals(com.hamzazengin.shinobi.capabilities.NinjaMasteryHelper.MAX_MASTERY,
                com.hamzazengin.shinobi.capabilities.NinjaMasteryHelper.getMastery(masteryMap, jutsuId));
    }
}
