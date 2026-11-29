package nadiendev.umc.mutants.bosses.twilight;

import java.util.ArrayList;
import java.util.List;
import javax.annotation.Nullable;
import nadiendev.umc.mutants.bosses.common.BossFx;
import nadiendev.umc.mutants.replacement.MutantReplacement;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.LargeFireball;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;
import twilightforest.block.GhastTrapBlock;
import twilightforest.entity.monster.CarminiteGhastling;
import twilightforest.init.TFBlocks;
import twilightforest.init.TFEntities;
import twilightforest.init.TFStructures;

/**
 * Mutant Ur-Ghast, "The Crimson Leviathan": a giant ghast with dozens of tentacles. Its armored hide shrugs off most
 * damage; it rains acid tears and carminite storms, calls carminite ghastlings and drinks their energy to heal. When a
 * ghast trap of the Dark Tower is activated near it, it is dragged over the trap with its core exposed.
 */
public class MutantUrGhast extends MutantTFBoss {

    public static final int FIREBALLS = 1, TEARS = 2, STORM = 3, SUMMON = 4, ABSORB = 5;

    private static final EntityDataAccessor<Boolean> TRAPPED = SynchedEntityData.defineId(MutantUrGhast.class, EntityDataSerializers.BOOLEAN);
    private static final DustParticleOptions CARMINE = new DustParticleOptions(new Vector3f(0.85F, 0.05F, 0.1F), 2.0F);

    private final List<BlockPos> traps = new ArrayList<>();
    private boolean trapsScanned;
    @Nullable
    private BlockPos activeTrap;
    private int trappedTicks;
    private int trapCooldown;
    private int attackCooldown = 40;
    private float orbit;
    @Nullable
    private Mob absorbing;

    public MutantUrGhast(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.setNoGravity(true);
        this.noCulling = true;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 500.0)
                .add(Attributes.ARMOR, 4.0)
                .add(Attributes.ATTACK_DAMAGE, 10.0)
                .add(Attributes.MOVEMENT_SPEED, 0.3)
                .add(Attributes.FOLLOW_RANGE, 64.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(TRAPPED, false);
    }

    @Override
    protected void registerGoals() {
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, false));
    }

    public boolean isTrapped() {
        return this.entityData.get(TRAPPED);
    }

    private Vec3 home() {
        GlobalPos home = this.getRestrictionPoint();
        return home != null ? Vec3.atCenterOf(home.pos()) : this.position();
    }

    @Override
    public void aiStep() {
        if (!this.level().isClientSide && this.isAlive()) {
            this.fly();
        }
        super.aiStep();
        if (this.level().isClientSide && this.random.nextInt(3) == 0) {
            this.level().addParticle(ParticleTypes.DRIPPING_LAVA, this.getRandomX(0.8), this.getY() + 0.5, this.getRandomZ(0.8), 0, 0, 0);
        }
    }

    private void fly() {
        Vec3 goal;
        LivingEntity target = this.target();
        if (this.isTrapped() && this.activeTrap != null) {
            goal = Vec3.atCenterOf(this.activeTrap).add(0, 3.0, 0);
        } else if (target != null) {
            this.orbit += 0.02F;
            goal = target.position().add(Mth.cos(this.orbit) * 12.0, 9.0, Mth.sin(this.orbit) * 12.0);
            Vec3 home = this.home();
            Vec3 off = goal.subtract(home);
            if (off.horizontalDistance() > 26.0) {
                goal = home.add(off.multiply(1, 0, 1).normalize().scale(26.0)).add(0, off.y, 0);
            }
        } else {
            goal = this.home().add(0, 8, 0);
        }
        Vec3 dir = goal.subtract(this.position());
        Vec3 motion = this.getDeltaMovement().scale(0.85);
        if (dir.lengthSqr() > 0.5) {
            motion = motion.add(dir.normalize().scale(this.isTrapped() ? 0.12 : 0.05));
        }
        this.setDeltaMovement(motion);
        if (target != null) {
            float yaw = (float) (Mth.atan2(target.getZ() - this.getZ(), target.getX() - this.getX()) * Mth.RAD_TO_DEG) - 90.0F;
            this.setYRot(Mth.approachDegrees(this.getYRot(), yaw, 5.0F));
            this.yBodyRot = this.getYRot();
        }
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        this.tickTraps();
        LivingEntity target = this.target();
        if (this.attackCooldown > 0) {
            this.attackCooldown--;
        }
        if (this.isTrapped()) {
            this.animation.stop();
            return;
        }
        switch (this.animation.id()) {
            case FIREBALLS -> this.tickFireballs(target);
            case TEARS -> this.tickTears();
            case STORM -> this.tickStorm();
            case SUMMON -> this.tickSummon();
            case ABSORB -> this.tickAbsorb();
            default -> this.chooseAttack(target);
        }
    }

    /** Finds the ghast traps of the tower once, then watches for one of them to be activated. */
    private void tickTraps() {
        if (!this.trapsScanned && this.tickCount > 20) {
            this.trapsScanned = true;
            BlockPos center = BlockPos.containing(this.home());
            for (BlockPos pos : BlockPos.betweenClosed(center.offset(-24, -24, -24), center.offset(24, 8, 24))) {
                if (this.level().getBlockState(pos).is(TFBlocks.GHAST_TRAP.get())) {
                    this.traps.add(pos.immutable());
                }
            }
        }
        if (this.trapCooldown > 0) {
            this.trapCooldown--;
        }
        if (this.isTrapped()) {
            this.trappedTicks++;
            boolean stillActive = this.activeTrap != null && this.level().getBlockState(this.activeTrap).getOptionalValue(GhastTrapBlock.ACTIVE).orElse(false);
            if (this.trappedTicks % 10 == 0) {
                BossFx.line(this.level(), CARMINE, Vec3.atCenterOf(this.activeTrap), this.position().add(0, 2, 0), 0.5);
            }
            if (this.trappedTicks > 200 || !stillActive && this.trappedTicks > 60) {
                this.entityData.set(TRAPPED, false);
                this.activeTrap = null;
                this.trapCooldown = 200;
                this.playSound(SoundEvents.GHAST_SCREAM, 5.0F, 0.4F);
            }
            return;
        }
        if (this.trapCooldown > 0 || this.tickCount % 10 != 0) {
            return;
        }
        for (BlockPos trap : this.traps) {
            BlockState state = this.level().getBlockState(trap);
            if (state.is(TFBlocks.GHAST_TRAP.get()) && state.getValue(GhastTrapBlock.ACTIVE) && trap.distSqr(this.blockPosition()) < 40 * 40) {
                this.activeTrap = trap;
                this.trappedTicks = 0;
                this.entityData.set(TRAPPED, true);
                this.playSound(SoundEvents.GHAST_HURT, 5.0F, 0.4F);
                return;
            }
        }
    }

    private void chooseAttack(@Nullable LivingEntity target) {
        if (target == null || this.attackCooldown > 0) {
            return;
        }
        List<CarminiteGhastling> ghastlings = this.ghastlings();
        int roll = this.random.nextInt(6);
        if (roll == 0 && ghastlings.size() < 4) {
            this.animation.play(SUMMON);
        } else if (roll == 1 && !ghastlings.isEmpty() && this.getHealth() < this.getMaxHealth()) {
            this.absorbing = ghastlings.get(0);
            this.animation.play(ABSORB);
        } else if (roll == 2) {
            this.animation.play(TEARS);
        } else if (roll == 3) {
            this.animation.play(STORM);
        } else {
            this.animation.play(FIREBALLS);
        }
    }

    private List<CarminiteGhastling> ghastlings() {
        return this.level().getEntitiesOfClass(CarminiteGhastling.class, this.getBoundingBox().inflate(32.0));
    }

    private void finish(int cooldown) {
        this.animation.stop();
        this.attackCooldown = cooldown;
    }

    private void tickFireballs(@Nullable LivingEntity target) {
        int t = this.animation.tick();
        if (target != null && (t == 10 || t == 18 || t == 26)) {
            Vec3 mouth = this.position().add(0, 2.5, 0).add(BossFx.forward(this.yBodyRot).scale(3.0));
            LargeFireball ball = new LargeFireball(this.level(), this, target.position().add(0, 1, 0).subtract(mouth).normalize(), 2);
            ball.setPos(mouth);
            this.level().addFreshEntity(ball);
            this.playSound(SoundEvents.GHAST_SHOOT, 5.0F, 0.5F);
        }
        if (t >= 34) {
            this.finish(30);
        }
    }

    /** Acid tears fall all around the arena and leave burning puddles. */
    private void tickTears() {
        int t = this.animation.tick();
        if (t == 1) {
            this.playSound(SoundEvents.GHAST_SCREAM, 5.0F, 0.5F);
        }
        if (t >= 10 && t < 90 && this.level() instanceof ServerLevel server) {
            server.sendParticles(ParticleTypes.FALLING_WATER, this.getX(), this.getY() + 1, this.getZ(), 10, 2.0, 0.5, 2.0, 0);
            if (t % 6 == 0) {
                Vec3 center = this.target() != null ? this.target().position() : this.position();
                Vec3 at = center.add(this.random.nextGaussian() * 6, 0, this.random.nextGaussian() * 6);
                double y = BossFx.groundY(server, at.add(0, 6, 0), 20);
                AreaEffectCloud acid = new AreaEffectCloud(server, at.x, y, at.z);
                acid.setOwner(this);
                acid.setParticle(CARMINE);
                acid.setRadius(2.5F);
                acid.setDuration(140);
                acid.setRadiusPerTick(-0.01F);
                acid.addEffect(new MobEffectInstance(MobEffects.POISON, 60, 1));
                acid.addEffect(new MobEffectInstance(MobEffects.HARM, 1, 0));
                server.addFreshEntity(acid);
                server.sendParticles(ParticleTypes.FALLING_LAVA, at.x, y + 6, at.z, 15, 0.4, 2.0, 0.4, 0);
            }
        }
        if (t >= 95) {
            this.finish(40);
        }
    }

    /** A carminite storm: red lightning hits the ground around the players. */
    private void tickStorm() {
        int t = this.animation.tick();
        if (t >= 10 && t < 80 && t % 6 == 0 && this.level() instanceof ServerLevel server) {
            for (Player player : server.getEntitiesOfClass(Player.class, this.getBoundingBox().inflate(40.0), p -> BossFx.canHit(this, p))) {
                Vec3 at = player.position().add(this.random.nextGaussian() * 4, 0, this.random.nextGaussian() * 4);
                at = new Vec3(at.x, BossFx.groundY(server, at.add(0, 4, 0), 16), at.z);
                BossFx.lightning(server, at, true, null);
                server.sendParticles(CARMINE, at.x, at.y + 1, at.z, 30, 0.6, 1.5, 0.6, 0);
                for (LivingEntity victim : BossFx.victims(this, at, 2.5)) {
                    victim.hurt(this.damageSources().indirectMagic(this, this), 7.0F);
                }
            }
        }
        if (t >= 85) {
            this.finish(40);
        }
    }

    private void tickSummon() {
        int t = this.animation.tick();
        if (t == 15 && this.level() instanceof ServerLevel server) {
            for (int i = 0; i < 2; i++) {
                Mob ghastling = TFEntities.CARMINITE_GHASTLING.get().create(server);
                if (ghastling == null) {
                    continue;
                }
                Vec3 at = this.position().add(this.random.nextGaussian() * 4, -1, this.random.nextGaussian() * 4);
                ghastling.moveTo(at.x, at.y, at.z, this.random.nextFloat() * 360, 0);
                MutantReplacement.markRolled(ghastling);
                ghastling.finalizeSpawn(server, server.getCurrentDifficultyAt(ghastling.blockPosition()), MobSpawnType.MOB_SUMMONED, null);
                server.addFreshEntity(ghastling);
            }
            this.playSound(SoundEvents.GHAST_WARN, 4.0F, 0.6F);
        }
        if (t >= 30) {
            this.finish(30);
        }
    }

    /** Drinks the energy of a ghastling: pulls it in, kills it and heals. */
    private void tickAbsorb() {
        int t = this.animation.tick();
        Mob ghastling = this.absorbing;
        if (ghastling == null || !ghastling.isAlive()) {
            this.finish(20);
            return;
        }
        Vec3 core = this.position().add(0, 2.5, 0);
        BossFx.pull(ghastling, core, 0.3);
        if (t % 3 == 0) {
            BossFx.line(this.level(), CARMINE, ghastling.position(), core, 0.6);
        }
        if (t >= 40 || ghastling.distanceToSqr(core) < 9.0) {
            BossFx.burst(this.level(), ParticleTypes.EXPLOSION, ghastling.position(), 2, 0.5, 0);
            ghastling.discard();
            this.heal(40.0F);
            this.playSound(SoundEvents.GENERIC_DRINK, 4.0F, 0.5F);
            this.absorbing = null;
            this.finish(30);
        }
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (source.is(DamageTypeTags.IS_FIRE) || source.getEntity() == this) {
            return false;
        }
        if (!source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            amount *= this.isTrapped() ? 1.5F : 0.15F;
        }
        return super.hurt(source, amount);
    }

    @Override
    public ResourceKey<Structure> getHomeStructure() {
        return TFStructures.DARK_TOWER;
    }

    @Override
    public Block getBossSpawner() {
        return TFBlocks.UR_GHAST_BOSS_SPAWNER.get();
    }

    @Override
    public int getBossBarColor() {
        return 0xC0102A;
    }

    @Override
    protected ResourceLocation progressAdvancement() {
        return tf("progress_ur_ghast");
    }

    @Override
    protected String progressCriterion() {
        return "ghast";
    }

    @Override
    public boolean fireImmune() {
        return true;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.GHAST_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.GHAST_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.GHAST_DEATH;
    }

    @Override
    protected float getSoundVolume() {
        return 6.0F;
    }

    @Override
    public float getVoicePitch() {
        return 0.4F;
    }

    @Override
    protected void checkFallDamage(double y, boolean onGround, BlockState state, BlockPos pos) {
    }
}
