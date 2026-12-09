package com.hamzazengin.shinobi.client.model.jutsu;

import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;

/**
 * Procedural 3D Great Fireball model featuring a counter-rotating inner core,
 * outer fireball sphere, and 3 intersecting 12-segment flame corona rings (128x128).
 */
public class FireballJutsuModel extends Model<EntityRenderState> {

    private static final int CORONA_SEGMENTS = 16;

    private final ModelPart innerCore;
    private final ModelPart outerSphere;
    private final ModelPart flameCorona;

    public FireballJutsuModel(ModelPart modelPart) {
        super(modelPart, RenderTypes::entityTranslucent);
        this.innerCore = modelPart.getChild("inner_core");
        this.outerSphere = modelPart.getChild("outer_sphere");
        this.flameCorona = modelPart.getChild("flame_corona");
    }

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        root.addOrReplaceChild("inner_core",
                CubeListBuilder.create()
                        .texOffs(0, 0)
                        .addBox(-6.5F, -6.5F, -6.5F, 13.0F, 13.0F, 13.0F, CubeDeformation.NONE)
                        .texOffs(52, 0)
                        .addBox(-7.5F, -5.0F, -5.0F, 15.0F, 10.0F, 10.0F, CubeDeformation.NONE),
                PartPose.ZERO);

        root.addOrReplaceChild("outer_sphere",
                CubeListBuilder.create()
                        .texOffs(0, 26)
                        .addBox(-9.5F, -9.5F, -9.5F, 19.0F, 19.0F, 19.0F, CubeDeformation.NONE)
                        .texOffs(56, 26)
                        .addBox(-10.8F, -7.2F, -7.2F, 21.6F, 14.4F, 14.4F, CubeDeformation.NONE)
                        .texOffs(0, 64)
                        .addBox(-7.2F, -10.8F, -7.2F, 14.4F, 21.6F, 14.4F, CubeDeformation.NONE)
                        .texOffs(56, 64)
                        .addBox(-7.2F, -7.2F, -10.8F, 14.4F, 14.4F, 21.6F, CubeDeformation.NONE),
                PartPose.ZERO);

        PartDefinition corona = root.addOrReplaceChild("flame_corona", CubeListBuilder.create(), PartPose.ZERO);
        addCoronaRing(corona, "ring_xy", 0.0F, 0.0F, 0.0F);
        addCoronaRing(corona, "ring_yz", 0.0F, (float) (Math.PI / 2.0D), (float) (Math.PI / 6.0D));
        addCoronaRing(corona, "ring_xz", (float) (Math.PI / 2.0D), 0.0F, (float) (-Math.PI / 6.0D));

        return LayerDefinition.create(mesh, 128, 128);
    }

    private static void addCoronaRing(PartDefinition parent, String prefix, float rotX, float rotY, float rotZ) {
        PartDefinition ring = parent.addOrReplaceChild(prefix, CubeListBuilder.create(), PartPose.rotation(rotX, rotY, rotZ));
        float radius = 12.2F;
        for (int i = 0; i < CORONA_SEGMENTS; i++) {
            double angle = (Math.PI * 2.0D * i) / CORONA_SEGMENTS;
            float cx = (float) (Math.cos(angle) * radius);
            float cy = (float) (Math.sin(angle) * radius);
            float tongueHeight = (i % 2 == 0) ? 6.0F : 4.6F;
            ring.addOrReplaceChild(prefix + "_seg_" + i,
                    CubeListBuilder.create()
                            .texOffs(0, 96)
                            .addBox(-1.8F, -tongueHeight * 0.5F, -1.3F, 3.6F, tongueHeight, 2.6F, CubeDeformation.NONE),
                    PartPose.offsetAndRotation(cx, cy, 0.0F, 0.0F, 0.0F, (float) angle));
        }
    }

    @Override
    public void setupAnim(EntityRenderState state) {
        super.setupAnim(state);
        setAnimationAngles(state != null ? state.ageInTicks : 0.0F);
    }

    public void setAnimationAngles(float ageInTicks) {
        this.innerCore.yRot = ageInTicks * 0.24F;
        this.innerCore.xRot = ageInTicks * 0.16F;

        this.outerSphere.yRot = -ageInTicks * 0.16F;
        this.outerSphere.zRot = ageInTicks * 0.12F;

        this.flameCorona.yRot = ageInTicks * 0.32F;
        this.flameCorona.xRot = -ageInTicks * 0.20F;
    }
}
