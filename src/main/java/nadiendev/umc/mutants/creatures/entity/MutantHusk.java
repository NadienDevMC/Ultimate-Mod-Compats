package nadiendev.umc.mutants.creatures.entity;

import fuzs.mutantmonsters.world.entity.EntityAnimation;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/**
 * Mutant Husk: the Mutant Zombie of Mutant Monsters in desert form. Everything it hurts starves; besides the Mutant
 * Zombie attacks it plunges its arms into the ground and turns it into quicksand around its target, and whoever is
 * caught can barely move before the crushing two-handed blow.
 */
public class MutantHusk extends MutantZombieVariant {

    public static final EntityAnimation QUICKSAND = new EntityAnimation(40);
    public static final EntityAnimation CRUSH = new EntityAnimation(36);
    private static final EntityAnimation[] SPECIALS = {QUICKSAND, CRUSH};
    private static final EntityAnimation[] ANIMATIONS = withSpecials(SPECIALS);
    private static final double ZONE_RADIUS = 3.5;

    private Vec3 zoneCenter = Vec3.ZERO;
    private int zoneTicks;

    public MutantHusk(EntityType<? extends MutantHusk> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 170.0)
                .add(Attributes.ATTACK_DAMAGE, 14.0)
                .add(Attributes.ARMOR, 6.0)
                .add(Attributes.MOVEMENT_SPEED, 0.26)
                .add(Attributes.FOLLOW_RANGE, 35.0)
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
    public void tick() {
        super.tick();
        if (!this.level().isClientSide && this.zoneTicks > 0) {
            this.zoneTicks--;
            this.tickZone();
        }
    }

    /** Everything standing in the quicksand sinks and can barely move. */
    private void tickZone() {
        BlockParticleOption sand = new BlockParticleOption(ParticleTypes.BLOCK, Blocks.SAND.defaultBlockState());
        if (this.tickCount % 2 == 0) {
            for (int i = 0; i < 6; i++) {
                double angle = this.random.nextDouble() * Math.PI * 2.0;
                double radius = this.random.nextDouble() * ZONE_RADIUS;
                MutantCombat.particles(this, sand, this.zoneCenter.add(Math.cos(angle) * radius, 0.1, Math.sin(angle) * radius), 2, 0.1, 0.05);
            }
        }
        for (LivingEntity living : MutantCombat.around(this, this.zoneCenter, ZONE_RADIUS)) {
            if (Math.abs(living.getY() - this.zoneCenter.y) > 1.5) {
                continue;
            }
            living.makeStuckInBlock(Blocks.SAND.defaultBlockState(), new Vec3(0.2, 0.02, 0.2));
            living.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 20, 3), this);
            if (this.tickCount % 20 == 0) {
                living.hurt(this.damageSources().inWall(), 1.0F);
            }
        }
    }

    /** Whether {@code living} is caught in the quicksand right now. */
    private boolean isTrapped(LivingEntity living) {
        return this.zoneTicks > 0 && living.position().distanceToSqr(this.zoneCenter) <= ZONE_RADIUS * ZONE_RADIUS;
    }

    @Override
    protected void chooseSpecial(LivingEntity target, double distance) {
        if (!this.onGround()) {
            return;
        }
        if (this.isTrapped(target) && distance < 25.0) {
            this.tryAnimation(CRUSH);
        } else if (this.zoneTicks <= 0 && distance < 144.0 && this.random.nextInt(30) == 0) {
            this.trySpecial(QUICKSAND, 160);
        }
    }

    @Override
    protected void onSpecialTick(EntityAnimation animation, int tick, float damage) {
        LivingEntity target = this.getTarget();
        if (animation == QUICKSAND) {
            if (tick == 4) {
                this.playSound(SoundEvents.HUSK_AMBIENT, 2.0F, 0.4F);
            }
            if (tick == 18) {
                this.zoneCenter = target != null && target.onGround() ? target.position() : this.position().add(this.getLookAngle().scale(4.0));
                this.zoneTicks = 140;
                this.playSound(SoundEvents.SAND_BREAK, 2.0F, 0.5F);
                this.playSound(SoundEvents.GENERIC_EXPLODE.value(), 0.4F, 0.6F);
                MutantCombat.particles(this, new BlockParticleOption(ParticleTypes.BLOCK, Blocks.SAND.defaultBlockState()),
                        this.zoneCenter.add(0.0, 0.2, 0.0), 80, ZONE_RADIUS * 0.6, 0.2);
            }
        } else if (animation == CRUSH) {
            if (tick == 6) {
                this.playSound(SoundEvents.HUSK_AMBIENT, 2.0F, 0.3F);
            }
            if (tick == 22) {
                this.playSound(SoundEvents.ANVIL_LAND, 1.0F, 0.5F);
                this.playSound(SoundEvents.GENERIC_EXPLODE.value(), 0.8F, 0.6F);
                MutantCombat.particles(this, new BlockParticleOption(ParticleTypes.BLOCK, Blocks.SAND.defaultBlockState()),
                        this.position().add(this.getLookAngle().scale(2.5)), 60, 1.2, 0.3);
                MutantCombat.strike(this, 4.5, 50.0F, damage * 2.2F, living -> {
                    living.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 2), this);
                    MutantCombat.knock(living, this.position(), 0.4, -0.5);
                });
                this.zoneTicks = Math.min(this.zoneTicks, 20);
            }
        }
    }

    @Override
    protected void onBlowHit(LivingEntity living) {
        living.addEffect(new MobEffectInstance(MobEffects.HUNGER, 200, 1), this);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("QuicksandTicks", this.zoneTicks);
        tag.putDouble("QuicksandX", this.zoneCenter.x);
        tag.putDouble("QuicksandY", this.zoneCenter.y);
        tag.putDouble("QuicksandZ", this.zoneCenter.z);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.zoneTicks = tag.getInt("QuicksandTicks");
        this.zoneCenter = new Vec3(tag.getDouble("QuicksandX"), tag.getDouble("QuicksandY"), tag.getDouble("QuicksandZ"));
    }
}
