package nadiendev.umc.mutants.creatures.entity;

import fuzs.mutantmonsters.world.entity.EntityAnimation;
import fuzs.mutantmonsters.world.entity.ai.goal.AnimationGoal;
import java.util.EnumSet;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.GoalSelector;

/**
 * Plays one animation the Mutant Monsters way: the mob sets the animation on the server, this goal sends it to the
 * clients and runs {@link MutantAnimated#onAnimationTick} until it ends. The mob stands still unless it moves itself.
 */
public class PlayAnimationGoal<T extends Mob & MutantAnimated> extends AnimationGoal<T> {

    private final EntityAnimation animation;

    public PlayAnimationGoal(T mob, EntityAnimation animation) {
        super(mob);
        this.animation = animation;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK, Flag.JUMP));
    }

    @Override
    protected EntityAnimation getAnimation() {
        return this.animation;
    }

    @Override
    public void start() {
        super.start();
        this.mob.getNavigation().stop();
    }

    @Override
    public void tick() {
        if (this.mob.getTarget() != null) {
            this.mob.getLookControl().setLookAt(this.mob.getTarget(), 30.0F, 30.0F);
        }
        this.mob.onAnimationTick(this.animation, this.mob.getAnimationTick());
    }

    /** One goal per animation of the mob, all at priority 0 like Mutant Monsters. */
    public static <T extends Mob & MutantAnimated> void addAll(T mob, GoalSelector selector) {
        for (EntityAnimation animation : mob.getAnimations()) {
            selector.addGoal(0, new PlayAnimationGoal<>(mob, animation));
        }
    }
}
