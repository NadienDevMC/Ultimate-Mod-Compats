package nadiendev.umc.mutants.bosses.common;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.EventHooks;

/**
 * Tears blocks out of the ground and pulls them toward a point as falling blocks (the tractor beam of the Void Colossus).
 * Blocks that reach the point are absorbed; blocks still flying when the pull stops fall back down.
 */
public final class BlockMagnet {

    private final Mob owner;
    private final List<FallingBlockEntity> flying = new ArrayList<>();

    public BlockMagnet(Mob owner) {
        this.owner = owner;
    }

    /** Rips one surface block out within {@code radius} of {@code around}; does nothing without mob griefing. */
    public void rip(Vec3 around, int radius, float maxHardness) {
        Level level = this.owner.level();
        if (!BossFx.griefing(this.owner) || this.flying.size() > 24) {
            return;
        }
        RandomSource random = this.owner.getRandom();
        int x = Mth.floor(around.x) + random.nextInt(radius * 2 + 1) - radius;
        int z = Mth.floor(around.z) + random.nextInt(radius * 2 + 1) - radius;
        BlockPos top = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, new BlockPos(x, 0, z)).below();
        if (Math.abs(top.getY() - around.y) > 8) {
            return;
        }
        BlockState state = level.getBlockState(top);
        float hardness = state.getDestroySpeed(level, top);
        if (state.isAir() || hardness < 0 || hardness > maxHardness || state.hasBlockEntity() || !state.getFluidState().isEmpty()
                || !EventHooks.onEntityDestroyBlock(this.owner, top, state)) {
            return;
        }
        FallingBlockEntity block = FallingBlockEntity.fall(level, top, state);
        block.setNoGravity(true);
        block.dropItem = false;
        block.setDeltaMovement(0, 0.4, 0);
        this.flying.add(block);
    }

    /** Steers the flying blocks toward {@code to}; each block that arrives is handed to {@code absorbed}. */
    public void tick(Vec3 to, Consumer<BlockState> absorbed) {
        Iterator<FallingBlockEntity> it = this.flying.iterator();
        while (it.hasNext()) {
            FallingBlockEntity block = it.next();
            if (!block.isAlive()) {
                it.remove();
                continue;
            }
            block.time = 1;
            Vec3 dir = to.subtract(block.position());
            if (dir.lengthSqr() < 4.0) {
                absorbed.accept(block.getBlockState());
                block.discard();
                it.remove();
                continue;
            }
            block.setDeltaMovement(dir.normalize().scale(Math.min(0.9, 0.25 + block.tickCount * 0.02)));
            block.hurtMarked = true;
        }
    }

    /** Lets every flying block fall. */
    public void release() {
        for (FallingBlockEntity block : this.flying) {
            if (block.isAlive()) {
                block.setNoGravity(false);
                block.dropItem = true;
            }
        }
        this.flying.clear();
    }

    public boolean isEmpty() {
        return this.flying.isEmpty();
    }
}
