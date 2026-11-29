package nadiendev.umc.mutants.extra.ravagerwarden.client;

import com.mojang.blaze3d.vertex.PoseStack;
import nadiendev.umc.UltimateModCompats;
import nadiendev.umc.mutants.bosses.client.AnimatedMeshLoader;
import nadiendev.umc.mutants.bosses.client.AnimatedMeshModel;
import nadiendev.umc.mutants.extra.ravagerwarden.entity.MutantRavager;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/**
 * Mutant Ravager: the static mesh "Mutant Ravager" by Elite Titan Cameraman (https://sketchfab.com/uTCAMERAMAN,
 * CC-BY-4.0), converted with {@code tools/modelos/bbmodel_to_umcanim.js --yaw 58.9 --center " -12.27,0,6.77" --maxtex 512}
 * (the source model stands diagonally), animated here: walk and gallop, head look, bite, the vanilla stun and roar, and
 * the mutant's charge, war roar and stomp.
 * <p>
 * Joints are in converted model pixels (y up, +Z forward, origin between the legs on the ground, a little forward).
 */
public class MutantRavagerRenderer extends MeshMobRenderer<MutantRavager> {

    public static final AnimatedMeshLoader MODEL = new AnimatedMeshLoader(
            ResourceLocation.fromNamespaceAndPath(UltimateModCompats.MODID, "models/entity/mutant_ravager.bin"));
    /** 0.085 blocks per pixel: horns 4.9 blocks up, head top 3.5, snout to tail club 6.7 blocks. */
    private static final float SCALE = 0.085F;

    private static final int HEAD = 0, JAW = 1, JAW_END = 5;
    private static final int FL_UP = 5, FL_LOW = 6, FR_UP = 7, FR_LOW = 8, BL_UP = 9, BL_LOW = 10, BR_UP = 11, BR_LOW = 12;
    private static final int TAIL1 = 13, TAIL2 = 17, TAIL3 = 20, TAIL_END = 24;

    private static final float[] NECK = {0.0F, 31.0F, 9.0F};
    private static final float[] HINGE = {0.0F, 25.5F, 11.0F};
    private static final float[][] HIPS = {{-8.5F, 32.0F, 2.8F}, {8.8F, 32.0F, 1.8F}, {-6.8F, 27.0F, -14.5F}, {7.0F, 27.0F, -15.3F}};
    private static final float[][] KNEES = {{-8.6F, 17.5F, 2.2F}, {8.7F, 17.2F, 1.2F}, {-6.9F, 15.6F, -15.0F}, {7.0F, 15.4F, -15.8F}};
    private static final float[][] TAIL_JOINTS = {{0.0F, 27.0F, -21.0F}, {0.0F, 23.5F, -30.0F}, {0.0F, 20.0F, -37.0F}};
    /** Where the hind feet stand: the body rears up around it. */
    private static final float REAR_Y = 0.0F, REAR_Z = -15.0F;

    public MutantRavagerRenderer(EntityRendererProvider.Context context) {
        super(context, MODEL, "mutant_ravager", SCALE, 2.0F,
                "node_id541_24", "node_id193_27", "node_id215_37", "node_id227_47", "node_id461_63",
                "_10", "_11", "_12", "_13", "_112", "_114", "_118", "_116",
                "_7", "_104", "_9", "_110",
                "_8", "_2", "_106",
                "_3", "node_id670_14", "node_id628_22", "_108");
    }

    @Override
    protected void animate(MutantRavager entity, AnimatedMeshModel model, PoseStack poseStack, float partialTick, float age) {
        float limb = entity.walkAnimation.position(partialTick);
        float amount = Math.min(1.0F, entity.walkAnimation.speed(partialTick));
        float headPitch = headPitch(entity, partialTick);
        float headYaw = headYaw(entity, partialTick, 45.0F);
        float headRoll = 0.0F;
        float jaw = Mth.sin(age * 0.08F) * 0.03F + 0.03F;
        float rear = 0.0F;
        float tailYaw = Mth.sin(age * 0.07F) * 0.12F + Mth.sin(limb * 0.35F) * 0.15F * amount;
        float tailPitch = 0.0F;
        // Leg swing, front left / front right / back left / back right; and the knee bends.
        float walk = Mth.cos(limb * 0.4F) * 0.55F * amount;
        float[] swing = {walk, -walk, -walk, walk};
        float[] knee = new float[4];
        for (int i = 0; i < 4; i++) {
            knee[i] = Math.max(0.0F, Mth.sin(limb * 0.4F + (i == 0 || i == 3 ? 0.0F : Mth.PI))) * 0.5F * amount;
        }
        float bob = Mth.sin(limb * 0.8F) * 0.6F * amount;

        // Vanilla moves: bite, stun (head shakes, dazed) and the roar after it.
        float attack = entity.getAttackTick() > 0 ? entity.getAttackTick() - partialTick : 0.0F;
        if (attack > 0.0F) {
            float bite = Mth.sin((10.0F - attack) / 10.0F * Mth.PI);
            jaw += bite * 0.8F;
            headPitch += bite * 0.35F;
        }
        if (entity.getStunnedTick() > 0) {
            headRoll += Mth.sin(age * 0.6F) * 0.25F;
            headPitch += 0.25F;
            jaw += 0.3F;
        }
        if (entity.getRoarTick() > 0) {
            float roar = Mth.sin((20.0F - entity.getRoarTick() + partialTick) / 20.0F * Mth.PI);
            headPitch -= roar * 0.6F;
            jaw += roar * 1.0F;
        }

        float t = entity.getSpecialTick() + partialTick;
        switch (entity.getSpecial()) {
            case MutantRavager.CHARGE -> {
                if (t < MutantRavager.CHARGE_WINDUP) {
                    // Scrapes the ground with a front leg, head low.
                    float paw = Mth.sin(t * 0.8F);
                    swing[0] = -0.3F + paw * 0.6F;
                    knee[0] = Math.max(0.0F, -paw) * 0.7F;
                    headPitch += 0.35F;
                    tailPitch += 0.15F;
                } else {
                    // Gallop: front legs together, back legs together.
                    float gallop = Mth.cos(age * 0.9F) * 0.85F;
                    swing[0] = swing[1] = gallop;
                    swing[2] = swing[3] = -gallop;
                    for (int i = 0; i < 4; i++) {
                        knee[i] = Math.max(0.0F, Mth.sin(age * 0.9F + (i < 2 ? 0.0F : Mth.PI))) * 0.7F;
                    }
                    headPitch = 0.45F;
                    headYaw = 0.0F;
                    tailPitch += 0.25F;
                    tailYaw *= 0.3F;
                    bob = Mth.sin(age * 1.8F) * 1.2F;
                    rear = Mth.sin(age * 0.9F) * 0.06F;
                }
            }
            case MutantRavager.ROAR -> {
                float up = ramp(t, 0.0F, MutantRavager.ROAR_HIT) * (1.0F - ramp(t, 32.0F, MutantRavager.ROAR_TICKS));
                headPitch -= up * 0.7F;
                jaw += up * 1.1F;
                rear -= up * 0.15F;
                if (t > MutantRavager.ROAR_HIT && t < 32.0F) {
                    headRoll += Mth.sin(age * 1.5F) * 0.08F;
                }
            }
            case MutantRavager.STOMP -> {
                float lift = ramp(t, 0.0F, 15.0F) * (1.0F - ramp(t, 15.0F, MutantRavager.STOMP_HIT));
                float settle = ramp(t, MutantRavager.STOMP_HIT, MutantRavager.STOMP_HIT + 2.0F) * (1.0F - ramp(t, 22.0F, MutantRavager.STOMP_TICKS));
                rear = -0.75F * lift + 0.05F * settle;
                // Front legs flail while it stands, hind legs stay planted.
                swing[0] = -0.9F * lift + Mth.sin(age * 0.9F) * 0.3F * lift;
                swing[1] = -0.9F * lift - Mth.sin(age * 0.9F) * 0.3F * lift;
                knee[0] = knee[1] = 0.8F * lift;
                swing[2] = swing[3] = -rear;
                knee[2] = knee[3] = 0.0F;
                headPitch -= 0.3F * lift;
                jaw += 0.9F * lift;
                tailPitch += 0.7F * lift;
            }
            default -> {
            }
        }

        poseStack.translate(0.0F, bob, 0.0F);
        pitchAround(poseStack, REAR_Y, REAR_Z, rear);

        model.rotateBone(this.bones[HEAD], NECK[0], NECK[1], NECK[2], headPitch, -headYaw, headRoll);
        for (int i = JAW; i < JAW_END; i++) {
            model.rotateBone(this.bones[i], HINGE[0], HINGE[1], HINGE[2], jaw, 0.0F, 0.0F);
        }
        int[][] legs = {{FL_UP, FL_LOW}, {FR_UP, FR_LOW}, {BL_UP, BL_LOW}, {BR_UP, BR_LOW}};
        for (int i = 0; i < 4; i++) {
            float[] hip = HIPS[i], k = KNEES[i];
            int upper = this.bones[legs[i][0]], lower = this.bones[legs[i][1]];
            model.rotateBone(upper, hip[0], hip[1], hip[2], swing[i], 0.0F, 0.0F);
            model.rotateBone(lower, hip[0], hip[1], hip[2], swing[i], 0.0F, 0.0F);
            model.rotateBone(lower, k[0], k[1], k[2], knee[i], 0.0F, 0.0F);
        }
        // The tail bends at three joints; every segment carries the turns of the joints before it.
        int[] firstOfSegment = {TAIL1, TAIL2, TAIL3, TAIL_END};
        for (int segment = 0; segment < 3; segment++) {
            for (int b = firstOfSegment[segment]; b < firstOfSegment[segment + 1]; b++) {
                for (int joint = 0; joint <= segment; joint++) {
                    float[] j = TAIL_JOINTS[joint];
                    model.rotateBone(this.bones[b], j[0], j[1], j[2], tailPitch * (joint == 0 ? 1.0F : 0.5F), tailYaw, 0.0F);
                }
            }
        }
    }
}
