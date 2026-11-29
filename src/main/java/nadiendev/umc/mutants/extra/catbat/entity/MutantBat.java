package nadiendev.umc.mutants.extra.catbat.entity;

import fuzs.mutantmonsters.world.entity.AdditionalSpawnDataEntity;
import fuzs.mutantmonsters.world.entity.EntityAnimation;
import java.util.EnumSet;
import nadiendev.umc.mutants.creatures.entity.MutantAnimated;
import nadiendev.umc.mutants.creatures.entity.MutantCombat;
import nadiendev.umc.mutants.creatures.entity.PlayAnimationGoal;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.server.level.ServerEntity;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomFlyingGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

/**
 * Mutant Bat: a big, owl-faced bat (the Meowl model) that hunts by flying. It circles its prey, bites to drain health,
 * dives from afar like a falcon and screeches: everything around goes dark and blind. When nothing is around it lands
 * and waddles about, taking off again as soon as it spots a player.
 */
public class MutantBat extends Monster implements MutantAnimated, GeoEntity {

    public static final EntityAnimation BITE = new EntityAnimation(16);
    public static final EntityAnimation DIVE = new EntityAnimation(40);
    public static final EntityAnimation SCREECH = new EntityAnimation(24);
    private static final EntityAnimation[] ANIMATIONS = {BITE, DIVE, SCREECH};

    /** Ticks of the dive: wind up, then the plunge, then the recovery. */
    private static final int DIVE_LAUNCH = 10;
    private static final int DIVE_RECOVER = 24;

    // Animations of the Blockbench model, with their names in the file.
    private static final RawAnimation IDLE = RawAnimation.begin().thenLoop("idle");
    private static final RawAnimation WALK = RawAnimation.begin().thenLoop("walk");
    private static final RawAnimation FLY = RawAnimation.begin().thenLoop("fly");
    private static final RawAnimation JUMP = RawAnimation.begin().thenLoop("jump");
    private static final RawAnimation JUMP_START = RawAnimation.begin().thenPlay("jump_start");
    private static final RawAnimation JUMP_END = RawAnimation.begin().thenPlay("jump_end");

    private EntityAnimation animation = EntityAnimation.NONE;
    private int animationTick;
    private int specialCooldown = 60;
    private int biteCooldown;
    private boolean diveHit;

    private final AnimatableInstanceCache geoCache = GeckoLibUtil.createInstanceCache(this);
    // Client only: take-off and landing, for the jump_start and jump_end animations.
    private boolean wasOnGround = true;
    private int airTicks;
    private int takeOffTicks;
    private int landTicks;

    public MutantBat(EntityType<? extends MutantBat> type, Level level) {
        super(type, level);
        this.xpReward = 30;
        this.moveControl = new FlyingMoveControl(this, 20, false);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 70.0)
                .add(Attributes.ATTACK_DAMAGE, 7.0)
                .add(Attributes.ARMOR, 2.0)
                .add(Attributes.MOVEMENT_SPEED, 0.28)
                .add(Attributes.FLYING_SPEED, 0.65)
                .add(Attributes.FOLLOW_RANGE, 40.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.3);
    }

    @Override
    protected PathNavigation createNavigation(Level level) {
        FlyingPathNavigation navigation = new FlyingPathNavigation(this, level);
        navigation.setCanOpenDoors(false);
        navigation.setCanFloat(true);
        navigation.setCanPassDoors(true);
        return navigation;
    }

    @Override
    protected void registerGoals() {
        PlayAnimationGoal.addAll(this, this.goalSelector);
        this.goalSelector.addGoal(1, new FloatGoal(this));
        this.goalSelector.addGoal(3, new HuntGoal());
        this.goalSelector.addGoal(6, new WaterAvoidingRandomFlyingGoal(this, 1.0));
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 12.0F));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this).setAlertOthers());
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true).setUnseenMemoryTicks(200));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, AbstractVillager.class, true));
        this.targetSelector.addGoal(4, new NearestAttackableTargetGoal<>(this, IronGolem.class, true));
    }

    // Mutant Monsters animation state.

    @Override
    public EntityAnimation getAnimation() {
        return this.animation;
    }

    @Override
    public void setAnimation(EntityAnimation animation) {
        this.animation = animation;
    }

    @Override
    public EntityAnimation[] getAnimations() {
        return ANIMATIONS;
    }

    @Override
    public int getAnimationTick() {
        return this.animationTick;
    }

    @Override
    public void setAnimationTick(int tick) {
        this.animationTick = tick;
    }

    private boolean trySpecial(EntityAnimation special, int cooldown) {
        if (this.specialCooldown > 0 || !this.tryAnimation(special)) {
            return false;
        }
        this.specialCooldown = cooldown;
        return true;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.isAnimationPlaying()) {
            this.animationTick++;
        }
        if (this.level().isClientSide) {
            this.tickClientFlight();
        } else {
            if (this.specialCooldown > 0) {
                this.specialCooldown--;
            }
            if (this.biteCooldown > 0) {
                this.biteCooldown--;
            }
        }
    }

    private void tickClientFlight() {
        boolean ground = this.onGround();
        if (this.wasOnGround && !ground) {
            this.takeOffTicks = 10;
        } else if (!this.wasOnGround && ground && this.airTicks > 10) {
            this.landTicks = 16;
        }
        this.airTicks = ground ? 0 : this.airTicks + 1;
        this.wasOnGround = ground;
        if (this.takeOffTicks > 0) {
            this.takeOffTicks--;
        }
        if (this.landTicks > 0) {
            this.landTicks--;
        }
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        LivingEntity target = this.getTarget();
        if (target == null || !target.isAlive() || this.isAnimationPlaying()) {
            return;
        }
        double distance = this.distanceToSqr(target);
        if (distance < 100.0 && this.random.nextInt(60) == 0 && this.trySpecial(SCREECH, 240)) {
            return;
        }
        if (distance > 25.0 && distance < 400.0 && this.hasLineOfSight(target) && this.random.nextInt(25) == 0) {
            this.trySpecial(DIVE, 80);
        }
    }

    @Override
    public void onAnimationTick(EntityAnimation current, int tick) {
        LivingEntity target = this.getTarget();
        float damage = (float) this.getAttributeValue(Attributes.ATTACK_DAMAGE);
        if (current == BITE) {
            if (tick < 6 && target != null) {
                this.flyTowards(target.getEyePosition().subtract(0.0, 0.4, 0.0), 0.35);
            }
            if (tick == 6) {
                this.playSound(SoundEvents.BAT_HURT, 1.5F, 0.5F);
                if (target != null && this.getBoundingBox().inflate(1.6).intersects(target.getBoundingBox())
                        && target.hurt(this.damageSources().mobAttack(this), damage)) {
                    // The bite drains blood: it heals 40% of what it dealt.
                    this.heal(damage * 0.4F);
                    MutantCombat.particles(this, ParticleTypes.DAMAGE_INDICATOR, target.getEyePosition(), 4, 0.3, 0.1);
                    MutantCombat.knock(target, this.position(), 0.3, 0.1);
                }
            }
        } else if (current == DIVE) {
            if (tick == 0) {
                this.diveHit = false;
                this.playSound(SoundEvents.BAT_TAKEOFF, 2.0F, 0.5F);
            }
            if (tick < DIVE_LAUNCH) {
                // Wind up: rise a little and hang in the air, staring at the prey.
                this.setDeltaMovement(this.getDeltaMovement().scale(0.5).add(0.0, 0.06, 0.0));
            } else if (tick < DIVE_RECOVER) {
                if (tick == DIVE_LAUNCH) {
                    this.playSound(SoundEvents.PHANTOM_SWOOP, 2.0F, 0.6F);
                }
                if (!this.diveHit && target != null) {
                    this.flyTowards(target.position().add(0.0, target.getBbHeight() * 0.5, 0.0), 1.5);
                    if (this.getBoundingBox().inflate(0.8).intersects(target.getBoundingBox())) {
                        this.diveHit = true;
                        if (target.hurt(this.damageSources().mobAttack(this), damage * 1.6F)) {
                            this.heal(damage * 0.4F);
                            target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 1), this);
                            MutantCombat.knock(target, this.position(), 0.9, 0.35);
                        }
                        MutantCombat.particles(this, ParticleTypes.CRIT, target.position().add(0.0, 1.0, 0.0), 12, 0.5, 0.2);
                        this.setDeltaMovement(this.getDeltaMovement().scale(-0.3).add(0.0, 0.5, 0.0));
                        this.setAnimationTick(DIVE_RECOVER);
                    } else if (this.horizontalCollision || this.verticalCollision && tick > DIVE_LAUNCH + 3) {
                        // Crashed into a wall: it shakes itself for the rest of the dive.
                        this.setAnimationTick(DIVE_RECOVER);
                    }
                }
            } else {
                this.setDeltaMovement(this.getDeltaMovement().scale(0.8).add(0.0, 0.03, 0.0));
            }
        } else if (current == SCREECH) {
            this.setDeltaMovement(this.getDeltaMovement().scale(0.6));
            if (tick == 8) {
                this.screech();
            }
        }
    }

    /** Sonic screech: what stands around goes dark and blind and takes a little sonic damage. */
    private void screech() {
        this.playSound(SoundEvents.BAT_AMBIENT, 4.0F, 0.4F);
        this.playSound(SoundEvents.WARDEN_SONIC_CHARGE, 1.0F, 1.8F);
        MutantCombat.particles(this, ParticleTypes.SONIC_BOOM, this.getEyePosition(), 1, 0.0, 0.0);
        MutantCombat.particles(this, ParticleTypes.SQUID_INK, this.getEyePosition(), 30, 3.0, 0.05);
        for (LivingEntity living : MutantCombat.around(this, this.position(), 10.0)) {
            if (living.hurt(this.damageSources().sonicBoom(this), 3.0F)) {
                living.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 160, 0), this);
                living.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 50, 0), this);
                living.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 0), this);
            }
        }
    }

    /** Sets the motion straight at {@code point}, for the bite and the dive. */
    private void flyTowards(Vec3 point, double speed) {
        Vec3 to = point.subtract(this.position());
        if (to.lengthSqr() < 1.0E-4) {
            return;
        }
        this.setDeltaMovement(to.normalize().scale(speed));
        this.hasImpulse = true;
        this.getLookControl().setLookAt(point);
        this.setYRot((float) (Mth.atan2(to.z, to.x) * Mth.RAD_TO_DEG) - 90.0F);
        this.yBodyRot = this.getYRot();
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        if (!this.isAnimationPlaying() && this.biteCooldown <= 0) {
            this.biteCooldown = 20;
            this.tryAnimation(BITE);
        }
        return true;
    }

    /** Its attacks happen in the air: while one plays it does not drop, even when the move control is idle. */
    @Override
    public boolean isNoGravity() {
        return super.isNoGravity() || this.isAnimationPlaying() && !this.onGround();
    }

    @Override
    public boolean causeFallDamage(float distance, float multiplier, DamageSource source) {
        return false;
    }

    @Override
    protected void checkFallDamage(double y, boolean onGround, BlockState state, BlockPos pos) {
    }

    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket(ServerEntity serverEntity) {
        return AdditionalSpawnDataEntity.getPacket(this, serverEntity);
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return this.getTarget() != null ? SoundEvents.BAT_AMBIENT : SoundEvents.CAT_STRAY_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.BAT_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.BAT_DEATH;
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
    }

    @Override
    public float getVoicePitch() {
        return (this.random.nextFloat() - this.random.nextFloat()) * 0.15F + 0.5F;
    }

    @Override
    protected float getSoundVolume() {
        return 1.4F;
    }

    @Override
    public int getMaxSpawnClusterSize() {
        return 1;
    }

    @Override
    public AABB getBoundingBoxForCulling() {
        return this.getBoundingBox().inflate(1.5);
    }

    @Override
    protected boolean canRide(Entity entity) {
        return false;
    }

    // GeckoLib.

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "main", 3, state -> {
            EntityAnimation current = this.getAnimation();
            int tick = this.getAnimationTick();
            if (current == DIVE) {
                return state.setAndContinue(tick < DIVE_LAUNCH ? JUMP_START : tick < DIVE_RECOVER ? JUMP : JUMP_END);
            }
            if (current == BITE) {
                return state.setAndContinue(JUMP_END);
            }
            if (current == SCREECH) {
                return state.setAndContinue(tick < 10 ? JUMP_START : JUMP);
            }
            if (this.takeOffTicks > 0) {
                return state.setAndContinue(JUMP_START);
            }
            if (this.landTicks > 0) {
                return state.setAndContinue(JUMP_END);
            }
            if (!this.onGround()) {
                return state.setAndContinue(FLY);
            }
            Vec3 motion = this.getDeltaMovement();
            boolean moving = motion.x * motion.x + motion.z * motion.z > 1.0E-4 || state.isMoving();
            return state.setAndContinue(moving ? WALK : IDLE);
        }));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.geoCache;
    }

    /**
     * Flies around the target and swoops in to bite: it keeps a few blocks above and to the side, then closes in when
     * the bite is ready. Dives and screeches are picked in {@link #customServerAiStep()}.
     */
    private class HuntGoal extends Goal {

        private float orbit;

        HuntGoal() {
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            LivingEntity target = MutantBat.this.getTarget();
            return target != null && target.isAlive();
        }

        @Override
        public void start() {
            this.orbit = MutantBat.this.random.nextFloat() * Mth.TWO_PI;
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void tick() {
            MutantBat bat = MutantBat.this;
            LivingEntity target = bat.getTarget();
            if (target == null) {
                return;
            }
            bat.getLookControl().setLookAt(target, 30.0F, 30.0F);
            this.orbit += 0.06F;
            Vec3 goal;
            if (bat.biteCooldown <= 0) {
                goal = target.position().add(0.0, target.getBbHeight() * 0.6, 0.0);
                if (bat.distanceToSqr(target) < 9.0 || bat.getBoundingBox().inflate(1.2).intersects(target.getBoundingBox())) {
                    bat.doHurtTarget(target);
                }
            } else {
                goal = target.position().add(Mth.cos(this.orbit) * 5.0, 3.0 + Mth.sin(this.orbit * 2.0F) * 0.8, Mth.sin(this.orbit) * 5.0);
            }
            bat.getMoveControl().setWantedPosition(goal.x, goal.y, goal.z, 1.2);
        }
    }
}
