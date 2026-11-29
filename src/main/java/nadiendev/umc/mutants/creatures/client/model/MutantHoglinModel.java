package nadiendev.umc.mutants.creatures.client.model;

import nadiendev.umc.mutants.creatures.entity.MutantHoglin;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

/**
 * Mutant Hoglin: the hoglin swollen at the front, a hunched shoulder hump under a long mane, massive forelegs, a low
 * heavy head and tusks grown far past its snout.
 */
public class MutantHoglinModel extends MutantCreatureModel<MutantHoglin> {

    private final ModelPart body;
    private final ModelPart chest;
    private final ModelPart head;
    private final ModelPart ear1;
    private final ModelPart ear2;
    private final ModelPart frontLeg1;
    private final ModelPart frontLeg2;
    private final ModelPart frontForeleg1;
    private final ModelPart frontForeleg2;
    private final ModelPart hindLeg1;
    private final ModelPart hindLeg2;
    private boolean enraged;

    public MutantHoglinModel(ModelPart root) {
        super(root);
        this.body = root.getChild("body");
        this.chest = this.body.getChild("chest");
        this.head = this.chest.getChild("head");
        this.ear1 = this.head.getChild("ear1");
        this.ear2 = this.head.getChild("ear2");
        this.frontLeg1 = this.chest.getChild("front_leg1");
        this.frontLeg2 = this.chest.getChild("front_leg2");
        this.frontForeleg1 = this.frontLeg1.getChild("front_foreleg1");
        this.frontForeleg2 = this.frontLeg2.getChild("front_foreleg2");
        this.hindLeg1 = this.body.getChild("hind_leg1");
        this.hindLeg2 = this.body.getChild("hind_leg2");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-8.0F, -7.0F, -4.0F, 16.0F, 14.0F, 18.0F), PartPose.offsetAndRotation(0.0F, -2.0F, 6.0F, -0.08F, 0.0F, 0.0F));
        PartDefinition chest = body.addOrReplaceChild("chest", CubeListBuilder.create().texOffs(0, 32).addBox(-10.0F, -9.0F, -14.0F, 20.0F, 18.0F, 14.0F), PartPose.offsetAndRotation(0.0F, -1.0F, -4.0F, 0.08F, 0.0F, 0.0F));
        chest.addOrReplaceChild("mane", CubeListBuilder.create().texOffs(0, 64).addBox(-2.0F, -6.0F, 0.0F, 4.0F, 6.0F, 26.0F), PartPose.offsetAndRotation(0.0F, -8.0F, -12.0F, 0.12F, 0.0F, 0.0F));
        PartDefinition head = chest.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 96).addBox(-8.0F, -4.0F, -18.0F, 16.0F, 8.0F, 18.0F), PartPose.offsetAndRotation(0.0F, 2.0F, -12.0F, 0.75F, 0.0F, 0.0F));
        head.addOrReplaceChild("tusk1", CubeListBuilder.create().texOffs(68, 0).addBox(-1.5F, -10.0F, -1.5F, 3.0F, 11.0F, 3.0F), PartPose.offsetAndRotation(-8.0F, 1.0F, -15.0F, -0.2F, 0.0F, -0.2F));
        head.addOrReplaceChild("tusk2", CubeListBuilder.create().texOffs(68, 0).mirror().addBox(-1.5F, -10.0F, -1.5F, 3.0F, 11.0F, 3.0F), PartPose.offsetAndRotation(8.0F, 1.0F, -15.0F, -0.2F, 0.0F, 0.2F));
        head.addOrReplaceChild("ear1", CubeListBuilder.create().texOffs(68, 14).addBox(-6.0F, -1.0F, -2.0F, 6.0F, 1.0F, 4.0F), PartPose.offsetAndRotation(-8.0F, -3.0F, -3.0F, 0.0F, 0.0F, -0.7F));
        head.addOrReplaceChild("ear2", CubeListBuilder.create().texOffs(68, 14).mirror().addBox(0.0F, -1.0F, -2.0F, 6.0F, 1.0F, 4.0F), PartPose.offsetAndRotation(8.0F, -3.0F, -3.0F, 0.0F, 0.0F, 0.7F));
        PartDefinition frontLeg1 = chest.addOrReplaceChild("front_leg1", CubeListBuilder.create().texOffs(88, 0).addBox(-4.0F, 0.0F, -4.0F, 8.0F, 10.0F, 8.0F), PartPose.offset(-7.0F, 8.0F, -8.0F));
        PartDefinition frontLeg2 = chest.addOrReplaceChild("front_leg2", CubeListBuilder.create().texOffs(88, 0).mirror().addBox(-4.0F, 0.0F, -4.0F, 8.0F, 10.0F, 8.0F), PartPose.offset(7.0F, 8.0F, -8.0F));
        frontLeg1.addOrReplaceChild("front_foreleg1", CubeListBuilder.create().texOffs(68, 20).addBox(-4.5F, 0.0F, -4.5F, 9.0F, 9.0F, 9.0F), PartPose.offset(0.0F, 10.0F, 0.0F));
        frontLeg2.addOrReplaceChild("front_foreleg2", CubeListBuilder.create().texOffs(68, 20).mirror().addBox(-4.5F, 0.0F, -4.5F, 9.0F, 9.0F, 9.0F), PartPose.offset(0.0F, 10.0F, 0.0F));
        PartDefinition hindLeg1 = body.addOrReplaceChild("hind_leg1", CubeListBuilder.create().texOffs(104, 20).addBox(-3.0F, 0.0F, -3.0F, 6.0F, 10.0F, 6.0F), PartPose.offset(-5.0F, 6.0F, 10.0F));
        PartDefinition hindLeg2 = body.addOrReplaceChild("hind_leg2", CubeListBuilder.create().texOffs(104, 20).mirror().addBox(-3.0F, 0.0F, -3.0F, 6.0F, 10.0F, 6.0F), PartPose.offset(5.0F, 6.0F, 10.0F));
        hindLeg1.addOrReplaceChild("hind_foreleg1", CubeListBuilder.create().texOffs(104, 36).addBox(-3.0F, 0.0F, -3.0F, 6.0F, 10.0F, 6.0F), PartPose.offset(0.0F, 9.5F, 0.0F));
        hindLeg2.addOrReplaceChild("hind_foreleg2", CubeListBuilder.create().texOffs(104, 36).mirror().addBox(-3.0F, 0.0F, -3.0F, 6.0F, 10.0F, 6.0F), PartPose.offset(0.0F, 9.5F, 0.0F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    /** An enraged hoglin glows red. */
    @Override
    public void renderToBuffer(com.mojang.blaze3d.vertex.PoseStack poseStack, com.mojang.blaze3d.vertex.VertexConsumer buffer, int packedLight, int packedOverlay, int color) {
        super.renderToBuffer(poseStack, buffer, packedLight, packedOverlay, this.enraged ? net.minecraft.util.FastColor.ARGB32.multiply(color, 0xFFFF8A80) : color);
    }

    @Override
    public void setupAnim(MutantHoglin entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        this.reset();
        this.enraged = entity.isEnraged();
        float gait = 0.6F;
        float amount = limbSwingAmount;
        float gore = this.time(entity, MutantHoglin.GORE);
        float charge = this.time(entity, MutantHoglin.CHARGE);
        float roar = this.time(entity, MutantHoglin.ROAR);
        if (gore >= 0.0F) {
            float dip = pose(gore, 0.0F, 4.0F, 4.0F, 6.0F);
            float toss = pose(gore, 4.0F, 7.0F, 9.0F, 16.0F);
            this.head.xRot += dip * 0.5F - toss * 1.1F;
            this.chest.xRot += dip * 0.15F - toss * 0.2F;
            this.frontLeg1.xRot -= toss * 0.3F;
            this.frontLeg2.xRot -= toss * 0.3F;
        } else if (charge >= 0.0F) {
            float lower = pose(charge, 0.0F, 6.0F, 40.0F, 46.0F);
            this.head.xRot += lower * 0.35F;
            this.ear1.zRot += lower * 0.5F;
            this.ear2.zRot -= lower * 0.5F;
            if (charge < 14.0F) {
                float scrape = Mth.sin(charge * 1.2F) * lower;
                this.frontLeg1.xRot += scrape * 0.5F;
                this.frontForeleg1.xRot -= Math.max(0.0F, scrape) * 0.5F;
                this.body.xRot += lower * 0.1F;
            } else if (charge < 42.0F) {
                limbSwing = ageInTicks * 1.6F;
                amount = 1.0F;
                gait = 0.9F;
            }
        } else if (roar >= 0.0F) {
            float rear = pose(roar, 0.0F, 8.0F, 18.0F, 28.0F);
            this.body.xRot -= rear * 0.35F;
            this.chest.xRot -= rear * 0.2F;
            this.head.xRot -= rear * 0.9F;
            this.frontLeg1.xRot -= rear * 0.8F;
            this.frontLeg2.xRot -= rear * 0.6F;
            this.hindLeg1.xRot += rear * 0.35F;
            this.hindLeg2.xRot += rear * 0.35F;
            this.head.zRot += Mth.sin(roar * 1.5F) * 0.06F * rear;
        }
        float walk = Mth.cos(limbSwing * gait) * amount;
        float walkOpposite = Mth.cos(limbSwing * gait + PI) * amount;
        this.frontLeg1.xRot += walk * 1.0F;
        this.frontLeg2.xRot += walkOpposite * 1.0F;
        this.frontForeleg1.xRot += Math.max(0.0F, -walk) * 0.6F;
        this.frontForeleg2.xRot += Math.max(0.0F, -walkOpposite) * 0.6F;
        this.hindLeg1.xRot += walkOpposite * 1.0F;
        this.hindLeg2.xRot += walk * 1.0F;
        this.body.y += Math.abs(Mth.sin(limbSwing * gait)) * amount * -1.5F;
        this.chest.zRot += walk * 0.04F;
        this.head.yRot += netHeadYaw * Mth.DEG_TO_RAD * 0.6F;
        this.head.zRot += Mth.sin(ageInTicks * 0.1F) * 0.02F;
        this.ear1.zRot += Mth.sin(ageInTicks * 0.2F) * 0.08F;
        this.ear2.zRot -= Mth.sin(ageInTicks * 0.2F) * 0.08F;
        this.chest.xRot += Mth.sin(ageInTicks * 0.08F) * 0.02F;
        if (this.enraged) {
            this.body.zRot += Mth.sin(ageInTicks * 2.5F) * 0.02F;
            this.head.xRot += Mth.sin(ageInTicks * 1.7F) * 0.04F;
        }
        if (entity.deathTime > 0) {
            float fall = ramp(entity.deathTime + this.partialTick, 0.0F, 15.0F);
            this.head.xRot += fall * 0.4F;
            this.frontLeg1.xRot -= fall * 0.5F;
            this.frontLeg2.xRot -= fall * 0.5F;
        }
    }
}
