package com.hamzazengin.shinobi.util;

import net.minecraft.world.level.block.state.properties.AttachFace;

import javax.annotation.Nullable;

/**
 * Compact bidirectional conversion between {@link AttachFace} and {@code byte}
 * for entity data serialization.
 */
public class StateUtils {

    public static byte faceToByte(@Nullable AttachFace face) {
        if (face == null) {
            return 0;
        }
        return switch (face) {
            case WALL -> 1;
            case CEILING -> 2;
            case FLOOR -> 0;
        };
    }

    public static AttachFace byteToFace(byte face) {
        return switch (face) {
            case 1 -> AttachFace.WALL;
            case 2 -> AttachFace.CEILING;
            default -> AttachFace.FLOOR;
        };
    }
}
