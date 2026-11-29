package nadiendev.umc.mutants.extra.drownedspider.entity;

import java.util.EnumSet;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

/**
 * Base of the Mutant Drowned and the Mutant Spider: a big monster with one special action at a time (a smash, a roar, a
 * leap...). The action is synced to the clients, which play the matching animation from its first tick; the server
 * runs its effects tick by tick and ends it after its duration.
 */
public abstract class ActionMutant extends Monster {

    public static final int NONE = 0;
    private static final EntityDataAccessor<Byte> DATA_ACTION = SynchedEntityData.defineId(ActionMutant.class, EntityDataSerializers.BYTE);

    private int actionTick;

    protected ActionMutant(EntityType<? extends ActionMutant> type, Level level) {
        super(type, level);
        this.xpReward = 30;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_ACTION, (byte) NONE);
    }

    public int getAction() {
        return this.entityData.get(DATA_ACTION);
    }

    /** Ticks since the current action started (on both sides). */
    public int getActionTick() {
        return this.actionTick;
    }

    public boolean isActing() {
        return this.getAction() != NONE;
    }

    protected void startAction(int action) {
        this.entityData.set(DATA_ACTION, (byte) action);
        this.actionTick = 0;
    }

    protected void stopAction() {
        this.entityData.set(DATA_ACTION, (byte) NONE);
        this.actionTick = 0;
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (DATA_ACTION.equals(key)) {
            this.actionTick = 0;
        }
    }

    /** How many ticks {@code action} lasts at most. */
    protected abstract int actionDuration(int action);

    /** Server side, every tick of {@code action} (the first call has {@code tick} 1). */
    protected abstract void tickAction(int action, int tick);

    @Override
    public void tick() {
        super.tick();
        int action = this.getAction();
        if (action == NONE) {
            return;
        }
        this.actionTick++;
        if (!this.level().isClientSide && this.isAlive()) {
            this.tickAction(action, this.actionTick);
            if (this.getAction() == action && this.actionTick >= this.actionDuration(action)) {
                this.stopAction();
            }
        }
    }

    /** Turns to face the target at once, for the moment an attack is released. */
    protected void faceTarget() {
        LivingEntity target = this.getTarget();
        if (target != null) {
            this.getLookControl().setLookAt(target, 30.0F, 30.0F);
            double dx = target.getX() - this.getX();
            double dz = target.getZ() - this.getZ();
            float yaw = (float) (Math.atan2(dz, dx) * (180.0 / Math.PI)) - 90.0F;
            this.setYRot(yaw);
            this.yBodyRot = yaw;
            this.yHeadRot = yaw;
        }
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
        return this.getBoundingBox().inflate(2.0);
    }

    @Override
    protected boolean canRide(Entity entity) {
        return false;
    }

    /** Holds the mutant in place (turning to its target) while an action plays. */
    protected class ActionGoal extends Goal {

        public ActionGoal() {
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK, Flag.JUMP));
        }

        @Override
        public boolean canUse() {
            return ActionMutant.this.isActing();
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void start() {
            ActionMutant.this.getNavigation().stop();
        }

        @Override
        public void tick() {
            LivingEntity target = ActionMutant.this.getTarget();
            if (target != null) {
                ActionMutant.this.getLookControl().setLookAt(target, 30.0F, 30.0F);
            }
        }
    }
}
