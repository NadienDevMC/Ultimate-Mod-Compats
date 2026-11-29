package nadiendev.umc.mutants.extra.ravagerwarden;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Queue;
import nadiendev.umc.mutants.extra.ravagerwarden.entity.MutantRavager;
import nadiendev.umc.mutants.replacement.MutantReplacement;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.monster.Ravager;
import net.minecraft.world.entity.raid.Raid;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

/**
 * Raid ravagers: the raid spawns them as an event, so {@link MutantReplacement} never rolls them. Every ravager that joins
 * a raid gets its own 1% roll here; on a hit, the next tick, a Mutant Ravager takes its place in the same wave (the raid
 * counts it like any raider) and its rider climbs onto the mutant.
 */
public final class RaidMutants {

    private static final String ROLLED = "umc_raid_mutant_rolled";
    private static final Queue<Ravager> PENDING = new ArrayDeque<>();

    private RaidMutants() {
    }

    static void init() {
        NeoForge.EVENT_BUS.addListener(RaidMutants::onJoin);
        NeoForge.EVENT_BUS.addListener(RaidMutants::onLevelTick);
    }

    private static void onJoin(EntityJoinLevelEvent event) {
        if (event.loadedFromDisk() || event.isCanceled() || !(event.getLevel() instanceof ServerLevel level)
                || event.getEntity().getType() != EntityType.RAVAGER || !(event.getEntity() instanceof Ravager ravager)
                || ravager.getCurrentRaid() == null || ravager.getPersistentData().getBoolean(ROLLED)) {
            return;
        }
        ravager.getPersistentData().putBoolean(ROLLED, true);
        if (level.getRandom().nextDouble() < MutantReplacement.CHANCE) {
            PENDING.add(ravager);
        }
    }

    private static void onLevelTick(LevelTickEvent.Post event) {
        if (PENDING.isEmpty() || !(event.getLevel() instanceof ServerLevel level)) {
            return;
        }
        int count = PENDING.size();
        for (int i = 0; i < count; i++) {
            Ravager ravager = PENDING.poll();
            if (ravager.level() != level) {
                if (!ravager.isRemoved()) {
                    PENDING.add(ravager);
                }
                continue;
            }
            swap(level, ravager);
        }
    }

    private static void swap(ServerLevel level, Ravager ravager) {
        Raid raid = ravager.getCurrentRaid();
        if (ravager.isRemoved() || !ravager.isAlive() || raid == null) {
            return;
        }
        MutantRavager mutant = RavagerWardenRegistry.MUTANT_RAVAGER.get().create(level);
        if (mutant == null) {
            return;
        }
        mutant.moveTo(ravager.getX(), ravager.getY(), ravager.getZ(), ravager.getYRot(), ravager.getXRot());
        mutant.finalizeSpawn(level, level.getCurrentDifficultyAt(mutant.blockPosition()), MobSpawnType.EVENT, null);
        MutantReplacement.markRolled(mutant);
        int wave = ravager.getWave();
        List<Entity> riders = new ArrayList<>(ravager.getPassengers());
        raid.removeFromRaid(ravager, true);
        raid.joinRaid(wave, mutant, null, true);
        level.addFreshEntity(mutant);
        for (Entity rider : riders) {
            rider.stopRiding();
            rider.startRiding(mutant, true);
        }
        ravager.discard();
    }
}
