package nadiendev.umc.mutants.replacement;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.FinalizeSpawnEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

/**
 * Every creature or boss that has a mutant has a 1% chance of appearing as its mutant instead. The roll happens once,
 * when the entity first joins the world; entities loaded from a save, spawned with eggs or commands, or created by a
 * conversion are never replaced. The replacement is added on the next tick, never inside the join event.
 */
public final class MutantReplacement {

    public static final double CHANCE = 0.01;

    /** Set on every entity that already had its roll, so it never rolls twice. */
    private static final String ROLLED = "umc_mutant_rolled";

    /** Creates the mutant that takes the place of {@code original}, or null to keep the original after all. */
    @FunctionalInterface
    public interface Replacer {
        @Nullable
        Entity replace(ServerLevel level, Mob original);
    }

    private record Rule(Predicate<Mob> condition, Replacer replacer, boolean conditional) {
    }

    private record Pending(ServerLevel level, Entity mutant) {
    }

    private static final Map<ResourceLocation, List<Rule>> RULES = new HashMap<>();
    private static final Queue<Pending> PENDING = new ArrayDeque<>();

    private MutantReplacement() {
    }

    public static void init(IEventBus modBus) {
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, MutantReplacement::onFinalizeSpawn);
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, MutantReplacement::onJoin);
        NeoForge.EVENT_BUS.addListener(MutantReplacement::onLevelTick);
        // The mutants Mutant Monsters already has.
        register(id("minecraft", "zombie"), id("mutantmonsters", "mutant_zombie"));
        register(id("minecraft", "skeleton"), id("mutantmonsters", "mutant_skeleton"));
        register(id("minecraft", "creeper"), id("mutantmonsters", "mutant_creeper"));
        register(id("minecraft", "enderman"), id("mutantmonsters", "mutant_enderman"));
        register(id("minecraft", "snow_golem"), id("mutantmonsters", "mutant_snow_golem"));
    }

    /**
     * {@code base} may appear as {@code mutant}; both are looked up by id, so they can belong to any mod. This rule has
     * no condition, so it is only used when none of the rules with a condition apply.
     */
    public static void register(ResourceLocation base, ResourceLocation mutant) {
        RULES.computeIfAbsent(base, key -> new ArrayList<>())
                .add(new Rule(original -> true, (level, original) -> spawnInPlace(level, original, mutant), false));
    }

    /** {@code base} may appear as {@code mutant}, but only when {@code condition} holds (a biome, for instance). */
    public static void register(ResourceLocation base, Predicate<Mob> condition, ResourceLocation mutant) {
        register(base, condition, (level, original) -> spawnInPlace(level, original, mutant));
    }

    /** A rule with its own way of creating the mutant, for bosses that need more than taking the same place. */
    public static void register(ResourceLocation base, Predicate<Mob> condition, Replacer replacer) {
        List<Rule> rules = RULES.computeIfAbsent(base, key -> new ArrayList<>());
        // Rules with a condition go before the rules without one, so a zombie in a cold biome becomes the frozen mutant
        // and not the plain one.
        int index = 0;
        while (index < rules.size() && rules.get(index).conditional()) {
            index++;
        }
        rules.add(index, new Rule(condition, replacer, true));
    }

    /** Marks an entity so it is never replaced, for mutants and for entities made by this mod. */
    public static void markRolled(Entity entity) {
        entity.getPersistentData().putBoolean(ROLLED, true);
    }

    /** Creates {@code mutant} where {@code original} stands, facing the same way, with its name and persistence. */
    @Nullable
    public static Entity spawnInPlace(ServerLevel level, Mob original, ResourceLocation mutant) {
        EntityType<?> type = BuiltInRegistries.ENTITY_TYPE.getOptional(mutant).orElse(null);
        if (type == null) {
            return null;
        }
        Entity entity = type.create(level);
        if (entity == null) {
            return null;
        }
        entity.moveTo(original.getX(), original.getY(), original.getZ(), original.getYRot(), original.getXRot());
        if (original.hasCustomName()) {
            entity.setCustomName(original.getCustomName());
        }
        if (entity instanceof Mob mob) {
            mob.finalizeSpawn(level, level.getCurrentDifficultyAt(mob.blockPosition()), MobSpawnType.EVENT, null);
            if (original.isPersistenceRequired()) {
                mob.setPersistenceRequired();
            }
        }
        markRolled(entity);
        return entity;
    }

    private static ResourceLocation id(String namespace, String path) {
        return ResourceLocation.fromNamespaceAndPath(namespace, path);
    }

    private static void onFinalizeSpawn(FinalizeSpawnEvent event) {
        MobSpawnType type = event.getSpawnType();
        if (type == MobSpawnType.SPAWN_EGG || type == MobSpawnType.COMMAND || type == MobSpawnType.CONVERSION
                || type == MobSpawnType.BUCKET || type == MobSpawnType.EVENT) {
            markRolled(event.getEntity());
        }
    }

    private static void onJoin(EntityJoinLevelEvent event) {
        if (event.loadedFromDisk() || event.isCanceled() || !(event.getLevel() instanceof ServerLevel level)
                || !(event.getEntity() instanceof Mob mob)) {
            return;
        }
        if (mob.getPersistentData().getBoolean(ROLLED)) {
            return;
        }
        markRolled(mob);
        List<Rule> rules = RULES.get(BuiltInRegistries.ENTITY_TYPE.getKey(mob.getType()));
        if (rules == null || level.getRandom().nextDouble() >= CHANCE) {
            return;
        }
        for (Rule rule : rules) {
            if (!rule.condition().test(mob)) {
                continue;
            }
            Entity mutant = rule.replacer().replace(level, mob);
            if (mutant != null) {
                event.setCanceled(true);
                PENDING.add(new Pending(level, mutant));
            }
            return;
        }
    }

    private static void onLevelTick(LevelTickEvent.Post event) {
        if (PENDING.isEmpty() || !(event.getLevel() instanceof ServerLevel level)) {
            return;
        }
        int count = PENDING.size();
        for (int i = 0; i < count; i++) {
            Pending pending = PENDING.poll();
            if (pending.level() == level) {
                level.addFreshEntity(pending.mutant());
            } else {
                PENDING.add(pending);
            }
        }
    }
}
