package nadiendev.umc.mutants.creatures.entity;

import nadiendev.umc.mutants.creatures.MutantCreatureTypes;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.HitResult;

/** The chunk of ice the Mutant Frozen Zombie hurls: it shatters on impact, hurting and freezing everything close. */
public class IceChunk extends ThrowableItemProjectile {

    public IceChunk(EntityType<? extends IceChunk> type, Level level) {
        super(type, level);
    }

    public IceChunk(Level level, LivingEntity owner) {
        super(MutantCreatureTypes.ICE_CHUNK.get(), owner, level);
    }

    @Override
    protected Item getDefaultItem() {
        return Items.PACKED_ICE;
    }

    @Override
    protected double getDefaultGravity() {
        return 0.04;
    }

    @Override
    protected void onHit(HitResult result) {
        super.onHit(result);
        if (this.level().isClientSide) {
            return;
        }
        Entity owner = this.getOwner();
        for (LivingEntity living : this.level().getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(2.5),
                e -> e != owner && (!(owner instanceof Mob mob) || MutantCombat.canHarm(mob, e)))) {
            if (this.distanceToSqr(living) > 7.0) {
                continue;
            }
            if (living.hurt(this.damageSources().thrown(this, owner), 8.0F)) {
                living.setTicksFrozen(Math.min(living.getTicksFrozen() + 120, living.getTicksRequiredToFreeze() + 40));
                living.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 80, 1));
            }
        }
        this.playSound(SoundEvents.GLASS_BREAK, 1.5F, 0.6F);
        if (this.level() instanceof net.minecraft.server.level.ServerLevel level) {
            level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.PACKED_ICE.defaultBlockState()),
                    this.getX(), this.getY(), this.getZ(), 40, 0.6, 0.4, 0.6, 0.2);
            level.sendParticles(ParticleTypes.SNOWFLAKE, this.getX(), this.getY(), this.getZ(), 20, 1.0, 0.5, 1.0, 0.05);
        }
        this.discard();
    }
}
