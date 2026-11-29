package nadiendev.umc.mutants.bosses.twilight.client;

import nadiendev.umc.mutants.bosses.twilight.MutantMinoshroom;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

/**
 * The Abyssal Minotaur: the Minoshroom's bull-headed body grown hunched and huge, a colossal axe in its right hand and
 * explosive mushrooms on its back (one less for each one that has burst).
 */
public class AbyssalMinotaurModel extends HierarchicalModel<MutantMinoshroom> {

    private static final float[][] MUSHROOMS = {{-6, -13, 4}, {5, -13, 3}, {-2, -9, 5}, {7, -6, 5}, {-8, -5, 5}, {1, -3, 5}};

    private final ModelPart root;
    private final ModelPart torso;
    private final ModelPart head;
    private final ModelPart leftArm;
    private final ModelPart rightArm;
    private final ModelPart leftLeg;
    private final ModelPart rightLeg;
    private final ModelPart[] mushrooms = new ModelPart[MUSHROOMS.length];

    public AbyssalMinotaurModel(ModelPart root) {
        this.root = root;
        this.torso = root.getChild("torso");
        this.head = this.torso.getChild("head");
        this.leftArm = this.torso.getChild("left_arm");
        this.rightArm = this.torso.getChild("right_arm");
        this.leftLeg = root.getChild("left_leg");
        this.rightLeg = root.getChild("right_leg");
        for (int i = 0; i < this.mushrooms.length; i++) {
            this.mushrooms[i] = this.torso.getChild("mushroom" + i);
        }
    }

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("left_leg", CubeListBuilder.create()
                .texOffs(0, 40).addBox(-2.5F, 0.0F, -2.5F, 5, 12, 5) // tex:fur
                , PartPose.offset(3.5F, 12.0F, 0.0F));
        root.addOrReplaceChild("right_leg", CubeListBuilder.create()
                .texOffs(0, 40).mirror().addBox(-2.5F, 0.0F, -2.5F, 5, 12, 5) // tex:fur
                , PartPose.offset(-3.5F, 12.0F, 0.0F));
        PartDefinition torso = root.addOrReplaceChild("torso", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-8.0F, -14.0F, -5.0F, 16, 14, 10) // tex:mycelium
                , PartPose.offset(0.0F, 12.0F, 0.0F));
        PartDefinition head = torso.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(52, 0).addBox(-5.0F, -8.0F, -6.0F, 10, 9, 8) // tex:fur
                .texOffs(88, 0).addBox(-3.0F, -3.0F, -9.0F, 6, 4, 3) // tex:snout
                , PartPose.offset(0.0F, -14.0F, -3.0F));
        head.addOrReplaceChild("left_horn", CubeListBuilder.create()
                .texOffs(88, 8).addBox(0.0F, -1.0F, -1.0F, 6, 2, 2) // tex:horn
                , PartPose.offsetAndRotation(5.0F, -6.0F, -2.0F, 0.0F, 0.0F, -0.6F));
        head.addOrReplaceChild("right_horn", CubeListBuilder.create()
                .texOffs(88, 8).mirror().addBox(-6.0F, -1.0F, -1.0F, 6, 2, 2) // tex:horn
                , PartPose.offsetAndRotation(-5.0F, -6.0F, -2.0F, 0.0F, 0.0F, 0.6F));
        torso.addOrReplaceChild("left_arm", CubeListBuilder.create()
                .texOffs(20, 40).addBox(-2.5F, -1.0F, -2.5F, 5, 16, 5) // tex:fur
                , PartPose.offset(10.5F, -12.0F, 0.0F));
        PartDefinition rightArm = torso.addOrReplaceChild("right_arm", CubeListBuilder.create()
                .texOffs(20, 40).mirror().addBox(-2.5F, -1.0F, -2.5F, 5, 16, 5) // tex:fur
                , PartPose.offset(-10.5F, -12.0F, 0.0F));
        rightArm.addOrReplaceChild("axe", CubeListBuilder.create()
                .texOffs(40, 40).addBox(-1.0F, 13.0F, -14.0F, 2, 2, 22) // tex:handle
                .texOffs(88, 40).addBox(-0.5F, 4.0F, -18.0F, 1, 16, 10) // tex:blade
                , PartPose.ZERO);
        for (int i = 0; i < MUSHROOMS.length; i++) {
            float[] at = MUSHROOMS[i];
            PartDefinition mushroom = torso.addOrReplaceChild("mushroom" + i, CubeListBuilder.create()
                    .texOffs(0, 70).addBox(-1.0F, -4.0F, -1.0F, 2, 4, 2) // tex:stem
                    , PartPose.offsetAndRotation(at[0], at[1], at[2], 0.4F, 0.0F, (i % 2 == 0 ? 0.2F : -0.2F)));
            mushroom.addOrReplaceChild("cap", CubeListBuilder.create()
                    .texOffs(8, 70).addBox(-3.0F, -3.0F, -3.0F, 6, 3, 6) // tex:cap
                    , PartPose.offset(0.0F, -4.0F, 0.0F));
        }
        return LayerDefinition.create(mesh, 128, 128);
    }

    @Override
    public ModelPart root() {
        return this.root;
    }

    @Override
    public void setupAnim(MutantMinoshroom entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        this.root.getAllParts().forEach(ModelPart::resetPose);
        float t = entity.animation.time(ageInTicks - entity.tickCount);
        float walk = Mth.cos(limbSwing * 0.5F) * limbSwingAmount;
        this.leftLeg.xRot = walk * 0.9F;
        this.rightLeg.xRot = -walk * 0.9F;
        this.torso.xRot = 0.25F + Mth.sin(ageInTicks * 0.07F) * 0.03F;
        this.head.yRot = netHeadYaw * Mth.DEG_TO_RAD;
        this.head.xRot = headPitch * Mth.DEG_TO_RAD - 0.25F;
        this.leftArm.xRot = -walk * 0.7F;
        this.rightArm.xRot = walk * 0.4F - 0.3F;
        this.leftArm.zRot = -0.1F;
        this.rightArm.zRot = 0.1F;
        switch (entity.animation.id()) {
            case MutantMinoshroom.SPLIT -> {
                if (t < 16) {
                    float up = t / 16.0F;
                    this.rightArm.xRot = -2.9F * up;
                    this.leftArm.xRot = -2.6F * up;
                    this.torso.xRot -= 0.3F * up;
                } else {
                    float down = Math.max(0.0F, 1.0F - (t - 16.0F) / 20.0F);
                    this.rightArm.xRot = -0.2F;
                    this.leftArm.xRot = -0.4F;
                    this.torso.xRot += 0.5F * down;
                }
            }
            case MutantMinoshroom.CHARGE -> {
                if (t < 12) {
                    this.rightLeg.xRot = Mth.sin(t * 0.8F) * 0.6F;
                    this.head.xRot += 0.3F;
                } else {
                    this.torso.xRot += 0.5F;
                    this.head.xRot += 0.5F;
                    this.leftLeg.xRot = Mth.cos(ageInTicks * 1.2F) * 1.0F;
                    this.rightLeg.xRot = -this.leftLeg.xRot;
                }
            }
            case MutantMinoshroom.SWING -> {
                float swing = t < 10 ? t / 10.0F : Math.max(0.0F, 1.0F - (t - 10.0F) / 8.0F);
                this.rightArm.xRot = -1.6F;
                this.rightArm.yRot = 1.2F - 2.4F * swing;
                this.torso.yRot = 0.4F - 0.8F * swing;
            }
            default -> {
            }
        }
        int count = entity.getMushrooms();
        for (int i = 0; i < this.mushrooms.length; i++) {
            this.mushrooms[i].visible = i < count;
        }
    }
}
