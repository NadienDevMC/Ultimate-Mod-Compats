package nadiendev.umc.mutants.creatures.entity;

import fuzs.mutantmonsters.world.entity.EntityAnimation;
import fuzs.mutantmonsters.world.entity.ai.goal.MutantMeleeAttackGoal;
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
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.entity.ai.control.SmoothSwimmingMoveControl;
import net.minecraft.world.entity.ai.goal.FollowOwnerGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.RandomSwimmingGoal;
import net.minecraft.world.entity.ai.goal.SitWhenOrderedToGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NonTameRandomTargetGoal;
import net.minecraft.world.entity.ai.goal.target.OwnerHurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.OwnerHurtTargetGoal;
import net.minecraft.world.entity.ai.navigation.AmphibiousPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.animal.AbstractFish;
import net.minecraft.world.entity.animal.Squid;
import net.minecraft.world.entity.monster.Drowned;
import net.minecraft.world.entity.monster.Guardian;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.phys.Vec3;

/**
 * Mutant Axolotl: a huge amphibian, at home in water and able to crawl on land. It bites, whips everything around with
 * its tail, and plays dead to heal when hurt badly. Befriend it with a bucket of tropical fish (or turn an axolotl with
 * Mythical A) and it guards you, healing you while you fight side by side.
 */
public class MutantAxolotl extends MutantCompanion {

    public static final EntityAnimation BITE = new EntityAnimation(14);
    public static final EntityAnimation TAIL_WHIP = new EntityAnimation(24);
    public static final EntityAnimation PLAY_DEAD = new EntityAnimation(160);
    private static final EntityAnimation[] ANIMATIONS = {BITE, TAIL_WHIP, PLAY_DEAD};

    private final MoveControl landControl;
    private final MoveControl waterControl;

    public MutantAxolotl(EntityType<? extends MutantAxolotl> type, Level level) {
        super(type, level);
        this.setPathfindingMalus(PathType.WATER, 0.0F);
        this.landControl = new MoveControl(this);
        this.waterControl = new SmoothSwimmingMoveControl(this, 85, 10, 0.12F, 0.5F, false);
        this.moveControl = this.landControl;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return TamableAnimal.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 110.0)
                .add(Attributes.ATTACK_DAMAGE, 9.0)
                .add(Attributes.ARMOR, 2.0)
                .add(Attributes.MOVEMENT_SPEED, 0.22)
                .add(Attributes.FOLLOW_RANGE, 32.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.7)
                .add(Attributes.STEP_HEIGHT, 1.0)
                .add(Attributes.OXYGEN_BONUS, 100.0);
    }

    @Override
    protected PathNavigation createNavigation(Level level) {
        return new AmphibiousPathNavigation(this, level);
    }

    @Override
    protected void registerGoals() {
        PlayAnimationGoal.addAll(this, this.goalSelector);
        this.goalSelector.addGoal(2, new SitWhenOrderedToGoal(this));
        this.goalSelector.addGoal(3, new MutantMeleeAttackGoal(this, 1.3).setMaxAttackTick(8));
        this.goalSelector.addGoal(4, new FollowOwnerGoal(this, 1.2, 10.0F, 4.0F));
        this.goalSelector.addGoal(5, new RandomSwimmingGoal(this, 1.0, 40));
        this.goalSelector.addGoal(6, new RandomStrollGoal(this, 0.8));
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new OwnerHurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new OwnerHurtTargetGoal(this));
        this.targetSelector.addGoal(3, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(4, new NearestAttackableTargetGoal<>(this, Drowned.class, true));
        this.targetSelector.addGoal(4, new NearestAttackableTargetGoal<>(this, Guardian.class, true));
        this.targetSelector.addGoal(5, new NonTameRandomTargetGoal<>(this, AbstractFish.class, false, null));
        this.targetSelector.addGoal(5, new NonTameRandomTargetGoal<>(this, Squid.class, false, null));
    }

    @Override
    public EntityAnimation[] getAnimations() {
        return ANIMATIONS;
    }

    @Override
    public boolean canDrownInFluidType(net.neoforged.neoforge.fluids.FluidType type) {
        return false;
    }

    @Override
    public boolean isPushedByFluid() {
        return false;
    }

    @Override
    public float getWalkTargetValue(net.minecraft.core.BlockPos pos, LevelReader level) {
        return level.getFluidState(pos).isEmpty() ? 0.0F : 10.0F;
    }

    @Override
    public void travel(Vec3 travelVector) {
        if (this.isControlledByLocalInstance() && this.isInWater()) {
            this.moveRelative(this.getSpeed(), travelVector);
            this.move(net.minecraft.world.entity.MoverType.SELF, this.getDeltaMovement());
            this.setDeltaMovement(this.getDeltaMovement().scale(0.9));
        } else {
            super.travel(travelVector);
        }
    }

    @Override
    protected void customServerAiStep() {
        // Swims smoothly in water and walks on land, keeping where it was heading.
        MoveControl wanted = this.isInWater() ? this.waterControl : this.landControl;
        if (wanted != this.moveControl) {
            if (this.moveControl.hasWanted()) {
                wanted.setWantedPosition(this.moveControl.getWantedX(), this.moveControl.getWantedY(), this.moveControl.getWantedZ(), this.moveControl.getSpeedModifier());
            }
            this.moveControl = wanted;
        }
        super.customServerAiStep();
        if (this.isAnimationPlaying()) {
            return;
        }
        if (this.getHealth() < this.getMaxHealth() * 0.3F && this.getLastHurtByMob() != null && this.random.nextInt(10) == 0) {
            if (this.trySpecial(PLAY_DEAD, 1200)) {
                return;
            }
        }
        LivingEntity target = this.getTarget();
        if (target != null && this.distanceToSqr(target) < 16.0 && this.random.nextInt(25) == 0) {
            this.trySpecial(TAIL_WHIP, 60);
        }
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        if (!this.isAnimationPlaying()) {
            this.tryAnimation(BITE);
        }
        return true;
    }

    @Override
    public void onAnimationTick(EntityAnimation animation, int tick) {
        float damage = (float) this.getAttributeValue(Attributes.ATTACK_DAMAGE);
        if (animation == BITE) {
            if (tick == 6) {
                this.playSound(SoundEvents.AXOLOTL_ATTACK, 1.5F, 0.6F);
                MutantCombat.strike(this, 2.4, 50.0F, damage, living -> this.onKillAssist(living));
            }
        } else if (animation == TAIL_WHIP) {
            if (tick == 10) {
                this.playSound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.5F, 0.5F);
                MutantCombat.particles(this, this.isInWater() ? ParticleTypes.BUBBLE : ParticleTypes.SWEEP_ATTACK, this.position().add(0.0, 0.6, 0.0), 20, 1.6, 0.1);
                for (LivingEntity living : MutantCombat.around(this, this.position(), 4.0)) {
                    if (living.hurt(this.damageSources().mobAttack(this), damage * 0.8F)) {
                        MutantCombat.knock(living, this.position(), 1.4, 0.3);
                        this.onKillAssist(living);
                    }
                }
            }
        } else if (animation == PLAY_DEAD) {
            if (tick == 1) {
                this.setTarget(null);
                this.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 160, 2), this);
                this.playSound(SoundEvents.AXOLOTL_HURT, 1.0F, 0.5F);
            }
            if (this.getLastHurtByMob() instanceof net.minecraft.world.entity.Mob mob && mob.getTarget() == this) {
                mob.setTarget(null);
            }
        }
    }

    /** Like axolotls, its companions heal while they fight together. */
    private void onKillAssist(LivingEntity living) {
        LivingEntity owner = this.getOwner();
        if (owner != null && owner.distanceToSqr(this) < 400.0 && (owner.isInWater() || this.isInWater())) {
            owner.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 100, 0), this);
        }
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (this.getAnimation() == PLAY_DEAD) {
            amount *= 0.5F;
        }
        return super.hurt(source, amount);
    }

    @Override
    protected boolean isTamingItem(ItemStack stack) {
        return stack.is(Items.TROPICAL_FISH_BUCKET);
    }

    @Override
    protected int tameChance() {
        return 3;
    }

    @Override
    protected ItemStack tamingRemainder(ItemStack stack) {
        return new ItemStack(Items.WATER_BUCKET);
    }

    @Override
    public boolean isFood(ItemStack stack) {
        return stack.is(ItemTags.AXOLOTL_FOOD) || stack.is(Items.TROPICAL_FISH) || stack.is(Items.COD) || stack.is(Items.SALMON);
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return this.isInWater() ? SoundEvents.AXOLOTL_IDLE_WATER : SoundEvents.AXOLOTL_IDLE_AIR;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.AXOLOTL_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.AXOLOTL_DEATH;
    }

    @Override
    protected SoundEvent getSwimSound() {
        return SoundEvents.AXOLOTL_SWIM;
    }
}
