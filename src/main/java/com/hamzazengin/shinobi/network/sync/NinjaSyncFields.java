package com.hamzazengin.shinobi.network.sync;

/**
 * Bitmask field definitions for 2-channel {@code NinjaData} synchronization:
 * <ul>
 *   <li><b>Self Channel ({@code long} bits {@code 0..32}):</b> Private player state sent exclusively to the owning player.</li>
 *   <li><b>Public Channel ({@code byte} bits {@code 0..4}):</b> Minimal visual state sent to players tracking the entity.</li>
 * </ul>
 */
public final class NinjaSyncFields {

    private NinjaSyncFields() {}

    // --- Self-Only 33-Bit Mask (Bits 0..32) ---
    public static final long SELF_CHAKRA               = 1L << 0;
    public static final long SELF_STAMINA              = 1L << 1;
    public static final long SELF_MAX_CHAKRA           = 1L << 2;
    public static final long SELF_MAX_STAMINA          = 1L << 3;
    public static final long SELF_CLAN                 = 1L << 4;
    public static final long SELF_CLAN_LOCKED          = 1L << 5;
    public static final long SELF_RANK                 = 1L << 6;
    public static final long SELF_CHAKRA_EXP           = 1L << 7;
    public static final long SELF_STAMINA_EXP          = 1L << 8;
    public static final long SELF_ENEMIES_DEFEATED     = 1L << 9;
    public static final long SELF_ROGUE_DEFEATED       = 1L << 10;
    public static final long SELF_AKATSUKI_DEFEATED    = 1L << 11;
    public static final long SELF_JUTSUS_CAST          = 1L << 12;
    public static final long SELF_UNLOCKED_JUTSUS      = 1L << 13;
    public static final long SELF_JUTSU_MASTERY        = 1L << 14;
    public static final long SELF_ACTIVE_MISSION_ID    = 1L << 15;
    public static final long SELF_MISSION_PROGRESS     = 1L << 16;
    public static final long SELF_COMPLETED_MISSIONS   = 1L << 17;
    public static final long SELF_MISSION_STATUS       = 1L << 18;
    public static final long SELF_CURRENTLY_CHANNELED  = 1L << 19;
    public static final long SELF_TICKS_CHANNELED      = 1L << 20;
    public static final long SELF_TOGGLE_ABILITY_DATA  = 1L << 21;
    public static final long SELF_ACTIVE_HAND_JUTSU    = 1L << 22;
    public static final long SELF_ACTIVE_HAND_TICKS    = 1L << 23;
    public static final long SELF_ACTIVE_JUTSUS_FLAG   = 1L << 24;
    public static final long SELF_KAGE_HAT_EQUIPPED    = 1L << 25;
    public static final long SELF_EQUIPPED_JUTSUS      = 1L << 26;
    public static final long SELF_SELECTED_JUTSU_SLOT  = 1L << 27;
    public static final long SELF_SUMMONING_CONTRACT   = 1L << 28;
    public static final long SELF_BOSSES_DEFEATED      = 1L << 29;
    public static final long SELF_S_RANK_MISSIONS      = 1L << 30;
    public static final long SELF_CHAKRA_NATURE        = 1L << 31;
    public static final long SELF_NATURE_DISCOVERED    = 1L << 32;

    public static final int SELF_FIELD_COUNT = 33;
    public static final long ALL_SELF_MASK = (1L << SELF_FIELD_COUNT) - 1L;

    // --- Public / Tracking 5-Bit Visual Mask (Bits 0..4) ---
    public static final byte PUBLIC_TOGGLE_ABILITY_DATA = (byte) (1 << 0);
    public static final byte PUBLIC_ACTIVE_HAND_JUTSU   = (byte) (1 << 1);
    public static final byte PUBLIC_ACTIVE_JUTSUS_FLAG  = (byte) (1 << 2);
    public static final byte PUBLIC_SHARINGAN_STAGE     = (byte) (1 << 3);
    public static final byte PUBLIC_SAGE_STAGE          = (byte) (1 << 4);

    public static final byte ALL_PUBLIC_MASK = (byte) 0x1F;
}
