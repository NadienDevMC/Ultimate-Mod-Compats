package nadiendev.umc.mutants.bosses.twilight;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

/** Paralysis, from Mutant Thor's rune lightning: no walking, no jumping, slow swings. */
public class ParalysisEffect extends MobEffect {

    public ParalysisEffect() {
        super(MobEffectCategory.HARMFUL, 0xF2E14B, ParticleTypes.ELECTRIC_SPARK);
        this.addAttributeModifier(Attributes.MOVEMENT_SPEED, TwilightBosses.id("effect.paralysis.speed"), -1.0, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
        this.addAttributeModifier(Attributes.JUMP_STRENGTH, TwilightBosses.id("effect.paralysis.jump"), -1.0, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
        this.addAttributeModifier(Attributes.ATTACK_SPEED, TwilightBosses.id("effect.paralysis.attack"), -0.5, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
    }

    @Override
    public boolean applyEffectTick(LivingEntity entity, int amplifier) {
        entity.setDeltaMovement(entity.getDeltaMovement().multiply(0.0, 1.0, 0.0));
        return true;
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        return true;
    }
}
