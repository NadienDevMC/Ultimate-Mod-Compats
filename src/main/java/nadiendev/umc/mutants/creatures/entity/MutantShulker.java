package nadiendev.umc.mutants.creatures.entity;

import fuzs.mutantmonsters.world.entity.EntityAnimation;
import fuzs.mutantmonsters.world.entity.ai.goal.MutantMeleeAttackGoal;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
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
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.ShulkerBullet;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * Mutant Shulker: a shell that grew legs and two huge arms. It never does the same thing twice in a row: homing bullet
 * barrages, a crushing slam that throws you into the air, a blink right behind you, or a pulse that lifts everyone
 * around and lets them fall. With its shell closed arrows bounce off and blows hurt it far less.
 */
public class MutantShulker extends MutantCreature {

    public static final EntityAnimation BULLETS = new EntityAnimation(32);
    public static final EntityAnimation SLAM = new EntityAnimation(24);
    public static final EntityAnimation BLINK = new EntityAnimation(18);
    public static final EntityAnimation PULSE = new EntityAnimation(40);
    private static final EntityAnimation[] ANIMATIONS = {BULLETS, SLAM, BLINK, PULSE};

    /** How far the lid is open, 0 to 100. */
    private static final EntityDataAccessor<Byte> PEEK = SynchedEntityData.defineId(MutantShulker.class, EntityDataSerializers.BYTE);
    private float openness;
    private float openness0;
    private EntityAnimation lastSpecial = EntityAnimation.NONE;

    public MutantShulker(EntityType<? extends MutantShulker> type, Level level) {
        super(type, level);
        this.xpReward = 35;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 130.0)
                .add(Attributes.ATTACK_DAMAGE, 11.0)
                .add(Attributes.ARMOR, 8.0)
                .add(Attributes.MOVEMENT_SPEED, 0.24)
                .add(Attributes.FOLLOW_RANGE, 40.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0)
                .add(Attributes.STEP_HEIGHT, 1.0);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(PEEK, (byte) 0);
    }

    @Override
    protected void registerCombatGoals() {
        this.goalSelector.addGoal(1, new MutantMeleeAttackGoal(this, 1.1).setMaxAttackTick(10));
    }

    @Override
    public EntityAnimation[] getAnimations() {
        return ANIMATIONS;
    }

    public boolean isClosed() {
        return this.entityData.get(PEEK) < 30;
    }

    /** How far the lid is open on the client, 0 to 1. */
    public float getOpenness(float partialTick) {
        return Mth.lerp(partialTick, this.openness0, this.openness);
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.level().isClientSide) {
            int peek;
            if (this.isAnimationPlaying()) {
                peek = this.getAnimation() == BLINK ? 0 : 100;
            } else {
                peek = this.getTarget() != null ? 40 : (this.walkAnimation.isMoving() ? 30 : 0);
            }
            this.entityData.set(PEEK, (byte) peek);
        }
        this.openness0 = this.openness;
        float wanted = this.entityData.get(PEEK) * 0.01F;
        this.openness = Mth.approach(this.openness, wanted, 0.1F);
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        if (!this.isAnimationPlaying() && this.random.nextInt(2) == 0) {
            this.pickSpecial(true);
        }
        return true;
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        LivingEntity target = this.getTarget();
        if (target != null && !this.isAnimationPlaying() && this.random.nextInt(25) == 0) {
            this.pickSpecial(this.distanceToSqr(target) < 16.0);
        }
    }

    /** Picks a random ability, never the one it used last. */
    private void pickSpecial(boolean close) {
        EntityAnimation[] options = close ? new EntityAnimation[]{SLAM, SLAM, BLINK, PULSE, BULLETS} : new EntityAnimation[]{BULLETS, BULLETS, BLINK, PULSE};
        EntityAnimation pick;
        do {
            pick = options[this.random.nextInt(options.length)];
        } while (pick == this.lastSpecial);
        if (this.trySpecial(pick, 30 + this.random.nextInt(40))) {
            this.lastSpecial = pick;
        }
    }

    @Override
    public void onAnimationTick(EntityAnimation animation, int tick) {
        LivingEntity target = this.getTarget();
        if (animation == BULLETS) {
            if (tick == 4) {
                this.playSound(SoundEvents.SHULKER_OPEN, 1.5F, 0.6F);
            }
            if ((tick == 10 || tick == 16 || tick == 22) && target != null) {
                Direction.Axis axis = Direction.Axis.values()[this.random.nextInt(3)];
                ShulkerBullet bullet = new ShulkerBullet(this.level(), this, target, axis);
                bullet.setPos(this.getX(), this.getY(0.75), this.getZ());
                this.level().addFreshEntity(bullet);
                this.playSound(SoundEvents.SHULKER_SHOOT, 2.0F, 0.6F + this.random.nextFloat() * 0.2F);
            }
        } else if (animation == SLAM) {
            if (tick == 12) {
                this.playSound(SoundEvents.SHULKER_CLOSE, 2.0F, 0.5F);
                this.playSound(SoundEvents.GENERIC_EXPLODE.value(), 0.6F, 0.8F);
                MutantCombat.particles(this, ParticleTypes.END_ROD, this.position().add(this.getLookAngle().scale(1.5)), 20, 1.0, 0.1);
                MutantCombat.strike(this, 3.5, 90.0F, (float) this.getAttributeValue(Attributes.ATTACK_DAMAGE) * 1.2F, living -> {
                    living.addEffect(new MobEffectInstance(MobEffects.LEVITATION, 50, 1), this);
                    MutantCombat.knock(living, this.position(), 0.8, 0.5);
                });
            }
        } else if (animation == BLINK) {
            if (tick == 2) {
                this.playSound(SoundEvents.SHULKER_CLOSE, 1.5F, 0.6F);
            }
            if (tick == 10) {
                this.blink(target);
            }
        } else if (animation == PULSE) {
            if (tick == 8) {
                this.playSound(SoundEvents.SHULKER_AMBIENT, 2.0F, 0.4F);
            }
            if (tick == 16) {
                MutantCombat.particles(this, ParticleTypes.END_ROD, this.position().add(0.0, 1.0, 0.0), 60, 4.0, 0.05);
                for (LivingEntity living : MutantCombat.around(this, this.position(), 10.0)) {
                    living.addEffect(new MobEffectInstance(MobEffects.LEVITATION, 40, 2), this);
                }
            }
        }
    }

    /** Teleports behind the target, or somewhere close when there is no room. */
    private void blink(LivingEntity target) {
        Vec3 origin = this.position();
        for (int attempt = 0; attempt < 16; attempt++) {
            Vec3 wanted;
            if (target != null && attempt < 8) {
                Vec3 behind = target.getLookAngle().multiply(1.0, 0.0, 1.0).normalize().scale(-2.5 - this.random.nextDouble());
                wanted = target.position().add(behind).add(this.random.nextGaussian() * 0.5, 0.0, this.random.nextGaussian() * 0.5);
            } else {
                wanted = origin.add((this.random.nextDouble() - 0.5) * 16.0, this.random.nextInt(5) - 2, (this.random.nextDouble() - 0.5) * 16.0);
            }
            if (this.randomTeleport(wanted.x, wanted.y, wanted.z, true)) {
                this.level().gameEvent(net.minecraft.world.level.gameevent.GameEvent.TELEPORT, origin, net.minecraft.world.level.gameevent.GameEvent.Context.of(this));
                this.playSound(SoundEvents.SHULKER_TELEPORT, 2.0F, 0.6F);
                if (target != null) {
                    this.lookAt(target, 360.0F, 360.0F);
                    this.yBodyRot = this.getYRot();
                    this.yHeadRot = this.getYRot();
                }
                return;
            }
        }
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (this.isClosed()) {
            if (source.getDirectEntity() instanceof AbstractArrow) {
                return false;
            }
            amount *= 0.5F;
        }
        boolean hurt = super.hurt(source, amount);
        if (hurt && !this.level().isClientSide && this.getHealth() < this.getMaxHealth() * 0.5F && this.random.nextInt(4) == 0
                && !this.isAnimationPlaying()) {
            this.tryAnimation(BLINK);
        }
        return hurt;
    }

    @Override
    public boolean canBeAffected(MobEffectInstance effect) {
        return effect.getEffect() != MobEffects.LEVITATION && super.canBeAffected(effect);
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.SHULKER_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return this.isClosed() ? SoundEvents.SHULKER_HURT_CLOSED : SoundEvents.SHULKER_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.SHULKER_DEATH;
    }

    @Override
    protected void playStepSound(BlockPos pos, net.minecraft.world.level.block.state.BlockState state) {
        this.playSound(SoundEvents.SHULKER_CLOSE, 0.2F, 0.5F);
    }

    @Override
    public boolean isAlliedTo(Entity entity) {
        return super.isAlliedTo(entity) || entity instanceof net.minecraft.world.entity.monster.Shulker;
    }

    /** Players are kept as targets through blinks. */
    @Override
    public boolean canAttack(LivingEntity target) {
        return super.canAttack(target) && !(target instanceof Player player && player.isCreative());
    }
}
