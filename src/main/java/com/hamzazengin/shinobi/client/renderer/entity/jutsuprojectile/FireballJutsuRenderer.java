package com.hamzazengin.shinobi.client.renderer.entity.jutsuprojectile;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.hamzazengin.shinobi.ShinobiMod;
import com.hamzazengin.shinobi.client.model.jutsu.JutsuObjMesh;
import com.hamzazengin.shinobi.client.util.RenderMathUtil;
import com.hamzazengin.shinobi.entity.jutsuprojectile.FireballJutsuEntity;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;

/**
 * Renders Great Fireball and Phoenix Flower mini fireball entities using {@code fireball_core.obj}
 * at full brightness with a counter-rotating 1.18x emissive halo layer.
 */
public class FireballJutsuRenderer extends EntityRenderer<FireballJutsuEntity, FireballJutsuRenderer.FireballRenderState> {

    public static final Identifier FIREBALL_TEX =
            Identifier.fromNamespaceAndPath(ShinobiMod.MOD_ID, "textures/entity/jutsu/projectiles/fireball_obj.png");
    private static final Identifier FIREBALL_OBJ =
            Identifier.fromNamespaceAndPath(ShinobiMod.MOD_ID, "models/entity/jutsu/fireball_core.obj");

    private static final RenderType CORE_RENDER_TYPE = RenderTypes.entityTranslucent(FIREBALL_TEX);
    private static final RenderType HALO_RENDER_TYPE = RenderTypes.eyes(FIREBALL_TEX);

    private static final float STANDARD_BASE_SCALE = 1.65F;
    private static final float MINI_BASE_SCALE = 0.525F;
    private static final float BASE_ALPHA = 0.92F;
    private static final float MIN_IMPACT_ALPHA = 0.15F;

    public static class FireballRenderState extends EntityRenderState {
        public float scale = STANDARD_BASE_SCALE;
        public float alpha = BASE_ALPHA;
        public boolean isMini;
    }

    public FireballJutsuRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public FireballRenderState createRenderState() {
        return new FireballRenderState();
    }

    @Override
    protected int getBlockLightLevel(FireballJutsuEntity entity, BlockPos pos) {
        return 15;
    }

    @Override
    public void extractRenderState(FireballJutsuEntity entity, FireballRenderState state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        boolean mini = entity.isPhoenixMini();
        state.isMini = mini;

        float baseScale = mini ? MINI_BASE_SCALE : STANDARD_BASE_SCALE;
        float growthProgress = Mth.clamp((entity.time + partialTicks) / FireballJutsuEntity.GROW_TIME, 0.0F, 1.0F);
        float scale = baseScale * (FireballJutsuEntity.INITIAL_SCALE + FireballJutsuEntity.GROW_SCALE * growthProgress);
        float alpha = BASE_ALPHA;

        if (entity.isImpacted()) {
            float impactAge = Math.max(0.0F, entity.getImpactTicks() + partialTicks);
            float impactProgress = Mth.clamp(impactAge / 10.0F, 0.0F, 1.0F);
            scale *= (1.0F + impactProgress * 0.55F);
            alpha = Math.max(MIN_IMPACT_ALPHA, Mth.lerp(impactProgress, BASE_ALPHA, MIN_IMPACT_ALPHA));
        }

        state.scale = scale;
        state.alpha = alpha;
    }

    @Override
    public void submit(FireballRenderState state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector,
                       CameraRenderState cameraRenderState) {
        JutsuObjMesh mesh = JutsuObjMesh.getOrLoad(FIREBALL_OBJ);
        float age = state.ageInTicks;
        float scale = state.scale;
        float alpha = state.alpha;

        poseStack.pushPose();
        try {
            poseStack.translate(0.0D, scale * 0.35D, 0.0D);

            // Inner glowing fireball core
            poseStack.pushPose();
            poseStack.scale(scale, scale, scale);
            poseStack.rotateDegrees(Axis.YP, age * 12.0F);
            poseStack.rotateDegrees(Axis.XP, age * 7.5F);
            submitNodeCollector.submitCustomGeometry(poseStack, CORE_RENDER_TYPE, (pose, consumer) ->
                    mesh.render(pose, consumer, RenderMathUtil.FULL_BRIGHT, OverlayTexture.NO_OVERLAY,
                            1.0F, 1.0F, 1.0F, alpha));
            poseStack.popPose();

            // Counter-rotating 1.18x emissive halo
            poseStack.pushPose();
            float haloScale = scale * 1.18F;
            poseStack.scale(haloScale, haloScale, haloScale);
            poseStack.rotateDegrees(Axis.YP, -age * 16.0F);
            poseStack.rotateDegrees(Axis.ZP, age * 10.0F);
            float haloAlpha = Math.max(0.10F, alpha * 0.52F);
            submitNodeCollector.submitCustomGeometry(poseStack, HALO_RENDER_TYPE, (pose, consumer) ->
                    mesh.render(pose, consumer, RenderMathUtil.FULL_BRIGHT, OverlayTexture.NO_OVERLAY,
                            1.0F, 0.55F, 0.15F, haloAlpha));
            poseStack.popPose();
        } finally {
            poseStack.popPose();
        }
        super.submit(state, poseStack, submitNodeCollector, cameraRenderState);
    }
}
