package nadiendev.umc.mutants.ultimatebosses.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import nadiendev.umc.mutants.ultimatebosses.MutantUBProfile.Body;
import nadiendev.umc.mutants.ultimatebosses.entity.MutantMove;
import nadiendev.umc.mutants.ultimatebosses.entity.MutantUBBoss;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

/**
 * The Mutant Monsters style body of the mutant Ultimate Bosses: a hunched brute with a small head sunk between huge
 * shoulders and long two-part arms, animated in code. One layout for every boss (texture 128x128), so any player-like
 * UB skin can be converted to it; {@link Body} only changes the proportions (and adds a robe).
 *
 * <p>Texture layout (box UV): head 0,0 · hat 32,0 · chest 0,16 · waist 0,40 · right arm 64,16 · left arm 96,16 ·
 * right forearm 64,40 · left forearm 96,40 · right leg 0,64 · left leg 24,64 · right foreleg 0,84 · left foreleg 24,84 ·
 * robe 48,64.
 */
public class MutantUBModel extends EntityModel<MutantUBBoss> {

    private static final float PI = (float) Math.PI;

    private final Body body;
    private final ModelPart pelvis;
    private final ModelPart waist;
    private final ModelPart chest;
    private final ModelPart head;
    private final ModelPart rightArm;
    private final ModelPart leftArm;
    private final ModelPart rightForearm;
    private final ModelPart leftForearm;
    private final ModelPart rightLeg;
    private final ModelPart leftLeg;
    private final ModelPart rightForeleg;
    private final ModelPart leftForeleg;
    private final ModelPart robe;
    private float partialTick;

    public MutantUBModel(ModelPart root, Body body) {
        this.body = body;
        this.pelvis = root.getChild("pelvis");
        this.waist = pelvis.getChild("waist");
        this.chest = waist.getChild("chest");
        this.head = chest.getChild("head");
        this.rightArm = chest.getChild("right_arm");
        this.leftArm = chest.getChild("left_arm");
        this.rightForearm = rightArm.getChild("right_forearm");
        this.leftForearm = leftArm.getChild("left_forearm");
        this.rightLeg = pelvis.getChild("right_leg");
        this.leftLeg = pelvis.getChild("left_leg");
        this.rightForeleg = rightLeg.getChild("right_foreleg");
        this.leftForeleg = leftLeg.getChild("left_foreleg");
        this.robe = pelvis.getChild("robe");
    }

    /** The mesh of one body shape. */
    public static LayerDefinition createLayer(Body body) {
        boolean slender = body == Body.SLENDER;
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition pelvis = root.addOrReplaceChild("pelvis", CubeListBuilder.create(), PartPose.offset(0.0F, slender ? 3.0F : 8.0F, 2.0F));

        // Torso: a narrow waist under a huge chest.
        PartDefinition waist = pelvis.addOrReplaceChild("waist", slender
                ? CubeListBuilder.create().texOffs(0, 40).addBox(-5.0F, -10.0F, -3.0F, 10.0F, 10.0F, 6.0F)
                : CubeListBuilder.create().texOffs(0, 40).addBox(-6.0F, -10.0F, -4.0F, 12.0F, 10.0F, 8.0F), PartPose.ZERO);
        PartDefinition chest = waist.addOrReplaceChild("chest", slender
                ? CubeListBuilder.create().texOffs(0, 16).addBox(-8.0F, -12.0F, -5.0F, 16.0F, 12.0F, 10.0F)
                : CubeListBuilder.create().texOffs(0, 16).addBox(-10.0F, -12.0F, -6.0F, 20.0F, 12.0F, 12.0F), PartPose.offset(0.0F, -9.0F, 0.0F));
        PartDefinition head = chest.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F),
                PartPose.offset(0.0F, -11.0F, slender ? -4.0F : -5.0F));
        head.addOrReplaceChild("hat", CubeListBuilder.create().texOffs(32, 0)
                .addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F, new CubeDeformation(0.5F)), PartPose.ZERO);

        // Arms: shoulder and a bigger forearm that almost reaches the ground.
        float shoulder = slender ? 10.5F : 13.5F;
        CubeListBuilder upperRight = slender
                ? CubeListBuilder.create().texOffs(64, 16).addBox(-2.5F, -2.0F, -2.5F, 5.0F, 16.0F, 5.0F)
                : CubeListBuilder.create().texOffs(64, 16).addBox(-3.5F, -2.0F, -3.5F, 7.0F, 14.0F, 7.0F);
        CubeListBuilder upperLeft = slender
                ? CubeListBuilder.create().texOffs(96, 16).addBox(-2.5F, -2.0F, -2.5F, 5.0F, 16.0F, 5.0F)
                : CubeListBuilder.create().texOffs(96, 16).addBox(-3.5F, -2.0F, -3.5F, 7.0F, 14.0F, 7.0F);
        PartDefinition rightArm = chest.addOrReplaceChild("right_arm", upperRight, PartPose.offset(-shoulder, -10.0F, 0.0F));
        PartDefinition leftArm = chest.addOrReplaceChild("left_arm", upperLeft, PartPose.offset(shoulder, -10.0F, 0.0F));
        float elbow = slender ? 13.0F : 11.0F;
        rightArm.addOrReplaceChild("right_forearm", forearm(64, slender), PartPose.offset(0.0F, elbow, 0.0F));
        leftArm.addOrReplaceChild("left_forearm", forearm(96, slender), PartPose.offset(0.0F, elbow, 0.0F));

        // Short bent legs.
        float hip = slender ? 3.0F : 4.0F;
        PartDefinition rightLeg = pelvis.addOrReplaceChild("right_leg", leg(0, 64, slender ? 12 : 9, slender), PartPose.offset(-hip, 0.0F, 0.0F));
        PartDefinition leftLeg = pelvis.addOrReplaceChild("left_leg", leg(24, 64, slender ? 12 : 9, slender), PartPose.offset(hip, 0.0F, 0.0F));
        float knee = slender ? 11.0F : 8.0F;
        rightLeg.addOrReplaceChild("right_foreleg", leg(0, 84, slender ? 10 : 8, slender), PartPose.offset(0.0F, knee, 0.0F));
        leftLeg.addOrReplaceChild("left_foreleg", leg(24, 84, slender ? 10 : 8, slender), PartPose.offset(0.0F, knee, 0.0F));

        pelvis.addOrReplaceChild("robe", body == Body.ROBED
                ? CubeListBuilder.create().texOffs(48, 64).addBox(-7.0F, 0.0F, -5.0F, 14.0F, 12.0F, 10.0F, new CubeDeformation(0.25F))
                : CubeListBuilder.create(), PartPose.offset(0.0F, -1.0F, 0.0F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    private static CubeListBuilder forearm(int u, boolean slender) {
        return slender
                ? CubeListBuilder.create().texOffs(u, 40).addBox(-3.0F, 0.0F, -3.0F, 6.0F, 18.0F, 6.0F)
                : CubeListBuilder.create().texOffs(u, 40).addBox(-4.0F, 0.0F, -4.0F, 8.0F, 16.0F, 8.0F);
    }

    private static CubeListBuilder leg(int u, int v, int length, boolean slender) {
        float size = slender ? 5.0F : 6.0F;
        return CubeListBuilder.create().texOffs(u, v).addBox(-size / 2.0F, 0.0F, -size / 2.0F, size, length, size);
    }

    @Override
    public void prepareMobModel(MutantUBBoss entity, float limbSwing, float limbSwingAmount, float partialTick) {
        this.partialTick = partialTick;
    }

    @Override
    public void setupAnim(MutantUBBoss entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        resetPose();
        float walk = Mth.sin(limbSwing * 0.45F) * limbSwingAmount;
        float breathe = Mth.sin(ageInTicks * 0.1F);
        float yaw = netHeadYaw * PI / 180.0F;
        float pitch = headPitch * PI / 180.0F;

        if (entity.deathTime > 0) {
            float fall = Math.min(1.0F, (entity.deathTime + partialTick) / 20.0F);
            walk *= 1.0F - fall;
            yaw *= 1.0F - fall;
            pitch *= 1.0F - fall;
            rightArm.xRot -= fall * 1.2F;
            leftArm.xRot -= fall * 1.2F;
            rightArm.zRot += fall * 0.6F;
            leftArm.zRot -= fall * 0.6F;
            head.xRot -= fall * 0.4F;
        }

        // Idle and walk.
        chest.xRot += breathe * 0.02F;
        rightArm.zRot -= breathe * 0.04F;
        leftArm.zRot += breathe * 0.04F;
        head.yRot += yaw * 0.8F;
        head.zRot -= yaw * 0.15F;
        head.xRot += pitch * 0.6F;
        chest.yRot += yaw * 0.2F - walk * 0.12F;
        chest.xRot += pitch * 0.3F;
        pelvis.y += Mth.cos(limbSwing * 0.9F) * limbSwingAmount * 0.6F;
        rightArm.xRot += walk * 0.6F;
        leftArm.xRot -= walk * 0.6F;
        rightLeg.xRot -= walk * 0.9F;
        leftLeg.xRot += walk * 0.9F;
        rightForeleg.xRot += Math.max(0.0F, walk) * 0.6F;
        leftForeleg.xRot += Math.max(0.0F, -walk) * 0.6F;
        if (body == Body.ROBED) {
            robe.xRot = Math.abs(walk) * 0.15F;
        }

        // Plain melee swing: both fists hammer down.
        if (attackTime > 0.0F) {
            float swing = Mth.sin(attackTime * PI);
            rightArm.xRot -= swing * 1.7F;
            leftArm.xRot -= swing * 1.2F;
            chest.xRot += swing * 0.25F;
        }

        MutantMove move = entity.currentMove();
        if (move != null && entity.deathTime <= 0) {
            float tick = entity.moveTick() + partialTick;
            switch (move) {
                case SLAM -> animateSlam(tick);
                case THROW -> animateThrow(tick);
                case ROAR -> animateRoar(tick);
                case CAST -> animateCast(tick);
            }
        }
    }

    private void resetPose() {
        boolean slender = body == Body.SLENDER;
        pelvis.y = slender ? 3.0F : 8.0F;
        waist.xRot = 0.25F;
        chest.xRot = slender ? 0.35F : 0.5F;
        chest.yRot = 0.0F;
        head.xRot = slender ? -0.6F : -0.75F;
        head.yRot = 0.0F;
        head.zRot = 0.0F;
        rightArm.xRot = -0.3F;
        rightArm.yRot = 0.0F;
        rightArm.zRot = 0.25F;
        leftArm.xRot = -0.3F;
        leftArm.yRot = 0.0F;
        leftArm.zRot = -0.25F;
        rightForearm.xRot = -0.7F;
        leftForearm.xRot = -0.7F;
        float legBend = slender ? 0.3F : 0.5F;
        rightLeg.xRot = -legBend;
        rightLeg.yRot = 0.0F;
        rightLeg.zRot = 0.08F;
        leftLeg.xRot = -legBend;
        leftLeg.yRot = 0.0F;
        leftLeg.zRot = -0.08F;
        rightForeleg.xRot = legBend;
        leftForeleg.xRot = legBend;
        robe.xRot = 0.0F;
    }

    /** Both fists raised over the head, then smashed into the ground. */
    private void animateSlam(float tick) {
        float up = ramp(tick, 0.0F, 8.0F) * (1.0F - ramp(tick, 8.0F, 11.0F));
        float down = ramp(tick, 8.0F, 11.0F) * (1.0F - ramp(tick, 16.0F, 24.0F));
        float arms = up * -2.6F + down * -0.9F;
        rightArm.xRot += arms;
        leftArm.xRot += arms;
        rightArm.zRot -= up * 0.2F;
        leftArm.zRot += up * 0.2F;
        rightForearm.xRot += up * -0.3F + down * 0.5F;
        leftForearm.xRot += up * -0.3F + down * 0.5F;
        chest.xRot += up * -0.5F + down * 0.6F;
        waist.xRot += up * -0.2F + down * 0.3F;
        head.xRot += up * 0.4F - down * 0.4F;
        rightLeg.xRot -= down * 0.3F;
        leftLeg.xRot -= down * 0.3F;
    }

    /** Reaches forward, lifts the victim over the head and hurls it. */
    private void animateThrow(float tick) {
        float reach = ramp(tick, 0.0F, 6.0F) * (1.0F - ramp(tick, 6.0F, 12.0F));
        float lift = ramp(tick, 6.0F, 12.0F) * (1.0F - ramp(tick, 14.0F, 16.0F));
        float hurl = ramp(tick, 14.0F, 16.0F) * (1.0F - ramp(tick, 17.0F, 22.0F));
        float arms = reach * -1.4F + lift * -2.7F + hurl * -1.0F;
        rightArm.xRot += arms;
        leftArm.xRot += arms;
        rightArm.zRot -= reach * 0.15F;
        leftArm.zRot += reach * 0.15F;
        rightForearm.xRot += reach * 0.4F + lift * -0.2F;
        leftForearm.xRot += reach * 0.4F + lift * -0.2F;
        chest.xRot += reach * 0.2F + lift * -0.4F + hurl * 0.5F;
        waist.xRot += lift * -0.15F + hurl * 0.2F;
    }

    /** Rears back with arms spread and shakes its head. */
    private void animateRoar(float tick) {
        float rear = ramp(tick, 0.0F, 8.0F) * (1.0F - ramp(tick, 30.0F, 40.0F));
        chest.xRot -= rear * 0.6F;
        waist.xRot -= rear * 0.2F;
        head.xRot -= rear * 0.5F;
        rightArm.xRot -= rear * 0.7F;
        leftArm.xRot -= rear * 0.7F;
        rightArm.zRot += rear * 1.1F;
        leftArm.zRot -= rear * 1.1F;
        rightForearm.xRot -= rear * 0.5F;
        leftForearm.xRot -= rear * 0.5F;
        if (tick > 8.0F && tick < 30.0F) {
            float shake = Mth.sin(tick * 1.6F) * rear;
            head.yRot += shake * 0.4F;
            head.zRot += shake * 0.25F;
            chest.yRot += shake * 0.05F;
        }
    }

    /** One fist raised to the sky to cast the twist, the other arm spread. */
    private void animateCast(float tick) {
        float raise = ramp(tick, 0.0F, 9.0F) * (1.0F - ramp(tick, 13.0F, 20.0F));
        rightArm.xRot -= raise * 2.6F;
        rightArm.zRot -= raise * 0.15F;
        rightForearm.xRot += raise * 0.5F;
        leftArm.zRot -= raise * 0.9F;
        leftArm.xRot -= raise * 0.4F;
        chest.xRot -= raise * 0.3F;
        head.xRot -= raise * 0.3F;
    }

    /** 0 before {@code from}, 1 after {@code to}, eased in between. */
    private static float ramp(float tick, float from, float to) {
        float progress = Mth.clamp((tick - from) / (to - from), 0.0F, 1.0F);
        return Mth.sin(progress * PI / 2.0F);
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int packedLight, int packedOverlay, int color) {
        pelvis.render(poseStack, buffer, packedLight, packedOverlay, color);
    }
}
