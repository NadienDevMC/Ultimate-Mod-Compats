package nadiendev.umc.mutants.creatures.entity;

import fuzs.mutantmonsters.world.entity.AdditionalSpawnDataEntity;
import fuzs.mutantmonsters.world.entity.EntityAnimation;
import fuzs.mutantmonsters.world.entity.ai.goal.MutantMeleeAttackGoal;
import fuzs.mutantmonsters.world.level.SeismicWave;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerEntity;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.goal.target.TargetGoal;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.animal.AbstractGolem;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

/**
 * Mutant Iron Golem: a towering guardian with fists like anvils. Wild ones protect villages and fight back when hurt.
 * The one you create with Mythical A is your friend: it follows you, defends you and smashes whatever attacks you.
 * Iron heals it.
 */
public class MutantIronGolem extends AbstractGolem implements MutantAnimated, OwnableEntity {

    public static final EntityAnimation SMASH = new EntityAnimation(26);
    public static final EntityAnimation UPPERCUT = new EntityAnimation(20);
    public static final EntityAnimation STOMP = new EntityAnimation(30);
    private static final EntityAnimation[] ANIMATIONS = {SMASH, UPPERCUT, STOMP};
    private static final EntityDataAccessor<Optional<UUID>> OWNER = SynchedEntityData.defineId(MutantIronGolem.class, EntityDataSerializers.OPTIONAL_UUID);

    private final List<SeismicWave> waves = new ArrayList<>();
    private EntityAnimation animation = EntityAnimation.NONE;
    private int animationTick;
    private int specialCooldown = 40;

    public MutantIronGolem(EntityType<? extends MutantIronGolem> type, Level level) {
        super(type, level);
        this.xpReward = 30;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 260.0)
                .add(Attributes.ATTACK_DAMAGE, 20.0)
                .add(Attributes.ARMOR, 10.0)
                .add(Attributes.MOVEMENT_SPEED, 0.28)
                .add(Attributes.FOLLOW_RANGE, 32.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0)
                .add(Attributes.STEP_HEIGHT, 1.0);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(OWNER, Optional.empty());
    }

    @Override
    protected void registerGoals() {
        PlayAnimationGoal.addAll(this, this.goalSelector);
        this.goalSelector.addGoal(1, new MutantMeleeAttackGoal(this, 1.1).setMaxAttackTick(0));
        this.goalSelector.addGoal(3, new FollowFriendGoal(this));
        this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.7));
        this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new DefendFriendGoal(this));
        this.targetSelector.addGoal(2, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, Mob.class, 5, false, false,
                living -> living instanceof Enemy && !(living instanceof Creeper)));
    }

    @Nullable
    @Override
    public UUID getOwnerUUID() {
        return this.entityData.get(OWNER).orElse(null);
    }

    /** Makes the player with {@code friend} as id the friend of this golem. */
    public void befriend(UUID friend) {
        this.entityData.set(OWNER, Optional.of(friend));
        this.setPersistenceRequired();
        this.setTarget(null);
    }

    @Override
    public boolean canAttack(LivingEntity target) {
        if (target instanceof Player player && player.getUUID().equals(this.getOwnerUUID())) {
            return false;
        }
        return super.canAttack(target);
    }

    @Override
    public boolean isAlliedTo(Entity entity) {
        if (this.getOwnerUUID() != null && (entity.getUUID().equals(this.getOwnerUUID())
                || entity instanceof OwnableEntity ownable && this.getOwnerUUID().equals(ownable.getOwnerUUID()))) {
            return true;
        }
        return super.isAlliedTo(entity);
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
    public EntityAnimation[] getAnimations() {
        return ANIMATIONS;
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
        if (!this.level().isClientSide) {
            if (this.specialCooldown > 0) {
                this.specialCooldown--;
            }
            MutantCombat.tickWaves(this, this.waves, (float) this.getAttributeValue(Attributes.ATTACK_DAMAGE) * 0.5F, living -> {
            });
        }
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        if (!this.isAnimationPlaying()) {
            this.tryAnimation(this.random.nextInt(3) == 0 ? UPPERCUT : SMASH);
        }
        return true;
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        LivingEntity target = this.getTarget();
        if (target != null && !this.isAnimationPlaying() && this.specialCooldown <= 0 && this.onGround()
                && this.distanceToSqr(target) < 64.0 && this.random.nextInt(30) == 0) {
            this.tryAnimation(STOMP);
            this.specialCooldown = 120;
        }
    }

    @Override
    public void onAnimationTick(EntityAnimation animation, int tick) {
        float damage = (float) this.getAttributeValue(Attributes.ATTACK_DAMAGE);
        if (animation == SMASH) {
            if (tick == 11) {
                this.playSound(SoundEvents.IRON_GOLEM_ATTACK, 2.0F, 0.5F);
                this.playSound(SoundEvents.ANVIL_LAND, 0.6F, 0.6F);
                MutantCombat.strike(this, 3.5, 70.0F, damage, living -> MutantCombat.knock(living, this.position(), 1.0, 0.4));
                MutantCombat.wavesAtTarget(this, this.waves, 2.0, 5.0);
            }
        } else if (animation == UPPERCUT) {
            if (tick == 9) {
                this.playSound(SoundEvents.IRON_GOLEM_ATTACK, 2.0F, 0.6F);
                MutantCombat.strike(this, 3.2, 50.0F, damage * 0.8F, living -> MutantCombat.knock(living, this.position(), 0.3, 1.4));
            }
        } else if (animation == STOMP) {
            if (tick == 6) {
                this.playSound(SoundEvents.IRON_GOLEM_HURT, 2.0F, 0.4F);
            }
            if (tick == 16) {
                this.playSound(SoundEvents.GENERIC_EXPLODE.value(), 1.0F, 0.6F);
                BlockState ground = this.getBlockStateOn();
                MutantCombat.particles(this, new BlockParticleOption(ParticleTypes.BLOCK, ground.isAir() ? Blocks.DIRT.defaultBlockState() : ground),
                        this.position(), 80, 2.0, 0.3);
                MutantCombat.ring(this, this.waves, 6.0);
            }
        }
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        float heal = stack.is(Items.IRON_INGOT) ? 25.0F : stack.is(Items.IRON_BLOCK) ? 120.0F : 0.0F;
        if (heal <= 0.0F || this.getHealth() >= this.getMaxHealth()) {
            return super.mobInteract(player, hand);
        }
        this.heal(heal);
        this.playSound(SoundEvents.IRON_GOLEM_REPAIR, 1.0F, 0.6F);
        stack.consume(1, player);
        return InteractionResult.sidedSuccess(this.level().isClientSide);
    }

    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket(ServerEntity serverEntity) {
        return AdditionalSpawnDataEntity.getPacket(this, serverEntity);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        if (this.getOwnerUUID() != null) {
            tag.putUUID("Owner", this.getOwnerUUID());
        }
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.hasUUID("Owner")) {
            this.entityData.set(OWNER, Optional.of(tag.getUUID("Owner")));
        }
    }

    @Override
    public float getVoicePitch() {
        return (this.random.nextFloat() - this.random.nextFloat()) * 0.2F + 0.6F;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.IRON_GOLEM_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.IRON_GOLEM_DEATH;
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
        this.playSound(SoundEvents.IRON_GOLEM_STEP, 1.2F, 0.6F);
    }

    @Override
    public boolean causeFallDamage(float distance, float multiplier, DamageSource source) {
        return false;
    }

    @Override
    public AABB getBoundingBoxForCulling() {
        return this.getBoundingBox().inflate(1.5);
    }

    @Override
    protected boolean canRide(Entity entity) {
        return false;
    }

    /** Walks back to its friend when it wanders too far. */
    static class FollowFriendGoal extends Goal {

        private final MutantIronGolem golem;
        private LivingEntity friend;

        FollowFriendGoal(MutantIronGolem golem) {
            this.golem = golem;
            this.setFlags(EnumSet.of(Flag.MOVE));
        }

        @Override
        public boolean canUse() {
            this.friend = this.golem.getOwner();
            return this.friend != null && this.golem.getTarget() == null && this.golem.distanceToSqr(this.friend) > 144.0;
        }

        @Override
        public boolean canContinueToUse() {
            return this.friend != null && this.friend.isAlive() && this.golem.getTarget() == null && this.golem.distanceToSqr(this.friend) > 25.0;
        }

        @Override
        public void tick() {
            this.golem.getLookControl().setLookAt(this.friend, 10.0F, this.golem.getMaxHeadXRot());
            if (this.golem.tickCount % 10 == 0) {
                this.golem.getNavigation().moveTo(this.friend, 1.1);
            }
        }

        @Override
        public void stop() {
            this.golem.getNavigation().stop();
        }
    }

    /** Attacks whatever hurts its friend, or whatever its friend attacks. */
    static class DefendFriendGoal extends TargetGoal {

        private final MutantIronGolem golem;
        private LivingEntity enemy;
        private int timestamp;
        private int hitTimestamp;

        DefendFriendGoal(MutantIronGolem golem) {
            super(golem, false);
            this.golem = golem;
            this.setFlags(EnumSet.of(Flag.TARGET));
        }

        @Override
        public boolean canUse() {
            LivingEntity friend = this.golem.getOwner();
            if (friend == null) {
                return false;
            }
            LivingEntity attacker = friend.getLastHurtByMob();
            if (attacker != null && friend.getLastHurtByMobTimestamp() != this.timestamp) {
                this.enemy = attacker;
                this.timestamp = friend.getLastHurtByMobTimestamp();
            } else if (friend.getLastHurtMob() != null && friend.getLastHurtMobTimestamp() != this.hitTimestamp) {
                this.enemy = friend.getLastHurtMob();
                this.hitTimestamp = friend.getLastHurtMobTimestamp();
                if (this.enemy instanceof Player || this.enemy instanceof OwnableEntity) {
                    return false;
                }
            } else {
                return false;
            }
            return this.enemy != null && this.enemy != this.golem && this.canAttack(this.enemy, TargetingConditions.DEFAULT);
        }

        @Override
        public void start() {
            this.mob.setTarget(this.enemy);
            super.start();
        }
    }
}
