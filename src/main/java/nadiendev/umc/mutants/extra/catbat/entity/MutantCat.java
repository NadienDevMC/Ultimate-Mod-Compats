package nadiendev.umc.mutants.extra.catbat.entity;

import fuzs.mutantmonsters.world.entity.EntityAnimation;
import fuzs.mutantmonsters.world.entity.ai.goal.MutantMeleeAttackGoal;
import java.util.List;
import nadiendev.umc.mutants.creatures.entity.MutantCombat;
import nadiendev.umc.mutants.creatures.entity.MutantCompanion;
import nadiendev.umc.mutants.creatures.entity.PlayAnimationGoal;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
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
import net.minecraft.world.entity.animal.Chicken;
import net.minecraft.world.entity.animal.Rabbit;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.monster.Phantom;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.PlayState;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

/**
 * Mutant Cat: a huge, silent white cat. Wild ones are calm by day, but hunt rabbits and chickens and stalk players at
 * night; hurting one makes it fight back. It scratches with both paws, pounces from afar and hisses: creepers run from
 * it, phantoms keep away and foes around it are weakened. Tame it with raw fish (or turn a cat or an ocelot with
 * Mythical A) and it becomes a companion that sits, follows and defends you.
 */
public class MutantCat extends MutantCompanion implements GeoEntity {

    public static final EntityAnimation SCRATCH = new EntityAnimation(12);
    public static final EntityAnimation POUNCE = new EntityAnimation(30);
    public static final EntityAnimation HISS = new EntityAnimation(40);
    private static final EntityAnimation[] ANIMATIONS = {SCRATCH, POUNCE, HISS};

    /** Whether it is chasing something: picks the "to target" walk and idle of the model. */
    private static final EntityDataAccessor<Boolean> HUNTING = SynchedEntityData.defineId(MutantCat.class, EntityDataSerializers.BOOLEAN);

    // Animations of the Blockbench model, with their names in the file.
    private static final RawAnimation WALK = RawAnimation.begin().thenLoop("animation.mocelot.walk");
    private static final RawAnimation WALK_TO_TARGET = RawAnimation.begin().thenLoop("animation.mocelot.walk_to_target");
    private static final RawAnimation IDLE = RawAnimation.begin().thenLoop("animation.mocelot.move");
    private static final RawAnimation IDLE_TO_TARGET = RawAnimation.begin().thenLoop("animation.mocelot.move_to_target");
    private static final RawAnimation SIT = RawAnimation.begin().thenLoop("animation.mcat.sit");
    private static final RawAnimation FLOWER = RawAnimation.begin().thenLoop("animation.mocelot.flower");
    private static final RawAnimation ATTACK = RawAnimation.begin().thenPlay("animation.mocelot.attack");

    private final AnimatableInstanceCache geoCache = GeckoLibUtil.createInstanceCache(this);
    /** Client only: the animation the attack controller saw last, to restart the swipe on every new attack. */
    private EntityAnimation geoLastAnimation = EntityAnimation.NONE;

    public MutantCat(EntityType<? extends MutantCat> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return TamableAnimal.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 90.0)
                .add(Attributes.ATTACK_DAMAGE, 9.0)
                .add(Attributes.ARMOR, 3.0)
                .add(Attributes.MOVEMENT_SPEED, 0.38)
                .add(Attributes.FOLLOW_RANGE, 32.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.4)
                .add(Attributes.STEP_HEIGHT, 1.25)
                .add(Attributes.SAFE_FALL_DISTANCE, 16.0);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(HUNTING, false);
    }

    public boolean isHunting() {
        return this.entityData.get(HUNTING);
    }

    @Override
    protected void registerGoals() {
        PlayAnimationGoal.addAll(this, this.goalSelector);
        this.goalSelector.addGoal(1, new FloatGoal(this));
        this.goalSelector.addGoal(2, new SitWhenOrderedToGoal(this));
        this.goalSelector.addGoal(3, new MutantMeleeAttackGoal(this, 1.3).setMaxAttackTick(8));
        this.goalSelector.addGoal(4, new FollowOwnerGoal(this, 1.1, 12.0F, 4.0F));
        this.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.9));
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 10.0F));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new OwnerHurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new OwnerHurtTargetGoal(this));
        this.targetSelector.addGoal(3, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(4, new NonTameRandomTargetGoal<>(this, Rabbit.class, false, null));
        this.targetSelector.addGoal(4, new NonTameRandomTargetGoal<>(this, Chicken.class, false, null));
        // A wild Mutant Cat is a night hunter: after dusk it stalks the players it sees.
        this.targetSelector.addGoal(5, new NonTameRandomTargetGoal<>(this, Player.class, true, living -> !this.level().isDay()));
    }

    @Override
    public EntityAnimation[] getAnimations() {
        return ANIMATIONS;
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        if (!this.isAnimationPlaying()) {
            this.tryAnimation(SCRATCH);
        }
        return true;
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        LivingEntity target = this.getTarget();
        this.entityData.set(HUNTING, target != null && target.isAlive());
        if (this.isAnimationPlaying() || !this.onGround() || this.isOrderedToSit()) {
            return;
        }
        // Hiss when a creeper comes close or when it is badly hurt with foes around.
        if (this.random.nextInt(30) == 0 && (this.nearbyCreeper() || target != null && this.getHealth() < this.getMaxHealth() * 0.4F)
                && this.trySpecial(HISS, 400)) {
            return;
        }
        if (target == null) {
            return;
        }
        double distance = this.distanceToSqr(target);
        if (distance > 9.0 && distance < 144.0 && this.hasLineOfSight(target) && this.random.nextInt(20) == 0) {
            this.trySpecial(POUNCE, 70);
        }
    }

    private boolean nearbyCreeper() {
        return !this.level().getEntitiesOfClass(Creeper.class, this.getBoundingBox().inflate(8.0)).isEmpty();
    }

    @Override
    public void onAnimationTick(EntityAnimation animation, int tick) {
        LivingEntity target = this.getTarget();
        float damage = (float) this.getAttributeValue(Attributes.ATTACK_DAMAGE);
        if (animation == SCRATCH) {
            if (tick == 5) {
                this.playSound(SoundEvents.CAT_HISS, 1.2F, 0.6F);
                // Both paws: a wide swipe in front that leaves the target bleeding a little.
                MutantCombat.strike(this, 2.6, 70.0F, damage, living -> {
                    MutantCombat.knock(living, this.position(), 0.35, 0.1);
                    living.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 40, 0), this);
                });
            }
        } else if (animation == POUNCE) {
            if (tick == 6) {
                this.playSound(SoundEvents.CAT_HISS, 1.6F, 0.5F);
                if (target != null) {
                    Vec3 to = target.position().subtract(this.position());
                    double horizontal = Math.max(0.1, Math.sqrt(to.x * to.x + to.z * to.z));
                    double speed = Math.min(2.1, horizontal * 0.22);
                    this.setDeltaMovement(to.x / horizontal * speed, 0.65, to.z / horizontal * speed);
                    this.hasImpulse = true;
                }
            }
            if (tick > 10 && tick < 24 && this.onGround()) {
                this.playSound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.4F, 0.6F);
                MutantCombat.particles(this, ParticleTypes.SWEEP_ATTACK, this.position().add(0.0, 0.6, 0.0), 4, 1.0, 0.0);
                MutantCombat.particles(this, ParticleTypes.POOF, this.position(), 12, 1.0, 0.05);
                for (LivingEntity living : MutantCombat.around(this, this.position(), 3.0)) {
                    if (living.hurt(this.damageSources().mobAttack(this), damage * 1.4F)) {
                        living.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 1), this);
                        MutantCombat.knock(living, this.position(), 0.6, 0.3);
                    }
                }
                this.setAnimationTick(24);
            }
        } else if (animation == HISS) {
            if (tick == 4) {
                this.playSound(SoundEvents.CAT_HISS, 3.0F, 0.4F);
            }
            if (tick == 12) {
                this.hiss();
            }
        }
    }

    /** Creepers flee, phantoms are driven off, foes around are weakened and pushed away. */
    private void hiss() {
        MutantCombat.particles(this, ParticleTypes.ANGRY_VILLAGER, this.position().add(0.0, this.getBbHeight(), 0.0), 6, 0.8, 0.0);
        List<Mob> mobs = this.level().getEntitiesOfClass(Mob.class, this.getBoundingBox().inflate(10.0), mob -> mob != this && mob.isAlive());
        for (Mob mob : mobs) {
            if (mob instanceof Creeper creeper) {
                creeper.setSwellDir(-1);
                creeper.setTarget(null);
                MutantCombat.knock(creeper, this.position(), 0.8, 0.2);
            } else if (mob instanceof Phantom phantom) {
                phantom.setTarget(null);
                phantom.setDeltaMovement(phantom.getDeltaMovement().add(0.0, 0.8, 0.0));
            }
        }
        for (LivingEntity living : MutantCombat.around(this, this.position(), 6.0)) {
            if (living instanceof Enemy || living == this.getTarget()) {
                living.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 120, 1), this);
                living.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 100, 0), this);
                MutantCombat.knock(living, this.position(), 0.7, 0.2);
            }
        }
    }

    @Override
    protected boolean isTamingItem(ItemStack stack) {
        return stack.is(ItemTags.CAT_FOOD);
    }

    @Override
    protected int tameChance() {
        return 8;
    }

    @Override
    public boolean isFood(ItemStack stack) {
        return stack.is(ItemTags.CAT_FOOD);
    }

    @Override
    protected SoundEvent getAmbientSound() {
        if (this.isHunting()) {
            return SoundEvents.CAT_HISS;
        }
        if (this.isTame()) {
            return this.random.nextInt(4) == 0 ? SoundEvents.CAT_PURREOW : SoundEvents.CAT_PURR;
        }
        return SoundEvents.CAT_STRAY_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.CAT_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.CAT_DEATH;
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
        // Cats are silent walkers, even the mutant ones.
    }

    // GeckoLib.

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "main", 4, state -> {
            if (this.getAnimation() == HISS) {
                return state.setAndContinue(FLOWER);
            }
            if (this.isInSittingPose()) {
                return state.setAndContinue(SIT);
            }
            boolean moving = state.getLimbSwingAmount() > 0.04F || state.isMoving();
            if (moving) {
                return state.setAndContinue(this.isHunting() ? WALK_TO_TARGET : WALK);
            }
            return state.setAndContinue(this.isHunting() ? IDLE_TO_TARGET : IDLE);
        }));
        controllers.add(new AnimationController<>(this, "attack", 0, state -> {
            EntityAnimation animation = this.getAnimation();
            boolean started = animation != this.geoLastAnimation;
            this.geoLastAnimation = animation;
            if (animation == SCRATCH || animation == POUNCE) {
                if (started) {
                    state.getController().forceAnimationReset();
                }
                return state.setAndContinue(ATTACK);
            }
            return state.getController().getAnimationState() == AnimationController.State.STOPPED ? PlayState.STOP : PlayState.CONTINUE;
        }));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.geoCache;
    }
}
