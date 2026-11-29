package nadiendev.umc.mutants.bosses.twilight;

import javax.annotation.Nullable;
import nadiendev.umc.mutants.bosses.common.BossFx;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.phys.Vec3;
import twilightforest.init.TFBlocks;
import twilightforest.init.TFStructures;

/**
 * Mutant Minoshroom, "The Abyssal Minotaur": a minotaur overgrown with mycelium and explosive mushrooms. Its colossal
 * axe splits the ground in a straight line of spore eruptions, it charges leaving a trail of fungal fire, and the
 * mushrooms on its back burst when it is hit.
 */
public class MutantMinoshroom extends MutantTFBoss {

    public static final int SPLIT = 1, CHARGE = 2, SWING = 3;
    public static final int MAX_MUSHROOMS = 6;

    private static final EntityDataAccessor<Integer> MUSHROOMS = SynchedEntityData.defineId(MutantMinoshroom.class, EntityDataSerializers.INT);

    private int attackCooldown = 30;
    private Vec3 lineDir = Vec3.ZERO;
    private Vec3 lineStart = Vec3.ZERO;

    public MutantMinoshroom(EntityType<? extends Monster> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 420.0)
                .add(Attributes.ARMOR, 10.0)
                .add(Attributes.ATTACK_DAMAGE, 18.0)
                .add(Attributes.MOVEMENT_SPEED, 0.3)
                .add(Attributes.FOLLOW_RANGE, 40.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0)
                .add(Attributes.STEP_HEIGHT, 1.5);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(MUSHROOMS, MAX_MUSHROOMS);
    }

    @Override
    protected void registerGoals() {
        this.addRestrictionGoals(this, this.goalSelector);
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, false));
    }

    public int getMushrooms() {
        return this.entityData.get(MUSHROOMS);
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        LivingEntity target = this.target();
        if (this.attackCooldown > 0) {
            this.attackCooldown--;
        }
        if (this.tickCount % 300 == 0 && this.getMushrooms() < MAX_MUSHROOMS) {
            this.entityData.set(MUSHROOMS, this.getMushrooms() + 1);
        }
        switch (this.animation.id()) {
            case SPLIT -> this.tickSplit(target);
            case CHARGE -> this.tickCharge(target);
            case SWING -> this.tickSwing(target);
            default -> this.chooseAttack(target);
        }
    }

    private void chooseAttack(@Nullable LivingEntity target) {
        if (target == null) {
            return;
        }
        double dist = this.distanceTo(target);
        if (this.attackCooldown > 0) {
            if (this.tickCount % 10 == 0) {
                this.getNavigation().moveTo(target, 1.0);
            }
            return;
        }
        this.getNavigation().stop();
        if (dist < 4.0) {
            this.animation.play(SWING);
        } else if (dist < 18.0 && this.random.nextBoolean()) {
            this.animation.play(SPLIT);
        } else {
            this.animation.play(CHARGE);
        }
    }

    private void finish(int cooldown) {
        this.animation.stop();
        this.attackCooldown = cooldown;
    }

    private void face(Vec3 dir) {
        this.setYRot((float) (Mth.atan2(dir.z, dir.x) * Mth.RAD_TO_DEG) - 90.0F);
        this.yBodyRot = this.getYRot();
        this.yHeadRot = this.getYRot();
    }

    private void tickSplit(@Nullable LivingEntity target) {
        int t = this.animation.tick();
        if (t < 16 && target != null) {
            Vec3 flat = target.position().subtract(this.position()).multiply(1, 0, 1);
            this.lineDir = flat.lengthSqr() > 0 ? flat.normalize() : BossFx.forward(this.getYRot());
            this.face(this.lineDir);
        }
        if (t == 16) {
            this.lineStart = this.position().add(this.lineDir.scale(2.5));
            this.playSound(SoundEvents.GENERIC_EXPLODE.value(), 2.0F, 0.6F);
        }
        if (t >= 16 && t < 36) {
            Vec3 point = this.lineStart.add(this.lineDir.scale((t - 16) * 1.0));
            this.erupt(point);
        }
        if (t >= 40) {
            this.finish(40);
        }
    }

    /** One spore eruption of the split line. */
    private void erupt(Vec3 point) {
        double y = BossFx.groundY(this.level(), point.add(0, 3, 0), 8);
        Vec3 at = new Vec3(point.x, y, point.z);
        BlockPos ground = BlockPos.containing(at).below();
        BlockState state = this.level().getBlockState(ground);
        if (this.level() instanceof ServerLevel server) {
            server.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, state.isAir() ? Blocks.MYCELIUM.defaultBlockState() : state),
                    at.x, at.y + 0.5, at.z, 12, 0.3, 0.6, 0.3, 0.2);
            server.sendParticles(ParticleTypes.SPORE_BLOSSOM_AIR, at.x, at.y + 1, at.z, 20, 0.5, 1.0, 0.5, 0.05);
            server.sendParticles(ParticleTypes.EXPLOSION, at.x, at.y + 0.5, at.z, 1, 0, 0, 0, 0);
        }
        if (BossFx.griefing(this) && (state.is(Blocks.GRASS_BLOCK) || state.is(Blocks.DIRT) || state.is(Blocks.PODZOL))) {
            this.level().setBlockAndUpdate(ground, Blocks.MYCELIUM.defaultBlockState());
        }
        for (LivingEntity victim : BossFx.victims(this, at.add(0, 0.5, 0), 1.8)) {
            if (victim.hurt(this.damageSources().mobAttack(this), 10.0F)) {
                victim.push(0, 1.0, 0);
                victim.hurtMarked = true;
                victim.addEffect(new MobEffectInstance(MobEffects.POISON, 80, 1), this);
            }
        }
    }

    private void tickCharge(@Nullable LivingEntity target) {
        int t = this.animation.tick();
        if (t < 12) {
            if (target != null) {
                Vec3 flat = target.position().subtract(this.position()).multiply(1, 0, 1);
                this.lineDir = flat.lengthSqr() > 0 ? flat.normalize() : BossFx.forward(this.getYRot());
                this.face(this.lineDir);
            }
            if (t == 1) {
                this.playSound(SoundEvents.RAVAGER_ROAR, 3.0F, 0.7F);
            }
            return;
        }
        if (t < 46) {
            this.face(this.lineDir);
            this.setDeltaMovement(this.lineDir.x * 0.8, this.getDeltaMovement().y, this.lineDir.z * 0.8);
            if (t % 2 == 0) {
                this.leaveFungalFire();
            }
            for (LivingEntity victim : this.level().getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(0.8),
                    e -> BossFx.canHit(this, e))) {
                if (victim.hurt(this.damageSources().mobAttack(this), 16.0F)) {
                    victim.push(this.lineDir.x * 2.0, 0.8, this.lineDir.z * 2.0);
                    victim.hurtMarked = true;
                }
            }
            if (this.horizontalCollision && t > 18) {
                this.playSound(SoundEvents.ZOMBIE_ATTACK_IRON_DOOR, 2.0F, 0.5F);
                this.finish(60);
            }
            return;
        }
        this.finish(40);
    }

    /** Fire behind the charge, and a cloud of spores where the fire cannot go. */
    private void leaveFungalFire() {
        Vec3 behind = this.position().subtract(this.lineDir.scale(1.5));
        BlockPos pos = BlockPos.containing(behind);
        if (BossFx.griefing(this) && this.level().getBlockState(pos).isAir() && BaseFireBlock.canBePlacedAt(this.level(), pos, this.getDirection())) {
            this.level().setBlockAndUpdate(pos, BaseFireBlock.getState(this.level(), pos));
        }
        if (this.level() instanceof ServerLevel server) {
            server.sendParticles(ParticleTypes.FLAME, behind.x, behind.y + 0.3, behind.z, 4, 0.4, 0.2, 0.4, 0.01);
            server.sendParticles(ParticleTypes.MYCELIUM, behind.x, behind.y + 0.3, behind.z, 8, 0.6, 0.3, 0.6, 0.01);
        }
        for (LivingEntity victim : BossFx.victims(this, behind, 1.4)) {
            victim.igniteForSeconds(4);
        }
    }

    private void tickSwing(@Nullable LivingEntity target) {
        int t = this.animation.tick();
        if (target != null) {
            this.getLookControl().setLookAt(target, 30, 30);
        }
        if (t == 10) {
            Vec3 at = this.position().add(BossFx.forward(this.yBodyRot).scale(2.0));
            for (LivingEntity victim : BossFx.victims(this, at.add(0, 1, 0), 3.2)) {
                this.doHurtTarget(victim);
            }
            this.playSound(SoundEvents.PLAYER_ATTACK_SWEEP, 2.0F, 0.6F);
        }
        if (t >= 20) {
            this.finish(15);
        }
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        boolean hurt = super.hurt(source, amount);
        if (hurt && !this.level().isClientSide && this.getMushrooms() > 0 && this.random.nextInt(4) == 0) {
            this.popMushroom();
        }
        return hurt;
    }

    /** A mushroom on its back explodes into a poison spore cloud. */
    private void popMushroom() {
        this.entityData.set(MUSHROOMS, this.getMushrooms() - 1);
        Vec3 at = this.position().add(0, this.getBbHeight() * 0.8, 0).subtract(BossFx.forward(this.yBodyRot).scale(0.8));
        this.level().explode(this, at.x, at.y, at.z, 1.5F, false, Level.ExplosionInteraction.NONE);
        AreaEffectCloud spores = new AreaEffectCloud(this.level(), this.getX(), this.getY(), this.getZ());
        spores.setOwner(this);
        spores.setParticle(ParticleTypes.SPORE_BLOSSOM_AIR);
        spores.setRadius(4.0F);
        spores.setDuration(100);
        spores.setRadiusPerTick(-0.02F);
        spores.addEffect(new MobEffectInstance(MobEffects.POISON, 100, 1));
        spores.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 120, 0));
        this.level().addFreshEntity(spores);
    }

    @Override
    public boolean doHurtTarget(net.minecraft.world.entity.Entity target) {
        boolean hit = super.doHurtTarget(target);
        if (hit && target instanceof LivingEntity living) {
            living.addEffect(new MobEffectInstance(MobEffects.POISON, 60, 0), this);
        }
        return hit;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("Mushrooms", this.getMushrooms());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("Mushrooms")) {
            this.entityData.set(MUSHROOMS, tag.getInt("Mushrooms"));
        }
    }

    @Override
    public ResourceKey<Structure> getHomeStructure() {
        return TFStructures.LABYRINTH;
    }

    @Override
    public Block getBossSpawner() {
        return TFBlocks.MINOSHROOM_BOSS_SPAWNER.get();
    }

    @Override
    public int getBossBarColor() {
        return 0xA02020;
    }

    @Nullable
    @Override
    protected ResourceLocation progressAdvancement() {
        return null;
    }

    @Override
    protected String progressCriterion() {
        return "";
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.COW_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.RAVAGER_HURT;
    }

    @Override
    public float getVoicePitch() {
        return 0.5F;
    }

    @Override
    protected float getSoundVolume() {
        return 2.0F;
    }
}
