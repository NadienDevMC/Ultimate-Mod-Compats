package nadiendev.umc.mutants.bosses.common;

import net.minecraft.world.damagesource.DamageSource;

/** A boss made of several {@link BossPart}s that decides what a hit on each part does. */
public interface MultipartBoss {

    boolean hurtPart(BossPart part, DamageSource source, float amount);

    /** False for parts that are gone (a cut head), so they cannot be hit. */
    default boolean isPartActive(BossPart part) {
        return true;
    }
}
