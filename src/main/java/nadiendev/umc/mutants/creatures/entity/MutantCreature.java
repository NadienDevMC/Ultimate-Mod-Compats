package nadiendev.umc.mutants.creatures.entity;

import fuzs.mutantmonsters.world.entity.AdditionalSpawnDataEntity;
import fuzs.mutantmonsters.world.entity.EntityAnimation;
import fuzs.mutantmonsters.world.entity.ai.goal.HurtByNearestTargetGoal;
import fuzs.mutantmonsters.world.entity.mutant.AbstractMutantMonster;
import fuzs.mutantmonsters.world.level.SeismicWave;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.server.level.ServerEntity;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

/**
 * The base of the hostile mutant creatures: a Mutant Monsters mutant with its animation state, the spawn data that
 * carries it to the clients, seismic waves and deeper voices.
 */
public abstract class MutantCreature extends AbstractMutantMonster implements MutantAnimated {

    protected final List<SeismicWave> waves = new ArrayList<>();
    private EntityAnimation animation = EntityAnimation.NONE;
    private int animationTick;
    /** Ticks until the mob may pick another special attack on its own. */
    protected int specialCooldown = 40;

    protected MutantCreature(EntityType<? extends MutantCreature> type, Level level) {
        super(type, level);
        this.xpReward = 30;
    }

    @Override
    protected void registerGoals() {
        PlayAnimationGoal.addAll(this, this.goalSelector);
        this.registerCombatGoals();
        this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 1.0));
        this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(0, new HurtByNearestTargetGoal(this).setAlertOthers());
        this.targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(this, Player.class, true).setUnseenMemoryTicks(300));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, IronGolem.class, true));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, AbstractVillager.class, true));
    }

    /** The movement and melee goals, between the animations and the idle goals. */
    protected abstract void registerCombatGoals();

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
        this.turnBodyToHead(this.isAnimationPlaying() ? 0.25F : 0.1F);
        if (!this.level().isClientSide) {
            if (this.specialCooldown > 0) {
                this.specialCooldown--;
            }
            this.tickWaves();
        }
    }

    /** Hurts what stands on the next seismic wave; mutants with waves override it with their own damage. */
    protected void tickWaves() {
        MutantCombat.tickWaves(this, this.waves, (float) this.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE) * 0.6F, living -> {
        });
    }

    /** Big mutants turn their body slowly after their head, like the Mutant Monsters ones. */
    private void turnBodyToHead(float speed) {
        float yaw = this.yHeadRot - this.yBodyRot;
        while (yaw < -180.0F) {
            yaw += 360.0F;
        }
        while (yaw >= 180.0F) {
            yaw -= 360.0F;
        }
        this.yBodyRot += yaw * speed;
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
        return 1.5F;
    }

    @Override
    public int getMaxSpawnClusterSize() {
        return 1;
    }

    @Override
    public AABB getBoundingBoxForCulling() {
        return this.getBoundingBox().inflate(1.5);
    }

    @Override
    protected boolean canRide(Entity entity) {
        return false;
    }

    /** Whether a special attack may start now, and starts its cooldown when it does. */
    protected boolean trySpecial(EntityAnimation animation, int cooldown) {
        if (this.specialCooldown > 0 || !this.tryAnimation(animation)) {
            return false;
        }
        this.specialCooldown = cooldown;
        return true;
    }

    /** Helper for subclasses that keep the default melee: the hostile mutants approach with {@link Monster} speed. */
    protected double distanceToTargetSqr() {
        return this.getTarget() == null ? Double.MAX_VALUE : this.distanceToSqr(this.getTarget());
    }
}
