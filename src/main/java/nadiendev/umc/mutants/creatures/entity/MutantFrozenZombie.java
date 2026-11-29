package nadiendev.umc.mutants.creatures.entity;

import fuzs.mutantmonsters.world.entity.EntityAnimation;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/**
 * Mutant Frozen Zombie: the Mutant Zombie of Mutant Monsters, frozen. Everything it hurts is chilled and slowed; besides
 * the Mutant Zombie attacks it hurls chunks of ice and breathes a freezing blizzard, and whoever it freezes solid
 * cannot move until the zombie walks up and shatters them with a two-handed smash.
 */
public class MutantFrozenZombie extends MutantZombieVariant {

    public static final EntityAnimation ICE_THROW = new EntityAnimation(30);
    public static final EntityAnimation BREATH = new EntityAnimation(50);
    public static final EntityAnimation SHATTER = new EntityAnimation(30);
    private static final EntityAnimation[] SPECIALS = {ICE_THROW, BREATH, SHATTER};
    private static final EntityAnimation[] ANIMATIONS = withSpecials(SPECIALS);

    @Nullable
    private UUID frozenTarget;
    private int frozenTicks;

    public MutantFrozenZombie(EntityType<? extends MutantFrozenZombie> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 160.0)
                .add(Attributes.ATTACK_DAMAGE, 13.0)
                .add(Attributes.ARMOR, 4.0)
                .add(Attributes.MOVEMENT_SPEED, 0.23)
                .add(Attributes.FOLLOW_RANGE, 40.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0)
                .add(Attributes.STEP_HEIGHT, 1.0);
    }

    @Override
    protected EntityAnimation[] specialAnimations() {
        return SPECIALS;
    }

    @Override
    public EntityAnimation[] getAnimations() {
        return ANIMATIONS;
    }

    @Override
    public boolean canFreeze() {
        return false;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level() instanceof ServerLevel level && this.frozenTicks > 0) {
            this.frozenTicks--;
            Entity entity = this.frozenTarget != null ? level.getEntity(this.frozenTarget) : null;
            if (entity instanceof LivingEntity living && living.isAlive()) {
                // Frozen solid: no walking, no jumping, the frost vignette full.
                living.makeStuckInBlock(Blocks.POWDER_SNOW.defaultBlockState(), new Vec3(0.02, 0.01, 0.02));
                living.setTicksFrozen(Math.max(living.getTicksFrozen(), living.getTicksRequiredToFreeze() + 20));
                if (this.tickCount % 4 == 0) {
                    MutantCombat.particles(this, ParticleTypes.SNOWFLAKE, living.position().add(0.0, living.getBbHeight() * 0.5, 0.0), 3, 0.4, 0.01);
                }
            } else {
                this.frozenTicks = 0;
            }
        }
    }

    /** Whether {@code living} is frozen solid by this zombie. */
    public boolean isFrozenSolid(LivingEntity living) {
        return this.frozenTicks > 0 && living.getUUID().equals(this.frozenTarget);
    }

    @Override
    protected void chooseSpecial(LivingEntity target, double distance) {
        if (this.isFrozenSolid(target) && distance < 20.0) {
            this.tryAnimation(SHATTER);
        } else if (distance > 25.0 && distance < 576.0 && this.hasLineOfSight(target) && this.random.nextInt(20) == 0) {
            this.trySpecial(distance < 144.0 && this.random.nextInt(3) == 0 ? BREATH : ICE_THROW, 50);
        }
    }

    @Override
    protected void onSpecialTick(EntityAnimation animation, int tick, float damage) {
        LivingEntity target = this.getTarget();
        if (animation == ICE_THROW) {
            if (tick == 4) {
                this.playSound(SoundEvents.GLASS_PLACE, 1.5F, 0.5F);
            }
            if (tick == 16 && target != null) {
                IceChunk chunk = new IceChunk(this.level(), this);
                Vec3 from = this.position().add(0.0, this.getBbHeight() + 0.4, 0.0);
                chunk.setPos(from);
                double dx = target.getX() - from.x;
                double dz = target.getZ() - from.z;
                double dy = target.getY(0.4) - from.y;
                double horizontal = Math.sqrt(dx * dx + dz * dz);
                chunk.shoot(dx, dy + horizontal * 0.18, dz, 1.3F, 2.0F);
                this.level().addFreshEntity(chunk);
                this.playSound(SoundEvents.SNOWBALL_THROW, 2.0F, 0.4F);
            }
        } else if (animation == BREATH) {
            if (tick == 10) {
                this.playSound(this.getAmbientSound(), 2.0F, 0.6F);
                this.playSound(SoundEvents.POWDER_SNOW_STEP, 2.0F, 0.5F);
            }
            if (tick >= 15 && tick <= 40) {
                Vec3 mouth = this.getEyePosition().add(this.getLookAngle().scale(1.2));
                Vec3 direction = target != null ? target.getEyePosition().subtract(mouth).normalize() : this.getLookAngle();
                for (int i = 1; i <= 8; i++) {
                    MutantCombat.particles(this, ParticleTypes.SNOWFLAKE, mouth.add(direction.scale(i * 1.2)), 2, 0.15 * i, 0.02);
                }
                for (LivingEntity living : MutantCombat.around(this, this.position(), 11.0)) {
                    Vec3 to = living.getEyePosition().subtract(mouth);
                    if (to.normalize().dot(direction) > 0.85 && this.hasLineOfSight(living)) {
                        living.setTicksFrozen(Math.min(living.getTicksFrozen() + 9, living.getTicksRequiredToFreeze() + 40));
                        living.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 30, 2), this);
                        if (living.getTicksFrozen() >= living.getTicksRequiredToFreeze() && living == target && this.frozenTicks <= 0) {
                            this.freezeSolid(living, 80);
                        }
                    }
                }
            }
        } else if (animation == SHATTER) {
            if (tick == 6) {
                this.playSound(this.getAmbientSound(), 2.0F, 0.6F);
            }
            if (tick == 18) {
                this.playSound(SoundEvents.GLASS_BREAK, 2.0F, 0.5F);
                this.playSound(SoundEvents.GENERIC_EXPLODE.value(), 0.6F, 0.7F);
                BlockParticleOption ice = new BlockParticleOption(ParticleTypes.BLOCK, Blocks.ICE.defaultBlockState());
                MutantCombat.particles(this, ice, this.position().add(this.getLookAngle().scale(2.5)).add(0.0, 1.0, 0.0), 60, 1.0, 0.3);
                MutantCombat.strike(this, 4.0, 50.0F, damage, living -> {
                    float bonus = this.isFrozenSolid(living) ? damage * 1.2F : 0.0F;
                    if (bonus > 0.0F) {
                        living.invulnerableTime = 0;
                        living.hurt(this.damageSources().freeze(), bonus);
                    }
                    MutantCombat.knock(living, this.position(), 1.2, 0.4);
                });
                this.frozenTicks = 0;
            }
        }
    }

    /** Freezes {@code living} solid for {@code ticks}. */
    public void freezeSolid(LivingEntity living, int ticks) {
        this.frozenTarget = living.getUUID();
        this.frozenTicks = ticks;
        this.playSound(SoundEvents.PLAYER_HURT_FREEZE, 2.0F, 0.6F);
        MutantCombat.particles(this, new BlockParticleOption(ParticleTypes.BLOCK, Blocks.PACKED_ICE.defaultBlockState()),
                living.position().add(0.0, living.getBbHeight() * 0.5, 0.0), 30, 0.5, 0.1);
    }

    @Override
    protected void onBlowHit(LivingEntity living) {
        living.setTicksFrozen(Math.min(living.getTicksFrozen() + 60, living.getTicksRequiredToFreeze() + 40));
        living.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 80, 1), this);
    }
}
