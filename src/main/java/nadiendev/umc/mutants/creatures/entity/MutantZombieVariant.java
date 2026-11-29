package nadiendev.umc.mutants.creatures.entity;

import fuzs.mutantmonsters.world.entity.EntityAnimation;
import fuzs.mutantmonsters.world.entity.mutant.MutantZombie;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import org.apache.commons.lang3.ArrayUtils;

/**
 * The zombie mutants (husk, frozen and jungle). Each one IS the Mutant Zombie of Mutant Monsters: same body, ground
 * slam, leap-and-grab throw, roar that raises zombies, three lives and burn-to-kill. On top of that each kind adds its
 * own special attacks (extra animations played after Mutant Monsters' own three) and what its blows do to whoever
 * they hit.
 */
public abstract class MutantZombieVariant extends MutantZombie implements MutantAnimated {

    /** Ticks until the mob may pick another special attack on its own. */
    protected int specialCooldown = 60;

    protected MutantZombieVariant(EntityType<? extends MutantZombieVariant> type, Level level) {
        super(type, level);
        this.xpReward = 35;
    }

    /** Mutant Monsters' three animations followed by {@code specials}; the order is the network id of each one. */
    protected static EntityAnimation[] withSpecials(EntityAnimation... specials) {
        return ArrayUtils.addAll(new EntityAnimation[]{SLAM_GROUND_ANIMATION, THROW_ANIMATION, ROAR_ANIMATION}, specials);
    }

    /** The extra animations of this kind (a static array: it is read while the entity is being constructed). */
    protected abstract EntityAnimation[] specialAnimations();

    @Override
    public EntityAnimation[] getAnimations() {
        return withSpecials(this.specialAnimations());
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        for (EntityAnimation animation : this.specialAnimations()) {
            this.goalSelector.addGoal(0, new PlayAnimationGoal<>(this, animation));
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.level().isClientSide && this.specialCooldown > 0) {
            this.specialCooldown--;
        }
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        LivingEntity target = this.getTarget();
        if (target != null && !this.isAnimationPlaying() && this.isAlive()) {
            this.chooseSpecial(target, this.distanceToSqr(target));
        }
    }

    /** Picks one of the special attacks of this kind against {@code target}, if any fits now. */
    protected abstract void chooseSpecial(LivingEntity target, double distanceSqr);

    /** Starts a special attack if it is off cooldown and nothing else plays. */
    protected boolean trySpecial(EntityAnimation animation, int cooldown) {
        if (this.specialCooldown > 0 || !this.tryAnimation(animation)) {
            return false;
        }
        this.specialCooldown = cooldown;
        return true;
    }

    @Override
    public void onAnimationTick(EntityAnimation animation, int tick) {
        this.onSpecialTick(animation, tick, (float) this.getAttributeValue(Attributes.ATTACK_DAMAGE));
    }

    /** The ticks of the special animations of this kind (Mutant Monsters runs its own three). */
    protected abstract void onSpecialTick(EntityAnimation animation, int tick, float damage);

    /** What else any damage of this mutant (slam waves, throw, specials) does to whoever it hurts. */
    protected void onBlowHit(LivingEntity living) {
    }

    @Override
    public boolean canBeAffected(MobEffectInstance effect) {
        return effect.getEffect() != MobEffects.POISON && super.canBeAffected(effect);
    }

    /** Applies {@link #onBlowHit} to everything a zombie mutant manages to hurt. */
    public static void onLivingDamage(LivingDamageEvent.Post event) {
        if (event.getSource().getEntity() instanceof MutantZombieVariant mutant && mutant != event.getEntity()
                && !mutant.level().isClientSide && event.getNewDamage() > 0.0F) {
            mutant.onBlowHit(event.getEntity());
        }
    }
}
