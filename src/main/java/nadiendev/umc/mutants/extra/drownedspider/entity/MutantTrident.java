package nadiendev.umc.mutants.extra.drownedspider.entity;

import nadiendev.umc.mutants.extra.drownedspider.DrownedSpiderTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ThrownTrident;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;

/**
 * The trident of the Mutant Drowned: a vanilla thrown trident (drawn with the vanilla renderer) that cannot be picked
 * up and always flies back to the mutant, after hitting something, after sticking in a block for a moment, or after
 * three seconds in the air. It slows what it hits. When it reaches its owner, the mutant holds it again.
 */
public class MutantTrident extends ThrownTrident {

    /** Ticks in the air before it turns back even without hitting anything. */
    private static final int MAX_FLIGHT = 60;
    /** Ticks a trident without owner (or an owner too far away) lives. */
    private static final int MAX_LIFE = 200;

    public MutantTrident(EntityType<? extends MutantTrident> type, Level level) {
        super(type, level);
        this.pickup = Pickup.DISALLOWED;
    }

    public MutantTrident(Level level, LivingEntity owner) {
        this(DrownedSpiderTypes.MUTANT_TRIDENT.get(), level);
        this.setOwner(owner);
        this.setPos(owner.getX(), owner.getEyeY() - 0.4, owner.getZ());
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        super.onHitEntity(result);
        if (result.getEntity() instanceof LivingEntity living && !this.level().isClientSide) {
            living.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 1), this.getOwner());
        }
        this.startReturning();
    }

    @Override
    public void tick() {
        if (!this.level().isClientSide && !this.isNoPhysics() && (this.inGroundTime > 8 || this.tickCount > MAX_FLIGHT)) {
            this.startReturning();
        }
        super.tick();
        Entity owner = this.getOwner();
        if (owner == null || !owner.isAlive() || this.tickCount > MAX_LIFE) {
            if (!this.level().isClientSide && (this.isNoPhysics() || this.tickCount > MAX_LIFE)) {
                this.discard();
            }
            return;
        }
        if (this.isNoPhysics()) {
            // The same flight home as a Loyalty III trident.
            Vec3 toOwner = owner.getEyePosition().subtract(this.position());
            this.setPosRaw(this.getX(), this.getY() + toOwner.y * 0.045, this.getZ());
            if (this.level().isClientSide) {
                this.yOld = this.getY();
            }
            this.setDeltaMovement(this.getDeltaMovement().scale(0.95).add(toOwner.normalize().scale(0.15)));
            if (!this.level().isClientSide && toOwner.lengthSqr() < 4.0) {
                if (owner instanceof MutantDrowned drowned) {
                    drowned.onTridentBack();
                }
                this.discard();
            }
        }
    }

    private void startReturning() {
        if (!this.isNoPhysics()) {
            this.setNoPhysics(true);
        }
    }

    /** It flies through the drowned it fights alongside. */
    @Override
    protected boolean canHitEntity(Entity target) {
        return super.canHitEntity(target) && !(target instanceof net.minecraft.world.entity.monster.Drowned) && !(target instanceof MutantDrowned);
    }

    @Override
    protected boolean tryPickup(Player player) {
        return false;
    }
}
