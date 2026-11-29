package nadiendev.umc.mutants.creatures.entity;

import fuzs.mutantmonsters.world.entity.EntityAnimation;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/**
 * Mutant Jungle Zombie: the Mutant Zombie of Mutant Monsters overgrown by the jungle. Its blows may poison; besides
 * the Mutant Zombie attacks it never loses track of its prey, climbs walls, speeds up when you run and lashes out a
 * vine that grabs you from afar and drags you into its fists.
 */
public class MutantJungleZombie extends MutantZombieVariant {

    public static final EntityAnimation VINE_GRAB = new EntityAnimation(40);
    private static final EntityAnimation[] SPECIALS = {VINE_GRAB};
    private static final EntityAnimation[] ANIMATIONS = withSpecials(SPECIALS);
    private static final ResourceLocation PURSUIT = ResourceLocation.fromNamespaceAndPath("umc", "mutant_jungle_zombie_pursuit");

    private boolean grabbed;

    public MutantJungleZombie(EntityType<? extends MutantJungleZombie> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 140.0)
                .add(Attributes.ATTACK_DAMAGE, 11.0)
                .add(Attributes.ARMOR, 4.0)
                .add(Attributes.MOVEMENT_SPEED, 0.28)
                .add(Attributes.FOLLOW_RANGE, 64.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0)
                .add(Attributes.STEP_HEIGHT, 1.5);
    }

    @Override
    protected EntityAnimation[] specialAnimations() {
        return SPECIALS;
    }

    @Override
    public EntityAnimation[] getAnimations() {
        return ANIMATIONS;
    }

    @Override
    protected void customServerAiStep() {
        LivingEntity target = this.getTarget();
        var speed = this.getAttribute(Attributes.MOVEMENT_SPEED);
        boolean chasing = target != null && this.distanceToSqr(target) > 64.0;
        if (speed != null) {
            if (chasing && !speed.hasModifier(PURSUIT)) {
                speed.addTransientModifier(new AttributeModifier(PURSUIT, 0.35, AttributeModifier.Operation.ADD_MULTIPLIED_BASE));
            } else if (!chasing && speed.hasModifier(PURSUIT)) {
                speed.removeModifier(PURSUIT);
            }
        }
        super.customServerAiStep();
    }

    @Override
    protected void chooseSpecial(LivingEntity target, double distance) {
        if (distance > 12.0 && distance < 196.0 && this.hasLineOfSight(target) && this.random.nextInt(15) == 0) {
            this.trySpecial(VINE_GRAB, 80);
        }
    }

    @Override
    protected void onSpecialTick(EntityAnimation animation, int tick, float damage) {
        if (animation != VINE_GRAB) {
            return;
        }
        LivingEntity target = this.getTarget();
        if (tick == 1) {
            this.grabbed = false;
        }
        if (tick == 6) {
            this.playSound(this.getAmbientSound(), 2.0F, 0.8F);
        }
        if (tick == 12) {
            this.playSound(SoundEvents.VINE_BREAK, 2.0F, 0.5F);
            this.grabbed = target != null && this.distanceToSqr(target) < 225.0 && this.hasLineOfSight(target);
            if (this.grabbed) {
                target.addEffect(new MobEffectInstance(MobEffects.POISON, 80, 1), this);
                this.playSound(SoundEvents.FISHING_BOBBER_RETRIEVE, 2.0F, 0.5F);
            }
        }
        if (this.grabbed && target != null && tick > 12 && tick < 30) {
            Vec3 hand = this.position().add(this.getLookAngle().scale(1.8)).add(0.0, 1.6, 0.0);
            Vec3 pull = this.position().add(this.getLookAngle().scale(1.8)).subtract(target.position());
            if (pull.lengthSqr() > 4.0) {
                Vec3 step = pull.normalize().scale(0.55);
                target.setDeltaMovement(step.x, Math.max(step.y, 0.05) + 0.04, step.z);
                target.hurtMarked = true;
                target.fallDistance = 0.0F;
                MutantCombat.sync(target);
            }
            // The vine: a trail of leaves and vines from the hand to the prey.
            BlockParticleOption vine = new BlockParticleOption(ParticleTypes.BLOCK, Blocks.VINE.defaultBlockState());
            BlockParticleOption leaves = new BlockParticleOption(ParticleTypes.BLOCK, Blocks.JUNGLE_LEAVES.defaultBlockState());
            Vec3 to = target.position().add(0.0, target.getBbHeight() * 0.5, 0.0);
            Vec3 line = to.subtract(hand);
            int steps = Math.max(2, (int) (line.length() * 1.5));
            for (int i = 0; i <= steps; i++) {
                MutantCombat.particles(this, i % 3 == 0 ? leaves : vine, hand.add(line.scale((double) i / steps)), 1, 0.05, 0.0);
            }
        }
        if (tick == 32) {
            this.playSound(SoundEvents.PLAYER_ATTACK_STRONG, 1.0F, 0.6F);
            MutantCombat.strike(this, 3.5, 60.0F, damage * 1.3F, living -> MutantCombat.knock(living, this.position(), 1.0, 0.35));
        }
    }

    @Override
    protected void onBlowHit(LivingEntity living) {
        if (this.random.nextInt(3) == 0) {
            living.addEffect(new MobEffectInstance(MobEffects.POISON, 100, 0), this);
        }
    }

    @Override
    public boolean onClimbable() {
        return this.horizontalCollision || super.onClimbable();
    }
}
