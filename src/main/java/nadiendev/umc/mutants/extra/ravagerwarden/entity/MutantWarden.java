package nadiendev.umc.mutants.extra.ravagerwarden.entity;

import javax.annotation.Nullable;
import nadiendev.umc.mutants.creatures.entity.MutantCombat;
import nadiendev.umc.mutants.replacement.MutantReplacement;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.BossEvent;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffectUtil;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.behavior.warden.SonicBoom;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.warden.Warden;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Mutant Warden: a warden half again as big, with a boss bar. It keeps everything the warden does (blind, it hunts by
 * vibrations and smell, gets angry, roars, sniffs, and is invulnerable while it digs out of the ground), always emerges
 * when it spawns, never digs back, and fights harder:
 * <ul>
 * <li><b>Resonant sonic boom</b> (replaces the vanilla one, 5 to 26 blocks): pierces every creature along a 28-block line
 * through walls, 22 damage that ignores armor, and grows sculk where it lands.</li>
 * <li><b>Sculk slam</b> (foes within 6 blocks): beats the ground, 60% of its attack to everything within 7 blocks,
 * launching it and spreading a wide sculk patch.</li>
 * <li>Its blows slow (Slowness II) and grow sculk under the victim.</li>
 * <li><b>Darkness aura</b>: Darkness for every player within 32 blocks, and Mining Fatigue within 16 (no tunnelling
 * away from it).</li>
 * </ul>
 */
public class MutantWarden extends Warden {

    public static final byte NONE = 0, SLAM = 1, BOOM = 2;
    public static final int SLAM_TICKS = 36, SLAM_HIT = 20, BOOM_TICKS = 44, BOOM_HIT = 34;
    public static final float BOOM_DAMAGE = 22.0F;
    private static final double BOOM_RANGE = 28.0;

    private static final EntityDataAccessor<Byte> SPECIAL = SynchedEntityData.defineId(MutantWarden.class, EntityDataSerializers.BYTE);
    private static final ResourceLocation CASTING = ResourceLocation.fromNamespaceAndPath("umc", "mutant_warden_casting");

    private final ServerBossEvent bossEvent = new ServerBossEvent(this.getDisplayName(), BossEvent.BossBarColor.BLUE,
            BossEvent.BossBarOverlay.NOTCHED_10);
    private int specialTick;
    private int slamCooldown = 100;
    private int boomCooldown = 80;
    @Nullable
    private Vec3 boomTarget;

    public MutantWarden(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.xpReward = 200;
        this.setPersistenceRequired();
        MutantReplacement.markRolled(this);
    }

    public static AttributeSupplier.Builder createMutantAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 750.0)
                .add(Attributes.MOVEMENT_SPEED, 0.32)
                .add(Attributes.ARMOR, 6.0)
                .add(Attributes.ARMOR_TOUGHNESS, 4.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0)
                .add(Attributes.ATTACK_KNOCKBACK, 1.8)
                .add(Attributes.ATTACK_DAMAGE, 36.0)
                .add(Attributes.FOLLOW_RANGE, 32.0)
                .add(Attributes.STEP_HEIGHT, 1.5);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(SPECIAL, NONE);
    }

    public byte getSpecial() {
        return this.entityData.get(SPECIAL);
    }

    public int getSpecialTick() {
        return this.specialTick;
    }

    private void setSpecial(byte special) {
        this.entityData.set(SPECIAL, special);
        this.specialTick = 0;
        AttributeInstance speed = this.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speed != null) {
            speed.removeModifier(CASTING);
            if (special != NONE) {
                // Stands still while it casts (the brain keeps walking otherwise).
                speed.addTransientModifier(new AttributeModifier(CASTING, -1.0, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
            }
        }
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (SPECIAL.equals(key)) {
            this.specialTick = 0;
        }
    }

    /** Always digs out of the ground, whatever spawned it (the shrieker, the 1% replacement, an egg or a command). */
    @Nullable
    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, MobSpawnType spawnType,
            @Nullable SpawnGroupData data) {
        return super.finalizeSpawn(level, difficulty, MobSpawnType.TRIGGERED, data);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.getSpecial() != NONE) {
            this.specialTick++;
        }
        if (this.level().isClientSide && this.getSpecial() == BOOM && this.specialTick < BOOM_HIT && this.random.nextInt(2) == 0) {
            this.level().addParticle(ParticleTypes.SCULK_SOUL, this.getRandomX(0.8), this.getY(0.75), this.getRandomZ(0.8), 0.0, 0.05, 0.0);
        }
    }

    @Override
    protected void customServerAiStep() {
        // The vanilla sonic boom never starts: the mutant fires its own.
        SonicBoom.setCooldown(this, 20);
        super.customServerAiStep();
        this.bossEvent.setProgress(this.getHealth() / this.getMaxHealth());
        ServerLevel level = (ServerLevel) this.level();
        if ((this.tickCount + this.getId()) % 100 == 0) {
            applyDarknessAround(level, this.position(), this, 32);
            MobEffectUtil.addEffectToPlayersAround(level, this, this.position(), 16.0,
                    new MobEffectInstance(MobEffects.DIG_SLOWDOWN, 140, 0, false, false), 100);
        }
        if (this.slamCooldown > 0) {
            this.slamCooldown--;
        }
        if (this.boomCooldown > 0) {
            this.boomCooldown--;
        }
        byte special = this.getSpecial();
        if (special != NONE) {
            this.tickSpecial(level, special, this.specialTick);
            return;
        }
        LivingEntity target = this.getTarget();
        if (target == null || !target.isAlive() || this.hasPose(Pose.EMERGING) || this.hasPose(Pose.DIGGING) || this.hasPose(Pose.ROARING)) {
            return;
        }
        double distance = this.distanceTo(target);
        if (this.slamCooldown == 0 && distance < 6.0 && this.onGround()) {
            this.setSpecial(SLAM);
            this.slamCooldown = 240;
            this.playSound(SoundEvents.WARDEN_ROAR, 3.0F, 0.6F);
        } else if (this.boomCooldown == 0 && distance > 5.0 && distance < 26.0) {
            this.setSpecial(BOOM);
            this.boomCooldown = 140;
            this.level().broadcastEntityEvent(this, (byte) 62);
            this.playSound(SoundEvents.WARDEN_SONIC_CHARGE, 4.0F, 0.7F);
        }
    }

    private void tickSpecial(ServerLevel level, byte special, int tick) {
        LivingEntity target = this.getTarget();
        if (target != null) {
            this.getLookControl().setLookAt(target, 30.0F, 30.0F);
        }
        if (special == SLAM) {
            if (tick == SLAM_HIT) {
                this.slam(level);
            }
            if (tick >= SLAM_TICKS) {
                this.setSpecial(NONE);
            }
        } else if (special == BOOM) {
            if (target != null && tick < BOOM_HIT - 4) {
                this.boomTarget = target.getEyePosition();
            }
            if (tick == BOOM_HIT && this.boomTarget != null) {
                this.resonantBoom(level, this.boomTarget);
            }
            if (tick >= BOOM_TICKS) {
                this.setSpecial(NONE);
                this.boomTarget = null;
            }
        }
    }

    /** The piercing sonic boom: every creature along the line (walls do not stop it). */
    private void resonantBoom(ServerLevel level, Vec3 aim) {
        Vec3 from = this.position().add(0.0, this.getBbHeight() * 0.62, 0.0);
        Vec3 dir = aim.subtract(from);
        if (dir.lengthSqr() < 1.0E-4) {
            return;
        }
        dir = dir.normalize();
        Vec3 to = from.add(dir.scale(BOOM_RANGE));
        for (int i = 1; i <= (int) BOOM_RANGE; i++) {
            Vec3 at = from.add(dir.scale(i));
            level.sendParticles(ParticleTypes.SONIC_BOOM, at.x, at.y, at.z, 1, 0.0, 0.0, 0.0, 0.0);
        }
        this.playSound(SoundEvents.WARDEN_SONIC_BOOM, 4.0F, 0.7F);
        AABB area = new AABB(from, to).inflate(1.5);
        for (LivingEntity living : level.getEntitiesOfClass(LivingEntity.class, area, e -> MutantCombat.canHarm(this, e) && this.canTargetEntity(e))) {
            if (living.getBoundingBox().inflate(0.75).clip(from, to).isEmpty()) {
                continue;
            }
            if (living.hurt(level.damageSources().sonicBoom(this), BOOM_DAMAGE)) {
                double resist = 1.0 - living.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE);
                living.push(dir.x * 2.5 * resist, 0.5 * resist, dir.z * 2.5 * resist);
                living.hurtMarked = true;
                MutantCombat.sync(living);
                SculkGrowth.spread(level, this, living.blockPosition(), 2, 6);
            }
        }
    }

    private void slam(ServerLevel level) {
        this.playSound(SoundEvents.WARDEN_ATTACK_IMPACT, 4.0F, 0.5F);
        this.playSound(SoundEvents.GENERIC_EXPLODE.value(), 1.5F, 0.6F);
        float damage = (float) this.getAttributeValue(Attributes.ATTACK_DAMAGE) * 0.6F;
        Vec3 center = this.position();
        for (LivingEntity living : MutantCombat.around(this, center, 7.0)) {
            if (living.hurt(this.damageSources().mobAttack(this), damage)) {
                MutantCombat.knock(living, center, 1.0, 0.9);
                living.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 140, 0), this);
            }
        }
        level.sendParticles(ParticleTypes.SCULK_SOUL, center.x, center.y + 0.3, center.z, 40, 3.0, 0.3, 3.0, 0.05);
        level.sendParticles(ParticleTypes.SONIC_BOOM, center.x, center.y + 0.5, center.z, 1, 0.0, 0.0, 0.0, 0.0);
        SculkGrowth.spread(level, this, this.blockPosition(), 5, 26);
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        boolean hit = super.doHurtTarget(target);
        if (hit && target instanceof LivingEntity living && this.level() instanceof ServerLevel level) {
            living.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 1), this);
            SculkGrowth.spread(level, this, living.blockPosition(), 2, 5);
        }
        return hit;
    }

    @Override
    public boolean canTargetEntity(@Nullable Entity entity) {
        return !(entity instanceof Warden) && super.canTargetEntity(entity);
    }

    @Override
    public void die(DamageSource source) {
        super.die(source);
        if (this.level() instanceof ServerLevel level) {
            SculkGrowth.spread(level, this, this.blockPosition(), 6, 40);
        }
    }

    @Override
    public float getVoicePitch() {
        return super.getVoicePitch() * 0.75F;
    }

    @Override
    public AABB getBoundingBoxForCulling() {
        // The arms and tendrils reach out of the hitbox.
        return this.getBoundingBox().inflate(1.5, 0.5, 1.5);
    }

    // ------------------------------------------------------------------------------------------------------- boss bar

    @Override
    public void startSeenByPlayer(ServerPlayer player) {
        super.startSeenByPlayer(player);
        this.bossEvent.addPlayer(player);
    }

    @Override
    public void stopSeenByPlayer(ServerPlayer player) {
        super.stopSeenByPlayer(player);
        this.bossEvent.removePlayer(player);
    }

    @Override
    public void setCustomName(@Nullable Component name) {
        super.setCustomName(name);
        this.bossEvent.setName(this.getDisplayName());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.bossEvent.setName(this.getDisplayName());
    }
}
