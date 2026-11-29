package nadiendev.umc.mutants.creatures.entity;

import fuzs.mutantmonsters.init.ModEntityTypes;
import fuzs.mutantmonsters.world.entity.MutantSkeletonBodyPart;
import fuzs.mutantmonsters.world.entity.mutant.MutantSkeleton;
import java.util.List;
import nadiendev.umc.mutants.creatures.MutantCreatureTypes;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;

/**
 * Mutant Wither Skeleton: literally the Mutant Skeleton of Mutant Monsters (same model, size, animations, attacks,
 * crossbow and bone shatter on death), with the wither touch: every blow and arrow withers, it is immune to fire and
 * wither, and its bones are charred black (its own texture, also on the bones it leaves behind).
 */
public class MutantWitherSkeleton extends MutantSkeleton {

    public MutantWitherSkeleton(EntityType<? extends MutantWitherSkeleton> type, Level level) {
        super(type, level);
    }

    /** The Mutant Skeleton stats, unchanged. */
    public static AttributeSupplier.Builder createAttributes() {
        return MutantSkeleton.registerAttributes();
    }

    /** Melee blows, the rib constriction and the crossbow arrows of a Mutant Wither Skeleton all wither the target. */
    public static void onLivingDamage(LivingDamageEvent.Post event) {
        if (event.getNewDamage() > 0.0F && event.getSource().getEntity() instanceof MutantWitherSkeleton skeleton
                && event.getEntity() != skeleton && !event.getEntity().level().isClientSide) {
            event.getEntity().addEffect(new MobEffectInstance(MobEffects.WITHER, 200, 1), skeleton);
        }
    }

    @Override
    public boolean canBeAffected(MobEffectInstance effect) {
        return effect.getEffect() != MobEffects.WITHER && super.canBeAffected(effect);
    }

    @Override
    public float getVoicePitch() {
        // A deeper, rattling version of the Mutant Skeleton voice.
        return super.getVoicePitch() * 0.8F;
    }

    @Override
    public void die(DamageSource cause) {
        super.die(cause);
        if (this.level().isClientSide) {
            return;
        }
        // The Mutant Skeleton shatters into its bones; swap the ones it just threw for charred ones.
        List<MutantSkeletonBodyPart> parts = this.level().getEntities(ModEntityTypes.BODY_PART_ENTITY_TYPE.value(),
                this.getBoundingBox().inflate(1.0, 4.0, 1.0), part -> part.tickCount == 0 && !(part instanceof MutantWitherSkeletonPart));
        for (MutantSkeletonBodyPart part : parts) {
            MutantWitherSkeletonPart charred = new MutantWitherSkeletonPart(MutantCreatureTypes.MUTANT_WITHER_SKELETON_PART.get(), this.level());
            charred.copyFrom(part);
            part.discard();
            this.level().addFreshEntity(charred);
        }
    }
}
