package nadiendev.umc.mutants.bosses.twilight;

import javax.annotation.Nullable;
import nadiendev.umc.mutants.bosses.common.BossAnimation;
import nadiendev.umc.mutants.replacement.MutantReplacement;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.core.GlobalPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.util.RandomSource;
import twilightforest.block.BossSpawnerBlock;
import twilightforest.entity.boss.BaseTFBoss;

/**
 * Base of the Twilight Forest mutant bosses. It is a real Twilight Forest boss ({@link BaseTFBoss}), so killing it
 * conquers the landmark, fills the boss chest and puts the spawner back on peaceful exactly like the original. On death
 * it also grants the kill criterion of the original boss progression advancement to everyone in the fight, and on its
 * first tick it removes the boss spawner it came from (the spawner would otherwise spawn the original again).
 */
public abstract class MutantTFBoss extends BaseTFBoss {

    private static final EntityDataAccessor<Integer> ANIMATION = SynchedEntityData.defineId(MutantTFBoss.class, EntityDataSerializers.INT);

    public final BossAnimation animation = new BossAnimation(this, ANIMATION);
    private boolean spawnerCleared;

    protected MutantTFBoss(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.xpReward = 400;
        MutantReplacement.markRolled(this);
    }

    /** The progression advancement of the original boss, or null if it has none. */
    @Nullable
    protected abstract ResourceLocation progressAdvancement();

    /** The criterion of {@link #progressAdvancement()} that killing the original grants. */
    protected abstract String progressCriterion();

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
        if (!this.spawnerCleared) {
            this.spawnerCleared = true;
            GlobalPos home = this.getRestrictionPoint();
            if (home != null && home.dimension() == this.level().dimension()
                    && this.level().getBlockState(home.pos()).getBlock() instanceof BossSpawnerBlock) {
                this.level().removeBlock(home.pos(), false);
            }
        }
    }

    @Override
    public int getHomeRadius() {
        return 30;
    }

    @Override
    public Block getDeathContainer(RandomSource random) {
        return Blocks.CHEST;
    }

    @Nullable
    public LivingEntity target() {
        LivingEntity target = this.getTarget();
        return target != null && target.isAlive() ? target : null;
    }

    @Override
    public void die(DamageSource source) {
        super.die(source);
        ResourceLocation id = this.progressAdvancement();
        if (id == null || !(this.level() instanceof ServerLevel server)) {
            return;
        }
        AdvancementHolder advancement = server.getServer().getAdvancements().get(id);
        if (advancement == null) {
            return;
        }
        for (ServerPlayer player : server.getPlayers(p -> p.distanceToSqr(this) < 96 * 96 || p == this.lastHurtByPlayer)) {
            player.getAdvancements().award(advancement, this.progressCriterion());
        }
    }

    @Override
    public boolean causeFallDamage(float distance, float multiplier, DamageSource source) {
        return false;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("SpawnerCleared", this.spawnerCleared);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.spawnerCleared = tag.getBoolean("SpawnerCleared");
    }

    protected static ResourceLocation tf(String path) {
        return ResourceLocation.fromNamespaceAndPath("twilightforest", path);
    }
}
