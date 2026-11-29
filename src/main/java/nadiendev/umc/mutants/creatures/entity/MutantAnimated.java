package nadiendev.umc.mutants.creatures.entity;

import fuzs.mutantmonsters.world.entity.AnimatedEntity;
import fuzs.mutantmonsters.world.entity.EntityAnimation;

/** A Mutant Monsters animated entity whose attack logic runs tick by tick while one of its animations plays. */
public interface MutantAnimated extends AnimatedEntity {

    /** Called on the server every tick of {@code animation}, with the tick it is at. */
    void onAnimationTick(EntityAnimation animation, int tick);

    /** Starts {@code animation} if nothing else is playing; the matching goal picks it up and syncs it. */
    default boolean tryAnimation(EntityAnimation animation) {
        if (this.isAnimationPlaying()) {
            return false;
        }
        this.setAnimation(animation);
        this.setAnimationTick(0);
        return true;
    }
}
