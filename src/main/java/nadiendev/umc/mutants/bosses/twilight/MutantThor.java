package nadiendev.umc.mutants.bosses.twilight;

import java.util.ArrayList;
import java.util.List;
import javax.annotation.Nullable;
import nadiendev.umc.mutants.bosses.common.BossFx;
import nadiendev.umc.mutants.bosses.twilight.entity.ThrownMjolnir;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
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
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.Difficulty;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.MaceItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.phys.Vec3;
import twilightforest.init.TFBlocks;
import twilightforest.init.TFStructures;

/**
 * Mutant Thor, "Lord of the Storm", the final boss of the Final Castle. Phase 1 (100-65%): throws Mjölnir through the
 * pillars and leaps with electric shockwaves. Phase 2 (65-30%): a magnetic field turns projectiles back, rune-marked
 * lightning paralyzes, and it teleports behind its target in a lightning bolt. Phase 3 (30-0%): it blows the roof off,
 * calls a storm with electric tornadoes and charges a four-second final blow that only a heavy weapon can interrupt.
 */
public class MutantThor extends MutantTFBoss {

    public static final int THROW = 1, LEAP = 2, SMASH = 3, RUNES = 4, BLINK = 5, FINAL_BLOW = 6, STUNNED = 7, ROAR = 8;
    public static final int FINAL_BLOW_CHARGE = 80;

    private static final EntityDataAccessor<Boolean> HAMMER_OUT = SynchedEntityData.defineId(MutantThor.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> PHASE = SynchedEntityData.defineId(MutantThor.class, EntityDataSerializers.INT);

    private final List<Vec3> runes = new ArrayList<>();
    private final List<Vec3> tornadoes = new ArrayList<>();
    private int attackCooldown = 40;
    private int finalBlowCooldown = 100;
    private int hammerTimeout;
    private boolean roofDestroyed;
    @Nullable
    private BoundingBox arena;
    private long castleKey;

    public MutantThor(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.xpReward = 1000;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 1000.0)
                .add(Attributes.ARMOR, 16.0)
                .add(Attributes.ARMOR_TOUGHNESS, 6.0)
                .add(Attributes.ATTACK_DAMAGE, 20.0)
                .add(Attributes.MOVEMENT_SPEED, 0.32)
                .add(Attributes.FOLLOW_RANGE, 64.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0)
                .add(Attributes.STEP_HEIGHT, 1.5);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(HAMMER_OUT, false);
        builder.define(PHASE, 1);
    }

    @Override
    protected void registerGoals() {
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, false));
    }

    /** Sets the throne room this Thor guards (its roof is what phase 3 destroys) and the castle it belongs to. */
    public void setArena(BoundingBox arena, long castleKey) {
        this.arena = arena;
        this.castleKey = castleKey;
        this.setRestrictionPoint(GlobalPos.of(this.level().dimension(), arena.getCenter()));
    }

    public boolean isHammerOut() {
        return this.entityData.get(HAMMER_OUT);
    }

    public int getPhase() {
        return this.entityData.get(PHASE);
    }

    /** The thrown Mjölnir came back. */
    public void catchHammer() {
        this.entityData.set(HAMMER_OUT, false);
        this.playSound(SoundEvents.ANVIL_PLACE, 1.5F, 0.6F);
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        this.updatePhase();
        if (this.isHammerOut() && ++this.hammerTimeout > 120) {
            this.catchHammer();
        }
        if (this.getPhase() >= 2) {
            this.magneticField();
        }
        if (this.getPhase() >= 3) {
            this.tickTornadoes();
        }
        this.tickRunes();
        LivingEntity target = this.target();
        if (this.attackCooldown > 0) {
            this.attackCooldown--;
        }
        if (this.finalBlowCooldown > 0) {
            this.finalBlowCooldown--;
        }
        if (target != null && this.animation.isIdle()) {
            this.getLookControl().setLookAt(target, 30, 30);
        }
        switch (this.animation.id()) {
            case THROW -> this.tickThrow(target);
            case LEAP -> this.tickLeap(target);
            case SMASH -> this.tickSmash(target);
            case RUNES -> this.tickRuneCast(target);
            case BLINK -> this.tickBlink(target);
            case FINAL_BLOW -> this.tickFinalBlow();
            case STUNNED -> {
                if (this.animation.tick() >= 60) {
                    this.finish(10);
                }
            }
            case ROAR -> {
                if (this.animation.tick() >= 40) {
                    this.finish(10);
                }
            }
            default -> this.chooseAttack(target);
        }
    }

    private void updatePhase() {
        float hp = this.getHealth() / this.getMaxHealth();
        int phase = hp > 0.65F ? 1 : hp > 0.30F ? 2 : 3;
        if (phase > this.getPhase()) {
            this.entityData.set(PHASE, phase);
            this.animation.play(ROAR);
            this.playSound(SoundEvents.LIGHTNING_BOLT_THUNDER, 6.0F, 0.6F);
            if (phase == 3) {
                this.startStorm();
            }
        }
    }

    /** Phase 3: blows the roof of the throne room away and calls a storm with three electric tornadoes. */
    private void startStorm() {
        if (!(this.level() instanceof ServerLevel server)) {
            return;
        }
        if (!this.roofDestroyed) {
            this.roofDestroyed = true;
            BoundingBox box = this.arena != null ? this.arena
                    : BoundingBox.fromCorners(this.blockPosition().offset(-10, 0, -10), this.blockPosition().offset(10, 14, 10));
            int roofFrom = Math.max(box.minY(), this.blockPosition().getY() + 6);
            for (BlockPos pos : BlockPos.betweenClosed(box.minX(), roofFrom, box.minZ(), box.maxX(), box.maxY() + 2, box.maxZ())) {
                BlockState state = server.getBlockState(pos);
                if (!state.isAir() && server.random.nextInt(3) != 0) {
                    server.destroyBlock(pos, false);
                } else if (!state.isAir()) {
                    server.removeBlock(pos, false);
                }
            }
            server.sendParticles(ParticleTypes.EXPLOSION_EMITTER, this.getX(), this.getY() + 10, this.getZ(), 4, 6, 1, 6, 0);
        }
        server.setWeatherParameters(0, 12000, true, true);
        for (int i = 0; i < 3; i++) {
            double angle = Math.PI * 2 * i / 3;
            this.tornadoes.add(this.position().add(Math.cos(angle) * 8, 0, Math.sin(angle) * 8));
        }
    }

    /** Arrows and other projectiles flying at Thor are turned back. */
    private void magneticField() {
        for (Projectile projectile : this.level().getEntitiesOfClass(Projectile.class, this.getBoundingBox().inflate(6.0),
                p -> !(p instanceof ThrownMjolnir) && p.getOwner() != this)) {
            Vec3 motion = projectile.getDeltaMovement();
            Vec3 toMe = this.position().add(0, 2, 0).subtract(projectile.position());
            if (motion.dot(toMe) > 0) {
                projectile.setDeltaMovement(motion.scale(-1.0));
                projectile.setOwner(this);
                projectile.hurtMarked = true;
                BossFx.burst(this.level(), ParticleTypes.ELECTRIC_SPARK, projectile.position(), 8, 0.2, 0.1);
            }
        }
    }

    private void tickTornadoes() {
        if (!(this.level() instanceof ServerLevel server)) {
            return;
        }
        for (int i = 0; i < this.tornadoes.size(); i++) {
            Vec3 pos = this.tornadoes.get(i);
            Player near = server.getNearestPlayer(pos.x, pos.y, pos.z, 32, p -> BossFx.canHit(this, (LivingEntity) p));
            if (near != null) {
                Vec3 dir = near.position().subtract(pos).multiply(1, 0, 1);
                if (dir.lengthSqr() > 0.01) {
                    pos = pos.add(dir.normalize().scale(0.11));
                }
            }
            pos = new Vec3(pos.x, BossFx.groundY(server, pos.add(0, 4, 0), 12), pos.z);
            this.tornadoes.set(i, pos);
            if (this.tickCount % 2 == 0) {
                for (int h = 0; h < 8; h++) {
                    double a = this.tickCount * 0.4 + h;
                    double r = 0.4 + h * 0.18;
                    server.sendParticles(h % 2 == 0 ? ParticleTypes.CLOUD : ParticleTypes.ELECTRIC_SPARK,
                            pos.x + Math.cos(a) * r, pos.y + h, pos.z + Math.sin(a) * r, 1, 0, 0, 0, 0);
                }
            }
            for (LivingEntity victim : BossFx.victims(this, pos.add(0, 1, 0), 2.5)) {
                Vec3 swirl = victim.position().subtract(pos);
                victim.setDeltaMovement(-swirl.z * 0.2, 0.45, swirl.x * 0.2);
                victim.hurtMarked = true;
                if (this.tickCount % 10 == 0) {
                    victim.hurt(this.damageSources().lightningBolt(), 3.0F);
                }
            }
            if (this.random.nextInt(60) == 0) {
                BossFx.lightning(server, pos, true, null);
            }
        }
    }

    private void tickRunes() {
        if (this.runes.isEmpty() || !(this.level() instanceof ServerLevel server)) {
            return;
        }
        for (Vec3 rune : this.runes) {
            for (int i = 0; i < 6; i++) {
                double a = this.tickCount * 0.2 + i * Math.PI / 3;
                server.sendParticles(ParticleTypes.ENCHANT, rune.x + Math.cos(a) * 1.8, rune.y + 0.2, rune.z + Math.sin(a) * 1.8, 1, 0, 0, 0, 0);
            }
            server.sendParticles(ParticleTypes.ELECTRIC_SPARK, rune.x, rune.y + 0.2, rune.z, 2, 0.6, 0, 0.6, 0);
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
        int phase = this.getPhase();
        if (phase == 3 && this.finalBlowCooldown <= 0 && dist < 14) {
            this.animation.play(FINAL_BLOW);
            this.playSound(SoundEvents.BEACON_POWER_SELECT, 4.0F, 0.5F);
            return;
        }
        if (dist < 4.5) {
            this.animation.play(SMASH);
            return;
        }
        int roll = this.random.nextInt(phase >= 2 ? 4 : 2);
        if (roll == 0 && !this.isHammerOut()) {
            this.animation.play(THROW);
        } else if (roll == 1 || roll == 0) {
            this.animation.play(LEAP);
        } else if (roll == 2) {
            this.animation.play(RUNES);
        } else {
            this.animation.play(BLINK);
        }
    }

    private void finish(int cooldown) {
        this.animation.stop();
        this.attackCooldown = cooldown;
    }

    private void tickThrow(@Nullable LivingEntity target) {
        int t = this.animation.tick();
        if (t == 14 && target != null && !this.isHammerOut()) {
            this.entityData.set(HAMMER_OUT, true);
            this.hammerTimeout = 0;
            ThrownMjolnir.shoot(this, new ItemStack(TwilightBosses.MUTANT_MJOLNIR.get()), target.getEyePosition().subtract(this.getEyePosition()),
                    26.0, 16.0F, false);
            this.playSound(SoundEvents.TRIDENT_THROW.value(), 3.0F, 0.5F);
        }
        if (t >= 24) {
            this.finish(30);
        }
    }

    private void tickLeap(@Nullable LivingEntity target) {
        int t = this.animation.tick();
        if (t == 10) {
            Vec3 to = target != null ? target.position().subtract(this.position()) : Vec3.ZERO;
            this.setDeltaMovement(to.x * 0.12, 1.3, to.z * 0.12);
            this.hasImpulse = true;
            this.playSound(SoundEvents.ELYTRA_FLYING, 2.0F, 0.6F);
        }
        if (t > 16 && this.onGround()) {
            BossFx.shockwave(this, this.position(), 7.0, 16.0F, 1.4,
                    this.getPhase() >= 2 ? new MobEffectInstance(TwilightBosses.PARALYSIS, 40, 0) : null, this.damageSources().lightningBolt());
            if (this.level() instanceof ServerLevel server) {
                for (int i = 0; i < 4; i++) {
                    double a = Math.PI / 2 * i;
                    BossFx.lightning(server, this.position().add(Math.cos(a) * 4, 0, Math.sin(a) * 4), true, null);
                }
            }
            this.playSound(SoundEvents.GENERIC_EXPLODE.value(), 3.0F, 0.6F);
            this.finish(30);
        } else if (t > 60) {
            this.finish(20);
        }
    }

    private void tickSmash(@Nullable LivingEntity target) {
        int t = this.animation.tick();
        if (t == 12) {
            Vec3 at = this.position().add(BossFx.forward(this.yBodyRot).scale(2.0));
            for (LivingEntity victim : BossFx.victims(this, at.add(0, 1, 0), 3.0)) {
                this.doHurtTarget(victim);
            }
            BossFx.groundRing(this.level(), at, 2.5);
            this.playSound(SoundEvents.ANVIL_LAND, 2.0F, 0.5F);
        }
        if (t >= 22) {
            this.finish(15);
        }
    }

    private void tickRuneCast(@Nullable LivingEntity target) {
        int t = this.animation.tick();
        if (t == 5 && target != null) {
            this.runes.clear();
            this.runes.add(target.position());
            for (int i = 0; i < 2; i++) {
                Vec3 near = target.position().add(this.random.nextGaussian() * 4, 0, this.random.nextGaussian() * 4);
                this.runes.add(new Vec3(near.x, BossFx.groundY(this.level(), near.add(0, 3, 0), 8), near.z));
            }
            this.playSound(SoundEvents.ENCHANTMENT_TABLE_USE, 3.0F, 0.5F);
        }
        if (t == 35 && this.level() instanceof ServerLevel server) {
            for (Vec3 rune : this.runes) {
                BossFx.lightning(server, rune, true, null);
                for (LivingEntity victim : BossFx.victims(this, rune.add(0, 0.5, 0), 2.5)) {
                    if (victim.hurt(this.damageSources().lightningBolt(), 14.0F)) {
                        victim.addEffect(new MobEffectInstance(TwilightBosses.PARALYSIS, 60, 0), this);
                    }
                }
            }
            this.runes.clear();
        }
        if (t >= 45) {
            this.finish(30);
        }
    }

    private void tickBlink(@Nullable LivingEntity target) {
        int t = this.animation.tick();
        if (t == 8 && target != null && this.level() instanceof ServerLevel server) {
            BossFx.lightning(server, this.position(), true, null);
            Vec3 behind = target.position().subtract(target.getLookAngle().multiply(1, 0, 1).normalize().scale(2.5));
            this.teleportTo(behind.x, BossFx.groundY(server, behind.add(0, 2, 0), 6), behind.z);
            BossFx.lightning(server, this.position(), true, null);
            this.lookAt(target, 360, 360);
            this.yBodyRot = this.getYRot();
        }
        if (t == 13 && target != null && this.distanceTo(target) < 5.0) {
            this.doHurtTarget(target);
            target.addEffect(new MobEffectInstance(TwilightBosses.PARALYSIS, 30, 0), this);
        }
        if (t >= 20) {
            this.finish(25);
        }
    }

    private void tickFinalBlow() {
        int t = this.animation.tick();
        this.getNavigation().stop();
        if (t % 5 == 0) {
            BossFx.burst(this.level(), ParticleTypes.ELECTRIC_SPARK, this.position().add(0, 3, 0), 20 + t / 2, 1.5, 0.3);
            this.playSound(SoundEvents.BEACON_AMBIENT, 4.0F, 0.5F + t / 160.0F);
        }
        if (t >= FINAL_BLOW_CHARGE) {
            if (this.level() instanceof ServerLevel server) {
                for (int i = 0; i < 8; i++) {
                    double a = Math.PI / 4 * i;
                    BossFx.lightning(server, this.position().add(Math.cos(a) * 7, 0, Math.sin(a) * 7), true, null);
                }
                server.sendParticles(ParticleTypes.EXPLOSION_EMITTER, this.getX(), this.getY() + 1, this.getZ(), 3, 3, 0.5, 3, 0);
            }
            for (LivingEntity victim : BossFx.victims(this, this.position(), 14.0)) {
                victim.hurt(this.damageSources().indirectMagic(this, this), 40.0F);
                Vec3 push = victim.position().subtract(this.position()).normalize().scale(2.0);
                victim.push(push.x, 1.0, push.z);
            }
            this.playSound(SoundEvents.LIGHTNING_BOLT_THUNDER, 8.0F, 0.5F);
            this.finalBlowCooldown = 300;
            this.finish(40);
        }
    }

    /** A heavy weapon (axe, mace, or anything that hits for 10 or more) interrupts the final blow. */
    private static boolean isHeavy(ItemStack stack, float damage) {
        return stack.getItem() instanceof AxeItem || stack.getItem() instanceof MaceItem || damage >= 10.0F;
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (source.is(DamageTypeTags.IS_LIGHTNING) || source.getEntity() == this) {
            return false;
        }
        if (this.animation.is(FINAL_BLOW) && source.getEntity() instanceof Player player && source.getDirectEntity() == player
                && isHeavy(player.getMainHandItem(), amount)) {
            this.animation.play(STUNNED);
            this.finalBlowCooldown = 400;
            this.playSound(SoundEvents.ANVIL_LAND, 3.0F, 0.4F);
            BossFx.burst(this.level(), ParticleTypes.CRIT, this.position().add(0, 3, 0), 40, 1.0, 0.4);
        }
        if (this.animation.is(STUNNED)) {
            amount *= 2.0F;
        }
        return super.hurt(source, amount);
    }

    @Override
    public void checkDespawn() {
        if (this.level().getDifficulty() == Difficulty.PEACEFUL && this.shouldDespawnInPeaceful()) {
            if (this.level() instanceof ServerLevel server) {
                ThorArena.forget(server, this.castleKey);
            }
            this.discard();
            return;
        }
        this.noActionTime = 0;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("Phase", this.getPhase());
        tag.putBoolean("RoofDestroyed", this.roofDestroyed);
        tag.putLong("Castle", this.castleKey);
        if (this.arena != null) {
            tag.putIntArray("Arena", new int[]{this.arena.minX(), this.arena.minY(), this.arena.minZ(), this.arena.maxX(), this.arena.maxY(), this.arena.maxZ()});
        }
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.entityData.set(PHASE, Math.max(1, tag.getInt("Phase")));
        this.roofDestroyed = tag.getBoolean("RoofDestroyed");
        this.castleKey = tag.getLong("Castle");
        int[] box = tag.getIntArray("Arena");
        if (box.length == 6) {
            this.arena = new BoundingBox(box[0], box[1], box[2], box[3], box[4], box[5]);
        }
        if (this.getPhase() >= 3) {
            for (int i = 0; i < 3; i++) {
                double angle = Math.PI * 2 * i / 3;
                this.tornadoes.add(this.position().add(Math.cos(angle) * 8, 0, Math.sin(angle) * 8));
            }
        }
    }

    @Override
    public ResourceKey<Structure> getHomeStructure() {
        return TFStructures.FINAL_CASTLE;
    }

    @Override
    public Block getBossSpawner() {
        return TFBlocks.FINAL_BOSS_BOSS_SPAWNER.get();
    }

    @Override
    public int getBossBarColor() {
        return 0x3FA9F5;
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
    public boolean doHurtTarget(Entity target) {
        boolean hit = super.doHurtTarget(target);
        if (hit && this.level() instanceof ServerLevel server && this.getPhase() >= 2) {
            BossFx.burst(server, ParticleTypes.ELECTRIC_SPARK, target.position().add(0, 1, 0), 20, 0.5, 0.2);
        }
        return hit;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.IRON_GOLEM_STEP;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.IRON_GOLEM_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.LIGHTNING_BOLT_THUNDER;
    }

    @Override
    public float getVoicePitch() {
        return 0.5F;
    }

    @Override
    protected void checkFallDamage(double y, boolean onGround, BlockState state, BlockPos pos) {
    }
}
