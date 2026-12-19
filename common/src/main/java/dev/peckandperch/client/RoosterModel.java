package dev.peckandperch.client;

import net.minecraft.client.model.animal.chicken.AdultChickenModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/**
 * Spec §8: the vanilla chicken's bones plus a bigger comb, a wattle and a tail.
 * Geometry exported from docs/blockbench/rooster.bbmodel; animated by the vanilla chicken code.
 */
public class RoosterModel extends AdultChickenModel {

    public RoosterModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        CubeDeformation none = CubeDeformation.NONE;

        PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(0, 15).addBox(-2.0F, -6.0F, -2.0F, 4.0F, 6.0F, 3.0F, none)
                .texOffs(22, 25).addBox(-0.5F, -7.0F, -2.0F, 1.0F, 1.0F, 3.0F, none)
                .texOffs(52, 25).addBox(-0.5F, -9.0F, -2.0F, 1.0F, 2.0F, 1.0F, none)
                .texOffs(31, 25).addBox(-0.5F, -10.0F, -1.0F, 1.0F, 3.0F, 1.0F, none)
                .texOffs(57, 25).addBox(-0.5F, -9.0F, 0.0F, 1.0F, 2.0F, 1.0F, none)
                .texOffs(0, 30).addBox(-0.5F, -6.5F, -2.6F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.05F)),
                PartPose.offset(0.0F, 15.0F, -4.0F));
        head.addOrReplaceChild("beak", CubeListBuilder.create()
                .texOffs(0, 25).addBox(-2.0F, -4.0F, -4.0F, 4.0F, 2.0F, 2.0F, none), PartPose.ZERO);
        head.addOrReplaceChild("red_thing", CubeListBuilder.create()
                .texOffs(13, 25).addBox(-1.0F, -2.0F, -3.0F, 2.0F, 2.0F, 2.0F, none)
                .texOffs(5, 30).addBox(-1.0F, 0.0F, -3.0F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.05F)), PartPose.ZERO);
        root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-3.0F, -4.0F, -3.0F, 6.0F, 8.0F, 6.0F, none),
                PartPose.offsetAndRotation(0.0F, 16.0F, 0.0F, -(float) (Math.PI / 2), 0.0F, 0.0F));
        root.addOrReplaceChild("right_leg", CubeListBuilder.create()
                .texOffs(15, 15).addBox(-1.0F, 0.0F, -3.0F, 3.0F, 5.0F, 3.0F, none), PartPose.offset(-2.0F, 19.0F, 1.0F));
        root.addOrReplaceChild("left_leg", CubeListBuilder.create()
                .texOffs(28, 15).addBox(-1.0F, 0.0F, -3.0F, 3.0F, 5.0F, 3.0F, none), PartPose.offset(1.0F, 19.0F, 1.0F));
        root.addOrReplaceChild("right_wing", CubeListBuilder.create()
                .texOffs(25, 0).addBox(0.0F, 0.0F, -3.0F, 1.0F, 4.0F, 6.0F, none), PartPose.offset(-4.0F, 13.0F, 0.0F));
        root.addOrReplaceChild("left_wing", CubeListBuilder.create()
                .texOffs(40, 0).addBox(-1.0F, 0.0F, -3.0F, 1.0F, 4.0F, 6.0F, none), PartPose.offset(4.0F, 13.0F, 0.0F));
        root.addOrReplaceChild("tail", CubeListBuilder.create()
                .texOffs(41, 15).addBox(-1.5F, -3.0F, -1.0F, 3.0F, 4.0F, 2.0F, none)
                .texOffs(36, 25).addBox(-1.0F, -5.0F, 0.0F, 2.0F, 3.0F, 1.0F, new CubeDeformation(0.05F))
                .texOffs(52, 15).addBox(-1.0F, -8.0F, 0.0F, 1.0F, 4.0F, 1.0F, new CubeDeformation(0.05F))
                .texOffs(57, 15).addBox(0.0F, -8.0F, 0.0F, 1.0F, 4.0F, 1.0F, new CubeDeformation(0.1F))
                .texOffs(43, 25).addBox(-0.5F, -8.0F, 1.0F, 1.0F, 1.0F, 3.0F, none),
                PartPose.offsetAndRotation(0.0F, 14.0F, 4.0F, 0.2618F, 0.0F, 0.0F));
        return LayerDefinition.create(mesh, 64, 64);
    }
}
