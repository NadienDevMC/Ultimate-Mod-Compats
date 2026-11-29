package nadiendev.umc.mutants.creatures.client.model;

import nadiendev.umc.mutants.creatures.entity.MutantWolf;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

/**
 * Mutant Wolf: a wolf grown into a hunched beast, a shaggy front twice the size of its back, thick forelegs, a long
 * snout with a jaw that opens to bite and howl.
 */
public class MutantWolfModel extends MutantCreatureModel<MutantWolf> {

    private final ModelPart body;
    private final ModelPart chest;
    private final ModelPart head;
    private final ModelPart jaw;
    private final ModelPart ear1;
    private final ModelPart ear2;
    private final ModelPart frontLeg1;
    private final ModelPart frontLeg2;
    private final ModelPart frontForeleg1;
    private final ModelPart frontForeleg2;
    private final ModelPart hindLeg1;
    private final ModelPart hindLeg2;
    private final ModelPart hindForeleg1;
    private final ModelPart hindForeleg2;
    private final ModelPart tail;

    public MutantWolfModel(ModelPart root) {
        super(root);
        this.body = root.getChild("body");
        this.chest = this.body.getChild("chest");
        this.head = this.chest.getChild("head");
        this.jaw = this.head.getChild("jaw");
        this.ear1 = this.head.getChild("ear1");
        this.ear2 = this.head.getChild("ear2");
        this.frontLeg1 = this.chest.getChild("front_leg1");
        this.frontLeg2 = this.chest.getChild("front_leg2");
        this.frontForeleg1 = this.frontLeg1.getChild("front_foreleg1");
        this.frontForeleg2 = this.frontLeg2.getChild("front_foreleg2");
        this.hindLeg1 = this.body.getChild("hind_leg1");
        this.hindLeg2 = this.body.getChild("hind_leg2");
        this.hindForeleg1 = this.hindLeg1.getChild("hind_foreleg1");
        this.hindForeleg2 = this.hindLeg2.getChild("hind_foreleg2");
        this.tail = this.body.getChild("tail");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-5.0F, -5.0F, 0.0F, 10.0F, 10.0F, 14.0F), PartPose.offsetAndRotation(0.0F, 7.0F, 4.0F, -0.15F, 0.0F, 0.0F));
        PartDefinition chest = body.addOrReplaceChild("chest", CubeListBuilder.create().texOffs(0, 24).addBox(-8.0F, -9.0F, -12.0F, 16.0F, 16.0F, 13.0F), PartPose.offsetAndRotation(0.0F, -1.0F, 1.0F, 0.15F, 0.0F, 0.0F));
        PartDefinition head = chest.addOrReplaceChild("head", CubeListBuilder.create().texOffs(58, 24).addBox(-5.0F, -5.0F, -7.0F, 10.0F, 9.0F, 8.0F), PartPose.offsetAndRotation(0.0F, -3.0F, -12.0F, 0.15F, 0.0F, 0.0F));
        head.addOrReplaceChild("snout", CubeListBuilder.create().texOffs(94, 24).addBox(-2.5F, -2.0F, -6.0F, 5.0F, 5.0F, 6.0F), PartPose.offset(0.0F, 0.0F, -7.0F));
        head.addOrReplaceChild("jaw", CubeListBuilder.create().texOffs(94, 35).addBox(-2.5F, 0.0F, -6.0F, 5.0F, 2.0F, 6.0F), PartPose.offset(0.0F, 3.0F, -7.0F));
        head.addOrReplaceChild("ear1", CubeListBuilder.create().texOffs(48, 0).addBox(-1.5F, -3.0F, -0.5F, 3.0F, 3.0F, 1.0F), PartPose.offsetAndRotation(-3.0F, -5.0F, -2.0F, 0.0F, 0.0F, -0.2F));
        head.addOrReplaceChild("ear2", CubeListBuilder.create().texOffs(48, 0).mirror().addBox(-1.5F, -3.0F, -0.5F, 3.0F, 3.0F, 1.0F), PartPose.offsetAndRotation(3.0F, -5.0F, -2.0F, 0.0F, 0.0F, 0.2F));
        PartDefinition frontLeg1 = chest.addOrReplaceChild("front_leg1", CubeListBuilder.create().texOffs(56, 0).addBox(-2.5F, 0.0F, -2.5F, 5.0F, 11.0F, 5.0F), PartPose.offset(-6.0F, -2.0F, -6.0F));
        PartDefinition frontLeg2 = chest.addOrReplaceChild("front_leg2", CubeListBuilder.create().texOffs(56, 0).mirror().addBox(-2.5F, 0.0F, -2.5F, 5.0F, 11.0F, 5.0F), PartPose.offset(6.0F, -2.0F, -6.0F));
        frontLeg1.addOrReplaceChild("front_foreleg1", CubeListBuilder.create().texOffs(76, 0).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 9.0F, 4.0F), PartPose.offset(0.0F, 10.5F, 0.0F));
        frontLeg2.addOrReplaceChild("front_foreleg2", CubeListBuilder.create().texOffs(76, 0).mirror().addBox(-2.0F, 0.0F, -2.0F, 4.0F, 9.0F, 4.0F), PartPose.offset(0.0F, 10.5F, 0.0F));
        PartDefinition hindLeg1 = body.addOrReplaceChild("hind_leg1", CubeListBuilder.create().texOffs(92, 0).addBox(-2.0F, 0.0F, -2.5F, 4.0F, 8.0F, 5.0F), PartPose.offsetAndRotation(-3.5F, 3.0F, 12.0F, 0.55F, 0.0F, 0.0F));
        PartDefinition hindLeg2 = body.addOrReplaceChild("hind_leg2", CubeListBuilder.create().texOffs(92, 0).mirror().addBox(-2.0F, 0.0F, -2.5F, 4.0F, 8.0F, 5.0F), PartPose.offsetAndRotation(3.5F, 3.0F, 12.0F, 0.55F, 0.0F, 0.0F));
        hindLeg1.addOrReplaceChild("hind_foreleg1", CubeListBuilder.create().texOffs(110, 0).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 8.0F, 3.0F), PartPose.offsetAndRotation(0.0F, 7.5F, 0.0F, -0.7F, 0.0F, 0.0F));
        hindLeg2.addOrReplaceChild("hind_foreleg2", CubeListBuilder.create().texOffs(110, 0).mirror().addBox(-1.5F, 0.0F, -1.5F, 3.0F, 8.0F, 3.0F), PartPose.offsetAndRotation(0.0F, 7.5F, 0.0F, -0.7F, 0.0F, 0.0F));
        body.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(58, 41).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 12.0F, 3.0F), PartPose.offsetAndRotation(0.0F, -3.0F, 14.0F, 0.9F, 0.0F, 0.0F));
        return LayerDefinition.create(mesh, 128, 64);
    }

    @Override
    public void setupAnim(MutantWolf entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        this.reset();
        float still = 1.0F;
        float bite = this.time(entity, MutantWolf.BITE);
        float pounce = this.time(entity, MutantWolf.POUNCE);
        float howl = this.time(entity, MutantWolf.HOWL);
        if (bite >= 0.0F) {
            float open = pose(bite, 0.0F, 4.0F, 4.0F, 6.0F);
            float snap = pose(bite, 4.0F, 6.0F, 8.0F, 14.0F);
            this.jaw.xRot += open * 0.9F;
            this.head.xRot -= open * 0.3F - snap * 0.3F;
            this.head.z -= snap * 3.0F;
            this.chest.xRot += snap * 0.15F;
            still = 0.5F;
        } else if (pounce >= 0.0F) {
            float crouch = pose(pounce, 0.0F, 6.0F, 6.0F, 8.0F);
            float leap = pose(pounce, 6.0F, 9.0F, 14.0F, 22.0F);
            this.body.y += crouch * 3.0F;
            this.body.xRot += crouch * 0.15F - leap * 0.2F;
            this.frontLeg1.xRot -= leap * 1.2F - crouch * 0.4F;
            this.frontLeg2.xRot -= leap * 1.2F - crouch * 0.4F;
            this.frontForeleg1.xRot += crouch * 0.6F;
            this.frontForeleg2.xRot += crouch * 0.6F;
            this.hindLeg1.xRot += leap * 0.8F;
            this.hindLeg2.xRot += leap * 0.8F;
            this.jaw.xRot += leap * 0.8F;
            this.ear1.zRot -= leap * 0.4F;
            this.ear2.zRot += leap * 0.4F;
            still = 0.0F;
        } else if (howl >= 0.0F) {
            float raise = pose(howl, 0.0F, 8.0F, 32.0F, 40.0F);
            this.head.xRot -= raise * 1.2F;
            this.chest.xRot -= raise * 0.3F;
            this.jaw.xRot += pose(howl, 8.0F, 12.0F, 30.0F, 36.0F) * 0.7F;
            this.hindLeg1.xRot -= raise * 0.6F;
            this.hindLeg2.xRot -= raise * 0.6F;
            this.body.y += raise * 2.0F;
            still = 0.0F;
        }
        if (entity.isInSittingPose()) {
            this.body.xRot -= 0.5F;
            this.body.y += 3.0F;
            this.chest.xRot += 0.2F;
            this.hindLeg1.xRot -= 1.3F;
            this.hindLeg2.xRot -= 1.3F;
            this.hindForeleg1.xRot += 0.9F;
            this.hindForeleg2.xRot += 0.9F;
            this.frontLeg1.xRot += 0.5F;
            this.frontLeg2.xRot += 0.5F;
            still = 0.0F;
        }
        float walk = Mth.cos(limbSwing * 0.7F) * limbSwingAmount * still;
        float walkOpposite = Mth.cos(limbSwing * 0.7F + PI) * limbSwingAmount * still;
        this.frontLeg1.xRot += walk * 1.1F;
        this.frontLeg2.xRot += walkOpposite * 1.1F;
        this.frontForeleg1.xRot += Math.max(0.0F, -walk) * 0.7F;
        this.frontForeleg2.xRot += Math.max(0.0F, -walkOpposite) * 0.7F;
        this.hindLeg1.xRot += walkOpposite * 1.0F;
        this.hindLeg2.xRot += walk * 1.0F;
        this.body.y -= Math.abs(Mth.sin(limbSwing * 0.7F)) * limbSwingAmount * 1.5F * still;
        float tailWag = entity.isTame() ? Mth.cos(ageInTicks * 0.6F) * 0.3F : Mth.sin(ageInTicks * 0.1F) * 0.1F;
        this.tail.yRot += tailWag;
        this.tail.xRot += limbSwingAmount * 0.3F;
        this.head.yRot += netHeadYaw * Mth.DEG_TO_RAD * 0.8F;
        this.head.xRot += headPitch * Mth.DEG_TO_RAD * 0.7F;
        this.chest.xRot += Mth.sin(ageInTicks * 0.12F) * 0.02F;
        if (entity.deathTime > 0) {
            float fall = ramp(entity.deathTime + this.partialTick, 0.0F, 15.0F);
            this.head.xRot += fall * 0.5F;
            this.jaw.xRot += fall * 0.4F;
        }
    }
}
