package nadiendev.umc.mutants.bosses.twilight;

import javax.annotation.Nullable;
import nadiendev.umc.mutants.bosses.common.BossFx;
import nadiendev.umc.mutants.bosses.common.BossPart;
import nadiendev.umc.mutants.bosses.common.MultipartBoss;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.LargeFireball;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.entity.PartEntity;
import org.joml.Vector3f;
import twilightforest.init.TFBlocks;
import twilightforest.init.TFStructures;

/**
 * Mutant Hydra, "The Primordial Hydra": starts with five heads and can grow up to nine. A cut head leaves a stump; if
 * the stump is not cauterized with fire or an explosion in five seconds, two heads grow back from it. The body cannot
 * be hurt: it dies when no head and no stump is left. Heads breathe blue fire, throw magma bombs and bite the ground.
 */
public class MutantHydra extends MutantTFBoss implements MultipartBoss {

    public static final int BREATH = 1, BOMB = 2, BITE = 3;
    public static final int SLOTS = 9;
    public static final int START_HEADS = 5;
    public static final float HEAD_HEALTH = 120.0F;
    public static final int STUMP_TIME = 100;

    @SuppressWarnings("unchecked")
    private static final EntityDataAccessor<Float>[] HEAD_HP = new EntityDataAccessor[SLOTS];
    private static final EntityDataAccessor<Integer> STUMPS = SynchedEntityData.defineId(MutantHydra.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> ATTACK_HEAD = SynchedEntityData.defineId(MutantHydra.class, EntityDataSerializers.INT);

    static {
        for (int i = 0; i < SLOTS; i++) {
            HEAD_HP[i] = SynchedEntityData.defineId(MutantHydra.class, EntityDataSerializers.FLOAT);
        }
    }

    private final BossPart[] heads = new BossPart[SLOTS];
    private final ServerBossEvent[] headBars = new ServerBossEvent[SLOTS];
    private final int[] stumpTimers = new int[SLOTS];
    private final boolean[] cauterized = new boolean[SLOTS];
    private final int[] lastHurt = new int[SLOTS];
    private int attackCooldown = 40;
    private boolean dying;

    public MutantHydra(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        for (int i = 0; i < SLOTS; i++) {
            this.heads[i] = new BossPart(this, "head", i, 2.0F, 2.0F);
            this.headBars[i] = new ServerBossEvent(Component.translatable("entity.umc.mutant_hydra.head", i + 1),
                    BossEvent.BossBarColor.BLUE, BossEvent.BossBarOverlay.NOTCHED_6);
        }
        this.setId(ENTITY_COUNTER.getAndAdd(SLOTS + 1) + 1);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, HEAD_HEALTH * START_HEADS)
                .add(Attributes.ARMOR, 14.0)
                .add(Attributes.ATTACK_DAMAGE, 18.0)
                .add(Attributes.MOVEMENT_SPEED, 0.2)
                .add(Attributes.FOLLOW_RANGE, 48.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0)
                .add(Attributes.STEP_HEIGHT, 2.0);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        for (int i = 0; i < SLOTS; i++) {
            builder.define(HEAD_HP[i], i < START_HEADS ? HEAD_HEALTH : 0.0F);
        }
        builder.define(STUMPS, 0);
        builder.define(ATTACK_HEAD, 2);
    }

    @Override
    protected void registerGoals() {
        this.addRestrictionGoals(this, this.goalSelector);
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, false));
    }

    @Override
    public void setId(int id) {
        super.setId(id);
        for (int i = 0; i < SLOTS; i++) {
            this.heads[i].setId(id + i + 1);
        }
    }

    @Override
    public boolean isMultipartEntity() {
        return true;
    }

    @Override
    public PartEntity<?>[] getParts() {
        return this.heads;
    }

    public float headHealth(int slot) {
        return this.entityData.get(HEAD_HP[slot]);
    }

    public boolean isAlive(int slot) {
        return this.headHealth(slot) > 0.0F;
    }

    public boolean isStump(int slot) {
        return (this.entityData.get(STUMPS) >> slot & 1) != 0;
    }

    public int attackHead() {
        return this.entityData.get(ATTACK_HEAD);
    }

    private void setStump(int slot, boolean stump) {
        int bits = this.entityData.get(STUMPS);
        this.entityData.set(STUMPS, stump ? bits | 1 << slot : bits & ~(1 << slot));
    }

    public int aliveHeads() {
        int count = 0;
        for (int i = 0; i < SLOTS; i++) {
            if (this.isAlive(i)) {
                count++;
            }
        }
        return count;
    }

    /** Where the head (or stump) of a slot is, in blocks from the feet: x right, y up, z forward. Shared with the model. */
    public Vec3 headOffset(int slot, float partialTick) {
        float age = this.tickCount + partialTick;
        float angle = (-64.0F + slot * 16.0F) * Mth.DEG_TO_RAD;
        double radius = this.isAlive(slot) ? 5.2 + (slot % 2) * 0.8 : 2.8;
        double up = this.isAlive(slot) ? 5.0 + (slot % 3) * 0.7 + 0.35 * Mth.sin(age * 0.09F + slot) : 3.2;
        double x = Mth.sin(angle) * radius;
        double z = Mth.cos(angle) * radius;
        if (!this.animation.isIdle() && this.attackHead() == slot && this.isAlive(slot)) {
            float t = this.animation.time(partialTick);
            float lunge = this.animation.is(BITE) ? Mth.sin(Mth.clamp(t / 14.0F, 0, 1) * Mth.PI) * 2.5F : Mth.clamp(t / 8.0F, 0, 1) * 0.8F;
            z += lunge;
            up -= this.animation.is(BITE) ? lunge * 1.4 : 0.0;
        }
        return new Vec3(x, up, z);
    }

    public Vec3 headPos(int slot) {
        Vec3 local = this.headOffset(slot, 0.0F);
        Vec3 fwd = BossFx.forward(this.yBodyRot);
        Vec3 right = BossFx.forward(this.yBodyRot + 90.0F).scale(-1);
        return this.position().add(right.scale(local.x)).add(0, local.y, 0).add(fwd.scale(local.z));
    }

    @Override
    public void aiStep() {
        super.aiStep();
        for (int i = 0; i < SLOTS; i++) {
            Vec3 pos = this.headPos(i).subtract(0, 1.0, 0);
            if (this.tickCount <= 1) {
                this.heads[i].snap(pos);
            } else {
                this.heads[i].place(pos);
            }
        }
        if (this.level().isClientSide) {
            for (int i = 0; i < SLOTS; i++) {
                if (this.isStump(i) && this.random.nextInt(2) == 0) {
                    Vec3 p = this.headPos(i);
                    this.level().addParticle(new DustParticleOptions(new Vector3f(0.6F, 0.05F, 0.05F), 1.2F), p.x, p.y, p.z, 0, -0.05, 0);
                }
            }
        }
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        this.setHealth(Mth.clamp(this.totalHealth(), 1.0F, this.getMaxHealth()));
        this.tickStumps();
        for (int i = 0; i < SLOTS; i++) {
            this.headBars[i].setVisible(this.isAlive(i));
            this.headBars[i].setProgress(Mth.clamp(this.headHealth(i) / HEAD_HEALTH, 0.0F, 1.0F));
        }
        LivingEntity target = this.target();
        if (this.attackCooldown > 0) {
            this.attackCooldown--;
        }
        if (target != null) {
            float yaw = (float) (Mth.atan2(target.getZ() - this.getZ(), target.getX() - this.getX()) * Mth.RAD_TO_DEG) - 90.0F;
            this.setYRot(Mth.approachDegrees(this.getYRot(), yaw, 3.0F));
            this.yBodyRot = this.getYRot();
            if (this.tickCount % 20 == 0) {
                if (this.distanceTo(target) > 12.0) {
                    this.getNavigation().moveTo(target, 0.8);
                } else {
                    this.getNavigation().stop();
                }
            }
        }
        switch (this.animation.id()) {
            case BREATH -> this.tickBreath(target);
            case BOMB -> this.tickBomb(target);
            case BITE -> this.tickBite(target);
            default -> this.chooseAttack(target);
        }
    }

    private float totalHealth() {
        float total = 0;
        for (int i = 0; i < SLOTS; i++) {
            total += Math.max(0, this.headHealth(i));
        }
        return total;
    }

    /** A stump that is not cauterized in time grows back as two heads. */
    private void tickStumps() {
        for (int i = 0; i < SLOTS; i++) {
            if (!this.isStump(i) || --this.stumpTimers[i] > 0) {
                continue;
            }
            this.setStump(i, false);
            this.entityData.set(HEAD_HP[i], HEAD_HEALTH);
            for (int j = 0; j < SLOTS; j++) {
                int slot = (i + 1 + j) % SLOTS;
                if (!this.isAlive(slot) && !this.isStump(slot) && !this.cauterized[slot]) {
                    this.entityData.set(HEAD_HP[slot], HEAD_HEALTH);
                    break;
                }
            }
            BossFx.burst(this.level(), ParticleTypes.EXPLOSION, this.headPos(i), 3, 0.6, 0.0);
            this.playSound(SoundEvents.ENDER_DRAGON_GROWL, 4.0F, 1.2F);
        }
    }

    private void chooseAttack(@Nullable LivingEntity target) {
        if (target == null || this.attackCooldown > 0 || this.aliveHeads() == 0) {
            return;
        }
        int[] alive = new int[SLOTS];
        int count = 0;
        for (int i = 0; i < SLOTS; i++) {
            if (this.isAlive(i)) {
                alive[count++] = i;
            }
        }
        int head = alive[this.random.nextInt(count)];
        this.entityData.set(ATTACK_HEAD, head);
        double dist = this.headPos(head).distanceTo(target.position());
        this.animation.play(dist < 6.5 ? BITE : this.random.nextBoolean() ? BREATH : BOMB);
    }

    private void finish() {
        this.animation.stop();
        this.attackCooldown = Math.max(6, 36 - this.aliveHeads() * 3);
    }

    private void tickBreath(@Nullable LivingEntity target) {
        int t = this.animation.tick();
        int head = this.attackHead();
        if (!this.isAlive(head)) {
            this.finish();
            return;
        }
        if (target != null && t >= 8 && t <= 38 && this.level() instanceof ServerLevel server) {
            Vec3 mouth = this.headPos(head);
            Vec3 aim = target.position().add(0, 1, 0).subtract(mouth).normalize();
            for (int i = 1; i < 14; i += 2) {
                Vec3 p = mouth.add(aim.scale(i));
                server.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, p.x, p.y, p.z, 3, 0.12 * i / 3, 0.12 * i / 3, 0.12 * i / 3, 0.02);
            }
            if (t % 5 == 0) {
                for (LivingEntity victim : BossFx.victims(this, mouth, 14.0)) {
                    Vec3 to = victim.position().add(0, victim.getBbHeight() / 2, 0).subtract(mouth).normalize();
                    if (to.dot(aim) > 0.9 && victim.hurt(this.damageSources().onFire(), 4.0F)) {
                        victim.igniteForSeconds(5);
                    }
                }
            }
            if (t == 8) {
                this.playSound(SoundEvents.BLAZE_SHOOT, 3.0F, 0.5F);
            }
        }
        if (t >= 44) {
            this.finish();
        }
    }

    private void tickBomb(@Nullable LivingEntity target) {
        int t = this.animation.tick();
        int head = this.attackHead();
        if (t == 12 && target != null && this.isAlive(head)) {
            Vec3 mouth = this.headPos(head);
            Vec3 aim = target.position().subtract(mouth).add(0, 3, 0).normalize();
            LargeFireball bomb = new LargeFireball(this.level(), this, aim, 1);
            bomb.setPos(mouth);
            this.level().addFreshEntity(bomb);
            this.playSound(SoundEvents.GHAST_SHOOT, 3.0F, 0.5F);
        }
        if (t >= 24) {
            this.finish();
        }
    }

    private void tickBite(@Nullable LivingEntity target) {
        int t = this.animation.tick();
        int head = this.attackHead();
        if (t == 8 && this.isAlive(head)) {
            Vec3 mouth = this.headPos(head);
            for (LivingEntity victim : BossFx.victims(this, mouth, 3.0)) {
                victim.hurt(this.damageSources().mobAttack(this), (float) this.getAttributeValue(Attributes.ATTACK_DAMAGE));
            }
            Vec3 ground = new Vec3(mouth.x, BossFx.groundY(this.level(), mouth, 8), mouth.z);
            BossFx.shockwave(this, ground, 3.5, 6.0F, 0.9, null, this.damageSources().mobAttack(this));
            this.playSound(SoundEvents.GENERIC_EXPLODE.value(), 2.0F, 0.8F);
        }
        if (t >= 20) {
            this.finish();
        }
    }

    @Override
    public boolean isPartActive(BossPart part) {
        return this.isAlive(part.index) || this.isStump(part.index);
    }

    @Override
    public boolean hurtPart(BossPart part, DamageSource source, float amount) {
        int slot = part.index;
        if (this.dying || source.getEntity() == this) {
            return false;
        }
        if (this.isStump(slot)) {
            if (burns(source)) {
                this.setStump(slot, false);
                this.cauterized[slot] = true;
                BossFx.burst(this.level(), ParticleTypes.FLAME, this.headPos(slot), 30, 0.5, 0.05);
                this.playSound(SoundEvents.FIRE_EXTINGUISH, 3.0F, 0.6F);
                this.checkDeath(source);
                return true;
            }
            return false;
        }
        if (!this.isAlive(slot) || this.tickCount - this.lastHurt[slot] < 10 && amount < 30.0F) {
            return false;
        }
        this.lastHurt[slot] = this.tickCount;
        if (source.getEntity() instanceof Player player) {
            this.setLastHurtByPlayer(player);
        }
        float hp = this.headHealth(slot) - amount * 0.9F;
        this.entityData.set(HEAD_HP[slot], Math.max(0.0F, hp));
        this.hurtTime = 10;
        this.level().broadcastDamageEvent(this, source);
        this.playSound(SoundEvents.ENDER_DRAGON_HURT, 3.0F, 1.0F);
        if (hp <= 0.0F) {
            this.setStump(slot, true);
            this.stumpTimers[slot] = STUMP_TIME;
            BossFx.burst(this.level(), new DustParticleOptions(new Vector3f(0.7F, 0.0F, 0.0F), 2.0F), this.headPos(slot), 40, 0.8, 0.1);
            this.playSound(SoundEvents.ENDER_DRAGON_GROWL, 4.0F, 0.7F);
            if (burns(source)) {
                this.setStump(slot, false);
                this.cauterized[slot] = true;
            }
            this.checkDeath(source);
        }
        return true;
    }

    /** Fire, explosions, burning projectiles and Fire Aspect weapons cauterize a stump. */
    private boolean burns(DamageSource source) {
        if (source.is(DamageTypeTags.IS_FIRE) || source.is(DamageTypeTags.IS_EXPLOSION)) {
            return true;
        }
        Entity direct = source.getDirectEntity();
        if (direct != null && direct.isOnFire()) {
            return true;
        }
        if (source.getEntity() instanceof LivingEntity attacker && direct == attacker) {
            return this.level().registryAccess().registryOrThrow(Registries.ENCHANTMENT).getHolder(Enchantments.FIRE_ASPECT)
                    .map(fire -> EnchantmentHelper.getItemEnchantmentLevel(fire, attacker.getMainHandItem()) > 0).orElse(false);
        }
        return false;
    }

    private void checkDeath(DamageSource source) {
        for (int i = 0; i < SLOTS; i++) {
            if (this.isAlive(i) || this.isStump(i)) {
                return;
            }
        }
        this.dying = true;
        this.setHealth(1.0F);
        super.hurt(source, Float.MAX_VALUE);
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (!this.dying && !source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            return false;
        }
        return super.hurt(source, amount);
    }

    @Override
    public void die(DamageSource source) {
        super.die(source);
        for (ServerBossEvent bar : this.headBars) {
            bar.removeAllPlayers();
        }
    }

    @Override
    public void startSeenByPlayer(ServerPlayer player) {
        super.startSeenByPlayer(player);
        for (ServerBossEvent bar : this.headBars) {
            bar.addPlayer(player);
        }
    }

    @Override
    public void stopSeenByPlayer(ServerPlayer player) {
        super.stopSeenByPlayer(player);
        for (ServerBossEvent bar : this.headBars) {
            bar.removePlayer(player);
        }
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        for (int i = 0; i < SLOTS; i++) {
            tag.putFloat("Head" + i, this.headHealth(i));
            tag.putBoolean("Cauterized" + i, this.cauterized[i]);
        }
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        for (int i = 0; i < SLOTS; i++) {
            if (tag.contains("Head" + i)) {
                this.entityData.set(HEAD_HP[i], tag.getFloat("Head" + i));
            }
            this.cauterized[i] = tag.getBoolean("Cauterized" + i);
        }
    }

    @Override
    public ResourceKey<Structure> getHomeStructure() {
        return TFStructures.HYDRA_LAIR;
    }

    @Override
    public Block getBossSpawner() {
        return TFBlocks.HYDRA_BOSS_SPAWNER.get();
    }

    @Override
    public int getBossBarColor() {
        return 0x142940;
    }

    @Override
    protected ResourceLocation progressAdvancement() {
        return tf("progress_hydra");
    }

    @Override
    protected String progressCriterion() {
        return "kill_hydra";
    }

    @Override
    public boolean fireImmune() {
        return true;
    }

    @Override
    public net.minecraft.world.phys.AABB getBoundingBoxForCulling() {
        return this.getBoundingBox().inflate(8.0);
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.ENDER_DRAGON_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.ENDER_DRAGON_HURT;
    }

    @Override
    public float getVoicePitch() {
        return 0.6F;
    }

    @Override
    protected float getSoundVolume() {
        return 3.0F;
    }

    @Override
    protected void checkFallDamage(double y, boolean onGround, net.minecraft.world.level.block.state.BlockState state, BlockPos pos) {
    }
}
