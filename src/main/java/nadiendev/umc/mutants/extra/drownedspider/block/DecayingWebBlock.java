package nadiendev.umc.mutants.extra.drownedspider.block;

import com.mojang.serialization.MapCodec;
import nadiendev.umc.mutants.extra.drownedspider.DrownedSpiderTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.WebBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * A cobweb spun by the Mutant Spider or the Broodweaver Spinneret: it traps like a cobweb, drops nothing and falls
 * apart on its own after {@link #MIN_LIFE} to {@link #MIN_LIFE} + {@link #EXTRA_LIFE} ticks. The removal is a scheduled
 * block tick, so it is saved with the chunk and still happens after a restart.
 */
public class DecayingWebBlock extends WebBlock {

    public static final MapCodec<DecayingWebBlock> CODEC = simpleCodec(DecayingWebBlock::new);
    public static final int MIN_LIFE = 100;
    public static final int EXTRA_LIFE = 60;

    public DecayingWebBlock(Properties properties) {
        super(properties);
    }

    @Override
    @SuppressWarnings({"unchecked", "rawtypes"})
    public MapCodec<WebBlock> codec() {
        return (MapCodec) CODEC;
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        super.onPlace(state, level, pos, oldState, movedByPiston);
        if (!level.isClientSide && !oldState.is(this)) {
            level.scheduleTick(pos, this, MIN_LIFE + level.getRandom().nextInt(EXTRA_LIFE + 1));
        }
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        level.removeBlock(pos, false);
        level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.COBWEB.defaultBlockState()),
                pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 12, 0.3, 0.3, 0.3, 0.05);
    }

    /**
     * Spins a decaying web at {@code pos} if the block there is air (never replaces anything else). Returns whether it
     * did.
     */
    public static boolean spin(Level level, BlockPos pos) {
        if (level.isClientSide || !level.isInWorldBounds(pos) || !level.getBlockState(pos).isAir()) {
            return false;
        }
        return level.setBlock(pos, DrownedSpiderTypes.DECAYING_WEB.get().defaultBlockState(), 3);
    }
}
