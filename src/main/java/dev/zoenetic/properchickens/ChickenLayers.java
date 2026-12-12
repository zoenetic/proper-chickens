package dev.zoenetic.properchickens;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

public final class ChickenLayers {

    private ChickenLayers() {
    }

    public static LayerDefinition temperate() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        PartPose headPose = PartPose.offset(0.0F, 13.0F, -4.5F);
        PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-1.5F, -3.0F, -1.5F, 3.0F, 6.0F, 3.0F)
                        .texOffs(14, 4).addBox(-1.0F, -4.0F, -0.5F, 2.0F, 1.0F, 3.0F),
                headPose);
        CubeListBuilder beak = CubeListBuilder.create()
                .texOffs(16, 0).addBox(-1.0F, -1.0F, -3.5F, 2.0F, 2.0F, 2.0F);
        CubeListBuilder redThing = CubeListBuilder.create()
                .texOffs(15, 5).addBox(-1.0F, 1.0F, -2.5F, 2.0F, 1.0F, 2.0F);
        //? if >=1.21.5 {
        head.addOrReplaceChild("beak", beak, PartPose.ZERO);
        head.addOrReplaceChild("red_thing", redThing, PartPose.ZERO);
        //?} else {
        /*root.addOrReplaceChild("beak", beak, headPose);
        root.addOrReplaceChild("red_thing", redThing, headPose);
        *///?}
        root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 9).addBox(-3.0F, -4.0F, -3.0F, 6.0F, 8.0F, 6.0F),
                PartPose.offsetAndRotation(0.0F, 17.0F, 0.0F, (float) (Math.PI / 2), 0.0F, 0.0F));
        root.addOrReplaceChild("left_wing", CubeListBuilder.create()
                        .texOffs(24, 13).addBox(-0.5F, -1.0F, -3.0F, 1.0F, 4.0F, 6.0F),
                PartPose.offset(3.5F, 16.0F, 0.0F));
        root.addOrReplaceChild("right_wing", CubeListBuilder.create()
                        .texOffs(24, 13).addBox(-0.5F, -1.0F, -3.0F, 1.0F, 4.0F, 6.0F),
                PartPose.offset(-3.5F, 16.0F, 0.0F));
        root.addOrReplaceChild("left_leg", CubeListBuilder.create()
                .texOffs(26, 0).addBox(-1.0F, 0.0F, -3.0F, 3.0F, 5.0F, 3.0F),
                PartPose.offset(1.0F, 19.0F, 1.0F));
        root.addOrReplaceChild("right_leg", CubeListBuilder.create()
                .texOffs(26, 0).addBox(-1.0F, 0.0F, -3.0F, 3.0F, 5.0F, 3.0F),
                PartPose.offset(-2.0F, 19.0F, 1.0F));
        root.addOrReplaceChild("tail", CubeListBuilder.create()
                .texOffs(3, 15).addBox(-2.0F, -1.0F, -1.0F, 4.0F, 2.0F, 2.0F),
                PartPose.offset(0.0F, 14.0F, 4.0F));
        return LayerDefinition.create(mesh, 64, 32);
    }

    public static LayerDefinition cold() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(41, 0).mirror().addBox(-2.5F, -4.0F, -1.5F, 5.0F, 3.0F, 4.0F).mirror(false)
                .texOffs(0, 0).addBox(-1.5F, -3.0F, -1.5F, 3.0F, 6.0F, 3.0F)
                .texOffs(16, 0).addBox(-1.0F, -1.0F, -3.5F, 2.0F, 2.0F, 2.0F)
                .texOffs(15, 5).addBox(-1.0F, 1.0F, -2.5F, 2.0F, 1.0F, 2.0F),
                PartPose.offset(0.0F, 13.0F, -4.5F));
        root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 9).addBox(-3.0F, -4.0F, -3.0F, 6.0F, 8.0F, 6.0F),
                PartPose.offsetAndRotation(0.0F, 17.0F, 0.0F, (float) (Math.PI / 2), 0.0F, 0.0F));
        root.addOrReplaceChild("left_wing", CubeListBuilder.create()
                        .texOffs(24, 13).addBox(-0.5F, -1.0F, -3.0F, 1.0F, 4.0F, 6.0F),
                PartPose.offset(3.5F, 16.0F, 0.0F));
        root.addOrReplaceChild("right_wing", CubeListBuilder.create()
                        .texOffs(24, 13).addBox(-0.5F, -1.0F, -3.0F, 1.0F, 4.0F, 6.0F),
                PartPose.offset(-3.5F, 16.0F, 0.0F));
        root.addOrReplaceChild("left_leg", CubeListBuilder.create()
                .texOffs(26, 0).addBox(-1.0F, 0.0F, -3.0F, 3.0F, 5.0F, 3.0F),
                PartPose.offset(1.0F, 19.0F, 1.0F));
        root.addOrReplaceChild("right_leg", CubeListBuilder.create()
                .texOffs(26, 0).addBox(-1.0F, 0.0F, -3.0F, 3.0F, 5.0F, 3.0F),
                PartPose.offset(-2.0F, 19.0F, 1.0F));
        root.addOrReplaceChild("tail", CubeListBuilder.create()
                .texOffs(37, 16).addBox(-1.5F, -2.0F, -2.0F, 3.0F, 3.0F, 4.0F),
                PartPose.offset(0.0F, 14.0F, 4.0F));
        return LayerDefinition.create(mesh, 64, 32);
    }
}