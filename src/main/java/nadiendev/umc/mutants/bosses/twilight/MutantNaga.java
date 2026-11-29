package nadiendev.umc.mutants.bosses.twilight;

import javax.annotation.Nullable;
import nadiendev.umc.mutants.bosses.common.BossFx;
import nadiendev.umc.mutants.bosses.common.BossPart;
import nadiendev.umc.mutants.bosses.common.MultipartBoss;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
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
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.entity.PartEntity;
import org.joml.Vector3f;
import twilightforest.init.TFBlocks;
import twilightforest.init.TFStructures;

/**
 * Mutant Naga, "The Titanic Serpent": a huge serpent of armored rings with retractable spikes. It charges through
 * walls, coils around its target to cage it while spitting poison, and squeezes at the end of the coil.
 */
public class MutantNaga extends MutantTFBoss implements MultipartBoss {

    public static final int CHARGE = 1, COIL = 2, BITE = 3;
    public static final int RINGS = 16;
    public static final double SPACING = 2.2;

    private static final EntityDataAccessor<Boolean> SPIKES = SynchedEntityData.defineId(MutantNaga.class, EntityDataSerializers.BOOLEAN);

    private final BossPart[] rings = new BossPart[RINGS];
    private int attackCooldown = 40;
    private int spikeTimer = 200;
    private Vec3 chargeDir = Vec3.ZERO;
    private Vec3 coilCenter = Vec3.ZERO;
    private float coilAngle;
    private boolean ringsPlaced;

    public MutantNaga(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        for (int i = 0; i < RINGS; i++) {
            this.rings[i] = new BossPart(this, "ring", i, 2.4F - i * 0.06F, 2.2F - i * 0.05F);
        }
        this.setId(ENTITY_COUNTER.getAndAdd(RINGS + 1) + 1);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 420.0)
                .add(Attributes.ARMOR, 12.0)
                .add(Attributes.ATTACK_DAMAGE, 14.0)
                .add(Attributes.MOVEMENT_SPEED, 0.32)
                .add(Attributes.FOLLOW_RANGE, 64.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0)
                .add(Attributes.STEP_HEIGHT, 2.0);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(SPIKES, false);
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
        for (int i = 0; i < RINGS; i++) {
            this.rings[i].setId(id + i + 1);
        }
    }

    @Override
    public boolean isMultipartEntity() {
        return true;
    }

    @Override
    public PartEntity<?>[] getParts() {
        return this.rings;
    }

    public BossPart ring(int i) {
        return this.rings[i];
    }

    public boolean spikesOut() {
        return this.entityData.get(SPIKES);
    }

    @Override
    public void aiStep() {
        super.aiStep();
        this.moveRings();
    }

    /** Every ring follows the one in front of it, keeping its distance, like a chain. */
    private void moveRings() {
        Vec3 back = BossFx.forward(this.yBodyRot).scale(-1);
        Vec3 lead = this.position().add(back.scale(1.2));
        for (int i = 0; i < RINGS; i++) {
            BossPart ring = this.rings[i];
            if (!this.ringsPlaced) {
                ring.snap(lead.add(back.scale(SPACING * (i + 1))));
                continue;
            }
            Vec3 dir = ring.position().subtract(lead);
            Vec3 pos = dir.lengthSqr() > SPACING * SPACING ? lead.add(dir.normalize().scale(SPACING)) : ring.position();
            double ground = BossFx.groundY(this.level(), pos.add(0, 1.5, 0), 4);
            pos = new Vec3(pos.x, Mth.lerp(0.4, pos.y, Math.max(ground, Math.min(pos.y, lead.y))), pos.z);
            ring.place(pos);
            float yaw = (float) (Mth.atan2(lead.z - pos.z, lead.x - pos.x) * Mth.RAD_TO_DEG) - 90.0F;
            ring.setYRot(yaw);
            lead = pos;
        }
        this.ringsPlaced = true;
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        LivingEntity target = this.target();
        if (this.attackCooldown > 0) {
            this.attackCooldown--;
        }
        if (--this.spikeTimer <= 0 && this.animation.isIdle()) {
            this.setSpikes(!this.spikesOut());
            this.spikeTimer = this.spikesOut() ? 100 : 160;
        }
        if (this.spikesOut() && this.tickCount % 10 == 0) {
            this.spikeContact();
        }
        switch (this.animation.id()) {
            case CHARGE -> this.tickCharge(target);
            case COIL -> this.tickCoil(target);
            case BITE -> this.tickBite(target);
            default -> this.chooseAttack(target);
        }
    }

    private void setSpikes(boolean out) {
        if (out != this.spikesOut()) {
            this.entityData.set(SPIKES, out);
            this.playSound(out ? SoundEvents.ARMOR_EQUIP_NETHERITE.value() : SoundEvents.ARMOR_EQUIP_IRON.value(), 2.0F, 0.6F);
        }
    }

    private void spikeContact() {
        for (BossPart ring : this.rings) {
            for (LivingEntity victim : this.level().getEntitiesOfClass(LivingEntity.class, ring.getBoundingBox().inflate(0.4),
                    e -> BossFx.canHit(this, e))) {
                victim.hurt(this.damageSources().thorns(this), 4.0F);
            }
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
            this.animation.play(BITE);
        } else if (dist < 14.0 && this.random.nextInt(3) == 0) {
            this.coilCenter = target.position();
            this.coilAngle = (float) Mth.atan2(this.getZ() - target.getZ(), this.getX() - target.getX());
            this.animation.play(COIL);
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

    private void tickCharge(@Nullable LivingEntity target) {
        int t = this.animation.tick();
        if (t < 14) {
            if (target != null) {
                Vec3 flat = target.position().subtract(this.position()).multiply(1, 0, 1);
                this.chargeDir = flat.lengthSqr() > 0 ? flat.normalize() : BossFx.forward(this.getYRot());
                this.face(this.chargeDir);
            }
            if (t == 1) {
                this.setSpikes(true);
                this.playSound(SoundEvents.RAVAGER_ROAR, 3.0F, 0.6F);
            }
            return;
        }
        if (t < 54) {
            this.face(this.chargeDir);
            this.setDeltaMovement(this.chargeDir.x * 0.85, this.getDeltaMovement().y, this.chargeDir.z * 0.85);
            AABB front = this.getBoundingBox().move(this.chargeDir.scale(1.2)).move(0, 0.6, 0);
            if (BossFx.breakBlocks(this, front, 6.0F, true) > 0 && t % 3 == 0) {
                this.playSound(SoundEvents.ZOMBIE_BREAK_WOODEN_DOOR, 2.0F, 0.6F);
            }
            for (LivingEntity victim : this.level().getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(1.0),
                    e -> BossFx.canHit(this, e))) {
                if (victim.hurt(this.damageSources().mobAttack(this), 16.0F)) {
                    victim.push(this.chargeDir.x * 1.8, 0.6, this.chargeDir.z * 1.8);
                }
            }
            return;
        }
        this.finish(40);
    }

    private void tickCoil(@Nullable LivingEntity target) {
        int t = this.animation.tick();
        if (target != null && t < 100) {
            this.coilCenter = this.coilCenter.lerp(target.position(), 0.05);
        }
        float radius = Mth.lerp(Mth.clamp(t / 60.0F, 0.0F, 1.0F), 6.5F, 3.4F);
        this.coilAngle += 0.16F;
        Vec3 goal = this.coilCenter.add(Mth.cos(this.coilAngle) * radius, 0, Mth.sin(this.coilAngle) * radius);
        Vec3 dir = goal.subtract(this.position()).multiply(1, 0, 1);
        if (dir.lengthSqr() > 1.0E-4) {
            Vec3 motion = dir.normalize().scale(Math.min(0.9, dir.length() * 0.5));
            this.setDeltaMovement(motion.x, this.getDeltaMovement().y, motion.z);
            this.face(motion);
        }
        if (target != null && t > 20) {
            Vec3 off = target.position().subtract(this.coilCenter).multiply(1, 0, 1);
            if (off.length() > radius - 1.0) {
                BossFx.pull(target, this.coilCenter, 0.25);
            }
            if (t % 20 == 0) {
                Vec3 mouth = this.position().add(0, 1.8, 0);
                BossFx.line(this.level(), new DustParticleOptions(new Vector3f(0.3F, 0.9F, 0.1F), 1.5F), mouth, target.getEyePosition(), 0.4);
                target.hurt(this.damageSources().indirectMagic(this, this), 5.0F);
                target.addEffect(new MobEffectInstance(MobEffects.POISON, 120, 1), this);
                this.playSound(SoundEvents.LLAMA_SPIT, 2.0F, 0.5F);
            }
        }
        if (t == 120 && target != null && target.position().distanceTo(this.coilCenter) < radius + 1.5) {
            target.hurt(this.damageSources().mobAttack(this), 14.0F);
            BossFx.burst(this.level(), ParticleTypes.CRIT, target.position().add(0, 1, 0), 30, 0.8, 0.3);
            this.playSound(SoundEvents.PLAYER_ATTACK_CRIT, 3.0F, 0.5F);
        }
        if (t >= 140) {
            this.finish(50);
        }
    }

    private void tickBite(@Nullable LivingEntity target) {
        int t = this.animation.tick();
        if (target != null) {
            this.getLookControl().setLookAt(target, 30, 30);
        }
        if (t == 7 && target != null && this.distanceTo(target) < 5.0) {
            this.doHurtTarget(target);
            target.addEffect(new MobEffectInstance(MobEffects.POISON, 100, 1), this);
        }
        if (t >= 15) {
            this.finish(15);
        }
    }

    @Override
    public boolean hurtPart(BossPart part, DamageSource source, float amount) {
        if (this.spikesOut() && source.getDirectEntity() instanceof LivingEntity attacker && attacker.distanceTo(part) < 5) {
            attacker.hurt(this.damageSources().thorns(this), 4.0F);
        }
        return this.hurt(source, amount * 0.75F);
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (source.is(DamageTypeTags.IS_DROWNING) || source.is(net.minecraft.world.damagesource.DamageTypes.IN_WALL)) {
            return false;
        }
        return super.hurt(source, amount);
    }

    @Override
    public ResourceKey<Structure> getHomeStructure() {
        return TFStructures.NAGA_COURTYARD;
    }

    @Override
    public Block getBossSpawner() {
        return TFBlocks.NAGA_BOSS_SPAWNER.get();
    }

    @Override
    public int getBossBarColor() {
        return 0x2F8F2A;
    }

    @Override
    protected ResourceLocation progressAdvancement() {
        return tf("progress_naga");
    }

    @Override
    protected String progressCriterion() {
        return "naga";
    }

    @Override
    public net.minecraft.world.phys.AABB getBoundingBoxForCulling() {
        return this.getBoundingBox().inflate(RINGS * SPACING);
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.RAVAGER_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.RAVAGER_HURT;
    }

    @Override
    protected float getSoundVolume() {
        return 3.0F;
    }

    @Override
    public float getVoicePitch() {
        return 0.5F;
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        boolean hit = super.doHurtTarget(target);
        if (hit) {
            this.playSound(SoundEvents.EVOKER_FANGS_ATTACK, 2.0F, 0.6F);
        }
        return hit;
    }
}
