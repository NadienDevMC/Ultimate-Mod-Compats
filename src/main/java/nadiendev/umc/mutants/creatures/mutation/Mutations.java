package nadiendev.umc.mutants.creatures.mutation;

import fuzs.mutantmonsters.MutantMonsters;
import fuzs.mutantmonsters.config.ServerConfig;
import fuzs.mutantmonsters.init.ModRegistry;
import fuzs.mutantmonsters.world.effect.ChemicalXMobEffect;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import nadiendev.umc.mutants.creatures.MutantCreatureTypes;
import nadiendev.umc.mutants.creatures.entity.MutantCompanion;
import nadiendev.umc.mutants.creatures.entity.MutantIronGolem;
import nadiendev.umc.mutants.replacement.MutantReplacement;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BiomeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * How mobs become mutant creatures. Formula Y and Compound Z turn hostile mobs into their mutants, Mythical A turns
 * friendly ones into companions. Like the skull spirit of Chemical X, the mob shakes for a few seconds and then bursts
 * into its mutant. Chemical X itself also learns the new mutants that do not depend on the biome.
 */
public final class Mutations {

    /** What a mutation item can do. */
    public enum Kind {
        HOSTILE,
        FRIENDLY
    }

    private record Rule(Predicate<Mob> condition, Kind kind, ResourceLocation mutant) {
    }

    private static final class Job {
        final Mob target;
        final EntityType<?> mutant;
        @Nullable
        final UUID player;
        final Kind kind;
        final boolean canFail;
        int ticks;

        Job(Mob target, EntityType<?> mutant, @Nullable UUID player, Kind kind, boolean canFail) {
            this.target = target;
            this.mutant = mutant;
            this.player = player;
            this.kind = kind;
            this.canFail = canFail;
        }
    }

    private static final int DURATION = 90;
    private static final Map<ResourceLocation, List<Rule>> RULES = new LinkedHashMap<>();
    private static final List<Job> JOBS = new ArrayList<>();

    private Mutations() {
    }

    /** {@code base} becomes {@code mutant} with items of {@code kind}, when {@code condition} holds. */
    public static void rule(ResourceLocation base, Predicate<Mob> condition, Kind kind, ResourceLocation mutant) {
        RULES.computeIfAbsent(base, key -> new ArrayList<>()).add(new Rule(condition, kind, mutant));
    }

    /** Whether the mob stands in a cold biome, where snow falls. */
    public static boolean isCold(Mob mob) {
        BlockPos pos = mob.blockPosition();
        Biome biome = mob.level().getBiome(pos).value();
        return biome.coldEnoughToSnow(pos) || mob.level().getBiome(pos).is(BiomeTags.SPAWNS_SNOW_FOXES);
    }

    /** Whether the mob stands in a jungle. */
    public static boolean isJungle(Mob mob) {
        return mob.level().getBiome(mob.blockPosition()).is(BiomeTags.IS_JUNGLE);
    }

    /** The mutant {@code mob} would become with an item of {@code kind}, or null when it has none. */
    @Nullable
    public static EntityType<?> mutantOf(Mob mob, Kind kind) {
        if (mob.isBaby()) {
            return null;
        }
        List<Rule> rules = RULES.get(BuiltInRegistries.ENTITY_TYPE.getKey(mob.getType()));
        if (rules != null) {
            for (Rule rule : rules) {
                if (rule.kind() == kind && rule.condition().test(mob)) {
                    return BuiltInRegistries.ENTITY_TYPE.getOptional(rule.mutant()).orElse(null);
                }
            }
        }
        if (kind == Kind.HOSTILE) {
            // The hostile formulas also work like Chemical X on the mobs Mutant Monsters already mutates.
            try {
                return ChemicalXMobEffect.getMutantOf(mob);
            } catch (RuntimeException exception) {
                return null;
            }
        }
        return null;
    }

    public static boolean isMutating(Mob mob) {
        for (Job job : JOBS) {
            if (job.target == mob) {
                return true;
            }
        }
        return false;
    }

    /** Starts turning {@code target} into {@code mutant}; with {@code canFail} one in four only explodes. */
    public static boolean start(Mob target, EntityType<?> mutant, @Nullable Player player, Kind kind, boolean canFail) {
        if (target.level().isClientSide || isMutating(target)) {
            return false;
        }
        if (kind == Kind.FRIENDLY && player != null && target instanceof OwnableEntity ownable
                && ownable.getOwnerUUID() != null && !ownable.getOwnerUUID().equals(player.getUUID())) {
            return false;
        }
        JOBS.add(new Job(target, mutant, player != null ? player.getUUID() : null, kind, canFail));
        target.playSound(kind == Kind.HOSTILE ? SoundEvents.ZOMBIE_VILLAGER_CURE : SoundEvents.BEACON_ACTIVATE, 1.0F, 0.6F);
        return true;
    }

    public static void onServerTick(ServerTickEvent.Post event) {
        if (event.getServer().getTickCount() % 100 == 0) {
            teachChemicalX();
        }
        if (JOBS.isEmpty()) {
            return;
        }
        Iterator<Job> iterator = JOBS.iterator();
        List<Job> finished = new ArrayList<>();
        while (iterator.hasNext()) {
            Job job = iterator.next();
            if (job.target.isRemoved() || !job.target.isAlive() || !(job.target.level() instanceof ServerLevel)) {
                iterator.remove();
                continue;
            }
            if (++job.ticks >= DURATION) {
                iterator.remove();
                finished.add(job);
            } else {
                shake(job);
            }
        }
        for (Job job : finished) {
            finish(job);
        }
    }

    private static void shake(Job job) {
        Mob target = job.target;
        ServerLevel level = (ServerLevel) target.level();
        target.setDeltaMovement((target.getRandom().nextFloat() - target.getRandom().nextFloat()) * 0.1F, target.getDeltaMovement().y,
                (target.getRandom().nextFloat() - target.getRandom().nextFloat()) * 0.1F);
        target.getNavigation().stop();
        double x = target.getX();
        double y = target.getY() + target.getBbHeight() * 0.5;
        double z = target.getZ();
        if (job.kind == Kind.HOSTILE) {
            level.sendParticles(ModRegistry.SKULL_SPIRIT_PARTICLE_TYPE.value(), x, y, z, 3, target.getBbWidth() * 0.6, target.getBbHeight() * 0.4,
                    target.getBbWidth() * 0.6, 0.02);
        } else {
            level.sendParticles(ParticleTypes.END_ROD, x, y, z, 2, target.getBbWidth() * 0.6, target.getBbHeight() * 0.4, target.getBbWidth() * 0.6, 0.02);
            level.sendParticles(ParticleTypes.HAPPY_VILLAGER, x, y, z, 1, target.getBbWidth() * 0.6, target.getBbHeight() * 0.4, target.getBbWidth() * 0.6, 0.0);
        }
        if (job.ticks % 20 == 0 && job.kind == Kind.HOSTILE) {
            target.hurt(level.damageSources().magic(), 0.0F);
        }
    }

    @SuppressWarnings("unchecked")
    private static void finish(Job job) {
        Mob target = job.target;
        ServerLevel level = (ServerLevel) target.level();
        level.sendParticles(ParticleTypes.EXPLOSION_EMITTER, target.getX(), target.getY() + 0.5, target.getZ(), 1, 0.0, 0.0, 0.0, 0.0);
        level.playSound(null, target.getX(), target.getY(), target.getZ(), SoundEvents.GENERIC_EXPLODE.value(), SoundSource.HOSTILE, 1.5F,
                0.8F + level.getRandom().nextFloat() * 0.2F);
        if (job.canFail && level.getRandom().nextInt(4) == 0) {
            // A failed mutation only hurts the mob and what stands next to it, like Chemical X.
            for (LivingEntity living : level.getEntitiesOfClass(LivingEntity.class, target.getBoundingBox().inflate(2.0))) {
                living.hurt(level.damageSources().magic(), 6.0F);
            }
            return;
        }
        Mob mutant = target.convertTo((EntityType<? extends Mob>) job.mutant, true);
        if (mutant == null) {
            return;
        }
        MutantReplacement.markRolled(mutant);
        mutant.setPersistenceRequired();
        clearSpace(level, mutant);
        if (job.kind == Kind.FRIENDLY && job.player != null) {
            Player player = level.getPlayerByUUID(job.player);
            if (mutant instanceof MutantCompanion companion) {
                if (player != null) {
                    companion.tameBy(player);
                } else {
                    companion.setTame(true, true);
                    companion.setOwnerUUID(job.player);
                }
            } else if (mutant instanceof MutantIronGolem golem) {
                golem.befriend(job.player);
            }
        }
    }

    /** Breaks the soft blocks the bigger mutant would be stuck in, without touching blocks with contents. */
    private static void clearSpace(ServerLevel level, Mob mutant) {
        AABB box = mutant.getBoundingBox();
        for (BlockPos pos : BlockPos.betweenClosed(Mth.floor(box.minX), Mth.floor(mutant.getY()), Mth.floor(box.minZ),
                Mth.floor(box.maxX), Mth.floor(box.maxY), Mth.floor(box.maxZ))) {
            var state = level.getBlockState(pos);
            float hardness = state.getDestroySpeed(level, pos);
            if (!state.isAir() && hardness >= 0.0F && hardness < 5.0F && !state.hasBlockEntity()
                    && !state.getCollisionShape(level, pos).isEmpty()) {
                level.destroyBlock(pos, true);
            }
        }
    }

    public static void onServerStarted(ServerStartedEvent event) {
        JOBS.clear();
        teachChemicalX();
    }

    /**
     * Adds the new mutants to the conversions of Chemical X. The map is rebuilt whenever the Mutant Monsters config
     * reloads, so this runs again every few seconds; entries the player configured are never replaced.
     */
    private static void teachChemicalX() {
        try {
            ServerConfig config = MutantMonsters.CONFIG.get(ServerConfig.class);
            Map<EntityType<?>, EntityType<?>> current = config.mutantXConversions;
            if (current == null || current.containsKey(EntityType.WITHER_SKELETON) && current.containsKey(EntityType.HOGLIN)) {
                return;
            }
            Map<EntityType<?>, EntityType<?>> merged = new HashMap<>(current);
            merged.putIfAbsent(EntityType.WITHER_SKELETON, MutantCreatureTypes.MUTANT_WITHER_SKELETON.get());
            merged.putIfAbsent(EntityType.BLAZE, MutantCreatureTypes.MUTANT_BLAZE.get());
            merged.putIfAbsent(EntityType.SHULKER, MutantCreatureTypes.MUTANT_SHULKER.get());
            merged.putIfAbsent(EntityType.HUSK, MutantCreatureTypes.MUTANT_HUSK.get());
            merged.putIfAbsent(EntityType.HOGLIN, MutantCreatureTypes.MUTANT_HOGLIN.get());
            config.mutantXConversions = Map.copyOf(merged);
        } catch (RuntimeException exception) {
            // The server config of Mutant Monsters is not loaded yet.
        }
    }
}
