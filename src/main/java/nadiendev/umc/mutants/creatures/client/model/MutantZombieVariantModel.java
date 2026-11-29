package nadiendev.umc.mutants.creatures.client.model;

import fuzs.mutantmonsters.client.model.MutantZombieModel;
import fuzs.mutantmonsters.world.entity.EntityAnimation;
import fuzs.mutantmonsters.world.entity.mutant.MutantZombie;
import nadiendev.umc.mutants.creatures.entity.MutantFrozenZombie;
import nadiendev.umc.mutants.creatures.entity.MutantHusk;
import nadiendev.umc.mutants.creatures.entity.MutantJungleZombie;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

/**
 * The Mutant Zombie model of Mutant Monsters, untouched (same geometry, walk, slam, throw, roar and death), with the
 * special attacks of the husk, frozen and jungle mutants posed on top of it.
 */
public class MutantZombieVariantModel extends MutantZombieModel {

    private final ModelPart waist;
    private final ModelPart chest;
    private final ModelPart head;
    private final ModelPart arm1;
    private final ModelPart arm2;
    private final ModelPart forearm1;
    private final ModelPart forearm2;
    private final ModelPart pelvis;
    private float partialTick;

    public MutantZombieVariantModel(ModelPart root) {
        super(root);
        this.pelvis = root.getChild("pelvis");
        this.waist = this.pelvis.getChild("waist");
        this.chest = this.waist.getChild("chest");
        this.head = this.chest.getChild("head");
        this.arm1 = this.chest.getChild("arm1");
        this.arm2 = this.chest.getChild("arm2");
        this.forearm1 = this.arm1.getChild("fore_arm1");
        this.forearm2 = this.arm2.getChild("fore_arm2");
    }

    @Override
    public void prepareMobModel(MutantZombie entity, float limbSwing, float limbSwingAmount, float partialTick) {
        super.prepareMobModel(entity, limbSwing, limbSwingAmount, partialTick);
        this.partialTick = partialTick;
    }

    @Override
    public void setupAnim(MutantZombie entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        super.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
        if (entity.deathTime > 0 || !entity.isAnimationPlaying()) {
            return;
        }
        if (entity instanceof MutantHusk) {
            this.animateHusk(entity);
        } else if (entity instanceof MutantFrozenZombie) {
            this.animateFrozen(entity);
        } else if (entity instanceof MutantJungleZombie) {
            this.animateJungle(entity);
        }
    }

    private void animateHusk(MutantZombie entity) {
        float sand = this.time(entity, MutantHusk.QUICKSAND);
        if (sand >= 0.0F) {
            float raise = pose(sand, 2, 12, 15, 18);
            float plunge = pose(sand, 15, 19, 32, 40);
            this.arm1.xRot -= raise * 2.8F - plunge * 0.4F;
            this.arm2.xRot -= raise * 2.8F - plunge * 0.4F;
            this.arm1.zRot -= raise * 0.2F;
            this.arm2.zRot += raise * 0.2F;
            this.head.xRot -= raise * 0.5F;
            this.waist.xRot += plunge * 0.6F - raise * 0.2F;
            this.chest.xRot += plunge * 0.5F;
            this.forearm1.xRot += plunge * 0.9F + raise * 0.5F;
            this.forearm2.xRot += plunge * 0.9F + raise * 0.5F;
            this.pelvis.y += plunge * 2.0F;
            return;
        }
        float crush = this.time(entity, MutantHusk.CRUSH);
        if (crush >= 0.0F) {
            this.animateSlam(crush, 18.0F, 22.0F, 34.0F);
            this.head.xRot -= pose(crush, 0, 10, 16, 20) * 0.6F;
        }
    }

    private void animateFrozen(MutantZombie entity) {
        float toss = this.time(entity, MutantFrozenZombie.ICE_THROW);
        if (toss >= 0.0F) {
            float back = pose(toss, 2, 12, 14, 17);
            float forward = pose(toss, 14, 17, 20, 28);
            this.arm2.xRot -= back * 3.0F + forward * 1.4F;
            this.arm2.zRot += back * 0.3F;
            this.forearm2.xRot += back * 0.6F;
            this.chest.yRot += back * 0.4F - forward * 0.3F;
            this.waist.xRot -= back * 0.2F - forward * 0.3F;
            return;
        }
        float breath = this.time(entity, MutantFrozenZombie.BREATH);
        if (breath >= 0.0F) {
            float inhale = pose(breath, 2, 12, 13, 16);
            float exhale = pose(breath, 13, 17, 40, 48);
            this.head.xRot -= inhale * 0.8F - exhale * 0.5F;
            this.chest.xRot -= inhale * 0.4F - exhale * 0.3F;
            this.arm1.zRot += inhale * 0.6F + exhale * 0.5F;
            this.arm2.zRot -= inhale * 0.6F + exhale * 0.5F;
            this.arm1.xRot += exhale * 0.4F;
            this.arm2.xRot += exhale * 0.4F;
            this.head.xRot += Mth.sin(breath * 2.0F) * 0.04F * exhale;
            return;
        }
        float shatter = this.time(entity, MutantFrozenZombie.SHATTER);
        if (shatter >= 0.0F) {
            this.animateSlam(shatter, 14.0F, 18.0F, 28.0F);
        }
    }

    private void animateJungle(MutantZombie entity) {
        float grab = this.time(entity, MutantJungleZombie.VINE_GRAB);
        if (grab < 0.0F) {
            return;
        }
        float aim = pose(grab, 2, 8, 30, 34);
        float reach = pose(grab, 8, 12, 14, 30);
        this.arm2.xRot -= aim * 1.3F + reach * 0.3F;
        this.arm2.zRot += aim * 0.3F;
        this.forearm2.xRot -= aim * 0.55F;
        this.chest.yRot -= aim * 0.3F;
        float jab = pose(grab, 28, 32, 33, 39);
        this.arm1.xRot -= jab * 1.8F;
        this.forearm1.xRot += jab * 0.8F;
        this.chest.yRot += jab * 0.5F;
    }

    /** A two-fisted slam: arms up, down at {@code hit}, back up by {@code end}. */
    private void animateSlam(float time, float raiseEnd, float hit, float end) {
        float up = pose(time, 0.0F, raiseEnd, raiseEnd, hit);
        float down = pose(time, raiseEnd, hit, hit + 4.0F, end);
        this.arm1.zRot -= up * 0.39F;
        this.arm2.zRot += up * 0.39F;
        this.arm1.xRot -= up * 2.6F + down * 1.9F;
        this.arm2.xRot -= up * 2.6F + down * 1.9F;
        this.forearm1.xRot += up * 0.6F + down * 1.0F;
        this.forearm2.xRot += up * 0.6F + down * 1.0F;
        this.waist.xRot += down * 0.7F - up * 0.2F;
        this.chest.xRot += down * 0.7F - up * 0.2F;
        this.head.xRot -= down * 0.5F;
    }

    /** The tick of the animation with the partial tick, or -1 when {@code animation} is not playing. */
    private float time(MutantZombie entity, EntityAnimation animation) {
        return entity.getAnimation() == animation ? entity.getAnimationTick() + this.partialTick : -1.0F;
    }

    private static float ramp(float time, float from, float to) {
        if (time < from) {
            return 0.0F;
        }
        if (time >= to) {
            return 1.0F;
        }
        return Mth.sin((time - from) / (to - from) * Mth.PI * 0.5F);
    }

    /** Rises from 0 to 1 between {@code a} and {@code b}, holds until {@code c} and falls back to 0 at {@code d}. */
    private static float pose(float time, float a, float b, float c, float d) {
        if (time < 0.0F) {
            return 0.0F;
        }
        if (time < b) {
            return ramp(time, a, b);
        }
        if (time < c) {
            return 1.0F;
        }
        return 1.0F - ramp(time, c, d);
    }
}
