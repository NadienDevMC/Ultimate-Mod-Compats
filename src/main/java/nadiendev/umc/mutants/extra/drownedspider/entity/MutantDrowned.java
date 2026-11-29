package nadiendev.umc.mutants.extra.drownedspider.entity;

import nadiendev.umc.mutants.replacement.MutantReplacement;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.Difficulty;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.monster.Drowned;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.entity.ai.navigation.AmphibiousPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;

/**
 * Mutant Drowned: a hulking drowned that is just as dangerous in water as on land. It breathes water, swims fast after
 * its prey and heals slowly while submerged. Besides its melee blows (which steal air from a target in water) it has
 * three special attacks:
 * <ul>
 *   <li><b>Smash</b> (close range, every 5 s): slams the ground and sends out a shockwave that hurts and throws back
 *   everything within 5 blocks of the impact.</li>
 *   <li><b>Trident throw</b> (7 to 26 blocks): hurls its trident, which slows what it hits and flies back to it.
 *   While the trident is away it cannot throw again.</li>
 *   <li><b>Roar</b> (when hurt below 75% or its prey is far, every 25 s): calls two or three drowned to its side and,
 *   for over three seconds, drags the players around it towards itself (into the water it lives in), slowing them and
 *   stealing the air of those already in water.</li>
 * </ul>
 */
public class MutantDrowned extends ActionMutant {

    public static final int SMASH = 1;
    public static final int ROAR = 2;
    public static final int THROW = 3;

    /** The smash animation is 1.56 s long; the body hits the ground at 0.8 s. */
    public static final int SMASH_TICKS = 31;
    private static final int SMASH_IMPACT = 16;
    /** The roar animation (6.76 s) is played 1.4 times faster: 97 ticks. */
    public static final double ROAR_SPEED = 1.4;
    public static final int ROAR_TICKS = 97;
    private static final int ROAR_CALL = 12;
    private static final int ROAR_PULL_END = 82;
    public static final int THROW_TICKS = 12;
    private static final int THROW_RELEASE = 6;

    private static final double SMASH_RADIUS = 5.0;
    private static final double ROAR_RADIUS = 18.0;

    private static final EntityDataAccessor<Boolean> DATA_TRIDENT_OUT = SynchedEntityData.defineId(MutantDrowned.class, EntityDataSerializers.BOOLEAN);

    private int smashCooldown = 40;
    private int roarCooldown = 200;
    private int throwCooldown = 60;
    private int tridentOutTicks;

    public MutantDrowned(EntityType<? extends MutantDrowned> type, Level level) {
        super(type, level);
        this.moveControl = new SwimMoveControl(this);
        this.setPathfindingMalus(PathType.WATER, 0.0F);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 120.0)
                .add(Attributes.ATTACK_DAMAGE, 11.0)
                .add(Attributes.ATTACK_KNOCKBACK, 1.0)
                .add(Attributes.ARMOR, 6.0)
                .add(Attributes.MOVEMENT_SPEED, 0.26)
                .add(Attributes.FOLLOW_RANGE, 40.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.8)
                .add(Attributes.STEP_HEIGHT, 1.0);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_TRIDENT_OUT, false);
    }

    @Override
    protected PathNavigation createNavigation(Level level) {
        return new AmphibiousPathNavigation(this, level);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new ActionGoal());
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.0, false));
        this.goalSelector.addGoal(5, new RandomStrollGoal(this, 0.8));
        this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 10.0F));
        this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(0, new HurtByTargetGoal(this, Drowned.class).setAlertOthers(Drowned.class));
        this.targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(this, Player.class, true).setUnseenMemoryTicks(300));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, AbstractVillager.class, true));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, IronGolem.class, true));
    }

    /** Whether its trident is flying (the model hides the one in its hand). */
    public boolean isTridentOut() {
        return this.entityData.get(DATA_TRIDENT_OUT);
    }

    private void setTridentOut(boolean out) {
        this.entityData.set(DATA_TRIDENT_OUT, out);
        this.tridentOutTicks = 0;
    }

    /** Called by its trident when it comes back. */
    void onTridentBack() {
        this.setTridentOut(false);
        this.playSound(SoundEvents.TRIDENT_RETURN, 1.0F, 0.7F);
    }

    // -- Water ---------------------------------------------------------------------------------------------------------

    // Water breathing comes from the minecraft:can_breathe_under_water entity tag (see the datagen); until the data is
    // generated, the air supply is simply kept full.
    @Override
    public void baseTick() {
        super.baseTick();
        if (!this.level().isClientSide && this.isAlive()) {
            this.setAirSupply(this.getMaxAirSupply());
        }
    }

    @Override
    public boolean isPushedByFluid() {
        return !this.isInWater();
    }

    @Override
    public void travel(Vec3 input) {
        if (this.isControlledByLocalInstance() && this.isInWater()) {
            this.moveRelative(0.03F, input);
            this.move(MoverType.SELF, this.getDeltaMovement());
            this.setDeltaMovement(this.getDeltaMovement().scale(0.9));
        } else {
            super.travel(input);
        }
    }

    /** Swims straight to where the path leads, faster than a drowned; walks normally on land. */
    private static final class SwimMoveControl extends MoveControl {

        private final MutantDrowned drowned;

        SwimMoveControl(MutantDrowned drowned) {
            super(drowned);
            this.drowned = drowned;
        }

        @Override
        public void tick() {
            if (!this.drowned.isInWater()) {
                if (!this.drowned.onGround()) {
                    this.drowned.setDeltaMovement(this.drowned.getDeltaMovement().add(0.0, -0.008, 0.0));
                }
                super.tick();
                return;
            }
            LivingEntity target = this.drowned.getTarget();
            if (target != null && target.getY() > this.drowned.getY()) {
                this.drowned.setDeltaMovement(this.drowned.getDeltaMovement().add(0.0, 0.004, 0.0));
            }
            if (this.operation != Operation.MOVE_TO || this.drowned.getNavigation().isDone()) {
                this.drowned.setSpeed(0.0F);
                return;
            }
            double dx = this.wantedX - this.drowned.getX();
            double dy = this.wantedY - this.drowned.getY();
            double dz = this.wantedZ - this.drowned.getZ();
            double distance = Math.sqrt(dx * dx + dy * dy + dz * dz);
            if (distance < 1.0E-4) {
                return;
            }
            dy /= distance;
            float yaw = (float) (Mth.atan2(dz, dx) * (180.0 / Math.PI)) - 90.0F;
            this.drowned.setYRot(this.rotlerp(this.drowned.getYRot(), yaw, 90.0F));
            this.drowned.yBodyRot = this.drowned.getYRot();
            float wanted = (float) (this.speedModifier * this.drowned.getAttributeValue(Attributes.MOVEMENT_SPEED));
            float speed = Mth.lerp(0.125F, this.drowned.getSpeed(), wanted);
            this.drowned.setSpeed(speed);
            this.drowned.setDeltaMovement(this.drowned.getDeltaMovement().add(speed * dx * 0.01, speed * dy * 0.12, speed * dz * 0.01));
        }
    }

    // -- Combat --------------------------------------------------------------------------------------------------------

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (this.smashCooldown > 0) {
            this.smashCooldown--;
        }
        if (this.roarCooldown > 0) {
            this.roarCooldown--;
        }
        if (this.throwCooldown > 0) {
            this.throwCooldown--;
        }
        if (this.isTridentOut() && ++this.tridentOutTicks > 240) {
            // The trident got lost (unloaded, destroyed...): it grows back.
            this.setTridentOut(false);
        }
        if (this.isInWater() && this.tickCount % 40 == 0 && this.getHealth() < this.getMaxHealth()) {
            this.heal(1.0F);
        }
        LivingEntity target = this.getTarget();
        if (this.isActing() || target == null || !target.isAlive()) {
            return;
        }
        double distance = this.distanceToSqr(target);
        boolean sees = this.getSensing().hasLineOfSight(target);
        if (this.smashCooldown <= 0 && sees && distance < 20.0) {
            this.startAction(SMASH);
            this.smashCooldown = 100;
        } else if (this.roarCooldown <= 0 && (this.getHealth() < this.getMaxHealth() * 0.75F || distance > 144.0)
                && this.random.nextInt(30) == 0) {
            this.startAction(ROAR);
            this.roarCooldown = 500;
        } else if (!this.isTridentOut() && this.throwCooldown <= 0 && sees && distance > 49.0 && distance < 26.0 * 26.0) {
            this.startAction(THROW);
            this.throwCooldown = 120;
        }
    }

    @Override
    protected int actionDuration(int action) {
        return switch (action) {
            case SMASH -> SMASH_TICKS;
            case ROAR -> ROAR_TICKS;
            case THROW -> THROW_TICKS;
            default -> 1;
        };
    }

    @Override
    protected void tickAction(int action, int tick) {
        switch (action) {
            case SMASH -> {
                if (tick < SMASH_IMPACT) {
                    this.faceTarget();
                } else if (tick == SMASH_IMPACT) {
                    this.smash();
                }
            }
            case ROAR -> {
                if (tick == 2) {
                    this.playSound(SoundEvents.RAVAGER_ROAR, 2.5F, 0.55F);
                    this.playSound(SoundEvents.DROWNED_AMBIENT_WATER, 2.5F, 0.5F);
                } else if (tick == ROAR_CALL) {
                    this.callDrowned();
                }
                if (tick >= ROAR_CALL && tick <= ROAR_PULL_END) {
                    this.pull(tick);
                }
            }
            case THROW -> {
                if (tick <= THROW_RELEASE) {
                    this.faceTarget();
                }
                if (tick == THROW_RELEASE) {
                    this.throwTrident();
                }
            }
            default -> {
            }
        }
    }

    /** Whether {@code entity} is on the side of the drowned. */
    private boolean isFriend(Entity entity) {
        return entity == this || entity instanceof Drowned || entity instanceof MutantDrowned || this.isAlliedTo(entity);
    }

    private void smash() {
        if (!(this.level() instanceof ServerLevel level)) {
            return;
        }
        Vec3 forward = Vec3.directionFromRotation(0.0F, this.getYRot());
        Vec3 center = this.position().add(forward.scale(1.6));
        float damage = (float) this.getAttributeValue(Attributes.ATTACK_DAMAGE);
        AABB area = new AABB(center, center).inflate(SMASH_RADIUS, 2.5, SMASH_RADIUS);
        for (LivingEntity living : level.getEntitiesOfClass(LivingEntity.class, area, e -> e.isAlive() && !this.isFriend(e))) {
            double distance = Math.sqrt(living.distanceToSqr(center.x, living.getY(), center.z));
            if (distance > SMASH_RADIUS) {
                continue;
            }
            if (living.hurt(this.damageSources().mobAttack(this), damage * (distance < 2.5 ? 1.4F : 0.8F))) {
                Vec3 away = new Vec3(living.getX() - center.x, 0.0, living.getZ() - center.z);
                away = away.lengthSqr() < 1.0E-4 ? forward : away.normalize();
                double strength = 0.4 + 1.1 * (1.0 - distance / (SMASH_RADIUS + 1.0));
                living.push(away.x * strength, 0.45, away.z * strength);
                living.hurtMarked = true;
            }
        }
        boolean wet = this.isInWater();
        for (int ring = 1; ring <= 5; ring++) {
            int points = ring * 8;
            for (int i = 0; i < points; i++) {
                double angle = Math.PI * 2.0 * i / points;
                double x = center.x + Math.cos(angle) * ring;
                double z = center.z + Math.sin(angle) * ring;
                if (wet) {
                    level.sendParticles(ParticleTypes.BUBBLE, x, center.y + 0.3, z, 2, 0.1, 0.2, 0.1, 0.05);
                } else {
                    BlockState below = level.getBlockState(BlockPos.containing(x, center.y - 0.5, z));
                    if (!below.isAir()) {
                        level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, below), x, center.y + 0.1, z, 2, 0.1, 0.1, 0.1, 0.1);
                    }
                }
            }
        }
        level.sendParticles(wet ? ParticleTypes.BUBBLE_COLUMN_UP : ParticleTypes.SPLASH, center.x, center.y + 0.2, center.z, 30, 1.2, 0.3, 1.2, 0.2);
        this.playSound(SoundEvents.GENERIC_EXPLODE.value(), 1.2F, 0.6F);
        this.playSound(SoundEvents.DROWNED_SHOOT, 2.0F, 0.5F);
    }

    /** Calls two drowned (three on hard) when fewer than six are already near. */
    private void callDrowned() {
        if (!(this.level() instanceof ServerLevel level)) {
            return;
        }
        int near = level.getEntitiesOfClass(Drowned.class, this.getBoundingBox().inflate(24.0)).size();
        int count = Math.min(level.getDifficulty() == Difficulty.HARD ? 3 : 2, 6 - near);
        for (int i = 0, tries = 0; i < count && tries < 20; tries++) {
            double x = this.getX() + (this.random.nextDouble() - 0.5) * 8.0;
            double z = this.getZ() + (this.random.nextDouble() - 0.5) * 8.0;
            double y = this.getY() + this.random.nextInt(3) - 1;
            Drowned drowned = EntityType.DROWNED.create(level);
            if (drowned == null) {
                return;
            }
            drowned.moveTo(x, y, z, this.random.nextFloat() * 360.0F, 0.0F);
            BlockPos pos = drowned.blockPosition();
            boolean supported = level.getFluidState(pos).isSource() || !level.getBlockState(pos.below()).getCollisionShape(level, pos.below()).isEmpty();
            if (!supported || !level.noCollision(drowned)) {
                continue;
            }
            drowned.finalizeSpawn(level, level.getCurrentDifficultyAt(pos), MobSpawnType.MOB_SUMMONED, null);
            MutantReplacement.markRolled(drowned);
            drowned.setTarget(this.getTarget());
            level.addFreshEntity(drowned);
            level.sendParticles(ParticleTypes.SPLASH, x, y + 1.0, z, 20, 0.4, 0.6, 0.4, 0.2);
            i++;
        }
    }

    /** The roar drags players (and its target) towards it, slows them and takes the air of those in water. */
    private void pull(int tick) {
        if (!(this.level() instanceof ServerLevel level)) {
            return;
        }
        LivingEntity target = this.getTarget();
        for (LivingEntity living : level.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(ROAR_RADIUS),
                e -> e.isAlive() && !this.isFriend(e) && e.distanceToSqr(this) < ROAR_RADIUS * ROAR_RADIUS)) {
            if (living instanceof Player player ? player.isCreative() || player.isSpectator() : living != target) {
                continue;
            }
            Vec3 toMe = this.position().subtract(living.position());
            if (toMe.horizontalDistanceSqr() < 6.25) {
                continue;
            }
            Vec3 pull = new Vec3(toMe.x, 0.0, toMe.z).normalize().scale(0.085);
            living.push(pull.x, living.isInWater() ? -0.035 : 0.0, pull.z);
            living.hurtMarked = true;
            if (living.isInWater() && tick % 2 == 0) {
                living.setAirSupply(Math.max(-19, living.getAirSupply() - 5));
            }
            if (tick % 20 == 0) {
                living.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 30, 0), this);
            }
        }
        if (tick % 4 == 0) {
            for (int i = 0; i < 16; i++) {
                double angle = Math.PI * 2.0 * i / 16 + tick * 0.1;
                double radius = 3.0 + (tick % 12) * 0.8;
                level.sendParticles(this.isInWater() ? ParticleTypes.BUBBLE : ParticleTypes.SPLASH,
                        this.getX() + Math.cos(angle) * radius, this.getY() + 0.5, this.getZ() + Math.sin(angle) * radius, 1, 0.0, 0.1, 0.0, 0.0);
            }
        }
    }

    private void throwTrident() {
        LivingEntity target = this.getTarget();
        if (target == null) {
            return;
        }
        MutantTrident trident = new MutantTrident(this.level(), this);
        Vec3 side = Vec3.directionFromRotation(0.0F, this.getYRot() + 90.0F).scale(-0.6);
        trident.setPos(this.getX() + side.x, this.getEyeY() - 0.3, this.getZ() + side.z);
        double dx = target.getX() - trident.getX();
        double dy = target.getY(0.4) - trident.getY();
        double dz = target.getZ() - trident.getZ();
        double horizontal = Math.sqrt(dx * dx + dz * dz);
        trident.shoot(dx, dy + horizontal * 0.12, dz, 2.0F, 12 - this.level().getDifficulty().getId() * 4);
        this.level().addFreshEntity(trident);
        this.setTridentOut(true);
        this.playSound(SoundEvents.DROWNED_SHOOT, 1.5F, 0.6F);
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        boolean hit = super.doHurtTarget(target);
        if (hit && target instanceof LivingEntity living && living.isInWater()) {
            living.setAirSupply(Math.max(-19, living.getAirSupply() - 90));
            this.level().playSound(null, living.getX(), living.getY(), living.getZ(), SoundEvents.PLAYER_HURT_DROWN, SoundSource.HOSTILE, 1.0F, 0.8F);
        }
        return hit;
    }

    // -- Sounds and data -----------------------------------------------------------------------------------------------

    @Override
    protected SoundEvent getAmbientSound() {
        return this.isInWater() ? SoundEvents.DROWNED_AMBIENT_WATER : SoundEvents.DROWNED_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return this.isInWater() ? SoundEvents.DROWNED_HURT_WATER : SoundEvents.DROWNED_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return this.isInWater() ? SoundEvents.DROWNED_DEATH_WATER : SoundEvents.DROWNED_DEATH;
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
        this.playSound(this.isInWater() ? SoundEvents.DROWNED_SWIM : SoundEvents.DROWNED_STEP, 0.6F, 0.6F);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("SmashCooldown", this.smashCooldown);
        tag.putInt("RoarCooldown", this.roarCooldown);
        tag.putInt("ThrowCooldown", this.throwCooldown);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.smashCooldown = tag.getInt("SmashCooldown");
        this.roarCooldown = tag.getInt("RoarCooldown");
        this.throwCooldown = tag.getInt("ThrowCooldown");
    }
}
