package nadiendev.umc.mutants.creatures.entity;

import fuzs.mutantmonsters.world.entity.EntityAnimation;
import fuzs.mutantmonsters.world.entity.ai.goal.MutantMeleeAttackGoal;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.ints.IntList;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * Mutant Hoglin: a charging beast. It gores whatever is close and tosses it in the air, and from afar it scrapes the
 * ground and charges through everything in its way. Hit it three times in a few seconds and it flies into a rage:
 * faster, harder hitting, and charging far more often.
 */
public class MutantHoglin extends MutantCreature {

    public static final EntityAnimation GORE = new EntityAnimation(16);
    public static final EntityAnimation CHARGE = new EntityAnimation(46);
    public static final EntityAnimation ROAR = new EntityAnimation(30);
    private static final EntityAnimation[] ANIMATIONS = {GORE, CHARGE, ROAR};
    private static final EntityDataAccessor<Boolean> ENRAGED = SynchedEntityData.defineId(MutantHoglin.class, EntityDataSerializers.BOOLEAN);
    private static final ResourceLocation RAGE_SPEED = ResourceLocation.fromNamespaceAndPath("umc", "mutant_hoglin_rage_speed");
    private static final ResourceLocation RAGE_DAMAGE = ResourceLocation.fromNamespaceAndPath("umc", "mutant_hoglin_rage_damage");

    private final IntList recentHits = new IntArrayList();
    private final Set<Integer> chargeHits = new HashSet<>();
    private int rageTicks;
    private Vec3 chargeDirection = Vec3.ZERO;

    public MutantHoglin(EntityType<? extends MutantHoglin> type, Level level) {
        super(type, level);
        this.xpReward = 35;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 160.0)
                .add(Attributes.ATTACK_DAMAGE, 12.0)
                .add(Attributes.ARMOR, 4.0)
                .add(Attributes.MOVEMENT_SPEED, 0.32)
                .add(Attributes.FOLLOW_RANGE, 40.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0)
                .add(Attributes.ATTACK_KNOCKBACK, 1.5)
                .add(Attributes.STEP_HEIGHT, 1.0);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(ENRAGED, false);
    }

    public boolean isEnraged() {
        return this.entityData.get(ENRAGED);
    }

    @Override
    protected void registerCombatGoals() {
        this.goalSelector.addGoal(1, new MutantMeleeAttackGoal(this, 1.2).setMaxAttackTick(6));
    }

    @Override
    public EntityAnimation[] getAnimations() {
        return ANIMATIONS;
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        if (!this.isAnimationPlaying()) {
            this.tryAnimation(GORE);
        }
        return true;
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (this.rageTicks > 0 && --this.rageTicks == 0) {
            this.setEnraged(false);
        }
        this.recentHits.removeIf(tick -> this.tickCount - tick > 60);
        LivingEntity target = this.getTarget();
        if (target == null || this.isAnimationPlaying() || !this.onGround()) {
            return;
        }
        double distance = this.distanceToSqr(target);
        if (distance > 25.0 && distance < 400.0 && this.hasLineOfSight(target) && this.random.nextInt(this.isEnraged() ? 8 : 25) == 0) {
            this.trySpecial(CHARGE, this.isEnraged() ? 30 : 80);
        }
    }

    @Override
    public void onAnimationTick(EntityAnimation animation, int tick) {
        LivingEntity target = this.getTarget();
        float damage = (float) this.getAttributeValue(Attributes.ATTACK_DAMAGE);
        if (animation == GORE) {
            if (tick == 6) {
                this.playSound(SoundEvents.HOGLIN_ATTACK, 1.5F, 0.6F);
                MutantCombat.strike(this, 3.0, 60.0F, damage, living -> MutantCombat.knock(living, this.position(), 0.6, 0.9));
            }
        } else if (animation == CHARGE) {
            if (tick < 14) {
                if (target != null) {
                    this.lookAt(target, 30.0F, 30.0F);
                    this.yBodyRot = this.getYRot();
                }
                if (tick % 4 == 0) {
                    this.playSound(SoundEvents.HOGLIN_STEP, 1.0F, 0.5F);
                    BlockState ground = this.getBlockStateOn();
                    MutantCombat.particles(this, new BlockParticleOption(ParticleTypes.BLOCK, ground), this.position(), 8, 0.6, 0.1);
                }
            }
            if (tick == 14) {
                this.playSound(SoundEvents.HOGLIN_ANGRY, 2.0F, 0.5F);
                this.chargeHits.clear();
                Vec3 to = target != null ? target.position().subtract(this.position()) : this.getLookAngle();
                this.chargeDirection = new Vec3(to.x, 0.0, to.z).normalize();
            }
            if (tick >= 14 && tick < 42) {
                double speed = this.isEnraged() ? 0.75 : 0.6;
                this.setDeltaMovement(this.chargeDirection.x * speed, this.getDeltaMovement().y, this.chargeDirection.z * speed);
                this.setYRot((float) Math.toDegrees(Math.atan2(-this.chargeDirection.x, this.chargeDirection.z)));
                this.yBodyRot = this.getYRot();
                this.yHeadRot = this.getYRot();
                for (LivingEntity living : MutantCombat.inFront(this, 1.2, 80.0F)) {
                    if (this.chargeHits.add(living.getId()) && living.hurt(this.damageSources().mobAttack(this), damage * 1.5F)) {
                        MutantCombat.knock(living, this.position(), 2.0, 0.7);
                        this.playSound(SoundEvents.HOGLIN_ATTACK, 1.5F, 0.5F);
                    }
                }
                if (this.horizontalCollision) {
                    this.playSound(SoundEvents.GENERIC_EXPLODE.value(), 0.5F, 0.8F);
                    MutantCombat.particles(this, ParticleTypes.CRIT, this.position().add(0.0, 1.5, 0.0), 20, 0.8, 0.2);
                    this.setDeltaMovement(this.chargeDirection.scale(-0.4).add(0.0, 0.2, 0.0));
                    this.setAnimationTick(42);
                }
            }
        } else if (animation == ROAR) {
            if (tick == 6) {
                this.playSound(SoundEvents.HOGLIN_ANGRY, 3.0F, 0.4F);
                this.playSound(SoundEvents.RAVAGER_ROAR, 1.5F, 0.8F);
            }
            if (tick == 10) {
                for (LivingEntity living : MutantCombat.around(this, this.position(), 5.0)) {
                    MutantCombat.knock(living, this.position(), 1.2, 0.3);
                }
            }
        }
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        boolean hurt = super.hurt(source, amount);
        if (hurt && !this.level().isClientSide && source.getEntity() instanceof LivingEntity) {
            this.recentHits.add(this.tickCount);
            if (this.recentHits.size() >= 3 && !this.isEnraged()) {
                this.recentHits.clear();
                this.setEnraged(true);
                if (!this.isAnimationPlaying()) {
                    this.tryAnimation(ROAR);
                }
            }
        }
        return hurt;
    }

    private void setEnraged(boolean enraged) {
        this.entityData.set(ENRAGED, enraged);
        this.rageTicks = enraged ? 240 : 0;
        AttributeInstance speed = this.getAttribute(Attributes.MOVEMENT_SPEED);
        AttributeInstance attack = this.getAttribute(Attributes.ATTACK_DAMAGE);
        if (speed == null || attack == null) {
            return;
        }
        speed.removeModifier(RAGE_SPEED);
        attack.removeModifier(RAGE_DAMAGE);
        if (enraged) {
            speed.addTransientModifier(new AttributeModifier(RAGE_SPEED, 0.4, AttributeModifier.Operation.ADD_MULTIPLIED_BASE));
            attack.addTransientModifier(new AttributeModifier(RAGE_DAMAGE, 0.5, AttributeModifier.Operation.ADD_MULTIPLIED_BASE));
        }
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (this.level().isClientSide && this.isEnraged() && this.random.nextInt(3) == 0) {
            this.level().addParticle(ParticleTypes.ANGRY_VILLAGER, this.getRandomX(0.6), this.getY(0.9), this.getRandomZ(0.6), 0.0, 0.0, 0.0);
        }
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return this.isEnraged() ? SoundEvents.HOGLIN_ANGRY : SoundEvents.HOGLIN_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.HOGLIN_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.HOGLIN_DEATH;
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
        this.playSound(SoundEvents.HOGLIN_STEP, 0.3F, 0.6F);
    }
}
