package nadiendev.umc.mutants.creatures.entity;

import fuzs.mutantmonsters.world.entity.EntityAnimation;
import java.util.EnumSet;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.projectile.LargeFireball;
import net.minecraft.world.entity.projectile.SmallFireball;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.phys.Vec3;

/**
 * Mutant Blaze: a floating fortress that fights from afar with fireball volleys and meteors, and burns everything
 * that comes close. Three shields of blaze rods orbit it: every shield has to be broken before its body takes
 * damage, and they grow back when it is left alone.
 */
public class MutantBlaze extends MutantCreature {

    public static final EntityAnimation VOLLEY = new EntityAnimation(40);
    public static final EntityAnimation METEOR = new EntityAnimation(50);
    public static final EntityAnimation INFERNO = new EntityAnimation(32);
    private static final EntityAnimation[] ANIMATIONS = {VOLLEY, METEOR, INFERNO};

    public static final int MAX_SHIELDS = 3;
    private static final float SHIELD_HEALTH = 24.0F;
    private static final EntityDataAccessor<Integer> SHIELDS = SynchedEntityData.defineId(MutantBlaze.class, EntityDataSerializers.INT);
    /** Client side: ticks since the last shield broke, for the shatter flash. */
    public int shieldBreakTicks = 100;
    private float shieldHealth = SHIELD_HEALTH;
    private int ticksSinceHurt;

    public MutantBlaze(EntityType<? extends MutantBlaze> type, Level level) {
        super(type, level);
        this.xpReward = 40;
        this.setPathfindingMalus(PathType.WATER, -1.0F);
        this.setPathfindingMalus(PathType.LAVA, 8.0F);
        this.setPathfindingMalus(PathType.DANGER_FIRE, 0.0F);
        this.setPathfindingMalus(PathType.DAMAGE_FIRE, 0.0F);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 140.0)
                .add(Attributes.ATTACK_DAMAGE, 9.0)
                .add(Attributes.ARMOR, 4.0)
                .add(Attributes.MOVEMENT_SPEED, 0.27)
                .add(Attributes.FOLLOW_RANGE, 48.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.8);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(SHIELDS, MAX_SHIELDS);
    }

    public int getShields() {
        return this.entityData.get(SHIELDS);
    }

    private void setShields(int shields) {
        this.entityData.set(SHIELDS, Mth.clamp(shields, 0, MAX_SHIELDS));
    }

    @Override
    protected void registerCombatGoals() {
        this.goalSelector.addGoal(1, new KeepDistanceGoal(this));
    }

    @Override
    public EntityAnimation[] getAnimations() {
        return ANIMATIONS;
    }

    @Override
    public void aiStep() {
        if (!this.onGround() && this.getDeltaMovement().y < 0.0) {
            this.setDeltaMovement(this.getDeltaMovement().multiply(1.0, 0.6, 1.0));
        }
        if (this.level().isClientSide) {
            this.shieldBreakTicks++;
            if (this.random.nextInt(16) == 0 && !this.isSilent()) {
                this.level().playLocalSound(this.getX(), this.getY() + 0.5, this.getZ(), SoundEvents.BLAZE_BURN, this.getSoundSource(),
                        1.0F + this.random.nextFloat(), this.random.nextFloat() * 0.5F + 0.2F, false);
            }
            for (int i = 0; i < 3; i++) {
                this.level().addParticle(ParticleTypes.LARGE_SMOKE, this.getRandomX(0.6), this.getRandomY(), this.getRandomZ(0.6), 0.0, 0.0, 0.0);
            }
            if (this.random.nextInt(3) == 0) {
                this.level().addParticle(ParticleTypes.FLAME, this.getRandomX(0.8), this.getRandomY(), this.getRandomZ(0.8), 0.0, 0.02, 0.0);
            }
        }
        super.aiStep();
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (this.isInWaterRainOrBubble()) {
            this.hurt(this.damageSources().drown(), 1.0F);
        }
        LivingEntity target = this.getTarget();
        if (target != null && target.getEyeY() > this.getEyeY() + 0.5 && this.canAttack(target)) {
            Vec3 motion = this.getDeltaMovement();
            this.setDeltaMovement(motion.add(0.0, (0.3 - motion.y) * 0.3, 0.0));
            this.hasImpulse = true;
        }
        // Shields grow back one by one when nothing hits it for ten seconds.
        if (++this.ticksSinceHurt > 200 && this.getShields() < MAX_SHIELDS && this.tickCount % 100 == 0) {
            this.setShields(this.getShields() + 1);
            this.shieldHealth = SHIELD_HEALTH;
            this.playSound(SoundEvents.BEACON_POWER_SELECT, 1.0F, 0.6F);
        }
        if (target == null || this.isAnimationPlaying() || !this.hasLineOfSight(target)) {
            return;
        }
        double distance = this.distanceToSqr(target);
        if (distance < 25.0) {
            this.trySpecial(INFERNO, 50);
        } else if (distance < 1024.0) {
            this.trySpecial(this.random.nextInt(3) == 0 ? METEOR : VOLLEY, 30 + this.random.nextInt(30));
        }
    }

    @Override
    public void onAnimationTick(EntityAnimation animation, int tick) {
        LivingEntity target = this.getTarget();
        if (animation == VOLLEY) {
            if (tick == 10 || tick == 20 || tick == 30) {
                if (target != null) {
                    this.level().levelEvent(null, 1018, this.blockPosition(), 0);
                    for (int i = 0; i < 3; i++) {
                        this.shootSmall(target, 0.4 * Math.sqrt(Math.sqrt(this.distanceToSqr(target))));
                    }
                }
            }
        } else if (animation == METEOR) {
            if (tick == 8) {
                this.playSound(SoundEvents.BLAZE_AMBIENT, 2.0F, 0.4F);
            }
            if (tick > 8 && tick < 30) {
                MutantCombat.particles(this, ParticleTypes.FLAME, this.position().add(0.0, this.getBbHeight() + 0.8, 0.0), 6, 0.5, 0.02);
            }
            if (tick == 30 && target != null) {
                Vec3 from = this.position().add(0.0, this.getBbHeight() + 0.8, 0.0);
                Vec3 to = target.position().add(0.0, target.getBbHeight() * 0.5, 0.0).subtract(from);
                LargeFireball fireball = new LargeFireball(this.level(), this, to.normalize(), 2);
                fireball.setPos(from);
                this.level().addFreshEntity(fireball);
                this.playSound(SoundEvents.GHAST_SHOOT, 2.0F, 0.5F);
                for (int i = 0; i < 4; i++) {
                    this.shootSmall(target, 2.0);
                }
            }
        } else if (animation == INFERNO) {
            if (tick == 4) {
                this.playSound(SoundEvents.BLAZE_SHOOT, 2.0F, 0.4F);
            }
            if (tick >= 12 && tick <= 20) {
                double radius = 1.0 + (tick - 12) * 0.6;
                for (int i = 0; i < 24; i++) {
                    double angle = Math.PI * 2.0 * i / 24.0;
                    MutantCombat.particles(this, ParticleTypes.FLAME, this.position().add(Math.cos(angle) * radius, 0.6, Math.sin(angle) * radius), 1, 0.05, 0.01);
                }
            }
            if (tick == 14) {
                float damage = (float) this.getAttributeValue(Attributes.ATTACK_DAMAGE);
                for (LivingEntity living : MutantCombat.around(this, this.position(), 6.0)) {
                    if (living.hurt(this.damageSources().mobAttack(this), damage)) {
                        living.igniteForSeconds(8.0F);
                        MutantCombat.knock(living, this.position(), 1.4, 0.4);
                    }
                }
            }
        }
    }

    private void shootSmall(LivingEntity target, double spread) {
        Vec3 from = new Vec3(this.getX(), this.getY(0.6), this.getZ());
        double dx = target.getX() - from.x;
        double dy = target.getY(0.5) - from.y;
        double dz = target.getZ() - from.z;
        Vec3 direction = new Vec3(this.random.triangle(dx, 2.297 * spread), dy, this.random.triangle(dz, 2.297 * spread));
        SmallFireball fireball = new SmallFireball(this.level(), this, direction.normalize());
        fireball.setPos(from.x, from.y, from.z);
        this.level().addFreshEntity(fireball);
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (this.isInvulnerableTo(source)) {
            return false;
        }
        this.ticksSinceHurt = 0;
        int shields = this.getShields();
        if (shields > 0 && !source.is(DamageTypeTags.BYPASSES_INVULNERABILITY) && !source.is(DamageTypeTags.IS_DROWNING)) {
            if (this.level().isClientSide || this.invulnerableTime > 10) {
                return false;
            }
            this.invulnerableTime = 20;
            this.shieldHealth -= amount;
            if (source.getEntity() instanceof LivingEntity attacker && attacker != this && this.getTarget() == null) {
                this.setTarget(attacker);
            }
            if (this.shieldHealth <= 0.0F) {
                this.setShields(shields - 1);
                this.shieldHealth = SHIELD_HEALTH;
                this.level().broadcastEntityEvent(this, (byte) 70);
                this.playSound(SoundEvents.SHIELD_BREAK, 2.0F, 0.5F);
                this.playSound(SoundEvents.GLASS_BREAK, 2.0F, 0.6F);
                MutantCombat.particles(this, ParticleTypes.LAVA, this.position().add(0.0, this.getBbHeight() * 0.5, 0.0), 20, 1.0, 0.2);
            } else {
                this.playSound(SoundEvents.SHIELD_BLOCK, 1.5F, 0.6F);
                MutantCombat.particles(this, ParticleTypes.SMOKE, this.position().add(0.0, this.getBbHeight() * 0.5, 0.0), 10, 0.8, 0.05);
            }
            return false;
        }
        return super.hurt(source, amount);
    }

    @Override
    public void handleEntityEvent(byte id) {
        if (id == 70) {
            this.shieldBreakTicks = 0;
        } else {
            super.handleEntityEvent(id);
        }
    }

    @Override
    public boolean isSensitiveToWater() {
        return true;
    }

    @Override
    public boolean isOnFire() {
        return this.isAnimationPlaying() && this.getAnimation() != VOLLEY;
    }

    @Override
    public float getLightLevelDependentMagicValue() {
        return 1.0F;
    }

    @Override
    public boolean causeFallDamage(float distance, float multiplier, DamageSource source) {
        return false;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("Shields", this.getShields());
        tag.putFloat("ShieldHealth", this.shieldHealth);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("Shields")) {
            this.setShields(tag.getInt("Shields"));
            this.shieldHealth = tag.getFloat("ShieldHealth");
        }
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.BLAZE_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.BLAZE_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.BLAZE_DEATH;
    }

    /** Keeps the blaze between eight and twelve blocks from its target, drifting sideways. */
    static class KeepDistanceGoal extends Goal {

        private final MutantBlaze blaze;
        private int strafeTicks;
        private boolean strafeLeft;

        KeepDistanceGoal(MutantBlaze blaze) {
            this.blaze = blaze;
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            LivingEntity target = this.blaze.getTarget();
            return target != null && target.isAlive() && this.blaze.canAttack(target);
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void stop() {
            this.blaze.getNavigation().stop();
        }

        @Override
        public void tick() {
            LivingEntity target = this.blaze.getTarget();
            if (target == null) {
                return;
            }
            this.blaze.getLookControl().setLookAt(target, 10.0F, 10.0F);
            double distance = this.blaze.distanceToSqr(target);
            if (distance > 144.0 || !this.blaze.hasLineOfSight(target)) {
                this.blaze.getNavigation().moveTo(target, 1.0);
            } else if (distance < 49.0) {
                Vec3 away = this.blaze.position().subtract(target.position()).normalize().scale(6.0);
                this.blaze.getNavigation().moveTo(this.blaze.getX() + away.x, this.blaze.getY(), this.blaze.getZ() + away.z, 1.1);
            } else {
                this.blaze.getNavigation().stop();
                if (--this.strafeTicks <= 0) {
                    this.strafeTicks = 40 + this.blaze.getRandom().nextInt(40);
                    this.strafeLeft = this.blaze.getRandom().nextBoolean();
                }
                this.blaze.getMoveControl().strafe(0.0F, this.strafeLeft ? 0.5F : -0.5F);
            }
        }
    }
}
