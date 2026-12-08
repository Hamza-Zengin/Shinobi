package com.hamzazengin.shinobi.client.model.item.model;

import com.hamzazengin.shinobi.client.util.ModelUtils;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.ArmorStandRenderState;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;

/**
 * 3D ANBU porcelain mask headgear model supporting animal-eared and earless variants (64x32 texture).
 */
public class AnbuMaskModel extends HumanoidModel<HumanoidRenderState> {

    public AnbuMaskModel(ModelPart modelPart) {
        super(modelPart);
    }

    public static LayerDefinition createLayer(boolean hasEars) {
        MeshDefinition mesh = ModelUtils.createBlankHumanoidMesh();
        PartDefinition root = mesh.getRoot();

        PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create(), PartPose.ZERO);
        head.addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.ZERO);

        head.addOrReplaceChild("mask",
                CubeListBuilder.create()
                        .texOffs(0, 0)
                        .addBox(-4.0F, -8.0F, -4.4F, 8.0F, 8.0F, 1.0F, CubeDeformation.NONE)
                        .texOffs(18, 0)
                        .addBox(-3.5F, -7.2F, -4.8F, 7.0F, 2.0F, 0.5F, CubeDeformation.NONE)
                        .texOffs(18, 3)
                        .addBox(-1.0F, -5.2F, -5.1F, 2.0F, 2.5F, 0.7F, CubeDeformation.NONE),
                PartPose.ZERO);

        head.addOrReplaceChild("mouth",
                CubeListBuilder.create()
                        .texOffs(18, 7)
                        .addBox(-2.5F, -2.5F, -4.8F, 5.0F, 2.0F, 0.6F, CubeDeformation.NONE),
                PartPose.ZERO);

        head.addOrReplaceChild("headband_left",
                CubeListBuilder.create()
                        .texOffs(0, 10)
                        .addBox(3.7F, -5.5F, -4.0F, 0.8F, 2.0F, 8.0F, CubeDeformation.NONE),
                PartPose.ZERO);

        head.addOrReplaceChild("headband_right",
                CubeListBuilder.create()
                        .texOffs(18, 10)
                        .addBox(-4.5F, -5.5F, -4.0F, 0.8F, 2.0F, 8.0F, CubeDeformation.NONE),
                PartPose.ZERO);

        head.addOrReplaceChild("headband_back",
                CubeListBuilder.create()
                        .texOffs(0, 20)
                        .addBox(-4.0F, -5.5F, 3.7F, 8.0F, 2.0F, 0.8F, CubeDeformation.NONE),
                PartPose.ZERO);

        if (hasEars) {
            head.addOrReplaceChild("left_ear",
                    CubeListBuilder.create()
                            .texOffs(36, 0)
                            .addBox(1.5F, -10.2F, -4.2F, 2.5F, 2.5F, 1.0F, CubeDeformation.NONE),
                    PartPose.rotation(0.0F, 0.0F, 0.18F));

            head.addOrReplaceChild("right_ear",
                    CubeListBuilder.create()
                            .texOffs(44, 0)
                            .addBox(-4.0F, -10.2F, -4.2F, 2.5F, 2.5F, 1.0F, CubeDeformation.NONE),
                    PartPose.rotation(0.0F, 0.0F, -0.18F));
        }

        return LayerDefinition.create(mesh, 64, 32);
    }

    @Override
    public void setupAnim(HumanoidRenderState state) {
        super.setupAnim(state);
        if (state instanceof ArmorStandRenderState armorStandState) {
            float degToRad = (float) (Math.PI / 180.0D);
            this.head.xRot = armorStandState.headPose.x() * degToRad;
            this.head.yRot = armorStandState.headPose.y() * degToRad;
            this.head.zRot = armorStandState.headPose.z() * degToRad;
            this.head.y = 1.0F;
        }
        this.head.xScale = 1.1F;
        this.head.yScale = 1.1F;
        this.head.zScale = 1.1F;
    }
}
