package nadiendev.umc.mutants.creatures.entity;

import fuzs.mutantmonsters.world.entity.AdditionalSpawnDataEntity;
import fuzs.mutantmonsters.world.entity.EntityAnimation;
import javax.annotation.Nullable;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.server.level.ServerEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

/**
 * The base of the friendly mutants that can become companions: a tamable animal with the Mutant Monsters animation
 * state. Wild ones fight back when hurt; tamed ones sit, follow and defend their owner.
 */
public abstract class MutantCompanion extends TamableAnimal implements MutantAnimated {

    private EntityAnimation animation = EntityAnimation.NONE;
    private int animationTick;
    protected int specialCooldown = 40;

    protected MutantCompanion(EntityType<? extends MutantCompanion> type, Level level) {
        super(type, level);
        this.xpReward = 20;
    }

    @Override
    public EntityAnimation getAnimation() {
        return this.animation;
    }

    @Override
    public void setAnimation(EntityAnimation animation) {
        this.animation = animation;
    }

    @Override
    public int getAnimationTick() {
        return this.animationTick;
    }

    @Override
    public void setAnimationTick(int tick) {
        this.animationTick = tick;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.isAnimationPlaying()) {
            this.animationTick++;
        }
        if (!this.level().isClientSide && this.specialCooldown > 0) {
            this.specialCooldown--;
        }
    }

    protected boolean trySpecial(EntityAnimation animation, int cooldown) {
        if (this.specialCooldown > 0 || !this.tryAnimation(animation)) {
            return false;
        }
        this.specialCooldown = cooldown;
        return true;
    }

    /** The item that tames a wild one, with a one in {@link #tameChance()} chance per item. */
    protected abstract boolean isTamingItem(ItemStack stack);

    protected int tameChance() {
        return 5;
    }

    /** What the companion leaves behind when taming with a bucket, or empty. */
    protected ItemStack tamingRemainder(ItemStack stack) {
        return ItemStack.EMPTY;
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!this.isTame() && this.isTamingItem(stack) && !this.isAngryAt(player)) {
            if (!this.level().isClientSide) {
                ItemStack remainder = this.tamingRemainder(stack);
                this.usePlayerItem(player, hand, stack);
                if (!remainder.isEmpty() && !player.getInventory().add(remainder)) {
                    player.drop(remainder, false);
                }
                if (this.random.nextInt(this.tameChance()) == 0 && !net.neoforged.neoforge.event.EventHooks.onAnimalTame(this, player)) {
                    this.tameBy(player);
                } else {
                    this.level().broadcastEntityEvent(this, (byte) 6);
                }
            }
            return InteractionResult.sidedSuccess(this.level().isClientSide);
        }
        if (this.isTame() && this.isFood(stack) && this.getHealth() < this.getMaxHealth()) {
            if (!this.level().isClientSide) {
                this.usePlayerItem(player, hand, stack);
                this.heal(this.getMaxHealth() * 0.15F);
                this.gameEvent(net.minecraft.world.level.gameevent.GameEvent.EAT, player);
            }
            return InteractionResult.sidedSuccess(this.level().isClientSide);
        }
        if (this.isTame() && this.isOwnedBy(player) && stack.isEmpty()) {
            if (!this.level().isClientSide) {
                this.setOrderedToSit(!this.isOrderedToSit());
                this.jumping = false;
                this.navigation.stop();
                this.setTarget(null);
            }
            return InteractionResult.sidedSuccess(this.level().isClientSide);
        }
        return super.mobInteract(player, hand);
    }

    private boolean isAngryAt(Player player) {
        return this.getTarget() == player;
    }

    /** Makes {@code player} the owner, like taming it. */
    public void tameBy(Player player) {
        this.tame(player);
        this.navigation.stop();
        this.setTarget(null);
        this.setOrderedToSit(false);
        this.setPersistenceRequired();
        this.level().broadcastEntityEvent(this, (byte) 7);
    }

    @Override
    public boolean wantsToAttack(LivingEntity target, LivingEntity owner) {
        if (target instanceof TamableAnimal tamable && tamable.isTame() && tamable.getOwner() == owner) {
            return false;
        }
        return !(target instanceof Player) || owner instanceof Player ownerPlayer && ownerPlayer.canHarmPlayer((Player) target);
    }

    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket(ServerEntity serverEntity) {
        return AdditionalSpawnDataEntity.getPacket(this, serverEntity);
    }

    @Override
    public float getVoicePitch() {
        return (this.random.nextFloat() - this.random.nextFloat()) * 0.2F + 0.6F;
    }

    @Override
    protected float getSoundVolume() {
        return 1.4F;
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob partner) {
        return null;
    }

    @Override
    public boolean canMate(Animal partner) {
        return false;
    }

    @Override
    public boolean canFallInLove() {
        return false;
    }

    @Override
    public AABB getBoundingBoxForCulling() {
        return this.getBoundingBox().inflate(1.0);
    }

    @Override
    protected boolean canRide(Entity entity) {
        return false;
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        return false;
    }
}
