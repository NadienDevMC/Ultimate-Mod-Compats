package nadiendev.umc.mutants.creatures.entity;

import fuzs.mutantmonsters.world.entity.EntityAnimation;
import fuzs.mutantmonsters.world.entity.ai.goal.MutantMeleeAttackGoal;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.FollowOwnerGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.SitWhenOrderedToGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NonTameRandomTargetGoal;
import net.minecraft.world.entity.ai.goal.target.OwnerHurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.OwnerHurtTargetGoal;
import net.minecraft.world.entity.animal.Rabbit;
import net.minecraft.world.entity.animal.Sheep;
import net.minecraft.world.entity.animal.Wolf;
import net.minecraft.world.entity.monster.AbstractSkeleton;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * Mutant Wolf: a huge hunched wolf. Wild ones hunt and fight back when hurt; tame it with bones (or turn a wolf with
 * Mythical A) and it becomes a companion that pounces on your enemies and howls to give you and its pack strength.
 */
public class MutantWolf extends MutantCompanion {

    public static final EntityAnimation BITE = new EntityAnimation(14);
    public static final EntityAnimation POUNCE = new EntityAnimation(28);
    public static final EntityAnimation HOWL = new EntityAnimation(40);
    private static final EntityAnimation[] ANIMATIONS = {BITE, POUNCE, HOWL};

    public MutantWolf(EntityType<? extends MutantWolf> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return TamableAnimal.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 100.0)
                .add(Attributes.ATTACK_DAMAGE, 10.0)
                .add(Attributes.ARMOR, 4.0)
                .add(Attributes.MOVEMENT_SPEED, 0.36)
                .add(Attributes.FOLLOW_RANGE, 32.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.6)
                .add(Attributes.STEP_HEIGHT, 1.0)
                .add(Attributes.SAFE_FALL_DISTANCE, 8.0);
    }

    @Override
    protected void registerGoals() {
        PlayAnimationGoal.addAll(this, this.goalSelector);
        this.goalSelector.addGoal(1, new FloatGoal(this));
        this.goalSelector.addGoal(2, new SitWhenOrderedToGoal(this));
        this.goalSelector.addGoal(3, new MutantMeleeAttackGoal(this, 1.25).setMaxAttackTick(8));
        this.goalSelector.addGoal(4, new FollowOwnerGoal(this, 1.1, 12.0F, 4.0F));
        this.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 1.0));
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new OwnerHurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new OwnerHurtTargetGoal(this));
        this.targetSelector.addGoal(3, new HurtByTargetGoal(this).setAlertOthers());
        this.targetSelector.addGoal(4, new NonTameRandomTargetGoal<>(this, Sheep.class, false, null));
        this.targetSelector.addGoal(4, new NonTameRandomTargetGoal<>(this, Rabbit.class, false, null));
        this.targetSelector.addGoal(5, new NonTameRandomTargetGoal<>(this, AbstractSkeleton.class, false, null));
    }

    @Override
    public EntityAnimation[] getAnimations() {
        return ANIMATIONS;
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        if (!this.isAnimationPlaying()) {
            this.tryAnimation(BITE);
        }
        return true;
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        LivingEntity target = this.getTarget();
        if (target == null || this.isAnimationPlaying() || !this.onGround() || this.isOrderedToSit()) {
            return;
        }
        double distance = this.distanceToSqr(target);
        if (this.getHealth() < this.getMaxHealth() * 0.5F && this.random.nextInt(40) == 0 && this.trySpecial(HOWL, 600)) {
            return;
        }
        if (distance > 12.0 && distance < 144.0 && this.hasLineOfSight(target) && this.random.nextInt(20) == 0) {
            this.trySpecial(POUNCE, 60);
        }
    }

    @Override
    public void onAnimationTick(EntityAnimation animation, int tick) {
        LivingEntity target = this.getTarget();
        float damage = (float) this.getAttributeValue(Attributes.ATTACK_DAMAGE);
        if (animation == BITE) {
            if (tick == 6) {
                this.playSound(SoundEvents.WOLF_GROWL, 1.0F, 0.6F);
                MutantCombat.strike(this, 2.4, 50.0F, damage, living -> MutantCombat.knock(living, this.position(), 0.4, 0.1));
            }
        } else if (animation == POUNCE) {
            if (tick == 6) {
                this.playSound(SoundEvents.WOLF_GROWL, 1.5F, 0.5F);
                if (target != null) {
                    Vec3 to = target.position().subtract(this.position());
                    double horizontal = Math.max(0.1, Math.sqrt(to.x * to.x + to.z * to.z));
                    double speed = Math.min(2.0, horizontal * 0.2);
                    this.setDeltaMovement(to.x / horizontal * speed, 0.6, to.z / horizontal * speed);
                    this.hasImpulse = true;
                }
            }
            if (tick > 10 && tick < 22 && this.onGround()) {
                this.playSound(SoundEvents.GENERIC_EXPLODE.value(), 0.4F, 0.9F);
                MutantCombat.particles(this, ParticleTypes.POOF, this.position(), 15, 1.0, 0.05);
                for (LivingEntity living : MutantCombat.around(this, this.position(), 3.0)) {
                    if (living.hurt(this.damageSources().mobAttack(this), damage * 1.4F)) {
                        living.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 1), this);
                        MutantCombat.knock(living, this.position(), 0.6, 0.3);
                    }
                }
                this.setAnimationTick(22);
            }
        } else if (animation == HOWL) {
            if (tick == 10) {
                this.playSound(SoundEvents.WOLF_HOWL, 3.0F, 0.5F);
            }
            if (tick == 20) {
                MutantCombat.particles(this, ParticleTypes.NOTE, this.position().add(0.0, this.getBbHeight() + 0.5, 0.0), 6, 0.6, 0.5);
                LivingEntity owner = this.getOwner();
                if (owner != null && owner.distanceToSqr(this) < 400.0) {
                    owner.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 600, 0), this);
                    owner.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 600, 0), this);
                }
                for (Wolf wolf : this.level().getEntitiesOfClass(Wolf.class, this.getBoundingBox().inflate(20.0))) {
                    if (this.isTame() ? wolf.isTame() && wolf.getOwnerUUID() != null && wolf.getOwnerUUID().equals(this.getOwnerUUID()) : !wolf.isTame()) {
                        wolf.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 600, 1), this);
                        if (target != null) {
                            wolf.setTarget(target);
                        }
                    }
                }
                this.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 200, 1), this);
            }
        }
    }

    @Override
    protected boolean isTamingItem(ItemStack stack) {
        return stack.is(Items.BONE);
    }

    @Override
    protected int tameChance() {
        return 6;
    }

    @Override
    public boolean isFood(ItemStack stack) {
        return stack.is(ItemTags.WOLF_FOOD);
    }

    @Override
    protected SoundEvent getAmbientSound() {
        if (this.getTarget() != null) {
            return SoundEvents.WOLF_GROWL;
        }
        return this.isTame() && this.getHealth() < this.getMaxHealth() * 0.4F ? SoundEvents.WOLF_WHINE : SoundEvents.WOLF_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.WOLF_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.WOLF_DEATH;
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
        this.playSound(SoundEvents.WOLF_STEP, 0.3F, 0.6F);
    }
}
