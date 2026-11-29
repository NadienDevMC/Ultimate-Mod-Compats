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
import net.minecraft.util.Mth;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.navigation.WallClimberNavigation;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.monster.CaveSpider;
import net.minecraft.world.entity.monster.Spider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.WebBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * Mutant Spider: a spider as big as a cart. It climbs walls, is immune to poison and cobwebs, and takes no fall damage
 * from its own leaps. Its bites poison (Poison II). Special attacks:
 * <ul>
 *   <li><b>Leap</b> (5 to 14 blocks, every 4 s): crouches and pounces in an arc onto its target, hurting and poisoning
 *   everything where it lands.</li>
 *   <li><b>Web</b> (4 to 24 blocks, every 7 s): spits a ball of web that slows and poisons, and spins a decaying cobweb
 *   around its victim (only with mobGriefing on; the web falls apart after 5 to 8 s).</li>
 * </ul>
 * When it dies, two or three cave spiders burst out of it.
 */
public class MutantSpider extends ActionMutant {

    public static final int LEAP = 1;
    public static final int WEB = 2;

    private static final int LEAP_JUMP = 6;
    private static final int LEAP_MAX = 45;
    private static final int WEB_TICKS = 14;
    private static final int WEB_RELEASE = 6;
    /** Client side: how long the bite animation keeps playing after a swing. */
    public static final int BITE_TICKS = 12;

    private static final EntityDataAccessor<Boolean> DATA_CLIMBING = SynchedEntityData.defineId(MutantSpider.class, EntityDataSerializers.BOOLEAN);

    private int leapCooldown = 40;
    private int webCooldown = 60;
    private int biteTicks;

    public MutantSpider(EntityType<? extends MutantSpider> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 90.0)
                .add(Attributes.ATTACK_DAMAGE, 9.0)
                .add(Attributes.ARMOR, 4.0)
                .add(Attributes.MOVEMENT_SPEED, 0.32)
                .add(Attributes.FOLLOW_RANGE, 40.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.6)
                .add(Attributes.STEP_HEIGHT, 1.0);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_CLIMBING, false);
    }

    @Override
    protected PathNavigation createNavigation(Level level) {
        return new WallClimberNavigation(this, level);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new ActionGoal());
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.15, true));
        this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.8));
        this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 10.0F));
        this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(0, new HurtByTargetGoal(this, Spider.class).setAlertOthers(Spider.class));
        this.targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(this, Player.class, true).setUnseenMemoryTicks(300));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, IronGolem.class, true));
    }

    // -- Spider abilities ----------------------------------------------------------------------------------------------

    public boolean isClimbing() {
        return this.entityData.get(DATA_CLIMBING);
    }

    @Override
    public boolean onClimbable() {
        return this.isClimbing();
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.level().isClientSide) {
            this.entityData.set(DATA_CLIMBING, this.horizontalCollision && !this.isActing());
        } else if (this.biteTicks > 0) {
            this.biteTicks--;
        }
    }

    /** Client side: ticks left of the bite animation. */
    public int getBiteTicks() {
        return this.biteTicks;
    }

    @Override
    public void swing(InteractionHand hand, boolean updateSelf) {
        super.swing(hand, updateSelf);
        if (this.level().isClientSide) {
            this.biteTicks = BITE_TICKS;
        }
    }

    @Override
    public void makeStuckInBlock(BlockState state, Vec3 motionMultiplier) {
        if (!(state.getBlock() instanceof WebBlock)) {
            super.makeStuckInBlock(state, motionMultiplier);
        }
    }

    @Override
    public boolean canBeAffected(MobEffectInstance effect) {
        return !effect.is(MobEffects.POISON) && super.canBeAffected(effect);
    }

    @Override
    public boolean causeFallDamage(float distance, float multiplier, DamageSource source) {
        return distance > 8.0F && super.causeFallDamage(distance - 8.0F, multiplier, source);
    }

    // -- Combat --------------------------------------------------------------------------------------------------------

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (this.leapCooldown > 0) {
            this.leapCooldown--;
        }
        if (this.webCooldown > 0) {
            this.webCooldown--;
        }
        LivingEntity target = this.getTarget();
        if (this.isActing() || target == null || !target.isAlive()) {
            return;
        }
        double distance = this.distanceToSqr(target);
        boolean sees = this.getSensing().hasLineOfSight(target);
        if (this.leapCooldown <= 0 && this.onGround() && sees && distance > 25.0 && distance < 196.0) {
            this.startAction(LEAP);
            this.leapCooldown = 80;
        } else if (this.webCooldown <= 0 && sees && distance > 16.0 && distance < 24.0 * 24.0
                && !(this.level().getBlockState(target.blockPosition()).getBlock() instanceof WebBlock)) {
            this.startAction(WEB);
            this.webCooldown = 140;
        }
    }

    @Override
    protected int actionDuration(int action) {
        return action == LEAP ? LEAP_MAX : WEB_TICKS;
    }

    @Override
    protected void tickAction(int action, int tick) {
        if (action == LEAP) {
            if (tick < LEAP_JUMP) {
                this.faceTarget();
            } else if (tick == LEAP_JUMP) {
                this.pounce();
            } else if (tick > LEAP_JUMP + 4 && (this.onGround() || this.isInWater() || this.isClimbing())) {
                this.land();
                this.stopAction();
            }
        } else if (action == WEB) {
            if (tick <= WEB_RELEASE) {
                this.faceTarget();
            }
            if (tick == WEB_RELEASE) {
                this.spitWeb();
            }
        }
    }

    private void pounce() {
        LivingEntity target = this.getTarget();
        if (target == null) {
            this.stopAction();
            return;
        }
        this.faceTarget();
        double dx = target.getX() - this.getX();
        double dz = target.getZ() - this.getZ();
        double horizontal = Math.sqrt(dx * dx + dz * dz);
        double vertical = Mth.clamp(0.45 + horizontal * 0.03 + Math.max(0.0, target.getY() - this.getY()) * 0.05, 0.5, 1.0);
        // Time in the air of a jump with this lift (gravity 0.08 per tick), then the speed that covers the distance.
        double airTicks = 2.0 * vertical / 0.08;
        double speed = Math.min(1.5, horizontal / (airTicks * 0.9));
        Vec3 direction = horizontal < 1.0E-3 ? Vec3.ZERO : new Vec3(dx / horizontal, 0.0, dz / horizontal);
        this.setDeltaMovement(direction.x * speed, vertical, direction.z * speed);
        this.hasImpulse = true;
        this.playSound(SoundEvents.SPIDER_AMBIENT, 2.0F, 0.45F);
    }

    private void land() {
        if (!(this.level() instanceof ServerLevel level)) {
            return;
        }
        float damage = (float) this.getAttributeValue(Attributes.ATTACK_DAMAGE) * 1.3F;
        for (LivingEntity living : level.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(1.5, 0.5, 1.5),
                e -> e != this && e.isAlive() && !(e instanceof Spider) && !(e instanceof MutantSpider) && !this.isAlliedTo(e))) {
            if (living.hurt(this.damageSources().mobAttack(this), damage)) {
                living.addEffect(new MobEffectInstance(MobEffects.POISON, 100, 1), this);
                Vec3 away = new Vec3(living.getX() - this.getX(), 0.0, living.getZ() - this.getZ());
                away = away.lengthSqr() < 1.0E-4 ? Vec3.directionFromRotation(0.0F, this.getYRot()) : away.normalize();
                living.push(away.x * 0.8, 0.35, away.z * 0.8);
                living.hurtMarked = true;
            }
        }
        BlockState below = level.getBlockState(this.blockPosition().below());
        if (!below.isAir()) {
            level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, below), this.getX(), this.getY() + 0.1, this.getZ(),
                    40, this.getBbWidth() * 0.5, 0.1, this.getBbWidth() * 0.5, 0.15);
        }
        this.playSound(SoundEvents.SPIDER_STEP, 2.0F, 0.5F);
        this.playSound(SoundEvents.GENERIC_SMALL_FALL, 1.5F, 0.6F);
    }

    private void spitWeb() {
        LivingEntity target = this.getTarget();
        if (target == null) {
            return;
        }
        WebShot web = new WebShot(this.level(), this);
        Vec3 forward = Vec3.directionFromRotation(0.0F, this.getYRot());
        web.setPos(this.getX() + forward.x * 1.4, this.getY() + 1.1, this.getZ() + forward.z * 1.4);
        double dx = target.getX() - web.getX();
        double dy = target.getY(0.5) - web.getY();
        double dz = target.getZ() - web.getZ();
        double horizontal = Math.sqrt(dx * dx + dz * dz);
        web.shoot(dx, dy + horizontal * 0.06, dz, 1.6F, 2.0F);
        this.level().addFreshEntity(web);
        this.playSound(SoundEvents.LLAMA_SPIT, 1.5F, 0.5F);
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        boolean hit = super.doHurtTarget(target);
        if (hit && target instanceof LivingEntity living) {
            int seconds = this.level().getDifficulty() == Difficulty.HARD ? 10 : 6;
            living.addEffect(new MobEffectInstance(MobEffects.POISON, seconds * 20, 1), this);
        }
        return hit;
    }

    /** Two or three cave spiders burst out of it when it dies. */
    @Override
    public void die(DamageSource source) {
        super.die(source);
        if (!(this.level() instanceof ServerLevel level)) {
            return;
        }
        int count = 2 + this.random.nextInt(2);
        for (int i = 0; i < count; i++) {
            CaveSpider spider = EntityType.CAVE_SPIDER.create(level);
            if (spider == null) {
                return;
            }
            spider.moveTo(this.getX() + (this.random.nextDouble() - 0.5) * 1.5, this.getY() + 0.3,
                    this.getZ() + (this.random.nextDouble() - 0.5) * 1.5, this.random.nextFloat() * 360.0F, 0.0F);
            spider.finalizeSpawn(level, level.getCurrentDifficultyAt(spider.blockPosition()), MobSpawnType.MOB_SUMMONED, null);
            MutantReplacement.markRolled(spider);
            if (source.getEntity() instanceof LivingEntity killer) {
                spider.setTarget(killer);
            }
            level.addFreshEntity(spider);
        }
    }

    // -- Sounds and data -----------------------------------------------------------------------------------------------

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.SPIDER_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.SPIDER_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.SPIDER_DEATH;
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
        this.playSound(SoundEvents.SPIDER_STEP, 0.4F, 0.5F);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("LeapCooldown", this.leapCooldown);
        tag.putInt("WebCooldown", this.webCooldown);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.leapCooldown = tag.getInt("LeapCooldown");
        this.webCooldown = tag.getInt("WebCooldown");
    }
}
