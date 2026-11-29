package nadiendev.umc.mutants.extra.ravagerwarden.client;

import com.mojang.blaze3d.vertex.PoseStack;
import nadiendev.umc.UltimateModCompats;
import nadiendev.umc.mutants.bosses.client.AnimatedMeshLoader;
import nadiendev.umc.mutants.bosses.client.AnimatedMeshModel;
import nadiendev.umc.mutants.extra.ravagerwarden.entity.MutantWarden;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.Pose;

/**
 * Mutant Warden: the static mesh "Mutant Warden" by Elite Titan Cameraman (https://sketchfab.com/uTCAMERAMAN, CC-BY-4.0),
 * converted with {@code tools/modelos/bbmodel_to_umcanim.js --skip Object_16 --maxtex 512} (Object_16 is a duplicate of
 * the left forearm), animated here from the vanilla warden's animation states (emerge, dig, roar, sniff, attack) and the
 * mutant's own sculk slam and resonant sonic boom. The two tendril planes use the only transparent texture: they are drawn
 * translucent and glowing, pulsing like the vanilla tendrils.
 */
public class MutantWardenRenderer extends MeshMobRenderer<MutantWarden> {

    public static final AnimatedMeshLoader MODEL = new AnimatedMeshLoader(
            ResourceLocation.fromNamespaceAndPath(UltimateModCompats.MODID, "models/entity/mutant_warden.bin"));
    /** 64 pixels tall -> 4.4 blocks, one and a half vanilla wardens. */
    private static final float SCALE = 4.4F / 64.0F;
    private static final String TENDRIL_TEXTURE = "material_6_diffuse";

    private static final int CHEST = 0, HEAD = 1, R_ARM = 2, R_FOREARM = 3, L_ARM = 4, L_FOREARM = 5, R_TENDRIL = 6, L_TENDRIL = 7;
    private static final int R_THIGH = 8, R_SHIN = 9, L_THIGH = 10, L_SHIN = 11;

    private static final float[] WAIST = {0.0F, 28.0F, 0.0F};
    private static final float[] NECK = {0.5F, 46.0F, 2.0F};
    private static final float[] R_TENDRIL_ROOT = {6.5F, 56.0F, 4.7F}, L_TENDRIL_ROOT = {-4.5F, 57.0F, 3.6F};
    private static final float[] R_SHOULDER = {19.3F, 43.0F, -3.9F}, R_ELBOW = {19.6F, 21.5F, -2.2F};
    private static final float[] L_SHOULDER = {-19.2F, 43.0F, -3.6F}, L_ELBOW = {-19.1F, 21.3F, -2.3F};
    private static final float[] R_HIP = {4.4F, 20.0F, 1.5F}, R_KNEE = {4.6F, 10.0F, -0.5F};
    private static final float[] L_HIP = {-5.4F, 20.0F, 1.5F}, L_KNEE = {-5.5F, 10.0F, -0.5F};
    /** How deep it sinks while it digs or emerges: a bit more than its height. */
    private static final float BURY = 66.0F;

    public MutantWardenRenderer(EntityRendererProvider.Context context) {
        super(context, MODEL, "mutant_warden", SCALE, 1.2F,
                "_2", "node_id153_9", "_4", "_5", "_8", "_6", "_11", "_12", "_14", "_16", "_20", "_18");
    }

    /** Milliseconds into a vanilla animation state, or -1 when it is not playing (or past {@code length}). */
    private static float millis(AnimationState state, float age, float length) {
        state.updateTime(age, 1.0F);
        if (!state.isStarted()) {
            return -1.0F;
        }
        float ms = state.getAccumulatedTime();
        return ms <= length ? ms : -1.0F;
    }

    @Override
    protected void animate(MutantWarden entity, AnimatedMeshModel model, PoseStack poseStack, float partialTick, float age) {
        float limb = entity.walkAnimation.position(partialTick);
        float amount = Math.min(1.0F, entity.walkAnimation.speed(partialTick));
        float walk = Mth.cos(limb * 0.5F) * 0.8F * amount;
        float rightLeg = walk, leftLeg = -walk;
        float rightKnee = Math.max(0.0F, -Mth.sin(limb * 0.5F)) * 0.6F * amount;
        float leftKnee = Math.max(0.0F, Mth.sin(limb * 0.5F)) * 0.6F * amount;
        // Arms: forward (rx), outwards (rz, mirrored), and the elbow.
        float rightArm = -walk * 0.5F, leftArm = walk * 0.5F;
        float armsOut = 0.0F, elbow = 0.15F;
        float chest = Mth.sin(age * 0.05F) * 0.02F;
        float headPitch = headPitch(entity, partialTick) * 0.5F;
        float headYaw = headYaw(entity, partialTick, 40.0F);
        float headRoll = 0.0F;
        float sink = 0.0F;
        float bob = Mth.sin(limb) * 0.5F * amount;

        float ms = millis(entity.attackAnimationState, age, 420.0F);
        if (ms >= 0.0F) {
            float swing = Mth.sin(ms / 420.0F * Mth.PI);
            rightArm -= swing * 1.5F;
            leftArm -= swing * 1.5F;
            chest += swing * 0.2F;
        }
        ms = millis(entity.roarAnimationState, age, 4200.0F);
        if (ms >= 0.0F) {
            float w = ramp(ms, 0.0F, 500.0F) * (1.0F - ramp(ms, 3600.0F, 4200.0F));
            chest -= 0.35F * w;
            headPitch -= 0.5F * w;
            armsOut += 0.9F * w;
            headRoll += Mth.sin(age * 2.0F) * 0.05F * w;
        }
        ms = millis(entity.sniffAnimationState, age, 4160.0F);
        if (ms >= 0.0F) {
            float w = ramp(ms, 0.0F, 400.0F) * (1.0F - ramp(ms, 3700.0F, 4160.0F));
            headYaw += Mth.sin(ms / 4160.0F * Mth.TWO_PI * 2.0F) * 0.5F * w;
            headPitch -= 0.2F * w;
            chest += 0.1F * w;
        }
        ms = millis(entity.emergeAnimationState, age, 6700.0F);
        if (ms >= 0.0F && entity.hasPose(Pose.EMERGING)) {
            float buried = 1.0F - ramp(ms, 300.0F, 5800.0F);
            sink = buried;
            rightArm -= 2.4F * buried;
            leftArm -= 2.4F * buried;
            chest += 0.35F * buried;
            headPitch -= 0.4F * buried;
        }
        ms = millis(entity.diggingAnimationState, age, 5000.0F);
        if (ms >= 0.0F && entity.hasPose(Pose.DIGGING)) {
            float buried = ramp(ms, 600.0F, 4600.0F);
            sink = Math.max(sink, buried);
            chest += 0.45F * buried;
            rightArm -= 0.8F * buried;
            leftArm -= 0.8F * buried;
        }

        float t = entity.getSpecialTick() + partialTick;
        switch (entity.getSpecial()) {
            case MutantWarden.SLAM -> {
                float lift = ramp(t, 0.0F, 17.0F) * (1.0F - ramp(t, 17.0F, MutantWarden.SLAM_HIT));
                float smash = ramp(t, 18.0F, MutantWarden.SLAM_HIT) * (1.0F - ramp(t, 26.0F, MutantWarden.SLAM_TICKS));
                rightArm += -2.7F * lift - 0.7F * smash;
                leftArm += -2.7F * lift - 0.7F * smash;
                chest += -0.25F * lift + 0.45F * smash;
                headPitch += -0.3F * lift + 0.2F * smash;
                rightKnee += 0.4F * smash;
                leftKnee += 0.4F * smash;
                rightLeg -= 0.25F * smash;
                leftLeg -= 0.25F * smash;
                bob -= 2.5F * smash;
            }
            case MutantWarden.BOOM -> {
                float lean = ramp(t, 0.0F, 28.0F) * (1.0F - ramp(t, 33.0F, MutantWarden.BOOM_HIT));
                float thrust = ramp(t, 33.0F, MutantWarden.BOOM_HIT + 1.0F) * (1.0F - ramp(t, 38.0F, MutantWarden.BOOM_TICKS));
                chest += -0.35F * lean + 0.35F * thrust;
                headPitch += -0.35F * lean + 0.25F * thrust;
                armsOut += 1.0F * lean + 0.4F * thrust;
                rightArm += -0.4F * lean + 0.3F * thrust;
                leftArm += -0.4F * lean + 0.3F * thrust;
            }
            default -> {
            }
        }

        poseStack.translate(0.0F, bob - sink * BURY, 0.0F);

        // Upper body around the waist, then the head, the arms and the tendrils.
        int[] upper = {CHEST, HEAD, R_ARM, R_FOREARM, L_ARM, L_FOREARM, R_TENDRIL, L_TENDRIL};
        for (int index : upper) {
            if (index == R_TENDRIL || index == L_TENDRIL) {
                continue; // children of the head group: they already follow it
            }
            model.rotateBone(this.bones[index], WAIST[0], WAIST[1], WAIST[2], chest, 0.0F, 0.0F);
        }
        model.rotateBone(this.bones[HEAD], NECK[0], NECK[1], NECK[2], headPitch, -headYaw, headRoll);
        arm(model, R_ARM, R_FOREARM, R_SHOULDER, R_ELBOW, rightArm, armsOut, elbow);
        arm(model, L_ARM, L_FOREARM, L_SHOULDER, L_ELBOW, leftArm, -armsOut, elbow);

        float tendril = entity.getTendrilAnimation(partialTick);
        float flap = Mth.sin(age * 0.9F) * tendril * 0.7F + Mth.sin(age * 0.08F) * 0.06F;
        model.rotateBone(this.bones[R_TENDRIL], R_TENDRIL_ROOT[0], R_TENDRIL_ROOT[1], R_TENDRIL_ROOT[2], 0.0F, flap * 0.3F, flap);
        model.rotateBone(this.bones[L_TENDRIL], L_TENDRIL_ROOT[0], L_TENDRIL_ROOT[1], L_TENDRIL_ROOT[2], 0.0F, -flap * 0.3F, -flap);

        leg(model, R_THIGH, R_SHIN, R_HIP, R_KNEE, rightLeg, rightKnee);
        leg(model, L_THIGH, L_SHIN, L_HIP, L_KNEE, leftLeg, leftKnee);
    }

    private void arm(AnimatedMeshModel model, int upper, int fore, float[] shoulder, float[] elbowJoint, float forward, float out, float bend) {
        for (int bone : new int[]{this.bones[upper], this.bones[fore]}) {
            model.rotateBone(bone, shoulder[0], shoulder[1], shoulder[2], forward, 0.0F, out);
        }
        model.rotateBone(this.bones[fore], elbowJoint[0], elbowJoint[1], elbowJoint[2], -bend, 0.0F, 0.0F);
    }

    private void leg(AnimatedMeshModel model, int thigh, int shin, float[] hip, float[] knee, float swing, float bend) {
        model.rotateBone(this.bones[thigh], hip[0], hip[1], hip[2], swing, 0.0F, 0.0F);
        model.rotateBone(this.bones[shin], hip[0], hip[1], hip[2], swing, 0.0F, 0.0F);
        model.rotateBone(this.bones[shin], knee[0], knee[1], knee[2], bend, 0.0F, 0.0F);
    }

    @Override
    protected RenderType renderType(AnimatedMeshModel model, int index, ResourceLocation texture) {
        return TENDRIL_TEXTURE.equals(model.textureNames[index]) ? RenderType.entityTranslucentEmissive(texture) : super.renderType(model, index, texture);
    }

    @Override
    protected int color(MutantWarden entity, AnimatedMeshModel model, int index, float partialTick) {
        if (!TENDRIL_TEXTURE.equals(model.textureNames[index])) {
            return 0xFFFFFFFF;
        }
        float glow = 0.55F + 0.45F * Math.max(entity.getTendrilAnimation(partialTick), entity.getHeartAnimation(partialTick));
        int alpha = entity.deathTime > 0 ? Math.max(0, (int) (glow * 255) - entity.deathTime * 12) : (int) (glow * 255);
        return alpha << 24 | 0xFFFFFF;
    }

    @Override
    protected int light(MutantWarden entity, AnimatedMeshModel model, int index, int light) {
        return TENDRIL_TEXTURE.equals(model.textureNames[index]) ? LightTexture.FULL_BRIGHT : light;
    }
}
