package nadiendev.umc.mutants.bosses.twilight.client;

import nadiendev.umc.mutants.bosses.twilight.MutantLich;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

/**
 * The Archnecromancer: the robed, crowned skeleton of the Lich with two giant skeletal arms growing from its back and
 * eight runic shields circling it.
 */
public class ArchnecromancerModel extends HierarchicalModel<MutantLich> {

    private final ModelPart root;
    private final ModelPart body;
    private final ModelPart head;
    private final ModelPart leftArm;
    private final ModelPart rightArm;
    private final ModelPart[] giantArms = new ModelPart[2];
    private final ModelPart[] forearms = new ModelPart[2];
    private final ModelPart[] shields = new ModelPart[MutantLich.MAX_SHIELDS];

    public ArchnecromancerModel(ModelPart root) {
        this.root = root;
        this.body = root.getChild("body");
        this.head = this.body.getChild("head");
        this.leftArm = this.body.getChild("left_arm");
        this.rightArm = this.body.getChild("right_arm");
        for (int i = 0; i < 2; i++) {
            this.giantArms[i] = this.body.getChild("giant_arm" + i);
            this.forearms[i] = this.giantArms[i].getChild("forearm");
        }
        for (int i = 0; i < this.shields.length; i++) {
            this.shields[i] = root.getChild("shield" + i);
        }
    }

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-5.0F, -12.0F, -3.0F, 10, 12, 6) // tex:robe
                .texOffs(0, 32).addBox(-6.0F, 0.0F, -4.0F, 12, 14, 8) // tex:robe
                , PartPose.offset(0.0F, 10.0F, 0.0F));
        PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(40, 0).addBox(-4.0F, -8.0F, -4.0F, 8, 8, 8) // tex:bone
                , PartPose.offset(0.0F, -12.0F, 0.0F));
        for (int i = 0; i < 4; i++) {
            float x = -3.0F + i * 2.0F;
            head.addOrReplaceChild("crown" + i, CubeListBuilder.create()
                    .texOffs(72, 0).addBox(-0.5F, -4.0F, -0.5F, 1, 4, 1) // tex:gold
                    , PartPose.offsetAndRotation(x, -8.0F, -3.5F, -0.2F, 0.0F, (i - 1.5F) * 0.2F));
        }
        body.addOrReplaceChild("left_arm", CubeListBuilder.create()
                .texOffs(32, 18).addBox(-1.0F, 0.0F, -1.0F, 2, 12, 2) // tex:bone
                , PartPose.offset(6.0F, -11.0F, 0.0F));
        body.addOrReplaceChild("right_arm", CubeListBuilder.create()
                .texOffs(32, 18).mirror().addBox(-1.0F, 0.0F, -1.0F, 2, 12, 2) // tex:bone
                , PartPose.offset(-6.0F, -11.0F, 0.0F));
        for (int i = 0; i < 2; i++) {
            float side = i == 0 ? 1.0F : -1.0F;
            PartDefinition upper = body.addOrReplaceChild("giant_arm" + i, CubeListBuilder.create()
                    .texOffs(0, 56).mirror(i == 1).addBox(-2.0F, 0.0F, -2.0F, 4, 14, 4) // tex:bone
                    , PartPose.offset(side * 9.0F, -11.0F, 3.0F));
            PartDefinition fore = upper.addOrReplaceChild("forearm", CubeListBuilder.create()
                    .texOffs(16, 56).mirror(i == 1).addBox(-1.5F, 0.0F, -1.5F, 3, 12, 3) // tex:bone
                    , PartPose.offset(0.0F, 13.0F, 0.0F));
            PartDefinition hand = fore.addOrReplaceChild("hand", CubeListBuilder.create()
                    .texOffs(28, 56).mirror(i == 1).addBox(-3.0F, 0.0F, -3.0F, 6, 5, 6) // tex:bone
                    , PartPose.offset(0.0F, 11.0F, 0.0F));
            for (int f = 0; f < 3; f++) {
                hand.addOrReplaceChild("claw" + f, CubeListBuilder.create()
                        .texOffs(52, 56).addBox(-0.5F, 0.0F, -0.5F, 1, 5, 1) // tex:bone
                        , PartPose.offsetAndRotation(-2.0F + f * 2.0F, 5.0F, -2.0F, -0.4F, 0.0F, 0.0F));
            }
        }
        for (int i = 0; i < MutantLich.MAX_SHIELDS; i++) {
            root.addOrReplaceChild("shield" + i, CubeListBuilder.create()
                    .texOffs(64, 32).addBox(-4.0F, -5.0F, -0.5F, 8, 10, 1) // tex:rune
                    , PartPose.ZERO);
        }
        return LayerDefinition.create(mesh, 128, 128);
    }

    @Override
    public ModelPart root() {
        return this.root;
    }

    @Override
    public void setupAnim(MutantLich entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        this.root.getAllParts().forEach(ModelPart::resetPose);
        float t = entity.animation.time(ageInTicks - entity.tickCount);
        this.head.yRot = netHeadYaw * Mth.DEG_TO_RAD;
        this.head.xRot = headPitch * Mth.DEG_TO_RAD;
        this.body.xRot = 0.05F;
        float sway = Mth.sin(ageInTicks * 0.06F);
        this.leftArm.zRot = -0.15F - sway * 0.05F;
        this.rightArm.zRot = 0.15F + sway * 0.05F;
        for (int i = 0; i < 2; i++) {
            float side = i == 0 ? 1.0F : -1.0F;
            this.giantArms[i].zRot = side * (0.9F + sway * 0.1F);
            this.giantArms[i].xRot = -0.4F;
            this.forearms[i].xRot = -0.9F + Mth.sin(ageInTicks * 0.08F + i) * 0.1F;
            this.forearms[i].zRot = -side * 0.5F;
        }
        switch (entity.animation.id()) {
            case MutantLich.ORBS -> {
                ModelPart arm = ((int) t / 12) % 2 == 0 ? this.giantArms[0] : this.giantArms[1];
                arm.xRot -= 1.2F * Math.max(0.0F, Mth.sin((t % 12.0F) / 12.0F * Mth.PI));
            }
            case MutantLich.SUMMON, MutantLich.TRAPS -> {
                float raise = Mth.clamp(t / 10.0F, 0.0F, 1.0F);
                this.leftArm.xRot = this.rightArm.xRot = -2.6F * raise;
                this.giantArms[0].zRot += 0.6F * raise;
                this.giantArms[1].zRot -= 0.6F * raise;
                this.head.xRot -= 0.4F * raise;
            }
            case MutantLich.SLAM -> {
                float lift = t < 14 ? t / 14.0F : Math.max(0.0F, 1.0F - (t - 14.0F) / 4.0F);
                for (int i = 0; i < 2; i++) {
                    this.giantArms[i].xRot = -0.4F - 2.4F * lift + (t >= 14 ? 1.2F : 0.0F);
                    this.forearms[i].xRot = -0.3F * lift;
                }
            }
            case MutantLich.BLINK -> this.body.xRot += Mth.sin(t * 0.6F) * 0.2F;
            default -> {
            }
        }
        int shields = entity.getShields();
        for (int i = 0; i < this.shields.length; i++) {
            ModelPart shield = this.shields[i];
            float angle = ageInTicks * 0.05F + i * Mth.TWO_PI / this.shields.length;
            shield.visible = i < shields;
            shield.x = Mth.sin(angle) * 16.0F;
            shield.z = Mth.cos(angle) * 16.0F;
            shield.y = 4.0F + Mth.sin(ageInTicks * 0.1F + i) * 2.0F;
            shield.yRot = angle;
        }
    }
}
