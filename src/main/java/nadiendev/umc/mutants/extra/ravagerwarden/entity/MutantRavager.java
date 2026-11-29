package nadiendev.umc.mutants.extra.ravagerwarden.entity;

import fuzs.mutantmonsters.world.level.SeismicWave;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import javax.annotation.Nullable;
import nadiendev.umc.mutants.creatures.entity.MutantCombat;
import nadiendev.umc.mutants.replacement.MutantReplacement;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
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
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.Ravager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.event.EventHooks;

/**
 * Mutant Ravager: a ravager twice the size, with a boss bar. On top of the vanilla bite (and the vanilla stun when a
 * shield blocks it) it has three attacks of its own:
 * <ul>
 * <li><b>Charge</b> (from 7 to 26 blocks away): scrapes the ground, then rams forward 16 blocks, trampling leaves, crops,
 * plants and glass (mob griefing), goring and launching what it meets. Hitting a wall stuns it for 2 s.</li>
 * <li><b>War roar</b> (close foes, and once when it drops under half health): knocks everything within 9 blocks back,
 * stuns it (Slowness IV, Weakness) and knocks shields out of players' hands.</li>
 * <li><b>Stomp</b> (crowded or close): rears up on its hind legs and slams down, with a ring of seismic waves.</li>
 * </ul>
 * It extends the vanilla ravager, so raids count it as one of theirs and illagers ride it.
 */
public class MutantRavager extends Ravager {

    public static final byte NONE = 0, CHARGE = 1, ROAR = 2, STOMP = 3;
    public static final int CHARGE_TICKS = 50, ROAR_TICKS = 40, STOMP_TICKS = 34;
    /** Ticks of the charge spent scraping the ground before running. */
    public static final int CHARGE_WINDUP = 16;
    public static final int ROAR_HIT = 14, STOMP_HIT = 18;

    private static final EntityDataAccessor<Byte> SPECIAL = SynchedEntityData.defineId(MutantRavager.class, EntityDataSerializers.BYTE);
    private static final ResourceLocation MUTANT_SPEED = ResourceLocation.fromNamespaceAndPath("umc", "mutant_ravager_speed");

    private final ServerBossEvent bossEvent = new ServerBossEvent(this.getDisplayName(), BossEvent.BossBarColor.RED,
            BossEvent.BossBarOverlay.NOTCHED_10);
    private final List<SeismicWave> waves = new ArrayList<>();
    private final Set<Integer> chargeHits = new HashSet<>();
    private Vec3 chargeDirection = Vec3.ZERO;
    /** Ticks into the current special attack, on both sides (the client restarts it when the synced attack changes). */
    private int specialTick;
    private int specialCooldown = 60;
    private boolean halfHealthRoar;

    public MutantRavager(EntityType<? extends MutantRavager> type, Level level) {
        super(type, level);
        this.xpReward = 120;
        MutantReplacement.markRolled(this);
        AttributeInstance speed = this.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speed != null) {
            // The vanilla ravager keeps resetting its base speed, so the mutant is faster through a modifier.
            speed.addOrReplacePermanentModifier(new AttributeModifier(MUTANT_SPEED, 0.15, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
        }
    }

    public static AttributeSupplier.Builder createMutantAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 320.0)
                .add(Attributes.MOVEMENT_SPEED, 0.3)
                .add(Attributes.ARMOR, 10.0)
                .add(Attributes.ARMOR_TOUGHNESS, 4.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0)
                .add(Attributes.ATTACK_DAMAGE, 18.0)
                .add(Attributes.ATTACK_KNOCKBACK, 2.0)
                .add(Attributes.FOLLOW_RANGE, 40.0)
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
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (SPECIAL.equals(key)) {
            this.specialTick = 0;
        }
    }

    @Override
    protected boolean isImmobile() {
        return super.isImmobile() || this.getSpecial() != NONE;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.getSpecial() != NONE) {
            this.specialTick++;
        }
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        this.bossEvent.setProgress(this.getHealth() / this.getMaxHealth());
        if (this.specialCooldown > 0) {
            this.specialCooldown--;
        }
        if (!this.waves.isEmpty()) {
            float damage = (float) this.getAttributeValue(Attributes.ATTACK_DAMAGE) * 0.5F;
            MutantCombat.tickWaves(this, this.waves, damage, living -> living.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 1), this));
        }
        byte special = this.getSpecial();
        if (special != NONE) {
            this.tickSpecial(special, this.specialTick);
            return;
        }
        LivingEntity target = this.getTarget();
        if (target == null || !target.isAlive() || this.getStunnedTick() > 0 || this.getRoarTick() > 0 || !this.onGround()
                || this.isVehicle() && this.getFirstPassenger() instanceof Player) {
            return;
        }
        if (!this.halfHealthRoar && this.getHealth() < this.getMaxHealth() * 0.5F) {
            this.halfHealthRoar = true;
            this.start(ROAR, 0);
            return;
        }
        if (this.specialCooldown > 0) {
            return;
        }
        double distance = this.distanceTo(target);
        int close = MutantCombat.around(this, this.position(), 5.0).size();
        if (distance > 7.0 && distance < 26.0 && this.hasLineOfSight(target) && this.random.nextInt(12) == 0) {
            this.start(CHARGE, 140);
        } else if (distance < 5.5 && (close >= 2 || this.random.nextInt(30) == 0)) {
            this.start(STOMP, 120);
        } else if (distance < 7.0 && this.random.nextInt(60) == 0) {
            this.start(ROAR, 200);
        }
    }

    private void start(byte special, int cooldown) {
        this.getNavigation().stop();
        this.setSpecial(special);
        this.specialCooldown = cooldown + 40;
    }

    private void tickSpecial(byte special, int tick) {
        LivingEntity target = this.getTarget();
        float damage = (float) this.getAttributeValue(Attributes.ATTACK_DAMAGE);
        if (special == CHARGE) {
            this.tickCharge(target, damage, tick);
        } else if (special == ROAR) {
            if (target != null) {
                this.getLookControl().setLookAt(target, 30.0F, 30.0F);
            }
            if (tick == 2) {
                this.playSound(SoundEvents.RAVAGER_ROAR, 4.0F, 0.55F);
            }
            if (tick == ROAR_HIT) {
                this.warRoar(damage);
            }
            if (tick >= ROAR_TICKS) {
                this.setSpecial(NONE);
            }
        } else if (special == STOMP) {
            if (target != null) {
                this.getLookControl().setLookAt(target, 30.0F, 30.0F);
            }
            if (tick == 4) {
                this.playSound(SoundEvents.RAVAGER_ROAR, 2.0F, 0.75F);
            }
            if (tick == STOMP_HIT) {
                this.stomp(damage);
            }
            if (tick >= STOMP_TICKS) {
                this.setSpecial(NONE);
            }
        }
    }

    private void tickCharge(@Nullable LivingEntity target, float damage, int tick) {
        if (tick < CHARGE_WINDUP) {
            if (target != null) {
                this.lookAt(target, 30.0F, 30.0F);
                this.yBodyRot = this.getYRot();
                this.yHeadRot = this.getYRot();
            }
            if (tick % 5 == 0) {
                this.playSound(SoundEvents.RAVAGER_STEP, 1.5F, 0.5F);
                MutantCombat.particles(this, new BlockParticleOption(ParticleTypes.BLOCK, this.getBlockStateOn()), this.position(), 14, 1.0, 0.1);
            }
            return;
        }
        if (tick == CHARGE_WINDUP) {
            this.playSound(SoundEvents.RAVAGER_ROAR, 3.0F, 0.65F);
            this.chargeHits.clear();
            Vec3 to = target != null ? target.position().subtract(this.position()) : this.getLookAngle();
            to = new Vec3(to.x, 0.0, to.z);
            this.chargeDirection = to.lengthSqr() < 1.0E-4 ? Vec3.directionFromRotation(0.0F, this.getYRot()) : to.normalize();
        }
        if (tick >= CHARGE_TICKS) {
            this.setSpecial(NONE);
            return;
        }
        double speed = 0.62;
        this.setDeltaMovement(this.chargeDirection.x * speed, this.getDeltaMovement().y, this.chargeDirection.z * speed);
        float yaw = (float) Math.toDegrees(Math.atan2(-this.chargeDirection.x, this.chargeDirection.z));
        this.setYRot(yaw);
        this.yBodyRot = yaw;
        this.yHeadRot = yaw;
        if (tick % 4 == 0) {
            this.playSound(SoundEvents.RAVAGER_STEP, 1.2F, 0.6F);
            MutantCombat.particles(this, ParticleTypes.CAMPFIRE_COSY_SMOKE, this.position().add(0.0, 0.3, 0.0), 2, 0.8, 0.01);
        }
        for (LivingEntity living : MutantCombat.inFront(this, 1.6, 75.0F)) {
            if (this.chargeHits.add(living.getId()) && living.hurt(this.damageSources().mobAttack(this), damage * 1.4F)) {
                MutantCombat.knock(living, this.position(), 2.4, 0.75);
                living.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 2), this);
                this.playSound(SoundEvents.RAVAGER_ATTACK, 2.0F, 0.6F);
            }
        }
        boolean broke = this.trample();
        if (this.horizontalCollision && !broke) {
            // Rammed something it cannot break: the vanilla stun (2 s), then the vanilla roar.
            this.playSound(SoundEvents.GENERIC_EXPLODE.value(), 0.8F, 0.7F);
            this.playSound(SoundEvents.RAVAGER_STUNNED, 2.0F, 0.6F);
            MutantCombat.particles(this, ParticleTypes.CRIT, this.position().add(0.0, 2.0, 0.0), 30, 1.2, 0.3);
            this.setDeltaMovement(this.chargeDirection.scale(-0.5).add(0.0, 0.25, 0.0));
            this.setSpecial(NONE);
            this.handleEntityEvent((byte) 39);
            this.level().broadcastEntityEvent(this, (byte) 39);
        }
    }

    /** Breaks the weak blocks in front of a charge: leaves, crops, plants, snow and glass. True if anything broke. */
    private boolean trample() {
        if (!EventHooks.canEntityGrief(this.level(), this)) {
            return false;
        }
        AABB box = this.getBoundingBox().move(this.chargeDirection.scale(0.6)).inflate(0.2, 0.0, 0.2);
        boolean broke = false;
        for (BlockPos pos : BlockPos.betweenClosed(Mth.floor(box.minX), Mth.floor(box.minY + 0.1), Mth.floor(box.minZ),
                Mth.floor(box.maxX), Mth.floor(box.maxY), Mth.floor(box.maxZ))) {
            BlockState state = this.level().getBlockState(pos);
            if (!state.isAir() && isWeak(state, pos) && this.level().destroyBlock(pos, true, this)) {
                broke = true;
            }
        }
        return broke;
    }

    private boolean isWeak(BlockState state, BlockPos pos) {
        if (state.hasBlockEntity()) {
            return false;
        }
        float hardness = state.getDestroySpeed(this.level(), pos);
        if (hardness < 0.0F || hardness > 0.6F) {
            return false;
        }
        return state.is(BlockTags.LEAVES) || state.is(BlockTags.CROPS) || state.is(BlockTags.FLOWERS) || state.is(BlockTags.SAPLINGS)
                || state.is(BlockTags.REPLACEABLE) || state.is(BlockTags.SNOW) || state.is(Tags.Blocks.GLASS_BLOCKS)
                || state.is(Tags.Blocks.GLASS_PANES) || state.getCollisionShape(this.level(), pos).isEmpty();
    }

    private void warRoar(float damage) {
        Vec3 center = this.position();
        for (LivingEntity living : MutantCombat.around(this, center, 9.0)) {
            living.hurt(this.damageSources().mobAttack(this), damage * 0.45F);
            MutantCombat.knock(living, center, 2.2, 0.5);
            living.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 50, 3), this);
            living.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 100, 0), this);
            if (living instanceof Player player && player.isBlocking()) {
                player.disableShield();
            }
        }
        if (this.level() instanceof ServerLevel level) {
            Vec3 head = this.position().add(Vec3.directionFromRotation(0.0F, this.getYRot()).scale(1.8)).add(0.0, 2.6, 0.0);
            level.sendParticles(ParticleTypes.SONIC_BOOM, head.x, head.y, head.z, 1, 0.0, 0.0, 0.0, 0.0);
            level.sendParticles(ParticleTypes.POOF, head.x, head.y, head.z, 60, 1.5, 0.8, 1.5, 0.15);
        }
        this.gameEvent(net.minecraft.world.level.gameevent.GameEvent.ENTITY_ACTION);
    }

    private void stomp(float damage) {
        this.playSound(SoundEvents.GENERIC_EXPLODE.value(), 1.5F, 0.6F);
        this.playSound(SoundEvents.RAVAGER_ATTACK, 2.0F, 0.5F);
        Vec3 front = this.position().add(Vec3.directionFromRotation(0.0F, this.getYRot()).scale(1.2));
        for (LivingEntity living : MutantCombat.around(this, front, 4.5)) {
            if (living.hurt(this.damageSources().mobAttack(this), damage * 1.1F)) {
                MutantCombat.knock(living, front, 0.9, 1.0);
            }
        }
        MutantCombat.particles(this, new BlockParticleOption(ParticleTypes.BLOCK, this.getBlockStateOn()), front, 60, 2.5, 0.2);
        MutantCombat.particles(this, ParticleTypes.EXPLOSION, front, 3, 1.5, 0.0);
        MutantCombat.ring(this, this.waves, 7.0);
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        boolean hit = super.doHurtTarget(target);
        if (hit && target instanceof LivingEntity living) {
            MutantCombat.knock(living, this.position(), 0.8, 0.45);
        }
        return hit;
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        // Fall damage is not a threat to it; the charge must not break its own legs.
        return !source.is(net.minecraft.tags.DamageTypeTags.IS_FALL) && super.hurt(source, amount);
    }

    @Override
    public float getVoicePitch() {
        return super.getVoicePitch() * 0.7F;
    }

    @Override
    protected float getSoundVolume() {
        return 2.0F;
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        return false;
    }

    @Override
    public AABB getBoundingBoxForCulling() {
        // The tail and the horns reach far out of the hitbox.
        return this.getBoundingBox().inflate(3.0, 1.5, 3.0);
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
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("UmcHalfHealthRoar", this.halfHealthRoar);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.halfHealthRoar = tag.getBoolean("UmcHalfHealthRoar");
        this.bossEvent.setName(this.getDisplayName());
    }
}
