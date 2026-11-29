package nadiendev.umc.mutants.bosses.twilight;

import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import nadiendev.umc.mutants.bosses.common.BossFx;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import twilightforest.init.TFStructures;
import twilightforest.world.components.structures.finalcastle.FinalCastleBossGazeboComponent;

/**
 * Places Mutant Thor in the throne room of the Final Castle. Twilight Forest 4.8 builds the boss room on top of the
 * castle keep as a {@link FinalCastleBossGazeboComponent} piece (its final boss spawner never spawns anything), so the
 * trigger is the piece itself: the first time a survival player walks into that room, Thor appears in the middle of it.
 * This does not depend on blocks of the template, survives structure changes that keep the piece, and works for castles
 * generated before this mod was added. Each castle (keyed by its start chunk) gets one Thor.
 */
public final class ThorArena extends SavedData {

    private static final String NAME = "umc_mutant_thor";

    private final LongSet spawned = new LongOpenHashSet();

    private static ThorArena get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(new SavedData.Factory<>(ThorArena::new, ThorArena::load, null), NAME);
    }

    private static ThorArena load(CompoundTag tag, HolderLookup.Provider registries) {
        ThorArena arena = new ThorArena();
        for (long key : tag.getLongArray("Spawned")) {
            arena.spawned.add(key);
        }
        return arena;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        tag.putLongArray("Spawned", this.spawned.toLongArray());
        return tag;
    }

    /** Lets a castle spawn its Thor again (when Thor was removed by peaceful difficulty). */
    public static void forget(ServerLevel level, long castle) {
        ThorArena arena = get(level);
        if (arena.spawned.remove(castle)) {
            arena.setDirty();
        }
    }

    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || player.tickCount % 40 != 0 || player.isSpectator() || player.isCreative()) {
            return;
        }
        ServerLevel level = player.serverLevel();
        if (level.getDifficulty() == net.minecraft.world.Difficulty.PEACEFUL) {
            return;
        }
        BlockPos pos = player.blockPosition();
        StructureStart start = level.structureManager().getStructureWithPieceAt(pos, holder -> holder.is(TFStructures.FINAL_CASTLE));
        if (!start.isValid()) {
            return;
        }
        for (StructurePiece piece : start.getPieces()) {
            if (piece instanceof FinalCastleBossGazeboComponent && piece.getBoundingBox().inflatedBy(2).isInside(pos)) {
                spawnThor(level, start, piece.getBoundingBox());
                return;
            }
        }
    }

    private static void spawnThor(ServerLevel level, StructureStart start, BoundingBox room) {
        long key = start.getChunkPos().toLong();
        ThorArena arena = get(level);
        if (arena.spawned.contains(key)) {
            return;
        }
        MutantThor thor = TwilightBosses.MUTANT_THOR.get().create(level);
        if (thor == null) {
            return;
        }
        BlockPos center = room.getCenter();
        double y = BossFx.groundY(level, new Vec3(center.getX() + 0.5, room.minY() + 4, center.getZ() + 0.5), 8);
        thor.moveTo(center.getX() + 0.5, y, center.getZ() + 0.5, level.random.nextFloat() * 360.0F, 0.0F);
        thor.finalizeSpawn(level, level.getCurrentDifficultyAt(center), MobSpawnType.STRUCTURE, null);
        thor.setArena(room, key);
        thor.setPersistenceRequired();
        level.addFreshEntity(thor);
        arena.spawned.add(key);
        arena.setDirty();
        BossFx.lightning(level, thor.position(), true, null);
        level.sendParticles(ParticleTypes.ELECTRIC_SPARK, thor.getX(), thor.getY() + 2, thor.getZ(), 80, 1.5, 2.0, 1.5, 0.2);
        level.playSound(null, center, SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.HOSTILE, 6.0F, 0.6F);
    }
}
