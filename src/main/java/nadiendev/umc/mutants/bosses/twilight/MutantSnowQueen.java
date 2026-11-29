package nadiendev.umc.mutants.bosses.twilight;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import javax.annotation.Nullable;
import nadiendev.umc.mutants.bosses.common.BossFx;
import nadiendev.umc.mutants.bosses.twilight.entity.GlacialClone;
import nadiendev.umc.mutants.replacement.MutantReplacement;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.FloatTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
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
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.phys.Vec3;
import twilightforest.init.TFBlocks;
import twilightforest.init.TFMobEffects;
import twilightforest.init.TFStructures;

/**
 * Mutant Snow Queen, "The Glacial Empress": she rides a spiked ice cloud, blinds the arena with blizzards, drops giant
 * stalactites, splits into ice clones and freezes solid anyone who stands still for three seconds.
 */
public class MutantSnowQueen extends MutantTFBoss {

    public static final int BLIZZARD = 1, STALACTITES = 2, CLONES = 3, FROST_BOLTS = 4;
    public static final int STILL_LIMIT = 60;

    private static final String STALACTITE_TAG = "umc_stalactite";

    private record Stillness(Vec3 anchor, int ticks) {
    }

    private record Stalactite(Display.BlockDisplay display, Vec3 ground) {
    }

    private final Map<UUID, Stillness> stillness = new HashMap<>();
    private final List<Stalactite> stalactites = new ArrayList<>();
    private int attackCooldown = 40;
    private float orbit;

    public MutantSnowQueen(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.setNoGravity(true);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 360.0)
                .add(Attributes.ARMOR, 8.0)
                .add(Attributes.ATTACK_DAMAGE, 10.0)
                .add(Attributes.MOVEMENT_SPEED, 0.3)
                .add(Attributes.FOLLOW_RANGE, 48.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0);
    }

    @Override
    protected void registerGoals() {
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, false));
    }

    @Override
    public void aiStep() {
        if (!this.level().isClientSide && this.isAlive()) {
            this.fly();
        }
        super.aiStep();
        if (this.level().isClientSide) {
            for (int i = 0; i < 2; i++) {
                this.level().addParticle(ParticleTypes.SNOWFLAKE, this.getRandomX(1.2), this.getY() + 0.2, this.getRandomZ(1.2), 0, -0.05, 0);
            }
        }
    }

    private void fly() {
        LivingEntity target = this.target();
        Vec3 motion = this.getDeltaMovement().scale(0.8);
        if (target != null) {
            this.orbit += 0.03F;
            Vec3 goal = target.position().add(Mth.cos(this.orbit) * 8.0, 4.0, Mth.sin(this.orbit) * 8.0);
            Vec3 dir = goal.subtract(this.position());
            if (dir.lengthSqr() > 0.5) {
                motion = motion.add(dir.normalize().scale(0.06));
            }
            float yaw = (float) (Mth.atan2(target.getZ() - this.getZ(), target.getX() - this.getX()) * Mth.RAD_TO_DEG) - 90.0F;
            this.setYRot(Mth.approachDegrees(this.getYRot(), yaw, 8.0F));
            this.yBodyRot = this.getYRot();
            this.getLookControl().setLookAt(target, 30, 30);
        } else {
            double ground = BossFx.groundY(this.level(), this.position(), 12);
            motion = motion.add(0, (ground + 3.0 - this.getY()) * 0.02, 0);
        }
        this.setDeltaMovement(motion);
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        this.tickStillness();
        this.tickStalactites();
        LivingEntity target = this.target();
        if (this.attackCooldown > 0) {
            this.attackCooldown--;
        }
        switch (this.animation.id()) {
            case BLIZZARD -> this.tickBlizzard();
            case STALACTITES -> this.tickStalactiteCast();
            case CLONES -> this.tickClones(target);
            case FROST_BOLTS -> this.tickBolts(target);
            default -> this.chooseAttack(target);
        }
    }

    /** Anyone in the fight who does not move for three seconds is frozen solid. */
    private void tickStillness() {
        for (Player player : this.level().getEntitiesOfClass(Player.class, this.getBoundingBox().inflate(32.0), p -> BossFx.canHit(this, p))) {
            Stillness state = this.stillness.get(player.getUUID());
            if (state == null || state.anchor().distanceToSqr(player.position()) > 0.36) {
                this.stillness.put(player.getUUID(), new Stillness(player.position(), 0));
                continue;
            }
            int ticks = state.ticks() + 1;
            if (ticks >= STILL_LIMIT) {
                player.setTicksFrozen(player.getTicksRequiredToFreeze() + 120);
                player.addEffect(new MobEffectInstance(TFMobEffects.FROSTY, 100, 2), this);
                player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 4), this);
                player.hurt(this.damageSources().freeze(), 6.0F);
                BossFx.burst(this.level(), new BlockParticleOption(ParticleTypes.BLOCK, Blocks.PACKED_ICE.defaultBlockState()),
                        player.position().add(0, 1, 0), 30, 0.4, 0.1);
                this.playSound(SoundEvents.GLASS_BREAK, 2.0F, 0.6F);
                ticks = 0;
            }
            this.stillness.put(player.getUUID(), new Stillness(state.anchor(), ticks));
        }
    }

    private void chooseAttack(@Nullable LivingEntity target) {
        if (target == null || this.attackCooldown > 0) {
            return;
        }
        int roll = this.random.nextInt(5);
        long clones = this.level().getEntitiesOfClass(GlacialClone.class, this.getBoundingBox().inflate(32.0)).size();
        if (roll == 0) {
            this.animation.play(BLIZZARD);
        } else if (roll == 1 && clones < 2) {
            this.animation.play(CLONES);
        } else if (roll <= 3) {
            this.animation.play(STALACTITES);
        } else {
            this.animation.play(FROST_BOLTS);
        }
    }

    private void finish(int cooldown) {
        this.animation.stop();
        this.attackCooldown = cooldown;
    }

    private void tickBlizzard() {
        int t = this.animation.tick();
        if (t == 1) {
            this.playSound(SoundEvents.ELYTRA_FLYING, 3.0F, 0.6F);
        }
        if (this.level() instanceof ServerLevel server && t % 4 == 0) {
            for (Player player : server.getEntitiesOfClass(Player.class, this.getBoundingBox().inflate(32.0), p -> BossFx.canHit(this, p))) {
                server.sendParticles(ParticleTypes.SNOWFLAKE, player.getX(), player.getY() + 1.5, player.getZ(), 60, 3.0, 1.5, 3.0, 0.2);
                server.sendParticles(ParticleTypes.WHITE_ASH, player.getX(), player.getY() + 1.5, player.getZ(), 40, 4.0, 2.0, 4.0, 0.1);
                if (t % 20 == 0) {
                    player.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 40, 0), this);
                    player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 0), this);
                    player.setTicksFrozen(Math.min(player.getTicksFrozen() + 30, player.getTicksRequiredToFreeze() + 40));
                }
            }
        }
        if (t >= 160) {
            this.finish(40);
        }
    }

    private void tickStalactiteCast() {
        int t = this.animation.tick();
        if (t == 10 && this.level() instanceof ServerLevel server) {
            for (Player player : server.getEntitiesOfClass(Player.class, this.getBoundingBox().inflate(28.0), p -> BossFx.canHit(this, p))) {
                for (int i = 0; i < 3; i++) {
                    Vec3 at = player.position().add(i == 0 ? 0 : this.random.nextGaussian() * 2.5, 0, i == 0 ? 0 : this.random.nextGaussian() * 2.5);
                    this.dropStalactite(server, at);
                }
            }
            this.playSound(SoundEvents.AMETHYST_BLOCK_CHIME, 3.0F, 0.5F);
        }
        if (t >= 40) {
            this.finish(30);
        }
    }

    /** A giant ice spike (a block display, so it never turns into a real block) falling on {@code at}. */
    private void dropStalactite(ServerLevel server, Vec3 at) {
        double ground = BossFx.groundY(server, at.add(0, 2, 0), 10);
        Display.BlockDisplay display = EntityType.BLOCK_DISPLAY.create(server);
        if (display == null) {
            return;
        }
        CompoundTag tag = new CompoundTag();
        tag.put("block_state", NbtUtils.writeBlockState(Blocks.PACKED_ICE.defaultBlockState()));
        tag.putInt("teleport_duration", 2);
        CompoundTag transform = new CompoundTag();
        transform.put("left_rotation", floats(0, 0, 0, 1));
        transform.put("right_rotation", floats(0, 0, 0, 1));
        transform.put("translation", floats(-0.6F, 0, -0.6F));
        transform.put("scale", floats(1.2F, 3.5F, 1.2F));
        tag.put("transformation", transform);
        display.load(tag);
        display.addTag(STALACTITE_TAG);
        display.moveTo(at.x, ground + 12.0, at.z, 0, 0);
        server.addFreshEntity(display);
        this.stalactites.add(new Stalactite(display, new Vec3(at.x, ground, at.z)));
        server.sendParticles(ParticleTypes.SNOWFLAKE, at.x, ground + 0.2, at.z, 20, 0.8, 0.0, 0.8, 0.0);
    }

    private static ListTag floats(float... values) {
        ListTag list = new ListTag();
        for (float value : values) {
            list.add(FloatTag.valueOf(value));
        }
        return list;
    }

    private void tickStalactites() {
        Iterator<Stalactite> it = this.stalactites.iterator();
        while (it.hasNext()) {
            Stalactite spike = it.next();
            Display.BlockDisplay display = spike.display();
            if (!display.isAlive()) {
                it.remove();
                continue;
            }
            double y = display.getY() - 0.7;
            if (this.level() instanceof ServerLevel server && display.tickCount % 3 == 0) {
                server.sendParticles(ParticleTypes.SNOWFLAKE, spike.ground().x, spike.ground().y + 0.1, spike.ground().z, 4, 0.6, 0, 0.6, 0);
            }
            if (y <= spike.ground().y) {
                display.discard();
                it.remove();
                BossFx.burst(this.level(), new BlockParticleOption(ParticleTypes.BLOCK, Blocks.PACKED_ICE.defaultBlockState()),
                        spike.ground().add(0, 0.5, 0), 40, 0.8, 0.2);
                this.level().playSound(null, BlockPos.containing(spike.ground()), SoundEvents.GLASS_BREAK, this.getSoundSource(), 2.0F, 0.6F);
                for (LivingEntity victim : BossFx.victims(this, spike.ground().add(0, 0.5, 0), 1.8)) {
                    if (victim.hurt(this.damageSources().mobAttack(this), 14.0F)) {
                        victim.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 80, 2), this);
                    }
                }
            } else {
                display.teleportTo(display.getX(), y, display.getZ());
            }
        }
    }

    private void tickClones(@Nullable LivingEntity target) {
        int t = this.animation.tick();
        if (t == 20 && this.level() instanceof ServerLevel server) {
            for (int i = 0; i < 3; i++) {
                GlacialClone clone = TwilightBosses.GLACIAL_CLONE.get().create(server);
                if (clone == null) {
                    continue;
                }
                double angle = Math.PI * 2 * i / 3 + this.random.nextFloat();
                Vec3 at = (target != null ? target.position() : this.position()).add(Math.cos(angle) * 7, 3, Math.sin(angle) * 7);
                clone.moveTo(at.x, at.y, at.z, this.getYRot(), 0);
                MutantReplacement.markRolled(clone);
                clone.finalizeSpawn(server, server.getCurrentDifficultyAt(clone.blockPosition()), MobSpawnType.MOB_SUMMONED, null);
                clone.setTarget(target);
                server.addFreshEntity(clone);
                server.sendParticles(ParticleTypes.SNOWFLAKE, at.x, at.y + 1, at.z, 40, 0.5, 1.0, 0.5, 0.05);
            }
            this.playSound(SoundEvents.ILLUSIONER_MIRROR_MOVE, 3.0F, 0.6F);
        }
        if (t >= 40) {
            this.finish(40);
        }
    }

    private void tickBolts(@Nullable LivingEntity target) {
        int t = this.animation.tick();
        if (target != null && (t == 8 || t == 16 || t == 24)) {
            frostBolt(this, target, 6.0F);
        }
        if (t >= 30) {
            this.finish(25);
        }
    }

    /** A hitscan frost bolt, shared with the ice clones. */
    public static void frostBolt(LivingEntity caster, LivingEntity target, float damage) {
        Vec3 from = caster.getEyePosition();
        BossFx.line(caster.level(), ParticleTypes.SNOWFLAKE, from, target.getEyePosition(), 0.5);
        if (caster.hasLineOfSight(target) && target.hurt(caster.damageSources().indirectMagic(caster, caster), damage)) {
            target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 1), caster);
            target.addEffect(new MobEffectInstance(TFMobEffects.FROSTY, 60, 0), caster);
        }
        caster.playSound(SoundEvents.SNOW_GOLEM_SHOOT, 1.5F, 0.6F);
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (source.is(DamageTypeTags.IS_FREEZING) || source.getEntity() instanceof GlacialClone) {
            return false;
        }
        return super.hurt(source, amount * (source.is(DamageTypeTags.IS_FIRE) ? 1.5F : 1.0F));
    }

    @Override
    public void die(DamageSource source) {
        super.die(source);
        for (Stalactite spike : this.stalactites) {
            spike.display().discard();
        }
        this.stalactites.clear();
        for (GlacialClone clone : this.level().getEntitiesOfClass(GlacialClone.class, this.getBoundingBox().inflate(48.0))) {
            clone.shatter();
        }
    }

    @Override
    public ResourceKey<Structure> getHomeStructure() {
        return TFStructures.AURORA_PALACE;
    }

    @Override
    public Block getBossSpawner() {
        return TFBlocks.SNOW_QUEEN_BOSS_SPAWNER.get();
    }

    @Override
    public int getBossBarColor() {
        return 0x9ADBF5;
    }

    @Override
    protected ResourceLocation progressAdvancement() {
        return tf("progress_glacier");
    }

    @Override
    protected String progressCriterion() {
        return "queen";
    }

    @Override
    public boolean canFreeze() {
        return false;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.ALLAY_AMBIENT_WITHOUT_ITEM;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.GLASS_HIT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.GLASS_BREAK;
    }

    @Override
    public float getVoicePitch() {
        return 0.6F;
    }

    @Override
    protected void checkFallDamage(double y, boolean onGround, BlockState state, BlockPos pos) {
    }
}
