package nadiendev.umc.mutants.bosses.twilight;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import javax.annotation.Nullable;
import nadiendev.umc.mutants.bosses.common.BossFx;
import nadiendev.umc.mutants.bosses.twilight.entity.NecroOrb;
import nadiendev.umc.mutants.replacement.MutantReplacement;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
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
import net.minecraft.world.entity.Entity;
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
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.phys.Vec3;
import twilightforest.init.TFBlocks;
import twilightforest.init.TFEntities;
import twilightforest.init.TFStructures;

/**
 * Mutant Lich, "The Archnecromancer": a floating lich with eight runic shields and two giant skeletal arms. While a
 * shield stands nothing hurts it; its soul orbs must be hit back into it to break them. Without shields it raises
 * lesser mutant zombies, lays soul traps on the floor and crushes with its arms.
 */
public class MutantLich extends MutantTFBoss {

    public static final int ORBS = 1, SUMMON = 2, TRAPS = 3, BLINK = 4, SLAM = 5;
    public static final int MAX_SHIELDS = 8;

    private static final EntityDataAccessor<Integer> SHIELDS = SynchedEntityData.defineId(MutantLich.class, EntityDataSerializers.INT);

    private record SoulTrap(Vec3 pos, int born) {
    }

    private final List<SoulTrap> traps = new ArrayList<>();
    private final List<Mob> minions = new ArrayList<>();
    private int attackCooldown = 40;

    public MutantLich(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.setNoGravity(true);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 360.0)
                .add(Attributes.ARMOR, 6.0)
                .add(Attributes.ATTACK_DAMAGE, 16.0)
                .add(Attributes.MOVEMENT_SPEED, 0.3)
                .add(Attributes.FOLLOW_RANGE, 48.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(SHIELDS, MAX_SHIELDS);
    }

    @Override
    protected void registerGoals() {
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, false));
    }

    public int getShields() {
        return this.entityData.get(SHIELDS);
    }

    /** Called by a soul orb sent back into the lich. */
    public void breakShield(@Nullable Entity by) {
        int shields = this.getShields();
        if (shields <= 0) {
            return;
        }
        this.entityData.set(SHIELDS, shields - 1);
        this.playSound(SoundEvents.GLASS_BREAK, 3.0F, 0.5F);
        BossFx.burst(this.level(), ParticleTypes.ENCHANTED_HIT, this.position().add(0, 2, 0), 40, 1.2, 0.4);
        if (shields - 1 == 0) {
            this.playSound(SoundEvents.WITHER_SPAWN, 2.0F, 1.4F);
            this.attackCooldown = 20;
        }
        if (by instanceof Player player) {
            this.setTarget(player);
        }
    }

    @Override
    public void aiStep() {
        if (!this.level().isClientSide && this.isAlive()) {
            this.hover();
        }
        super.aiStep();
        if (this.level().isClientSide && this.random.nextInt(2) == 0) {
            this.level().addParticle(ParticleTypes.SOUL_FIRE_FLAME, this.getRandomX(0.8), this.getY() + 0.2, this.getRandomZ(0.8), 0, -0.03, 0);
        }
    }

    /** Floats a little above the floor, keeping some distance from its target. */
    private void hover() {
        LivingEntity target = this.target();
        double ground = BossFx.groundY(this.level(), this.position(), 8);
        Vec3 motion = this.getDeltaMovement().scale(0.7);
        double wantY = ground + 1.2 + Mth.sin(this.tickCount * 0.05F) * 0.3;
        motion = motion.add(0, (wantY - this.getY()) * 0.08, 0);
        if (target != null && this.animation.isIdle()) {
            Vec3 flat = target.position().subtract(this.position()).multiply(1, 0, 1);
            double keep = this.getShields() > 0 ? 9.0 : 5.0;
            double dist = flat.length();
            if (dist > 0.1) {
                double push = dist > keep + 2 ? 0.05 : dist < keep - 2 ? -0.05 : 0.0;
                motion = motion.add(flat.normalize().scale(push));
            }
        }
        this.setDeltaMovement(motion);
        if (target != null) {
            this.getLookControl().setLookAt(target, 30, 30);
            float yaw = (float) (Mth.atan2(target.getZ() - this.getZ(), target.getX() - this.getX()) * Mth.RAD_TO_DEG) - 90.0F;
            this.setYRot(Mth.approachDegrees(this.getYRot(), yaw, 10.0F));
            this.yBodyRot = this.getYRot();
        }
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        LivingEntity target = this.target();
        this.tickTraps();
        this.minions.removeIf(minion -> !minion.isAlive());
        if (this.attackCooldown > 0) {
            this.attackCooldown--;
        }
        switch (this.animation.id()) {
            case ORBS -> this.tickOrbs(target);
            case SUMMON -> this.tickSummon();
            case TRAPS -> this.tickPlaceTraps();
            case BLINK -> this.tickBlink(target);
            case SLAM -> this.tickSlam();
            default -> this.chooseAttack(target);
        }
    }

    private void chooseAttack(@Nullable LivingEntity target) {
        if (target == null || this.attackCooldown > 0) {
            return;
        }
        double dist = this.distanceTo(target);
        if (this.getShields() > 0) {
            this.animation.play(dist < 4.0 || this.random.nextInt(5) == 0 ? BLINK : ORBS);
            return;
        }
        if (dist < 4.5) {
            this.animation.play(SLAM);
        } else {
            int roll = this.random.nextInt(4);
            this.animation.play(roll == 0 && this.minions.size() < 6 ? SUMMON : roll == 1 ? TRAPS : roll == 2 ? BLINK : ORBS);
        }
    }

    private void finish(int cooldown) {
        this.animation.stop();
        this.attackCooldown = cooldown;
    }

    private void tickOrbs(@Nullable LivingEntity target) {
        int t = this.animation.tick();
        if (target != null && (t == 10 || t == 22 || t == 34)) {
            Vec3 hand = this.position().add(BossFx.forward(this.yBodyRot + (t == 22 ? -60 : 60)).scale(1.6)).add(0, 3.0, 0);
            NecroOrb orb = new NecroOrb(TwilightBosses.NECRO_ORB.get(), this, target.getEyePosition().subtract(hand));
            orb.setPos(hand);
            this.level().addFreshEntity(orb);
            this.playSound(SoundEvents.EVOKER_CAST_SPELL, 2.0F, 0.6F);
        }
        if (t >= 44) {
            this.finish(this.getShields() > 0 ? 30 : 40);
        }
    }

    private void tickSummon() {
        int t = this.animation.tick();
        if (t == 20 && this.level() instanceof ServerLevel server) {
            for (int i = 0; i < 3 && this.minions.size() < 6; i++) {
                Mob zombie = TFEntities.LICH_MINION.get().create(server);
                if (zombie == null) {
                    continue;
                }
                Vec3 at = this.position().add(this.random.nextGaussian() * 3, 0, this.random.nextGaussian() * 3);
                zombie.moveTo(at.x, BossFx.groundY(server, at.add(0, 2, 0), 8), at.z, this.random.nextFloat() * 360, 0);
                MutantReplacement.markRolled(zombie);
                zombie.finalizeSpawn(server, server.getCurrentDifficultyAt(zombie.blockPosition()), MobSpawnType.MOB_SUMMONED, null);
                zombie.setCustomName(Component.translatable("entity.umc.lesser_mutant_zombie"));
                zombie.getAttribute(Attributes.MAX_HEALTH).setBaseValue(40.0);
                zombie.setHealth(40.0F);
                zombie.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 12000, 1));
                zombie.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 12000, 0));
                zombie.setTarget(this.getTarget());
                server.addFreshEntity(zombie);
                this.minions.add(zombie);
                server.sendParticles(ParticleTypes.SOUL, at.x, zombie.getY() + 1, at.z, 20, 0.4, 0.8, 0.4, 0.05);
            }
            this.playSound(SoundEvents.ZOMBIE_VILLAGER_CONVERTED, 2.0F, 0.5F);
        }
        if (t >= 40) {
            this.finish(40);
        }
    }

    private void tickPlaceTraps() {
        int t = this.animation.tick();
        if (t == 15) {
            for (Player player : this.level().getEntitiesOfClass(Player.class, this.getBoundingBox().inflate(24.0), p -> BossFx.canHit(this, p))) {
                this.traps.add(new SoulTrap(player.position(), this.tickCount));
                for (int i = 0; i < 3; i++) {
                    Vec3 near = player.position().add(this.random.nextGaussian() * 3, 0, this.random.nextGaussian() * 3);
                    this.traps.add(new SoulTrap(new Vec3(near.x, BossFx.groundY(this.level(), near.add(0, 2, 0), 6), near.z), this.tickCount));
                }
            }
            this.playSound(SoundEvents.SCULK_SHRIEKER_SHRIEK, 2.0F, 0.6F);
        }
        if (t >= 30) {
            this.finish(30);
        }
    }

    /** Soul traps arm for a second and a half, then root, wither and drain whoever stands on them for five seconds. */
    private void tickTraps() {
        if (!(this.level() instanceof ServerLevel server)) {
            return;
        }
        Iterator<SoulTrap> it = this.traps.iterator();
        while (it.hasNext()) {
            SoulTrap trap = it.next();
            int age = this.tickCount - trap.born();
            if (age > 130) {
                it.remove();
                continue;
            }
            boolean armed = age >= 30;
            if (age % 4 == 0) {
                for (int i = 0; i < 8; i++) {
                    double a = Math.PI * 2 * i / 8 + age * 0.05;
                    server.sendParticles(armed ? ParticleTypes.SOUL_FIRE_FLAME : ParticleTypes.SOUL,
                            trap.pos().x + Math.cos(a) * 1.3, trap.pos().y + 0.1, trap.pos().z + Math.sin(a) * 1.3, 1, 0, 0, 0, 0);
                }
            }
            if (armed && age % 10 == 0) {
                for (LivingEntity victim : BossFx.victims(this, trap.pos().add(0, 0.5, 0), 1.5)) {
                    if (victim.hurt(this.damageSources().indirectMagic(this, this), 3.0F)) {
                        victim.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 20, 6), this);
                        victim.addEffect(new MobEffectInstance(MobEffects.WITHER, 60, 0), this);
                        this.heal(2.0F);
                        BossFx.line(server, ParticleTypes.SOUL, victim.position().add(0, 1, 0), this.position().add(0, 2, 0), 0.6);
                    }
                }
            }
        }
    }

    private void tickBlink(@Nullable LivingEntity target) {
        int t = this.animation.tick();
        if (t == 10) {
            BossFx.burst(this.level(), ParticleTypes.SOUL, this.position().add(0, 1.5, 0), 30, 0.5, 0.05);
            Vec3 base = target != null ? target.position() : this.position();
            for (int i = 0; i < 10; i++) {
                double angle = this.random.nextDouble() * Math.PI * 2;
                double x = base.x + Math.cos(angle) * 9;
                double z = base.z + Math.sin(angle) * 9;
                double y = BossFx.groundY(this.level(), new Vec3(x, base.y + 4, z), 10) + 1.2;
                if (this.randomTeleport(x, y, z, false)) {
                    break;
                }
            }
            this.playSound(SoundEvents.ENDERMAN_TELEPORT, 2.0F, 0.5F);
        }
        if (t >= 20) {
            this.finish(20);
        }
    }

    private void tickSlam() {
        int t = this.animation.tick();
        if (t == 14) {
            Vec3 at = this.position().add(BossFx.forward(this.yBodyRot).scale(2.5));
            BossFx.shockwave(this, at, 4.5, 16.0F, 1.2, new MobEffectInstance(MobEffects.WITHER, 60, 1), this.damageSources().mobAttack(this));
            this.playSound(SoundEvents.SKELETON_HURT, 3.0F, 0.4F);
        }
        if (t >= 25) {
            this.finish(15);
        }
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (this.getShields() > 0 && !source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            if (source.getEntity() instanceof Player && this.tickCount % 4 == 0) {
                this.playSound(SoundEvents.SHIELD_BLOCK, 2.0F, 0.6F);
                BossFx.burst(this.level(), ParticleTypes.ENCHANTED_HIT, this.position().add(0, 2, 0), 8, 1.0, 0.2);
            }
            return false;
        }
        return super.hurt(source, amount);
    }

    @Override
    public void die(DamageSource source) {
        super.die(source);
        for (Mob minion : this.minions) {
            minion.kill();
        }
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("Shields", this.getShields());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("Shields")) {
            this.entityData.set(SHIELDS, tag.getInt("Shields"));
        }
    }

    @Override
    public ResourceKey<Structure> getHomeStructure() {
        return TFStructures.LICH_TOWER;
    }

    @Override
    public Block getBossSpawner() {
        return TFBlocks.LICH_BOSS_SPAWNER.get();
    }

    @Override
    public int getBossBarColor() {
        return 0x6A0DAD;
    }

    @Override
    protected ResourceLocation progressAdvancement() {
        return tf("progress_lich");
    }

    @Override
    protected String progressCriterion() {
        return "kill_lich";
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.SKELETON_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.WITHER_SKELETON_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.WITHER_DEATH;
    }

    @Override
    public float getVoicePitch() {
        return 0.5F;
    }

    @Override
    protected void checkFallDamage(double y, boolean onGround, net.minecraft.world.level.block.state.BlockState state, BlockPos pos) {
    }
}
