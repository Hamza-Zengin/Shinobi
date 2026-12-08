package com.hamzazengin.shinobi.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.hamzazengin.shinobi.entity.item.PaperBombEntity;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.MovingBlockRenderState;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.properties.AttachFace;

/**
 * Renders primed {@link PaperBombEntity} instances using {@link MovingBlockRenderState},
 * aligned to their floor, ceiling, or wall attachment surface.
 */
public class PaperBombRenderer extends EntityRenderer<PaperBombEntity, PaperBombRenderer.PaperBombRenderState> {

    public static class PaperBombRenderState extends EntityRenderState {
        public final MovingBlockRenderState movingBlockRenderState = new MovingBlockRenderState();
        public AttachFace face = AttachFace.FLOOR;
        public Direction dir = Direction.NORTH;
    }

    public PaperBombRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public PaperBombRenderState createRenderState() {
        return new PaperBombRenderState();
    }

    @Override
    public void extractRenderState(PaperBombEntity entity, PaperBombRenderState state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        state.face = entity.getVertRotation();
        state.dir = entity.getRotation();

        BlockPos blockPos = entity.blockPosition();
        Level level = entity.level();
        state.movingBlockRenderState.randomSeedPos = entity.getOrigin();
        state.movingBlockRenderState.blockPos = blockPos;
        state.movingBlockRenderState.blockState = entity.renderBlockState;
        state.movingBlockRenderState.biome = level.getBiome(blockPos);
        if (level instanceof ClientLevel clientLevel) {
            state.movingBlockRenderState.cardinalLighting = clientLevel.cardinalLighting();
        }
        state.movingBlockRenderState.lightEngine = level.getLightEngine();
    }

    @Override
    public void submit(PaperBombRenderState state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector,
                       CameraRenderState cameraRenderState) {
        poseStack.pushPose();
        try {
            double offsetX = -0.5D;
            double offsetY = -0.25D;
            double offsetZ = -0.5D;

            AttachFace face = state.face != null ? state.face : AttachFace.FLOOR;
            Direction dir = state.dir != null ? state.dir : Direction.NORTH;
            switch (face) {
                case FLOOR -> offsetY += 0.25D;
                case CEILING -> offsetY -= 0.25D;
                case WALL -> {
                    offsetX += dir.getStepX() * 0.25D;
                    offsetZ += dir.getStepZ() * 0.25D;
                }
            }

            poseStack.translate(offsetX, offsetY, offsetZ);
            submitNodeCollector.submitMovingBlock(poseStack, state.movingBlockRenderState, state.outlineColor);
        } finally {
            poseStack.popPose();
        }
        super.submit(state, poseStack, submitNodeCollector, cameraRenderState);
    }
}
