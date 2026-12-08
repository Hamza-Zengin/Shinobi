package com.hamzazengin.shinobi.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.hamzazengin.shinobi.ShinobiMod;
import com.hamzazengin.shinobi.entity.projectile.SenbonEntity;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.ArrowRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.ArrowRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;

/**
 * Renders thin metal senbon needles as four intersecting 90-degree fin quads with tapered tips.
 */
public class SenbonRenderer extends ArrowRenderer<SenbonEntity, ArrowRenderState> {

    public static final Identifier RES_ARROW =
            Identifier.fromNamespaceAndPath(ShinobiMod.MOD_ID, "textures/entity/projectiles/senbon.png");

    private static final float ARROW_UNIT_SCALE = 0.05625F;

    public SenbonRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public ArrowRenderState createRenderState() {
        return new ArrowRenderState();
    }

    @Override
    protected Identifier getTextureLocation(ArrowRenderState state) {
        return RES_ARROW;
    }

    @Override
    public void submit(ArrowRenderState state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector,
                       CameraRenderState cameraRenderState) {
        poseStack.pushPose();
        try {
            poseStack.rotateDegrees(Axis.YP, state.yRot - 90.0F);
            poseStack.rotateDegrees(Axis.ZP, state.xRot);
            poseStack.scale(0.5F, 0.5F, 0.5F);
            poseStack.scale(ARROW_UNIT_SCALE, ARROW_UNIT_SCALE, ARROW_UNIT_SCALE);
            poseStack.translate(-4.0F, 0.0F, 0.0F);

            int light = state.lightCoords;
            submitNodeCollector.submitCustomGeometry(poseStack, RenderTypes.entityCutout(RES_ARROW), (pose, consumer) -> {
                for (int i = 0; i < 4; i++) {
                    float angle = (float) (i * Math.PI * 0.5D);
                    float cos = (float) Math.cos(angle);
                    float sin = (float) Math.sin(angle);
                    emitNeedleFin(pose, consumer, cos, sin, light);
                }
            });
        } finally {
            poseStack.popPose();
        }
    }

    private static void emitNeedleFin(PoseStack.Pose pose, VertexConsumer consumer,
                                      float cos, float sin, int packedLight) {
        float halfThick = 1.0F;
        float ny = -sin;
        float nz = cos;

        // Shaft quad (-8..+6 along X)
        addVertex(pose, consumer, -8.0F, -halfThick * cos, -halfThick * sin, 0.0F, 0.0F, 0.0F, ny, nz, packedLight);
        addVertex(pose, consumer, 6.0F, -halfThick * cos, -halfThick * sin, 0.75F, 0.0F, 0.0F, ny, nz, packedLight);
        addVertex(pose, consumer, 6.0F, halfThick * cos, halfThick * sin, 0.75F, 0.15625F, 0.0F, ny, nz, packedLight);
        addVertex(pose, consumer, -8.0F, halfThick * cos, halfThick * sin, 0.0F, 0.15625F, 0.0F, ny, nz, packedLight);

        // Tapered needle tip quad (+6..+10 along X)
        float tipHalf = 0.2F;
        addVertex(pose, consumer, 6.0F, -halfThick * cos, -halfThick * sin, 0.75F, 0.0F, 0.0F, ny, nz, packedLight);
        addVertex(pose, consumer, 10.0F, -tipHalf * cos, -tipHalf * sin, 1.0F, 0.05F, 0.0F, ny, nz, packedLight);
        addVertex(pose, consumer, 10.0F, tipHalf * cos, tipHalf * sin, 1.0F, 0.10625F, 0.0F, ny, nz, packedLight);
        addVertex(pose, consumer, 6.0F, halfThick * cos, halfThick * sin, 0.75F, 0.15625F, 0.0F, ny, nz, packedLight);
    }

    private static void addVertex(PoseStack.Pose pose, VertexConsumer consumer,
                                  float x, float y, float z, float u, float v,
                                  float nx, float ny, float nz, int packedLight) {
        consumer.addVertex(pose.pose(), x, y, z)
                .setColor(255, 255, 255, 255)
                .setUv(u, v)
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(packedLight)
                .setNormal(pose, nx, ny, nz);
    }
}
