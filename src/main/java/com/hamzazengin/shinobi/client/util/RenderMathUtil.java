package com.hamzazengin.shinobi.client.util;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.Mth;

/**
 * Minimal clean-room client rendering math and lightmap helpers.
 */
public final class RenderMathUtil {

    public static final int FULL_BRIGHT = LightCoordsUtil.FULL_BRIGHT;
    public static final int MIN_AMBIENT_LIGHT = LightCoordsUtil.pack(12, 12);

    private RenderMathUtil() {}

    /**
     * Clamps both block and sky lightmap components to at least the components packed in {@code minLight}.
     */
    public static int clampMinLight(int lightCoords, int minLight) {
        return LightCoordsUtil.max(lightCoords, minLight);
    }

    /**
     * Returns {@code 1.0F} until {@code fadeStart}, then linearly fades to {@code 0.0F} as {@code progress} approaches {@code 1.0F}.
     */
    public static float fadeOut(float progress, float fadeStart) {
        if (Float.isNaN(progress) || progress <= fadeStart) {
            return 1.0F;
        }
        if (progress >= 1.0F || fadeStart >= 1.0F) {
            return 0.0F;
        }
        return Mth.clamp((1.0F - progress) / (1.0F - fadeStart), 0.0F, 1.0F);
    }

    /**
     * Applies uniform scaling along X, Y, and Z axes.
     */
    public static void scaleUniform(PoseStack poseStack, float scale) {
        poseStack.scale(scale, scale, scale);
    }

    /**
     * Applies standard Minecraft entity model coordinate inversion ({@code -scale, -scale, scale}).
     */
    public static void scaleEntityModel(PoseStack poseStack, float scale) {
        poseStack.scale(-scale, -scale, scale);
    }
}
