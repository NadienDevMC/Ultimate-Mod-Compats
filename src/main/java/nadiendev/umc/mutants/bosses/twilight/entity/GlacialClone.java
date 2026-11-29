package nadiendev.umc.mutants.bosses.twilight.entity;

import nadiendev.umc.mutants.bosses.twilight.MutantSnowQueen;
import nadiendev.umc.mutants.replacement.MutantReplacement;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/** An ice clone of the Glacial Empress: frail, floats around its target throwing frost bolts and melts after 20 seconds. */
public class GlacialClone extends Monster {

    public static final int LIFETIME = 400;

    public GlacialClone(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.setNoGravity(true);
        this.xpReward = 0;
        MutantReplacement.markRolled(this);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 20.0)
                .add(Attributes.FOLLOW_RANGE, 40.0);
    }

    @Override
    protected void registerGoals() {
        this.targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(this, Player.class, false));
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (this.level().isClientSide) {
            this.level().addParticle(ParticleTypes.SNOWFLAKE, this.getRandomX(0.8), this.getY() + 0.3, this.getRandomZ(0.8), 0, -0.04, 0);
            return;
        }
        LivingEntity target = this.getTarget();
        Vec3 motion = this.getDeltaMovement().scale(0.8);
        if (target != null) {
            float angle = this.tickCount * 0.04F + this.getId();
            Vec3 goal = target.position().add(Mth.cos(angle) * 7, 3.5, Mth.sin(angle) * 7);
            Vec3 dir = goal.subtract(this.position());
            if (dir.lengthSqr() > 0.5) {
                motion = motion.add(dir.normalize().scale(0.05));
            }
            this.getLookControl().setLookAt(target, 30, 30);
            this.setYRot((float) (Mth.atan2(target.getZ() - this.getZ(), target.getX() - this.getX()) * Mth.RAD_TO_DEG) - 90.0F);
            this.yBodyRot = this.getYRot();
            if (this.tickCount % 35 == 0) {
                MutantSnowQueen.frostBolt(this, target, 3.0F);
            }
        }
        this.setDeltaMovement(motion);
        if (this.tickCount > LIFETIME) {
            this.shatter();
        }
    }

    /** Breaks the clone into ice. */
    public void shatter() {
        if (this.level() instanceof ServerLevel server) {
            server.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.ICE.defaultBlockState()), this.getX(), this.getY() + 1, this.getZ(),
                    30, 0.4, 0.8, 0.4, 0.1);
        }
        this.playSound(SoundEvents.GLASS_BREAK, 1.0F, 1.2F);
        this.discard();
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (source.is(DamageTypeTags.IS_FREEZING) || source.getEntity() instanceof MutantSnowQueen) {
            return false;
        }
        return super.hurt(source, amount);
    }

    @Override
    public boolean causeFallDamage(float distance, float multiplier, DamageSource source) {
        return false;
    }

    @Override
    public boolean canFreeze() {
        return false;
    }

    @Override
    protected boolean shouldDropLoot() {
        return false;
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        return true;
    }
}
