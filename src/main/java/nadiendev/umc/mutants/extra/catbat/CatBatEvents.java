package nadiendev.umc.mutants.extra.catbat;

import java.util.List;
import nadiendev.umc.mutants.endgame.creatures.item.EndgamePowers;
import nadiendev.umc.mutants.extra.catbat.entity.MutantCat;
import nadiendev.umc.mutants.extra.catbat.item.ProwlerClawsItem;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.Phantom;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingFallEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/**
 * Game events of the Mutant Cat and its claws: creepers flee from both, phantoms keep away from both, the claws stop fall
 * damage and their pounce slams the ground on landing.
 */
public final class CatBatEvents {

    private static final double PHANTOM_RANGE = 16.0;
    private static final float SLAM_DAMAGE = 12.0F;
    private static final double SLAM_RADIUS = 3.5;

    private CatBatEvents() {
    }

    static void register(IEventBus bus) {
        bus.addListener(CatBatEvents::onJoin);
        bus.addListener(CatBatEvents::onEntityTick);
        bus.addListener(CatBatEvents::onPlayerTick);
        bus.addListener(CatBatEvents::onFall);
    }

    /** Creepers fear the Mutant Cat like they fear cats, and players with the Prowler Claws in hand. */
    private static void onJoin(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide() || !(event.getEntity() instanceof Creeper creeper)) {
            return;
        }
        creeper.goalSelector.addGoal(3, new AvoidEntityGoal<>(creeper, MutantCat.class, 10.0F, 1.0, 1.3));
        creeper.goalSelector.addGoal(3, new AvoidEntityGoal<>(creeper, Player.class, 6.0F, 1.0, 1.2,
                living -> living instanceof Player player && ProwlerClawsItem.holds(player)));
    }

    /** Phantoms that come near a Mutant Cat or a player with the claws drop their target and fly off. */
    private static void onEntityTick(EntityTickEvent.Pre event) {
        if (!(event.getEntity() instanceof Phantom phantom) || phantom.level().isClientSide) {
            return;
        }
        if (phantom.getTarget() == null && phantom.tickCount % 10 != 0) {
            return;
        }
        LivingEntity scare = scarer(phantom);
        if (scare == null) {
            return;
        }
        phantom.setTarget(null);
        Vec3 away = phantom.position().subtract(scare.position());
        away = away.lengthSqr() < 1.0E-4 ? new Vec3(0.0, 1.0, 0.0) : away.normalize();
        phantom.setDeltaMovement(phantom.getDeltaMovement().add(away.x * 0.3, 0.25, away.z * 0.3));
    }

    private static LivingEntity scarer(Phantom phantom) {
        List<MutantCat> cats = phantom.level().getEntitiesOfClass(MutantCat.class, phantom.getBoundingBox().inflate(PHANTOM_RANGE), LivingEntity::isAlive);
        if (!cats.isEmpty()) {
            return cats.get(0);
        }
        for (Player player : phantom.level().players()) {
            if (player.distanceToSqr(phantom) <= PHANTOM_RANGE * PHANTOM_RANGE && ProwlerClawsItem.holds(player)) {
                return player;
            }
        }
        return null;
    }

    /** The pounce of the claws: landing slams every foe around. */
    private static void onPlayerTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        if (!(player.level() instanceof ServerLevel level)) {
            return;
        }
        CompoundTag data = player.getPersistentData();
        if (!data.contains(ProwlerClawsItem.POUNCE_TAG)) {
            return;
        }
        long elapsed = level.getGameTime() - data.getLong(ProwlerClawsItem.POUNCE_TAG);
        if (elapsed > 100 || elapsed < 0) {
            data.remove(ProwlerClawsItem.POUNCE_TAG);
            return;
        }
        if (elapsed < 4 || !player.onGround() && !player.isInWater()) {
            return;
        }
        data.remove(ProwlerClawsItem.POUNCE_TAG);
        for (LivingEntity living : level.getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(SLAM_RADIUS, 1.5, SLAM_RADIUS),
                e -> e.distanceToSqr(player) <= SLAM_RADIUS * SLAM_RADIUS && EndgamePowers.isFoe(player, e))) {
            if (living.hurt(level.damageSources().playerAttack(player), SLAM_DAMAGE)) {
                living.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 1), player);
                Vec3 away = living.position().subtract(player.position());
                away = new Vec3(away.x, 0.0, away.z);
                if (away.lengthSqr() > 1.0E-4) {
                    away = away.normalize();
                    living.push(away.x * 0.7, 0.35, away.z * 0.7);
                    living.hurtMarked = true;
                }
            }
        }
        level.sendParticles(ParticleTypes.SWEEP_ATTACK, player.getX(), player.getY() + 0.5, player.getZ(), 6, 1.5, 0.2, 1.5, 0.0);
        level.sendParticles(ParticleTypes.POOF, player.getX(), player.getY() + 0.1, player.getZ(), 20, 1.5, 0.1, 1.5, 0.05);
        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, 1.2F, 0.6F);
        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.CAT_HISS, SoundSource.PLAYERS, 1.0F, 0.5F);
    }

    /** A cat always lands on its feet: no fall damage with the claws in hand or during a pounce. */
    private static void onFall(LivingFallEvent event) {
        if (event.getEntity() instanceof Player player
                && (ProwlerClawsItem.holds(player) || player.getPersistentData().contains(ProwlerClawsItem.POUNCE_TAG))) {
            event.setDamageMultiplier(0.0F);
        }
    }
}
