package nadiendev.umc.mutants.creatures.client.model;

import nadiendev.umc.mutants.creatures.entity.MutantIronGolem;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

/**
 * Mutant Iron Golem: a gorilla-like golem, its huge chest hunched over a small head with the long iron golem nose,
 * arms that reach the ground and fists like anvils.
 */
public class MutantIronGolemModel extends MutantCreatureModel<MutantIronGolem> {

    private final ModelPart pelvis;
    private final ModelPart waist;
    private final ModelPart chest;
    private final ModelPart head;
    private final ModelPart arm1;
    private final ModelPart arm2;
    private final ModelPart forearm1;
    private final ModelPart forearm2;
    private final ModelPart leg1;
    private final ModelPart leg2;
    private final ModelPart foreleg1;
    private final ModelPart foreleg2;

    public MutantIronGolemModel(ModelPart root) {
        super(root);
        this.pelvis = root.getChild("pelvis");
        this.waist = this.pelvis.getChild("waist");
        this.chest = this.waist.getChild("chest");
        this.head = this.chest.getChild("head");
        this.arm1 = this.chest.getChild("arm1");
        this.arm2 = this.chest.getChild("arm2");
        this.forearm1 = this.arm1.getChild("forearm1");
        this.forearm2 = this.arm2.getChild("forearm2");
        this.leg1 = this.pelvis.getChild("leg1");
        this.leg2 = this.pelvis.getChild("leg2");
        this.foreleg1 = this.leg1.getChild("foreleg1");
        this.foreleg2 = this.leg2.getChild("foreleg2");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition pelvis = root.addOrReplaceChild("pelvis", CubeListBuilder.create(), PartPose.offset(0.0F, 4.0F, 3.0F));
        PartDefinition waist = pelvis.addOrReplaceChild("waist", CubeListBuilder.create().texOffs(0, 30).addBox(-6.0F, -8.0F, -4.0F, 12.0F, 8.0F, 8.0F), PartPose.rotation(0.2F, 0.0F, 0.0F));
        PartDefinition chest = waist.addOrReplaceChild("chest", CubeListBuilder.create().texOffs(0, 0).addBox(-14.0F, -14.0F, -8.0F, 28.0F, 14.0F, 16.0F), PartPose.offsetAndRotation(0.0F, -7.0F, 0.0F, 0.45F, 0.0F, 0.0F));
        PartDefinition head = chest.addOrReplaceChild("head", CubeListBuilder.create().texOffs(40, 30).addBox(-4.0F, -10.0F, -4.0F, 8.0F, 10.0F, 8.0F), PartPose.offsetAndRotation(0.0F, -11.0F, -7.0F, -0.6F, 0.0F, 0.0F));
        head.addOrReplaceChild("nose", CubeListBuilder.create().texOffs(72, 30).addBox(-1.0F, -1.0F, -2.0F, 2.0F, 4.0F, 2.0F), PartPose.offset(0.0F, -4.0F, -4.0F));
        PartDefinition arm1 = chest.addOrReplaceChild("arm1", CubeListBuilder.create().texOffs(88, 0).addBox(-4.0F, 0.0F, -4.0F, 8.0F, 16.0F, 8.0F), PartPose.offsetAndRotation(-15.0F, -11.0F, 0.0F, -0.2F, 0.0F, 0.15F));
        PartDefinition arm2 = chest.addOrReplaceChild("arm2", CubeListBuilder.create().texOffs(88, 0).mirror().addBox(-4.0F, 0.0F, -4.0F, 8.0F, 16.0F, 8.0F), PartPose.offsetAndRotation(15.0F, -11.0F, 0.0F, -0.2F, 0.0F, -0.15F));
        PartDefinition forearm1 = arm1.addOrReplaceChild("forearm1", CubeListBuilder.create().texOffs(0, 48).addBox(-5.0F, 0.0F, -5.0F, 10.0F, 14.0F, 10.0F), PartPose.offsetAndRotation(0.0F, 15.0F, 0.0F, -0.5F, 0.0F, 0.0F));
        PartDefinition forearm2 = arm2.addOrReplaceChild("forearm2", CubeListBuilder.create().texOffs(0, 48).mirror().addBox(-5.0F, 0.0F, -5.0F, 10.0F, 14.0F, 10.0F), PartPose.offsetAndRotation(0.0F, 15.0F, 0.0F, -0.5F, 0.0F, 0.0F));
        forearm1.addOrReplaceChild("fist1", CubeListBuilder.create().texOffs(40, 48).addBox(-6.0F, 0.0F, -6.0F, 12.0F, 8.0F, 12.0F), PartPose.offset(0.0F, 13.0F, 0.0F));
        forearm2.addOrReplaceChild("fist2", CubeListBuilder.create().texOffs(40, 48).mirror().addBox(-6.0F, 0.0F, -6.0F, 12.0F, 8.0F, 12.0F), PartPose.offset(0.0F, 13.0F, 0.0F));
        PartDefinition leg1 = pelvis.addOrReplaceChild("leg1", CubeListBuilder.create().texOffs(88, 24).addBox(-4.0F, 0.0F, -4.0F, 8.0F, 10.0F, 8.0F), PartPose.offsetAndRotation(-6.0F, 0.0F, 0.0F, -0.3F, 0.0F, 0.05F));
        PartDefinition leg2 = pelvis.addOrReplaceChild("leg2", CubeListBuilder.create().texOffs(88, 24).mirror().addBox(-4.0F, 0.0F, -4.0F, 8.0F, 10.0F, 8.0F), PartPose.offsetAndRotation(6.0F, 0.0F, 0.0F, -0.3F, 0.0F, -0.05F));
        leg1.addOrReplaceChild("foreleg1", CubeListBuilder.create().texOffs(88, 42).addBox(-4.5F, 0.0F, -4.5F, 9.0F, 10.0F, 9.0F), PartPose.offsetAndRotation(0.0F, 9.5F, 0.0F, 0.3F, 0.0F, 0.0F));
        leg2.addOrReplaceChild("foreleg2", CubeListBuilder.create().texOffs(88, 42).mirror().addBox(-4.5F, 0.0F, -4.5F, 9.0F, 10.0F, 9.0F), PartPose.offsetAndRotation(0.0F, 9.5F, 0.0F, 0.3F, 0.0F, 0.0F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    @Override
    public void setupAnim(MutantIronGolem entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        this.reset();
        float still = 1.0F;
        float smash = this.time(entity, MutantIronGolem.SMASH);
        float uppercut = this.time(entity, MutantIronGolem.UPPERCUT);
        float stomp = this.time(entity, MutantIronGolem.STOMP);
        if (smash >= 0.0F) {
            float up = pose(smash, 0.0F, 8.0F, 8.0F, 11.0F);
            float down = pose(smash, 8.0F, 11.0F, 14.0F, 24.0F);
            this.arm1.xRot -= up * 2.8F + down * 1.6F;
            this.arm2.xRot -= up * 2.8F + down * 1.6F;
            this.arm1.zRot -= up * 0.2F;
            this.arm2.zRot += up * 0.2F;
            this.forearm1.xRot += up * 0.3F + down * 0.5F;
            this.forearm2.xRot += up * 0.3F + down * 0.5F;
            this.waist.xRot += down * 0.5F - up * 0.25F;
            this.chest.xRot += down * 0.4F - up * 0.2F;
            this.head.xRot -= down * 0.4F;
            still = 0.0F;
        } else if (uppercut >= 0.0F) {
            float low = pose(uppercut, 0.0F, 6.0F, 6.0F, 9.0F);
            float up = pose(uppercut, 6.0F, 9.0F, 12.0F, 20.0F);
            this.arm1.xRot += low * 0.6F - up * 2.6F;
            this.forearm1.xRot += low * 0.3F + up * 0.2F;
            this.chest.yRot += low * 0.5F - up * 0.6F;
            this.waist.xRot += low * 0.3F - up * 0.3F;
            this.chest.xRot -= up * 0.3F;
            still = 0.3F;
        } else if (stomp >= 0.0F) {
            float lift = pose(stomp, 0.0F, 12.0F, 12.0F, 16.0F);
            float land = pose(stomp, 12.0F, 16.0F, 20.0F, 30.0F);
            this.leg1.xRot -= lift * 1.1F;
            this.foreleg1.xRot += lift * 0.8F;
            this.arm1.zRot += lift * 0.9F - land * 0.4F;
            this.arm2.zRot -= lift * 0.9F - land * 0.4F;
            this.chest.xRot -= lift * 0.3F - land * 0.4F;
            this.head.xRot -= lift * 0.4F;
            this.pelvis.y += land * 2.0F;
            still = 0.0F;
        }
        float walk = walk(limbSwing, limbSwingAmount, 0.45F, 0.0F) * still;
        float breathe = Mth.sin(ageInTicks * 0.08F);
        this.chest.xRot += breathe * 0.02F;
        this.arm1.zRot -= breathe * 0.03F;
        this.arm2.zRot += breathe * 0.03F;
        this.head.yRot += netHeadYaw * Mth.DEG_TO_RAD * 0.8F;
        this.head.xRot += headPitch * Mth.DEG_TO_RAD * 0.6F;
        this.arm1.xRot -= walk * 0.7F;
        this.arm2.xRot += walk * 0.7F;
        this.leg1.xRot += walk * 0.8F;
        this.leg2.xRot -= walk * 0.8F;
        this.foreleg1.xRot += Math.max(0.0F, -walk) * 0.6F;
        this.foreleg2.xRot += Math.max(0.0F, walk) * 0.6F;
        this.chest.zRot += walk * 0.05F;
        this.pelvis.y -= Math.abs(walk) * 0.8F;
        if (entity.deathTime > 0) {
            float fall = ramp(entity.deathTime + this.partialTick, 0.0F, 20.0F);
            this.arm1.xRot -= fall * 1.0F;
            this.arm2.xRot -= fall * 1.0F;
            this.head.xRot += fall * 0.5F;
        }
    }
}
