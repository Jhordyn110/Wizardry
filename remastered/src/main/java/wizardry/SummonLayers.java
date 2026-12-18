package wizardry;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;

// Adapted from Electroblob's ModelPhoenix and ModelIceGiant. Spike pivots are relative to their parent.
final class SummonLayers {
    static LayerDefinition phoenix() {
        var mesh=new MeshDefinition();
        var root=mesh.getRoot();
        var body=root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 34).addBox(0F, 0F, -3F, 6, 15, 6),
            PartPose.offsetAndRotation(-3f, 0f, -5f, 0.296706f, 0f, 0f));
        body.addOrReplaceChild("rightWing", CubeListBuilder.create().texOffs(0, 0).mirror().addBox(-27F, -27F, 0F, 27, 34, 0),
            PartPose.offsetAndRotation(0f, 5f, 0f, 0.1745329f, 0f, 0f));
        body.addOrReplaceChild("leftWing", CubeListBuilder.create().texOffs(0, 0).addBox(0F, -27F, 0F, 27, 34, 0),
            PartPose.offsetAndRotation(6f, 5f, 0f, 0.1745329f, 0f, 0f));
        var tail=body.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(20, 55).addBox(-1F, 0F, -1F, 2, 7, 2),
            PartPose.offsetAndRotation(3f, 15f, 2f, 0.4014257f, 0f, 0f));
        var neck=root.addOrReplaceChild("neck", CubeListBuilder.create().texOffs(24, 44).addBox(-1F, -4F, -1F, 2, 4, 2),
            PartPose.offsetAndRotation(0f, 0f, -4f, 0.2443461f, 0f, 0f));
        tail.addOrReplaceChild("tailFeathers", CubeListBuilder.create().texOffs(0, 57).addBox(-5F, 0F, 0F, 10, 7, 0),
            PartPose.offsetAndRotation(0f, 7f, 1f, 0.5235988f, 0f, 0f));
        var head=neck.addOrReplaceChild("head", CubeListBuilder.create().texOffs(24, 34).addBox(-2F, -4F, -5F, 4, 4, 6),
            PartPose.offsetAndRotation(0f, -4f, 0f, 0f, 0f, 0f));
        head.addOrReplaceChild("beak", CubeListBuilder.create().texOffs(32, 44).addBox(-0.5F, 4F, -1F, 1, 2, 3),
            PartPose.offsetAndRotation(0f, -5f, -8f, 0.2792527f, 0f, 0f));
        head.addOrReplaceChild("plume", CubeListBuilder.create().texOffs(28, 50).addBox(-0.03333334F, 1F, 0F, 0, 5, 5),
            PartPose.offsetAndRotation(0f, -7f, 0f, 0f, 0f, 0f));
        return LayerDefinition.create(mesh,64,64);
    }
    static LayerDefinition ice_giant() {
        var mesh=new MeshDefinition();
        var root=mesh.getRoot();
        var iceGiantHead=root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 10).addBox(-6.0F, -14.0F, -6.5F, 12, 12, 12),
            PartPose.offsetAndRotation(0f, -7f, -1f, 0f, 0f, 0f));
        var iceGiantBody=root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 40).addBox(-9.0F, -2.0F, -6.0F, 18, 12, 11).texOffs(0, 70).addBox(-4.5F, 10.0F, -3.0F, 9, 5, 6, new CubeDeformation(.5f)),
            PartPose.offsetAndRotation(0f, -7f, 0f, 0f, 0f, 0f));
        var iceGiantRightArm=root.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(60, 21).addBox(-13.0F, -2.5F, -3.0F, 4, 30, 6),
            PartPose.offsetAndRotation(0f, -7f, 0f, 0f, 0f, 0f));
        var iceGiantLeftArm=root.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(60, 58).addBox(9.0F, -2.5F, -3.0F, 4, 30, 6),
            PartPose.offsetAndRotation(0f, -7f, 0f, 0f, 0f, 0f));
        root.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(37, 0).addBox(-3.5F, -3.0F, -3.0F, 6, 16, 5),
            PartPose.offsetAndRotation(-4f, 11f, 0f, 0f, 0f, 0f));
        root.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(60, 0).mirror().addBox(-3.5F, -3.0F, -3.0F, 6, 16, 5),
            PartPose.offsetAndRotation(5f, 11f, 0f, 0f, 0f, 0f));
        iceGiantHead.addOrReplaceChild("headSpike1", CubeListBuilder.create().texOffs(0, 0).addBox(-4F, -4F, 0F, 4, 4, 4),
            PartPose.offsetAndRotation(-4f, -3f, -4f, -0.1047198f, -0.5235988f, 0.9599311f));
        iceGiantHead.addOrReplaceChild("headSpike2", CubeListBuilder.create().texOffs(0, 0).addBox(0F, -4F, 0F, 4, 4, 4),
            PartPose.offsetAndRotation(4f, -9f, 1f, 0.5585054f, 0.9250245f, -0.5235988f));
        iceGiantHead.addOrReplaceChild("headSpike3", CubeListBuilder.create().texOffs(0, 0).addBox(-2F, -2F, -2F, 4, 4, 4),
            PartPose.offsetAndRotation(4f, -6f, 5f, 0.7853982f, -1.396263f, 0.7853982f));
        iceGiantHead.addOrReplaceChild("headSpike4", CubeListBuilder.create().texOffs(0, 0).addBox(-4F, -4F, 0F, 4, 4, 4),
            PartPose.offsetAndRotation(-4f, -9f, 1f, 0.5585054f, -0.9250245f, 0.5235988f));
        iceGiantHead.addOrReplaceChild("headSpike5", CubeListBuilder.create().texOffs(0, 0).addBox(0F, -4F, 0F, 4, 4, 4),
            PartPose.offsetAndRotation(4f, -3f, -4f, 0.5235988f, -0.9599311f, 0.1047198f));
        iceGiantRightArm.addOrReplaceChild("rightArmSpike1", CubeListBuilder.create().texOffs(0, 0).addBox(-2F, -2F, -2F, 4, 4, 4),
            PartPose.offsetAndRotation(-11f, -1f, 0f, 0.7853982f, 1.134464f, 0.9599311f));
        iceGiantHead.addOrReplaceChild("headSpike6", CubeListBuilder.create().texOffs(0, 0).addBox(-2F, -2F, -2F, 4, 4, 4),
            PartPose.offsetAndRotation(-4f, -6f, 5f, 0.7853982f, -1.745329f, 0.7853982f));
        iceGiantLeftArm.addOrReplaceChild("leftArmSpike1", CubeListBuilder.create().texOffs(0, 0).addBox(-2F, -2F, -2F, 4, 4, 4),
            PartPose.offsetAndRotation(11f, -1f, 0f, 0.7853982f, -1.134464f, -0.9599311f));
        iceGiantLeftArm.addOrReplaceChild("leftArmSpike2", CubeListBuilder.create().texOffs(0, 0).addBox(-2F, -2F, -2F, 4, 4, 4),
            PartPose.offsetAndRotation(12f, 3f, 0f, 0.7853982f, 0f, -0.9599311f));
        iceGiantBody.addOrReplaceChild("bodySpike1", CubeListBuilder.create().texOffs(32, 69).addBox(-3F, -3F, -3F, 6, 6, 6),
            PartPose.offsetAndRotation(-4f, 3f, 3f, 0.2808018f, 0.8096675f, 0.8339369f));
        iceGiantRightArm.addOrReplaceChild("rightArmSpike2", CubeListBuilder.create().texOffs(0, 0).addBox(-2F, -2F, -2F, 4, 4, 4),
            PartPose.offsetAndRotation(-12f, 3f, 0f, 0.7853982f, 0f, 0.9599311f));
        iceGiantBody.addOrReplaceChild("bodySpike2", CubeListBuilder.create().texOffs(32, 69).addBox(-3F, -3F, -3F, 6, 6, 6),
            PartPose.offsetAndRotation(4f, 3f, 3f, 0.2808018f, -0.8096757f, -0.8339358f));
        iceGiantBody.addOrReplaceChild("bodySpike3", CubeListBuilder.create().texOffs(0, 0).addBox(-2F, -2F, -2F, 4, 4, 4),
            PartPose.offsetAndRotation(6f, 5f, -5f, 1.120006f, -1.347726f, -0.8969422f));
        iceGiantBody.addOrReplaceChild("bodySpike4", CubeListBuilder.create().texOffs(32, 69).addBox(-3F, -3F, -3F, 6, 6, 6),
            PartPose.offsetAndRotation(0f, 3f, -4f, 0.7853982f, -1.570796f, 0.9599311f));
        iceGiantHead.addOrReplaceChild("headSpike7", CubeListBuilder.create().texOffs(0, 0).addBox(-2F, -2F, -2F, 4, 4, 4),
            PartPose.offsetAndRotation(0f, -13f, 5f, 0.7853982f, 1.570796f, 0.7853982f));
        iceGiantBody.addOrReplaceChild("bodySpike5", CubeListBuilder.create().texOffs(0, 0).addBox(-2F, -2F, -2F, 4, 4, 4),
            PartPose.offsetAndRotation(-6f, 5f, -5f, 1.120006f, 1.347725f, 0.896934f));
        return LayerDefinition.create(mesh,128,128);
    }
}
