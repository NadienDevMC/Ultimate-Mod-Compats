package nadiendev.umc.mutants.bosses.wither;

import javax.annotation.Nullable;
import nadiendev.umc.mutants.bosses.common.BlockMagnet;
import nadiendev.umc.mutants.bosses.common.BossAnimation;
import nadiendev.umc.mutants.bosses.common.BossFx;
import nadiendev.umc.mutants.bosses.common.MutantBossMob;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.WitherSkull;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Mutant Wither, "The Void Colossus": a Wither grown into a Wither Storm. Phase 1 floats, fires blue skulls and pulls
 * blocks and players into its chest with a tractor beam; below half health it crashes down, builds a rock armor from
 * absorbed blocks and charges with withering shockwaves.
 */
public class MutantWither extends MutantBossMob {

    public static final int SKULLS = 1, BEAM = 2, FALL = 3, ABSORB = 4, CHARGE = 5, SLAM = 6, INTRO = 7;
    public static final int MAX_SHELL = 60;

    private static final EntityDataAccessor<Boolean> GROUNDED = SynchedEntityData.defineId(MutantWither.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> SHELL = SynchedEntityData.defineId(MutantWither.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> BEAM_TARGET = SynchedEntityData.defineId(MutantWither.class, EntityDataSerializers.INT);

    private final BlockMagnet magnet = new BlockMagnet(this);
    private int attackCooldown = 40;
    private int beamCooldown = 100;
    private int absorbCooldown = 0;
    private boolean introDone;
    private Vec3 chargeDir = Vec3.ZERO;

    public MutantWither(EntityType<? extends Monster> type, Level level) {
        super(type, level, BossEvent.BossBarColor.PURPLE);
        this.setNoGravity(true);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 600.0)
                .add(Attributes.ARMOR, 8.0)
                .add(Attributes.ATTACK_DAMAGE, 16.0)
                .add(Attributes.MOVEMENT_SPEED, 0.3)
                .add(Attributes.FLYING_SPEED, 0.6)
                .add(Attributes.FOLLOW_RANGE, 64.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0)
                .add(Attributes.STEP_HEIGHT, 1.5);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(GROUNDED, false);
        builder.define(SHELL, 0);
        builder.define(BEAM_TARGET, -1);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 32.0F));
        this.goalSelector.addGoal(9, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, false));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, LivingEntity.class, 0, false, false,
                entity -> !entity.getType().is(EntityTypeTags.WITHER_FRIENDS) && entity.attackable()));
    }

    public boolean isGrounded() {
        return this.entityData.get(GROUNDED);
    }

    public int getShell() {
        return this.entityData.get(SHELL);
    }

    @Nullable
    public Entity getBeamTarget() {
        int id = this.entityData.get(BEAM_TARGET);
        return id < 0 ? null : this.level().getEntity(id);
    }

    /** The command block heart in the middle of the ribs, where the beam pulls. */
    public Vec3 chestPos() {
        return this.position().add(BossFx.forward(this.yBodyRot).scale(0.5)).add(0, this.getBbHeight() * 0.65, 0);
    }

    /**
     * Head 0 is the big middle head; 1 and 2 are the side heads. Placed on the Wither Storm model: the heads hang under
     * the body, the middle one at about 2.4 blocks and the side ones at about 1.9 blocks, 1.5 blocks to each side.
     */
    public Vec3 headPos(int head) {
        Vec3 side = BossFx.forward(this.yBodyRot + 90.0F);
        double offset = head == 0 ? 0 : head == 1 ? -1.5 : 1.5;
        return this.position().add(side.scale(offset)).add(0, this.getBbHeight() * (head == 0 ? 0.48 : 0.38), 0)
                .add(BossFx.forward(this.yBodyRot).scale(0.5));
    }

    @Override
    public void aiStep() {
        if (!this.level().isClientSide && !this.isGrounded() && this.isAlive()) {
            this.flyTowardTarget();
        }
        super.aiStep();
        if (this.level().isClientSide) {
            this.clientParticles();
        }
    }

    private void flyTowardTarget() {
        Vec3 motion = this.getDeltaMovement().multiply(1.0, 0.6, 1.0);
        LivingEntity target = this.target();
        if (this.animation.is(INTRO)) {
            this.setDeltaMovement(0, 0.02, 0);
            return;
        }
        if (target != null) {
            double wantY = target.getY() + (this.animation.is(BEAM) ? 7.0 : 5.0);
            double dy = motion.y;
            if (this.getY() < wantY) {
                dy = Math.max(0.0, dy);
                dy += 0.3 - dy * 0.6;
            }
            motion = new Vec3(motion.x, dy, motion.z);
            Vec3 flat = new Vec3(target.getX() - this.getX(), 0.0, target.getZ() - this.getZ());
            double keep = this.animation.is(BEAM) ? 100.0 : 64.0;
            if (flat.horizontalDistanceSqr() > keep) {
                Vec3 dir = flat.normalize();
                motion = motion.add(dir.x * 0.3 - motion.x * 0.6, 0.0, dir.z * 0.3 - motion.z * 0.6);
            }
        }
        this.setDeltaMovement(motion);
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        LivingEntity target = this.target();
        if (target != null) {
            this.getLookControl().setLookAt(target, 30.0F, 30.0F);
            if (!this.isGrounded() || !this.animation.isIdle()) {
                this.setYRot(rotateToward(this.getYRot(), target));
                this.yBodyRot = this.getYRot();
            }
        }
        if (!this.introDone && this.animation.isIdle()) {
            this.animation.play(INTRO);
        }
        if (this.attackCooldown > 0) {
            this.attackCooldown--;
        }
        if (this.beamCooldown > 0) {
            this.beamCooldown--;
        }
        if (this.absorbCooldown > 0) {
            this.absorbCooldown--;
        }
        if (!this.isGrounded() && this.getHealth() <= this.getMaxHealth() * 0.5F && this.introDone
                && (this.animation.isIdle() || this.animation.is(SKULLS))) {
            this.endBeam();
            this.animation.play(FALL);
        }
        switch (this.animation.id()) {
            case INTRO -> this.tickIntro();
            case SKULLS -> this.tickSkulls(target);
            case BEAM -> this.tickBeam(target);
            case FALL -> this.tickFall();
            case ABSORB -> this.tickAbsorb();
            case CHARGE -> this.tickCharge(target);
            case SLAM -> this.tickSlam();
            default -> this.chooseAttack(target);
        }
        if (this.isGrounded() && this.animation.isIdle() && target != null && this.tickCount % 10 == 0) {
            this.getNavigation().moveTo(target, 1.0);
        }
        if (this.tickCount % 20 == 0 && this.getHealth() < this.getMaxHealth()) {
            this.heal(1.0F);
        }
    }

    private float rotateToward(float yaw, Entity target) {
        float wanted = (float) (Mth.atan2(target.getZ() - this.getZ(), target.getX() - this.getX()) * Mth.RAD_TO_DEG) - 90.0F;
        return Mth.approachDegrees(yaw, wanted, 10.0F);
    }

    private void chooseAttack(@Nullable LivingEntity target) {
        if (target == null || this.attackCooldown > 0) {
            return;
        }
        double dist = this.distanceTo(target);
        if (!this.isGrounded()) {
            if (this.beamCooldown <= 0 && dist < 24 && this.hasLineOfSight(target) && this.random.nextInt(3) == 0) {
                this.animation.play(BEAM);
                this.entityData.set(BEAM_TARGET, target.getId());
            } else {
                this.animation.play(SKULLS);
            }
            return;
        }
        this.getNavigation().stop();
        if (dist < 5.5) {
            this.animation.play(SLAM);
        } else if (this.getShell() < MAX_SHELL / 3 && this.absorbCooldown <= 0) {
            this.animation.play(ABSORB);
        } else if (dist > 7 && this.random.nextInt(3) != 0) {
            this.animation.play(CHARGE);
        } else {
            this.animation.play(SKULLS);
        }
    }

    private void finish(int cooldown) {
        this.animation.stop();
        this.attackCooldown = cooldown;
    }

    private void tickIntro() {
        int t = this.animation.tick();
        if (t % 5 == 0) {
            BossFx.burst(this.level(), ParticleTypes.SQUID_INK, this.chestPos(), 20, 1.5, 0.05);
        }
        if (t >= 80) {
            this.introDone = true;
            this.level().explode(this, this.getX(), this.getEyeY(), this.getZ(), 7.0F, false, Level.ExplosionInteraction.NONE);
            this.playSound(SoundEvents.WITHER_SPAWN, 4.0F, 0.6F);
            this.finish(20);
        }
    }

    private void tickSkulls(@Nullable LivingEntity target) {
        int t = this.animation.tick();
        if (target != null && (t == 8 || t == 14 || t == 20 || t == 26)) {
            int head = t == 8 ? 0 : t == 14 ? 1 : t == 20 ? 2 : 0;
            Vec3 from = this.headPos(head);
            Vec3 dir = target.getEyePosition().subtract(from).normalize();
            WitherSkull skull = new WitherSkull(this.level(), this, dir);
            skull.setOwner(this);
            skull.setPos(from);
            skull.setDangerous(true);
            this.level().addFreshEntity(skull);
            this.playSound(SoundEvents.WITHER_SHOOT, 2.0F, 0.6F);
        }
        if (t >= 32) {
            this.finish(this.isGrounded() ? 30 : 25);
        }
    }

    private void tickBeam(@Nullable LivingEntity target) {
        int t = this.animation.tick();
        Vec3 chest = this.chestPos();
        if (t > 10 && target != null && target.isAlive() && target.distanceTo(this) < 28) {
            BossFx.pull(target, chest, 0.22);
            if (t % 3 == 0) {
                this.magnet.rip(target.position(), 6, 5.0F);
            }
            if (target.position().add(0, target.getBbHeight() / 2, 0).distanceTo(chest) < 3.0 && t % 10 == 0) {
                target.hurt(this.damageSources().indirectMagic(this, this), 8.0F);
                target.addEffect(new MobEffectInstance(MobEffects.WITHER, 100, 1), this);
            }
            if (t % 20 == 0) {
                this.playSound(SoundEvents.BEACON_AMBIENT, 3.0F, 0.5F);
            }
        }
        this.magnet.tick(chest, state -> {
            this.heal(2.0F);
            BossFx.burst(this.level(), new BlockParticleOption(ParticleTypes.BLOCK, state), chest, 12, 0.6, 0.2);
        });
        if (t >= 90 || target == null) {
            this.endBeam();
            this.beamCooldown = 200;
            this.finish(30);
        }
    }

    private void endBeam() {
        this.entityData.set(BEAM_TARGET, -1);
        this.magnet.release();
    }

    private void tickFall() {
        int t = this.animation.tick();
        if (t == 1) {
            this.setNoGravity(false);
            this.entityData.set(GROUNDED, true);
            this.playSound(SoundEvents.WITHER_DEATH, 4.0F, 0.5F);
        }
        if (t > 5 && this.onGround() && t < 100) {
            BossFx.shockwave(this, this.position(), 9.0, 14.0F, 1.6, new MobEffectInstance(MobEffects.WITHER, 160, 2),
                    this.damageSources().mobAttack(this));
            this.playSound(SoundEvents.GENERIC_EXPLODE.value(), 4.0F, 0.6F);
            this.absorbCooldown = 0;
            this.finish(40);
        } else if (t >= 100) {
            this.finish(20);
        }
    }

    private void tickAbsorb() {
        int t = this.animation.tick();
        Vec3 chest = this.chestPos();
        if (t > 8 && t < 60 && t % 2 == 0) {
            this.magnet.rip(this.position(), 9, 50.0F);
        }
        this.magnet.tick(chest, this::absorbBlock);
        if (t % 20 == 0) {
            this.playSound(SoundEvents.RESPAWN_ANCHOR_CHARGE, 3.0F, 0.5F);
        }
        if (t >= 80) {
            this.magnet.release();
            this.absorbCooldown = 300;
            this.finish(20);
        }
    }

    private void absorbBlock(BlockState state) {
        int gain = state.is(Blocks.OBSIDIAN) || state.is(Blocks.CRYING_OBSIDIAN) ? 8 : state.is(BlockTags.BASE_STONE_OVERWORLD) || state.is(Blocks.COBBLESTONE) ? 4 : 2;
        this.entityData.set(SHELL, Math.min(MAX_SHELL, this.getShell() + gain));
        BossFx.burst(this.level(), new BlockParticleOption(ParticleTypes.BLOCK, state), this.chestPos(), 16, 0.8, 0.2);
        this.playSound(SoundEvents.STONE_PLACE, 2.0F, 0.6F);
    }

    private void tickCharge(@Nullable LivingEntity target) {
        int t = this.animation.tick();
        if (t < 15) {
            if (target != null) {
                Vec3 flat = target.position().subtract(this.position()).multiply(1, 0, 1);
                this.chargeDir = flat.lengthSqr() > 0 ? flat.normalize() : BossFx.forward(this.getYRot());
                this.setYRot((float) (Mth.atan2(this.chargeDir.z, this.chargeDir.x) * Mth.RAD_TO_DEG) - 90.0F);
                this.yBodyRot = this.getYRot();
            }
            if (t == 1) {
                this.playSound(SoundEvents.RAVAGER_ROAR, 4.0F, 0.5F);
            }
            return;
        }
        if (t < 45) {
            this.setYRot((float) (Mth.atan2(this.chargeDir.z, this.chargeDir.x) * Mth.RAD_TO_DEG) - 90.0F);
            this.yBodyRot = this.getYRot();
            this.setDeltaMovement(this.chargeDir.x * 0.95, this.getDeltaMovement().y, this.chargeDir.z * 0.95);
            AABB front = this.getBoundingBox().move(this.chargeDir.scale(1.0)).deflate(0.2, 0, 0.2).move(0, 0.6, 0);
            BossFx.breakBlocks(this, front, 3.0F, true);
            if (t % 4 == 0) {
                BossFx.shockwave(this, this.position(), 4.0, 10.0F, 1.2, new MobEffectInstance(MobEffects.WITHER, 100, 2),
                        this.damageSources().mobAttack(this));
                this.playSound(SoundEvents.ZOMBIE_BREAK_WOODEN_DOOR, 2.0F, 0.5F);
            }
            if (this.horizontalCollision && t > 20) {
                BossFx.shockwave(this, this.position(), 6.0, 14.0F, 1.6, new MobEffectInstance(MobEffects.WITHER, 140, 2),
                        this.damageSources().mobAttack(this));
                this.finish(40);
            }
            return;
        }
        this.finish(30);
    }

    private void tickSlam() {
        int t = this.animation.tick();
        if (t == 12) {
            Vec3 at = this.position().add(BossFx.forward(this.yBodyRot).scale(2.5));
            BossFx.shockwave(this, at, 5.5, 18.0F, 1.4, new MobEffectInstance(MobEffects.WITHER, 100, 2),
                    this.damageSources().mobAttack(this));
            this.playSound(SoundEvents.GENERIC_EXPLODE.value(), 2.0F, 0.8F);
        }
        if (t >= 25) {
            this.finish(15);
        }
    }

    private void clientParticles() {
        Entity beam = this.getBeamTarget();
        if (beam != null) {
            Vec3 from = this.chestPos();
            Vec3 to = beam.position().add(0, beam.getBbHeight() / 2, 0);
            Vec3 dir = to.subtract(from);
            for (int i = 0; i < 6; i++) {
                double f = this.random.nextDouble();
                Vec3 p = from.add(dir.scale(f));
                this.level().addParticle(ParticleTypes.REVERSE_PORTAL, p.x, p.y, p.z, -dir.x * 0.02, -dir.y * 0.02, -dir.z * 0.02);
            }
        }
        if (this.random.nextInt(3) == 0) {
            Vec3 c = this.chestPos();
            this.level().addParticle(ParticleTypes.SQUID_INK, c.x + this.random.nextGaussian(), c.y - 1.5, c.z + this.random.nextGaussian(), 0, -0.05, 0);
        }
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (this.animation.is(INTRO) && !source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            return false;
        }
        if (source.is(DamageTypeTags.IS_DROWNING) || source.getEntity() instanceof MutantWither) {
            return false;
        }
        if (source.getDirectEntity() instanceof WitherSkull && source.getEntity() == this) {
            return false;
        }
        int shell = this.getShell();
        if (shell > 0 && !source.is(DamageTypeTags.BYPASSES_ARMOR)) {
            int absorbed = Math.min(shell, Mth.ceil(amount));
            this.entityData.set(SHELL, shell - absorbed);
            amount = Math.max(0.0F, amount - absorbed * 0.8F);
            BossFx.burst(this.level(), new BlockParticleOption(ParticleTypes.BLOCK, Blocks.OBSIDIAN.defaultBlockState()),
                    this.position().add(0, this.getBbHeight() / 2, 0), 10, 1.0, 0.2);
            if (amount <= 0.0F) {
                this.playSound(SoundEvents.STONE_BREAK, 2.0F, 0.7F);
                return false;
            }
        }
        return super.hurt(source, amount);
    }

    @Override
    public boolean canBeAffected(MobEffectInstance effect) {
        return effect.getEffect() != MobEffects.WITHER && super.canBeAffected(effect);
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        boolean hit = super.doHurtTarget(target);
        if (hit && target instanceof LivingEntity living) {
            living.addEffect(new MobEffectInstance(MobEffects.WITHER, 100, 2), this);
        }
        return hit;
    }

    @Override
    public void die(DamageSource source) {
        this.magnet.release();
        super.die(source);
    }

    @Override
    protected void tickDeath() {
        this.deathTime++;
        if (this.level() instanceof ServerLevel server && this.deathTime % 5 == 0) {
            Vec3 c = this.chestPos();
            server.sendParticles(ParticleTypes.EXPLOSION, c.x, c.y, c.z, 3, 1.5, 1.5, 1.5, 0.0);
        }
        if (this.deathTime >= 60 && !this.level().isClientSide && !this.isRemoved()) {
            this.level().broadcastEntityEvent(this, (byte) 60);
            this.remove(RemovalReason.KILLED);
        }
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("Grounded", this.isGrounded());
        tag.putInt("Shell", this.getShell());
        tag.putBoolean("IntroDone", this.introDone);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.entityData.set(GROUNDED, tag.getBoolean("Grounded"));
        this.entityData.set(SHELL, tag.getInt("Shell"));
        this.introDone = tag.getBoolean("IntroDone");
        this.setNoGravity(!this.isGrounded());
    }

    /** Only the mutant that takes the place of a summoned Wither plays the rising intro. */
    @Override
    public net.minecraft.world.entity.SpawnGroupData finalizeSpawn(net.minecraft.world.level.ServerLevelAccessor level,
                                                                   net.minecraft.world.DifficultyInstance difficulty,
                                                                   net.minecraft.world.entity.MobSpawnType spawnType,
                                                                   @Nullable net.minecraft.world.entity.SpawnGroupData data) {
        this.introDone = spawnType != net.minecraft.world.entity.MobSpawnType.EVENT;
        return super.finalizeSpawn(level, difficulty, spawnType, data);
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.WITHER_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.WITHER_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.WITHER_DEATH;
    }

    @Override
    public float getVoicePitch() {
        return 0.6F;
    }

    @Override
    protected float getSoundVolume() {
        return 4.0F;
    }

    @Override
    public boolean fireImmune() {
        return true;
    }
}
