package nadiendev.umc.mutants.bosses.twilight.entity;

import nadiendev.umc.mutants.bosses.twilight.MutantLich;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractHurtingProjectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * A runic soul orb of the Archnecromancer. It can be hit back like a ghast fireball; an orb sent back into the
 * Archnecromancer breaks one of its shields.
 */
public class NecroOrb extends AbstractHurtingProjectile {

    public NecroOrb(EntityType<? extends NecroOrb> type, Level level) {
        super(type, level);
        this.accelerationPower = 0.0;
    }

    public NecroOrb(EntityType<? extends NecroOrb> type, LivingEntity owner, Vec3 direction) {
        super(type, owner, direction.normalize(), owner.level());
        this.accelerationPower = 0.0;
        this.setDeltaMovement(direction.normalize().scale(0.55));
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide) {
            for (int i = 0; i < 2; i++) {
                this.level().addParticle(ParticleTypes.SOUL_FIRE_FLAME, this.getRandomX(0.4), this.getRandomY(), this.getRandomZ(0.4), 0, 0, 0);
            }
            this.level().addParticle(ParticleTypes.ENCHANT, this.getX(), this.getY() + 0.2, this.getZ(), 0, 0.1, 0);
        }
        if (this.tickCount > 200) {
            this.discard();
        }
    }

    @Override
    public boolean isPickable() {
        return true;
    }

    @Override
    public float getPickRadius() {
        return 1.0F;
    }

    /** A player hit sends the orb back where they look, and makes it theirs. */
    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (this.isInvulnerableTo(source)) {
            return false;
        }
        Entity attacker = source.getEntity();
        if (attacker instanceof Player player && !this.level().isClientSide) {
            this.setOwner(player);
            this.setDeltaMovement(player.getLookAngle().scale(0.9));
            this.hurtMarked = true;
            this.playSound(SoundEvents.SHIELD_BLOCK, 1.0F, 1.6F);
            return true;
        }
        return false;
    }

    @Override
    protected boolean canHitEntity(Entity target) {
        if (target instanceof MutantLich) {
            return this.getOwner() instanceof Player;
        }
        return super.canHitEntity(target);
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        super.onHitEntity(result);
        if (this.level().isClientSide) {
            return;
        }
        Entity hit = result.getEntity();
        if (hit instanceof MutantLich lich) {
            lich.breakShield(this.getOwner());
        } else if (hit instanceof LivingEntity living) {
            Entity owner = this.getOwner();
            living.hurt(this.damageSources().indirectMagic(this, owner), 8.0F);
            living.addEffect(new MobEffectInstance(MobEffects.WITHER, 80, 1), owner);
        }
    }

    @Override
    protected void onHit(HitResult result) {
        super.onHit(result);
        if (!this.level().isClientSide) {
            this.playSound(SoundEvents.SOUL_ESCAPE.value(), 1.5F, 0.8F);
            ((net.minecraft.server.level.ServerLevel) this.level()).sendParticles(ParticleTypes.SOUL, this.getX(), this.getY(), this.getZ(), 12, 0.3, 0.3, 0.3, 0.05);
            this.discard();
        }
    }

    @Override
    protected boolean shouldBurn() {
        return false;
    }

    @Override
    protected ParticleOptions getTrailParticle() {
        return ParticleTypes.SOUL;
    }

    @Override
    protected float getInertia() {
        return 1.0F;
    }
}
