package nadiendev.umc.mutants.extra.ravagerwarden.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.MultifaceBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.event.EventHooks;

/**
 * Grows sculk where the Mutant Warden strikes: the ground blocks sculk may replace (the vanilla tag) turn into sculk,
 * sometimes with a sculk vein on top. Only with mob griefing. Never shriekers or sensors, so it never calls more wardens.
 */
public final class SculkGrowth {

    private SculkGrowth() {
    }

    /** Up to {@code tries} blocks of the ground within {@code radius} of {@code center} become sculk. */
    public static void spread(ServerLevel level, Entity source, BlockPos center, int radius, int tries) {
        if (!EventHooks.canEntityGrief(level, source)) {
            return;
        }
        RandomSource random = level.getRandom();
        int grown = 0;
        for (int i = 0; i < tries; i++) {
            BlockPos column = center.offset(random.nextInt(radius * 2 + 1) - radius, 0, random.nextInt(radius * 2 + 1) - radius);
            if (column.distSqr(center) > (double) radius * radius + 1) {
                continue;
            }
            for (int dy = 1; dy >= -3; dy--) {
                BlockPos pos = column.above(dy);
                BlockState state = level.getBlockState(pos);
                BlockPos above = pos.above();
                BlockState over = level.getBlockState(above);
                if (state.is(BlockTags.SCULK_REPLACEABLE) && !state.is(Blocks.SCULK) && !state.hasBlockEntity()
                        && (over.isAir() || over.canBeReplaced())) {
                    level.setBlock(pos, Blocks.SCULK.defaultBlockState(), 3);
                    if (over.isAir() && random.nextInt(4) == 0) {
                        level.setBlock(above, Blocks.SCULK_VEIN.defaultBlockState().setValue(MultifaceBlock.getFaceProperty(Direction.DOWN), true), 3);
                    }
                    level.sendParticles(ParticleTypes.SCULK_CHARGE_POP, pos.getX() + 0.5, pos.getY() + 1.1, pos.getZ() + 0.5, 3, 0.3, 0.1, 0.3, 0.0);
                    grown++;
                    break;
                }
            }
        }
        if (grown > 0) {
            level.playSound(null, center, SoundEvents.SCULK_BLOCK_SPREAD, SoundSource.HOSTILE, 1.5F, 0.8F);
        }
    }
}
