package nadiendev.umc.mutants.bosses.twilight.entity;

import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import org.joml.Vector3f;
import twilightforest.init.TFItems;

/** The red energy grenade of the Carminite Cannon: bursts on impact without breaking blocks. */
public class CarminiteGrenade extends ThrowableItemProjectile {

    private static final DustParticleOptions RED = new DustParticleOptions(new Vector3f(0.9F, 0.05F, 0.1F), 1.5F);

    public CarminiteGrenade(EntityType<? extends CarminiteGrenade> type, Level level) {
        super(type, level);
    }

    public CarminiteGrenade(EntityType<? extends CarminiteGrenade> type, LivingEntity owner, Level level) {
        super(type, owner, level);
    }

    @Override
    protected Item getDefaultItem() {
        return TFItems.CARMINITE.get();
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide) {
            this.level().addParticle(RED, this.getX(), this.getY(), this.getZ(), 0, 0, 0);
        }
    }

    @Override
    protected double getDefaultGravity() {
        return 0.02;
    }

    @Override
    protected void onHit(HitResult result) {
        super.onHit(result);
        if (!this.level().isClientSide) {
            this.level().explode(this, this.damageSources().explosion(this, this.getOwner()), null,
                    this.getX(), this.getY(), this.getZ(), 2.5F, false, Level.ExplosionInteraction.NONE);
            ((ServerLevel) this.level()).sendParticles(RED, this.getX(), this.getY(), this.getZ(), 40, 1.0, 1.0, 1.0, 0.1);
            this.discard();
        }
    }
}
