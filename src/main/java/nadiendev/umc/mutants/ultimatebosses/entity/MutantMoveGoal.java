package nadiendev.umc.mutants.ultimatebosses.entity;

import java.util.EnumSet;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;

/** Starts one mutant move when the boss allows it and holds movement and looking until the move ends. */
public class MutantMoveGoal extends Goal {

    private final MutantUBBoss boss;
    private final MutantMove move;

    public MutantMoveGoal(MutantUBBoss boss, MutantMove move) {
        this.boss = boss;
        this.move = move;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK, Flag.JUMP));
    }

    @Override
    public boolean canUse() {
        return boss.canStartMove(move);
    }

    @Override
    public boolean canContinueToUse() {
        return boss.currentMove() == move;
    }

    @Override
    public void start() {
        boss.getNavigation().stop();
        boss.startMove(move);
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void tick() {
        LivingEntity target = boss.getTarget();
        if (target != null) {
            boss.getLookControl().setLookAt(target, 30.0F, 30.0F);
        }
    }
}
