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
 * Shared 3D shinobi village headband (Hitai-ate) model with front metal plate,
 * wrap-around cloth bands, and trailing back knot ties (64x32 texture).
 */
public class HeadbandModel extends HumanoidModel<HumanoidRenderState> {

    public HeadbandModel(ModelPart modelPart) {
        super(modelPart);
    }

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = ModelUtils.createBlankHumanoidMesh();
        PartDefinition root = mesh.getRoot();

        PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create(), PartPose.ZERO);
        head.addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.ZERO);

        head.addOrReplaceChild("front",
                CubeListBuilder.create()
                        .texOffs(0, 0)
                        .addBox(-4.2F, -7.2F, -4.3F, 8.4F, 2.2F, 0.8F, CubeDeformation.NONE),
                PartPose.ZERO);

        head.addOrReplaceChild("back",
                CubeListBuilder.create()
                        .texOffs(0, 4)
                        .addBox(-4.2F, -7.2F, 3.5F, 8.4F, 2.2F, 0.8F, CubeDeformation.NONE),
                PartPose.ZERO);

        head.addOrReplaceChild("left",
                CubeListBuilder.create()
                        .texOffs(0, 8)
                        .addBox(3.5F, -7.2F, -4.1F, 0.8F, 2.2F, 8.2F, CubeDeformation.NONE),
                PartPose.ZERO);

        head.addOrReplaceChild("right",
                CubeListBuilder.create()
                        .texOffs(18, 8)
                        .addBox(-4.3F, -7.2F, -4.1F, 0.8F, 2.2F, 8.2F, CubeDeformation.NONE),
                PartPose.ZERO);

        head.addOrReplaceChild("metal_plate",
                CubeListBuilder.create()
                        .texOffs(20, 0)
                        .addBox(-2.6F, -7.0F, -4.65F, 5.2F, 1.8F, 0.5F, CubeDeformation.NONE),
                PartPose.ZERO);

        head.addOrReplaceChild("knot",
                CubeListBuilder.create()
                        .texOffs(34, 0)
                        .addBox(-1.0F, -7.0F, 4.1F, 2.0F, 1.8F, 1.0F, CubeDeformation.NONE),
                PartPose.ZERO);

        head.addOrReplaceChild("knot_left",
                CubeListBuilder.create()
                        .texOffs(34, 4)
                        .addBox(0.3F, -6.2F, 4.5F, 1.2F, 4.2F, 0.6F, CubeDeformation.NONE),
                PartPose.rotation(0.25F, 0.12F, -0.22F));

        head.addOrReplaceChild("knot_right",
                CubeListBuilder.create()
                        .texOffs(40, 4)
                        .addBox(-1.5F, -6.2F, 4.5F, 1.2F, 4.2F, 0.6F, CubeDeformation.NONE),
                PartPose.rotation(0.25F, -0.12F, 0.22F));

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
