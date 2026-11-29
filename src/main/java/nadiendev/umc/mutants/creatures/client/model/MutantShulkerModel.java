package nadiendev.umc.mutants.creatures.client.model;

import nadiendev.umc.mutants.creatures.entity.MutantShulker;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

/**
 * Mutant Shulker: a swollen shulker shell on two stubby legs, two big arms pushed out of the gap of the shell, and the
 * head peeking out of the lid when it opens.
 */
public class MutantShulkerModel extends MutantCreatureModel<MutantShulker> {

    private final ModelPart base;
    private final ModelPart lid;
    private final ModelPart head;
    private final ModelPart arm1;
    private final ModelPart arm2;
    private final ModelPart forearm1;
    private final ModelPart forearm2;
    private final ModelPart leg1;
    private final ModelPart leg2;

    public MutantShulkerModel(ModelPart root) {
        super(root);
        this.base = root.getChild("base");
        this.lid = this.base.getChild("lid");
        this.head = this.base.getChild("head");
        this.arm1 = this.base.getChild("arm1");
        this.arm2 = this.base.getChild("arm2");
        this.forearm1 = this.arm1.getChild("forearm1");
        this.forearm2 = this.arm2.getChild("forearm2");
        this.leg1 = this.base.getChild("leg1");
        this.leg2 = this.base.getChild("leg2");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition base = root.addOrReplaceChild("base", CubeListBuilder.create().texOffs(0, 34).addBox(-10.0F, -9.0F, -10.0F, 20.0F, 9.0F, 20.0F), PartPose.offset(0.0F, 16.0F, 0.0F));
        base.addOrReplaceChild("lid", CubeListBuilder.create().texOffs(0, 0).addBox(-10.0F, -14.0F, -20.0F, 20.0F, 14.0F, 20.0F), PartPose.offset(0.0F, -9.0F, 10.0F));
        base.addOrReplaceChild("flesh", CubeListBuilder.create().texOffs(24, 63).addBox(-7.0F, -6.0F, -7.0F, 14.0F, 6.0F, 14.0F), PartPose.offset(0.0F, -9.0F, 0.0F));
        base.addOrReplaceChild("head", CubeListBuilder.create().texOffs(80, 0).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F), PartPose.offset(0.0F, -7.0F, -1.0F));
        PartDefinition arm1 = base.addOrReplaceChild("arm1", CubeListBuilder.create().texOffs(80, 16).addBox(-3.0F, 0.0F, -3.0F, 6.0F, 12.0F, 6.0F), PartPose.offsetAndRotation(-11.0F, -7.0F, -1.0F, -0.5F, 0.0F, 0.5F));
        PartDefinition arm2 = base.addOrReplaceChild("arm2", CubeListBuilder.create().texOffs(80, 16).mirror().addBox(-3.0F, 0.0F, -3.0F, 6.0F, 12.0F, 6.0F), PartPose.offsetAndRotation(11.0F, -7.0F, -1.0F, -0.5F, 0.0F, -0.5F));
        arm1.addOrReplaceChild("forearm1", CubeListBuilder.create().texOffs(80, 34).addBox(-3.5F, 0.0F, -3.5F, 7.0F, 12.0F, 7.0F), PartPose.offsetAndRotation(0.0F, 11.0F, 0.0F, -0.9F, 0.0F, -0.3F));
        arm2.addOrReplaceChild("forearm2", CubeListBuilder.create().texOffs(80, 34).mirror().addBox(-3.5F, 0.0F, -3.5F, 7.0F, 12.0F, 7.0F), PartPose.offsetAndRotation(0.0F, 11.0F, 0.0F, -0.9F, 0.0F, 0.3F));
        base.addOrReplaceChild("leg1", CubeListBuilder.create().texOffs(0, 63).addBox(-3.0F, 0.0F, -3.0F, 6.0F, 8.0F, 6.0F), PartPose.offset(-5.0F, 0.0F, 1.0F));
        base.addOrReplaceChild("leg2", CubeListBuilder.create().texOffs(0, 63).mirror().addBox(-3.0F, 0.0F, -3.0F, 6.0F, 8.0F, 6.0F), PartPose.offset(5.0F, 0.0F, 1.0F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    @Override
    public void setupAnim(MutantShulker entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        this.reset();
        float open = entity.getOpenness(this.partialTick);
        float still = 1.0F;
        float bullets = this.time(entity, MutantShulker.BULLETS);
        float slam = this.time(entity, MutantShulker.SLAM);
        float blink = this.time(entity, MutantShulker.BLINK);
        float pulse = this.time(entity, MutantShulker.PULSE);
        if (bullets >= 0.0F) {
            float spread = pose(bullets, 0.0F, 6.0F, 26.0F, 32.0F);
            float kick = Math.max(0.0F, Mth.cos((bullets - 10.0F) / 6.0F * PI * 2.0F)) * spread;
            this.arm1.zRot += spread * 0.6F;
            this.arm2.zRot -= spread * 0.6F;
            this.arm1.xRot += spread * 0.3F;
            this.arm2.xRot += spread * 0.3F;
            this.head.xRot -= kick * 0.3F;
            this.lid.xRot -= kick * 0.15F;
            still = 0.3F;
        } else if (slam >= 0.0F) {
            float up = pose(slam, 0.0F, 9.0F, 9.0F, 12.0F);
            float down = pose(slam, 9.0F, 12.0F, 15.0F, 24.0F);
            this.arm1.xRot -= up * 2.6F + down * 1.2F;
            this.arm2.xRot -= up * 2.6F + down * 1.2F;
            this.arm1.zRot -= up * 0.3F;
            this.arm2.zRot += up * 0.3F;
            this.forearm1.xRot += up * 0.6F + down * 0.9F;
            this.forearm2.xRot += up * 0.6F + down * 0.9F;
            this.base.xRot += down * 0.25F - up * 0.1F;
            this.base.y += down * 1.5F;
            still = 0.0F;
        } else if (blink >= 0.0F) {
            float tuck = pose(blink, 0.0F, 6.0F, 12.0F, 18.0F);
            float squash = pose(blink, 6.0F, 9.0F, 11.0F, 14.0F);
            this.arm1.zRot -= tuck * 0.6F;
            this.arm2.zRot += tuck * 0.6F;
            this.arm1.xRot += tuck * 0.5F;
            this.arm2.xRot += tuck * 0.5F;
            this.forearm1.xRot -= tuck * 0.6F;
            this.forearm2.xRot -= tuck * 0.6F;
            float scale = 1.0F - squash * 0.6F;
            this.base.xScale = scale;
            this.base.yScale = 1.0F + squash * 0.3F;
            this.base.zScale = scale;
            still = 0.0F;
        } else if (pulse >= 0.0F) {
            float raise = pose(pulse, 0.0F, 12.0F, 16.0F, 28.0F);
            float shake = pose(pulse, 12.0F, 16.0F, 20.0F, 30.0F) * Mth.sin(pulse * 3.0F) * 0.08F;
            this.arm1.xRot -= raise * 2.2F;
            this.arm2.xRot -= raise * 2.2F;
            this.arm1.zRot += raise * 0.9F;
            this.arm2.zRot -= raise * 0.9F;
            this.base.zRot += shake;
            this.lid.xRot -= raise * 0.4F;
            still = 0.0F;
        }
        // The lid and the head follow how far the shell is open.
        this.lid.xRot -= open * 0.85F;
        this.head.y -= open * 6.0F;
        this.head.yRot += netHeadYaw * Mth.DEG_TO_RAD * open;
        this.head.xRot += headPitch * Mth.DEG_TO_RAD * open;
        float walk = walk(limbSwing, limbSwingAmount, 0.6F, 0.0F) * still;
        this.leg1.xRot += walk * 1.0F;
        this.leg2.xRot -= walk * 1.0F;
        this.base.zRot += walk * 0.06F;
        this.base.y -= Math.abs(walk) * 1.0F;
        this.arm1.xRot -= walk * 0.4F;
        this.arm2.xRot += walk * 0.4F;
        float breathe = Mth.sin(ageInTicks * 0.08F);
        this.arm1.zRot -= breathe * 0.04F;
        this.arm2.zRot += breathe * 0.04F;
        if (entity.deathTime > 0) {
            float fall = ramp(entity.deathTime + this.partialTick, 0.0F, 15.0F);
            this.lid.xRot += 0.85F * open * fall;
            this.arm1.zRot += fall * 0.8F;
            this.arm2.zRot -= fall * 0.8F;
        }
    }
}
