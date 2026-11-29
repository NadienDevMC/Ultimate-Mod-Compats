package nadiendev.umc.mutants.bosses.common;

import javax.annotation.Nullable;
import nadiendev.umc.mutants.replacement.MutantReplacement;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.portal.DimensionTransition;

/**
 * Base of the mutant bosses that do not belong to Twilight Forest: a monster with a synced attack animation, a boss bar
 * and the usual boss rules (never despawns, no fall damage, no portals).
 */
public abstract class MutantBossMob extends Monster {

    private static final EntityDataAccessor<Integer> ANIMATION = SynchedEntityData.defineId(MutantBossMob.class, EntityDataSerializers.INT);

    public final BossAnimation animation = new BossAnimation(this, ANIMATION);
    protected final ServerBossEvent bossEvent;

    protected MutantBossMob(EntityType<? extends Monster> type, Level level, BossEvent.BossBarColor color) {
        super(type, level);
        this.bossEvent = new ServerBossEvent(this.getDisplayName(), color, BossEvent.BossBarOverlay.PROGRESS);
        this.bossEvent.setDarkenScreen(true);
        this.xpReward = 500;
        this.setPersistenceRequired();
        MutantReplacement.markRolled(this);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(ANIMATION, 0);
    }

    @Override
    public void tick() {
        super.tick();
        this.animation.update();
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        this.bossEvent.setProgress(this.getHealth() / this.getMaxHealth());
    }

    @Override
    public void startSeenByPlayer(ServerPlayer player) {
        super.startSeenByPlayer(player);
        if (this.showsBossBar()) {
            this.bossEvent.addPlayer(player);
        }
    }

    @Override
    public void stopSeenByPlayer(ServerPlayer player) {
        super.stopSeenByPlayer(player);
        this.bossEvent.removePlayer(player);
    }

    /** False to hide the main boss bar (the dragon uses the bar of the dragon fight). */
    protected boolean showsBossBar() {
        return true;
    }

    @Override
    public void setCustomName(@Nullable Component name) {
        super.setCustomName(name);
        this.bossEvent.setName(this.getDisplayName());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.bossEvent.setName(this.getDisplayName());
    }

    @Nullable
    public LivingEntity target() {
        LivingEntity target = this.getTarget();
        return target != null && target.isAlive() ? target : null;
    }

    @Override
    public boolean causeFallDamage(float distance, float multiplier, DamageSource source) {
        return false;
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        return false;
    }

    @Override
    public boolean canUsePortal(boolean allowPassengers) {
        return false;
    }

    @Nullable
    @Override
    public net.minecraft.world.entity.Entity changeDimension(DimensionTransition transition) {
        return null;
    }

    @Override
    protected boolean canRide(net.minecraft.world.entity.Entity vehicle) {
        return false;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    protected float getKnockback(net.minecraft.world.entity.Entity target, DamageSource source) {
        return 1.5F;
    }
}
