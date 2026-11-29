package nadiendev.umc.mutants.bosses.twilight.client;

import nadiendev.umc.mutants.bosses.twilight.MutantThor;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

/**
 * Lord of the Storm: a hunched giant in the Mutant Monsters way (huge arms, small legs), with a winged helmet, a braided
 * beard, a cape and Mjölnir in the right hand (hidden while it is thrown).
 */
public class StormLordModel extends HierarchicalModel<MutantThor> {

    private final ModelPart root;
    private final ModelPart torso;
    private final ModelPart head;
    private final ModelPart cape;
    private final ModelPart leftArm;
    private final ModelPart rightArm;
    private final ModelPart leftFore;
    private final ModelPart rightFore;
    private final ModelPart hammer;
    private final ModelPart leftLeg;
    private final ModelPart rightLeg;

    public StormLordModel(ModelPart root) {
        this.root = root;
        this.torso = root.getChild("torso");
        this.head = this.torso.getChild("head");
        this.cape = this.torso.getChild("cape");
        this.leftArm = this.torso.getChild("left_arm");
        this.rightArm = this.torso.getChild("right_arm");
        this.leftFore = this.leftArm.getChild("fore");
        this.rightFore = this.rightArm.getChild("fore");
        this.hammer = this.rightFore.getChild("hammer");
        this.leftLeg = root.getChild("left_leg");
        this.rightLeg = root.getChild("right_leg");
    }

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("left_leg", CubeListBuilder.create()
                .texOffs(0, 48).addBox(-3.0F, 0.0F, -3.0F, 6, 14, 6) // tex:pants
                , PartPose.offset(4.0F, 10.0F, 0.0F));
        root.addOrReplaceChild("right_leg", CubeListBuilder.create()
                .texOffs(0, 48).mirror().addBox(-3.0F, 0.0F, -3.0F, 6, 14, 6) // tex:pants
                , PartPose.offset(-4.0F, 10.0F, 0.0F));
        PartDefinition torso = root.addOrReplaceChild("torso", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-9.0F, -16.0F, -5.0F, 18, 16, 10) // tex:skin
                .texOffs(56, 0).addBox(-9.5F, -16.5F, -5.5F, 19, 10, 11) // tex:armor
                , PartPose.offset(0.0F, 10.0F, 0.0F));
        PartDefinition head = torso.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(0, 26).addBox(-4.5F, -9.0F, -4.5F, 9, 9, 9) // tex:helmet
                .texOffs(54, 26).addBox(-4.0F, -2.0F, -5.5F, 8, 7, 3) // tex:beard
                , PartPose.offset(0.0F, -16.0F, -2.0F));
        head.addOrReplaceChild("left_wing", CubeListBuilder.create()
                .texOffs(36, 26).addBox(0.0F, -1.0F, -1.0F, 7, 2, 2) // tex:silver
                , PartPose.offsetAndRotation(4.5F, -6.0F, 0.0F, 0.0F, 0.3F, -0.7F));
        head.addOrReplaceChild("right_wing", CubeListBuilder.create()
                .texOffs(36, 26).mirror().addBox(-7.0F, -1.0F, -1.0F, 7, 2, 2) // tex:silver
                , PartPose.offsetAndRotation(-4.5F, -6.0F, 0.0F, 0.0F, -0.3F, 0.7F));
        torso.addOrReplaceChild("cape", CubeListBuilder.create()
                .texOffs(76, 26).addBox(-9.0F, 0.0F, 0.0F, 18, 22, 1) // tex:cape
                , PartPose.offset(0.0F, -16.0F, 5.0F));
        PartDefinition leftArm = torso.addOrReplaceChild("left_arm", CubeListBuilder.create()
                .texOffs(24, 48).addBox(-3.0F, -2.0F, -3.0F, 6, 14, 6) // tex:skin
                , PartPose.offset(12.0F, -14.0F, 0.0F));
        leftArm.addOrReplaceChild("fore", CubeListBuilder.create()
                .texOffs(48, 48).addBox(-3.5F, 0.0F, -3.5F, 7, 12, 7) // tex:bracer
                , PartPose.offset(0.0F, 12.0F, 0.0F));
        PartDefinition rightArm = torso.addOrReplaceChild("right_arm", CubeListBuilder.create()
                .texOffs(24, 48).mirror().addBox(-3.0F, -2.0F, -3.0F, 6, 14, 6) // tex:skin
                , PartPose.offset(-12.0F, -14.0F, 0.0F));
        PartDefinition rightFore = rightArm.addOrReplaceChild("fore", CubeListBuilder.create()
                .texOffs(48, 48).mirror().addBox(-3.5F, 0.0F, -3.5F, 7, 12, 7) // tex:bracer
                , PartPose.offset(0.0F, 12.0F, 0.0F));
        rightFore.addOrReplaceChild("hammer", CubeListBuilder.create()
                .texOffs(76, 50).addBox(-1.0F, 0.0F, -1.0F, 2, 12, 2) // tex:handle
                .texOffs(84, 50).addBox(-5.0F, 10.0F, -3.5F, 10, 7, 7) // tex:hammer
                , PartPose.offset(0.0F, 10.0F, -1.0F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    @Override
    public ModelPart root() {
        return this.root;
    }

    @Override
    public void setupAnim(MutantThor entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        this.root.getAllParts().forEach(ModelPart::resetPose);
        float t = entity.animation.time(ageInTicks - entity.tickCount);
        float walk = Mth.cos(limbSwing * 0.5F) * limbSwingAmount;
        this.leftLeg.xRot = walk;
        this.rightLeg.xRot = -walk;
        this.torso.xRot = 0.3F + Mth.sin(ageInTicks * 0.06F) * 0.03F;
        this.head.yRot = netHeadYaw * Mth.DEG_TO_RAD;
        this.head.xRot = headPitch * Mth.DEG_TO_RAD - 0.3F;
        this.cape.xRot = 0.1F + limbSwingAmount * 0.6F + Mth.sin(ageInTicks * 0.1F) * 0.05F;
        this.leftArm.xRot = -walk * 0.6F;
        this.rightArm.xRot = walk * 0.6F;
        this.leftArm.zRot = -0.15F;
        this.rightArm.zRot = 0.15F;
        this.leftFore.xRot = -0.3F;
        this.rightFore.xRot = -0.5F;
        this.hammer.visible = !entity.isHammerOut();
        switch (entity.animation.id()) {
            case MutantThor.THROW -> {
                float wind = t < 14 ? t / 14.0F : Math.max(0.0F, 1.0F - (t - 14.0F) / 4.0F);
                this.rightArm.xRot = -3.0F * wind + (t >= 14 ? -0.8F : 0.0F);
                this.torso.yRot = 0.5F * wind;
            }
            case MutantThor.LEAP -> {
                float crouch = t < 10 ? t / 10.0F : 0.0F;
                this.torso.xRot += 0.4F * crouch;
                this.leftArm.xRot = this.rightArm.xRot = t < 10 ? 0.5F : -2.8F;
            }
            case MutantThor.SMASH -> {
                float lift = t < 12 ? t / 12.0F : Math.max(0.0F, 1.0F - (t - 12.0F) / 3.0F);
                this.rightArm.xRot = this.leftArm.xRot = -3.0F * lift + (t >= 12 ? -0.6F : 0.0F);
                this.torso.xRot += t >= 12 ? 0.4F : -0.2F * lift;
            }
            case MutantThor.RUNES -> {
                float raise = Mth.clamp(t / 8.0F, 0.0F, 1.0F);
                this.rightArm.xRot = -3.1F * raise;
                this.leftArm.zRot = -1.2F * raise;
            }
            case MutantThor.BLINK -> this.rightArm.xRot = t > 8 ? -2.0F + (t - 8.0F) * 0.3F : 0.0F;
            case MutantThor.FINAL_BLOW -> {
                float charge = Mth.clamp(t / MutantThor.FINAL_BLOW_CHARGE, 0.0F, 1.0F);
                this.rightArm.xRot = this.leftArm.xRot = -3.1F;
                this.torso.xRot -= 0.3F * charge;
                this.torso.y += Mth.sin(ageInTicks * 2.0F) * 0.4F * charge;
            }
            case MutantThor.STUNNED -> {
                this.torso.xRot += 0.6F;
                this.head.xRot += 0.5F;
                this.leftArm.xRot = this.rightArm.xRot = 0.4F;
                this.torso.zRot = Mth.sin(ageInTicks * 0.3F) * 0.1F;
            }
            case MutantThor.ROAR -> {
                this.torso.xRot -= 0.4F;
                this.head.xRot -= 0.5F;
                this.leftArm.zRot = -1.0F;
                this.rightArm.zRot = 1.0F;
            }
            default -> {
            }
        }
    }
}
