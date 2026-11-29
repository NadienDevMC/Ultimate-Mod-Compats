package nadiendev.umc.mutants.bosses.twilight.entity;

import java.util.HashSet;
import java.util.Set;
import nadiendev.umc.mutants.bosses.common.BossFx;
import nadiendev.umc.mutants.bosses.twilight.MutantThor;
import nadiendev.umc.mutants.bosses.twilight.TwilightBosses;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * A thrown Mjölnir. It flies straight through anything (pillars included), hurting everything on its way, then comes
 * back to whoever threw it and hurts everything again. Thrown by a player it chains lightning to nearby enemies.
 */
public class ThrownMjolnir extends Projectile {

    private static final EntityDataAccessor<ItemStack> ITEM = SynchedEntityData.defineId(ThrownMjolnir.class, EntityDataSerializers.ITEM_STACK);
    private static final EntityDataAccessor<Boolean> RETURNING = SynchedEntityData.defineId(ThrownMjolnir.class, EntityDataSerializers.BOOLEAN);

    private final Set<Integer> hit = new HashSet<>();
    private Vec3 start = Vec3.ZERO;
    private double range = 20.0;
    private float damage = 14.0F;
    private boolean chain;
    private boolean fromBoss;

    public ThrownMjolnir(EntityType<? extends ThrownMjolnir> type, Level level) {
        super(type, level);
        this.noPhysics = true;
    }

    /** Throws {@code stack} from {@code owner} toward {@code direction}. */
    public static ThrownMjolnir shoot(LivingEntity owner, ItemStack stack, Vec3 direction, double range, float damage, boolean chain) {
        ThrownMjolnir hammer = new ThrownMjolnir(TwilightBosses.THROWN_MJOLNIR.get(), owner.level());
        hammer.setOwner(owner);
        hammer.entityData.set(ITEM, stack.copy());
        Vec3 from = owner.getEyePosition().subtract(0, 0.3, 0);
        hammer.setPos(from);
        hammer.start = from;
        hammer.range = range;
        hammer.damage = damage;
        hammer.chain = chain;
        hammer.fromBoss = owner instanceof MutantThor;
        hammer.setDeltaMovement(direction.normalize().scale(1.5));
        owner.level().addFreshEntity(hammer);
        return hammer;
    }

    public ItemStack getItem() {
        return this.entityData.get(ITEM);
    }

    public boolean isReturning() {
        return this.entityData.get(RETURNING);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(ITEM, ItemStack.EMPTY);
        builder.define(RETURNING, false);
    }

    @Override
    public void tick() {
        super.tick();
        this.noPhysics = true;
        if (!this.level().isClientSide) {
            Entity owner = this.getOwner();
            if (owner == null || !owner.isAlive() || owner.level() != this.level()) {
                if (!this.fromBoss && !this.getItem().isEmpty()) {
                    this.spawnAtLocation(this.getItem());
                }
                this.discard();
                return;
            }
            if (!this.isReturning() && (this.position().distanceTo(this.start) > this.range || this.tickCount > 60)) {
                this.startReturn();
            }
            if (this.isReturning()) {
                Vec3 to = owner.position().add(0, owner.getBbHeight() * 0.6, 0).subtract(this.position());
                if (to.length() < 1.8) {
                    this.arrive(owner);
                    return;
                }
                this.setDeltaMovement(to.normalize().scale(1.6));
            }
            this.hitAlongPath(owner);
        } else {
            this.level().addParticle(ParticleTypes.ELECTRIC_SPARK, this.getX(), this.getY(), this.getZ(), 0, 0, 0);
        }
        Vec3 motion = this.getDeltaMovement();
        this.setPos(this.getX() + motion.x, this.getY() + motion.y, this.getZ() + motion.z);
    }

    private void startReturn() {
        this.entityData.set(RETURNING, true);
        this.hit.clear();
        this.playSound(SoundEvents.TRIDENT_RETURN, 2.0F, 0.6F);
    }

    private void hitAlongPath(Entity owner) {
        for (LivingEntity victim : this.level().getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(0.8))) {
            if (victim == owner || this.hit.contains(victim.getId()) || !BossFx.canHit(owner, victim)) {
                continue;
            }
            this.hit.add(victim.getId());
            if (victim.hurt(this.damageSources().trident(this, owner), this.damage)) {
                this.playSound(SoundEvents.TRIDENT_HIT, 2.0F, 0.6F);
                if (this.chain) {
                    this.chainLightning(owner, victim);
                }
                if (owner instanceof Player && !this.isReturning()) {
                    this.startReturn();
                }
            }
        }
    }

    /** Lightning jumps from the hit target to up to three enemies near it. */
    private void chainLightning(Entity owner, LivingEntity from) {
        if (!(this.level() instanceof ServerLevel server)) {
            return;
        }
        int jumps = 0;
        for (LivingEntity next : BossFx.victims(owner, from.position(), 6.0)) {
            if (next == from || next == owner || !(next instanceof net.minecraft.world.entity.monster.Enemy) && next != from.getLastHurtByMob()) {
                continue;
            }
            BossFx.line(server, ParticleTypes.ELECTRIC_SPARK, from.position().add(0, 1, 0), next.position().add(0, 1, 0), 0.4);
            BossFx.lightning(server, next.position(), true, null);
            next.hurt(this.damageSources().indirectMagic(this, owner), 6.0F);
            if (++jumps >= 3) {
                break;
            }
        }
        BossFx.lightning(server, from.position(), true, null);
    }

    private void arrive(Entity owner) {
        if (owner instanceof Player player) {
            ItemStack stack = this.getItem();
            if (!stack.isEmpty() && !player.getAbilities().instabuild && !player.getInventory().add(stack)) {
                player.drop(stack, false);
            }
            this.playSound(SoundEvents.TRIDENT_RETURN, 1.0F, 1.0F);
        } else if (owner instanceof MutantThor thor) {
            thor.catchHammer();
        }
        this.discard();
    }

    @Override
    protected boolean canHitEntity(Entity target) {
        return false;
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double distance) {
        return distance < 128 * 128;
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        if (!this.getItem().isEmpty()) {
            tag.put("Item", this.getItem().save(this.registryAccess()));
        }
        tag.putBoolean("Returning", this.isReturning());
        tag.putBoolean("Chain", this.chain);
        tag.putBoolean("FromBoss", this.fromBoss);
        tag.putFloat("Damage", this.damage);
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("Item")) {
            this.entityData.set(ITEM, ItemStack.parse(this.registryAccess(), tag.getCompound("Item")).orElse(ItemStack.EMPTY));
        }
        this.entityData.set(RETURNING, true);
        this.chain = tag.getBoolean("Chain");
        this.fromBoss = tag.getBoolean("FromBoss");
        this.damage = tag.getFloat("Damage");
    }
}
