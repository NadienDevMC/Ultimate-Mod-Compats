package nadiendev.umc.mutants.creatures.client.model;

import nadiendev.umc.mutants.creatures.entity.MutantBlaze;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

/**
 * Mutant Blaze: a big blaze head over a burning core with two heavy arms of fused rods, three rings of rods spinning
 * around it and up to three shields of plated rods orbiting further out.
 */
public class MutantBlazeModel extends MutantCreatureModel<MutantBlaze> {

    private static final int RODS = 12;
    private final ModelPart core;
    private final ModelPart head;
    private final ModelPart arm1;
    private final ModelPart arm2;
    private final ModelPart forearm1;
    private final ModelPart forearm2;
    private final ModelPart tail1;
    private final ModelPart tail2;
    private final ModelPart[] rods = new ModelPart[RODS];
    private final ModelPart[] shields = new ModelPart[MutantBlaze.MAX_SHIELDS];

    public MutantBlazeModel(ModelPart root) {
        super(root);
        this.core = root.getChild("core");
        this.head = this.core.getChild("head");
        this.arm1 = this.core.getChild("arm1");
        this.arm2 = this.core.getChild("arm2");
        this.forearm1 = this.arm1.getChild("forearm1");
        this.forearm2 = this.arm2.getChild("forearm2");
        this.tail1 = this.core.getChild("tail1");
        this.tail2 = this.tail1.getChild("tail2");
        for (int i = 0; i < RODS; i++) {
            this.rods[i] = root.getChild("rod" + i);
        }
        for (int i = 0; i < this.shields.length; i++) {
            this.shields[i] = root.getChild("shield" + i);
        }
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition core = root.addOrReplaceChild("core", CubeListBuilder.create().texOffs(40, 0).addBox(-4.0F, -8.0F, -3.0F, 8.0F, 8.0F, 6.0F), PartPose.offsetAndRotation(0.0F, 4.0F, 0.0F, 0.15F, 0.0F, 0.0F));
        core.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0).addBox(-5.0F, -10.0F, -5.0F, 10.0F, 10.0F, 10.0F), PartPose.offsetAndRotation(0.0F, -7.0F, -1.0F, -0.15F, 0.0F, 0.0F));
        PartDefinition arm1 = core.addOrReplaceChild("arm1", CubeListBuilder.create().texOffs(68, 0).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 12.0F, 3.0F), PartPose.offsetAndRotation(-5.0F, -6.0F, 0.0F, -0.3F, 0.0F, 0.6F));
        PartDefinition arm2 = core.addOrReplaceChild("arm2", CubeListBuilder.create().texOffs(68, 0).mirror().addBox(-1.5F, 0.0F, -1.5F, 3.0F, 12.0F, 3.0F), PartPose.offsetAndRotation(5.0F, -6.0F, 0.0F, -0.3F, 0.0F, -0.6F));
        PartDefinition forearm1 = arm1.addOrReplaceChild("forearm1", CubeListBuilder.create().texOffs(80, 0).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F), PartPose.offsetAndRotation(0.0F, 11.0F, 0.0F, -0.8F, 0.0F, -0.4F));
        PartDefinition forearm2 = arm2.addOrReplaceChild("forearm2", CubeListBuilder.create().texOffs(80, 0).mirror().addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F), PartPose.offsetAndRotation(0.0F, 11.0F, 0.0F, -0.8F, 0.0F, 0.4F));
        forearm1.addOrReplaceChild("fist1", CubeListBuilder.create().texOffs(96, 0).addBox(-2.5F, 0.0F, -2.5F, 5.0F, 4.0F, 5.0F), PartPose.offset(0.0F, 11.0F, 0.0F));
        forearm2.addOrReplaceChild("fist2", CubeListBuilder.create().texOffs(96, 0).mirror().addBox(-2.5F, 0.0F, -2.5F, 5.0F, 4.0F, 5.0F), PartPose.offset(0.0F, 11.0F, 0.0F));
        PartDefinition tail1 = core.addOrReplaceChild("tail1", CubeListBuilder.create().texOffs(8, 20).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 10.0F, 3.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.2F, 0.0F, 0.0F));
        tail1.addOrReplaceChild("tail2", CubeListBuilder.create().texOffs(8, 20).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 10.0F, 3.0F), PartPose.offsetAndRotation(0.0F, 9.0F, 0.0F, 0.3F, 0.0F, 0.0F));
        for (int i = 0; i < RODS; i++) {
            root.addOrReplaceChild("rod" + i, CubeListBuilder.create().texOffs(0, 20).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 8.0F, 2.0F), PartPose.ZERO);
        }
        for (int i = 0; i < MutantBlaze.MAX_SHIELDS; i++) {
            root.addOrReplaceChild("shield" + i, CubeListBuilder.create().texOffs(20, 20).addBox(-4.0F, -5.0F, -0.5F, 8.0F, 10.0F, 1.0F), PartPose.ZERO);
        }
        return LayerDefinition.create(mesh, 128, 64);
    }

    @Override
    public void setupAnim(MutantBlaze entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        this.reset();
        float spin = 1.0F;
        float volley = this.time(entity, MutantBlaze.VOLLEY);
        float meteor = this.time(entity, MutantBlaze.METEOR);
        float inferno = this.time(entity, MutantBlaze.INFERNO);
        if (volley >= 0.0F) {
            float aim = pose(volley, 0.0F, 6.0F, 34.0F, 40.0F);
            float recoil = Math.max(0.0F, Mth.cos((volley - 10.0F) / 10.0F * PI * 2.0F)) * aim;
            this.arm1.xRot -= aim * 1.1F - recoil * 0.3F;
            this.arm2.xRot -= aim * 1.1F - recoil * 0.3F;
            this.arm1.zRot -= aim * 0.4F;
            this.arm2.zRot += aim * 0.4F;
            this.forearm1.xRot += aim * 0.5F;
            this.forearm2.xRot += aim * 0.5F;
            spin = 1.0F + aim;
        } else if (meteor >= 0.0F) {
            float raise = pose(meteor, 4.0F, 14.0F, 28.0F, 31.0F);
            float hurl = pose(meteor, 28.0F, 31.0F, 34.0F, 46.0F);
            this.arm1.xRot -= raise * 2.8F + hurl * 1.2F;
            this.arm2.xRot -= raise * 2.8F + hurl * 1.2F;
            this.arm1.zRot -= raise * 0.4F;
            this.arm2.zRot += raise * 0.4F;
            this.forearm1.xRot += raise * 0.4F;
            this.forearm2.xRot += raise * 0.4F;
            this.forearm1.zRot += raise * 0.4F;
            this.forearm2.zRot -= raise * 0.4F;
            this.head.xRot -= raise * 0.4F - hurl * 0.3F;
            this.core.xRot += hurl * 0.4F - raise * 0.2F;
            spin = 1.0F + raise * 2.0F;
        } else if (inferno >= 0.0F) {
            float gather = pose(inferno, 0.0F, 10.0F, 10.0F, 13.0F);
            float burst = pose(inferno, 10.0F, 13.0F, 20.0F, 30.0F);
            this.arm1.zRot -= gather * 0.6F - burst * 1.0F;
            this.arm2.zRot += gather * 0.6F - burst * 1.0F;
            this.arm1.xRot += gather * 0.3F;
            this.arm2.xRot += gather * 0.3F;
            this.forearm1.xRot += gather * 0.6F;
            this.forearm2.xRot += gather * 0.6F;
            this.core.xRot += gather * 0.3F - burst * 0.3F;
            this.head.xRot -= burst * 0.4F;
            this.core.y -= burst * 2.0F;
            spin = 1.0F + gather * 3.0F + burst * 2.0F;
        }
        float bob = Mth.sin(ageInTicks * 0.1F);
        this.core.y += bob * 0.8F;
        this.arm1.zRot += bob * 0.05F;
        this.arm2.zRot -= bob * 0.05F;
        this.tail1.xRot += Mth.sin(ageInTicks * 0.15F) * 0.1F + limbSwingAmount * 0.5F;
        this.tail2.xRot += Mth.sin(ageInTicks * 0.15F - 0.8F) * 0.15F;
        this.head.yRot += netHeadYaw * Mth.DEG_TO_RAD;
        this.head.xRot += headPitch * Mth.DEG_TO_RAD;
        // Three rings of rods like the blaze, wider and spinning faster while it attacks.
        float angle = ageInTicks * PI * -0.1F * spin;
        for (int i = 0; i < 4; i++) {
            this.rods[i].y = -6.0F + Mth.cos((i * 2 + ageInTicks) * 0.25F);
            this.rods[i].x = Mth.cos(angle) * 10.0F;
            this.rods[i].z = Mth.sin(angle) * 10.0F;
            angle += PI * 0.5F;
        }
        angle = PI * 0.25F + ageInTicks * PI * 0.06F * spin;
        for (int i = 4; i < 8; i++) {
            this.rods[i].y = 2.0F + Mth.cos((i * 2 + ageInTicks) * 0.25F);
            this.rods[i].x = Mth.cos(angle) * 8.0F;
            this.rods[i].z = Mth.sin(angle) * 8.0F;
            angle += PI * 0.5F;
        }
        angle = PI * 0.15F + ageInTicks * PI * -0.04F * spin;
        for (int i = 8; i < RODS; i++) {
            this.rods[i].y = 10.0F + Mth.cos((i * 1.5F + ageInTicks) * 0.5F);
            this.rods[i].x = Mth.cos(angle) * 5.5F;
            this.rods[i].z = Mth.sin(angle) * 5.5F;
            angle += PI * 0.5F;
        }
        int shields = entity.getShields();
        float flash = Mth.clamp(1.0F - (entity.shieldBreakTicks + this.partialTick) / 10.0F, 0.0F, 1.0F);
        angle = ageInTicks * 0.04F;
        for (int i = 0; i < this.shields.length; i++) {
            ModelPart shield = this.shields[i];
            boolean breaking = i == shields && flash > 0.0F;
            shield.visible = i < shields || breaking;
            float a = angle + i * PI * 2.0F / this.shields.length;
            float radius = 15.0F + (breaking ? (1.0F - flash) * 8.0F : 0.0F);
            shield.x = Mth.sin(a) * radius;
            shield.z = Mth.cos(a) * radius;
            shield.y = 0.0F + Mth.sin(ageInTicks * 0.08F + i * 2.0F) * 2.0F;
            shield.yRot = a;
            shield.xRot = breaking ? (1.0F - flash) * 1.2F : 0.0F;
        }
    }
}
