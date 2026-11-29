package nadiendev.umc.mutants.ultimatebosses.entity;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;
import javax.annotation.Nullable;
import nadiendev.umc.UltimateModCompats;
import nadiendev.umc.mutants.ultimatebosses.MutantUBProfile;
import nadiendev.umc.mutants.ultimatebosses.MutantUBProfile.Ability;
import nadiendev.umc.mutants.ultimatebosses.MutantUBProfile.EffectSpec;
import nadiendev.umc.mutants.ultimatebosses.MutantUBProfile.Twist;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundGameEventPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.RemoveBlockGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.EvokerFangs;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ProjectileDeflection;
import net.minecraft.world.entity.projectile.WitherSkull;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.nadiendev.ultimatebosses.entity.boss.AbstractUBBoss;
import net.nadiendev.ultimatebosses.entity.boss.ai.EvokerFangsAttackGoal;
import net.nadiendev.ultimatebosses.entity.boss.ai.HerobrineSummonMinionsGoal;
import net.neoforged.neoforge.event.EventHooks;

/**
 * The mutant version of an Ultimate Bosses boss. It is an {@link AbstractUBBoss}, so it keeps UB's boss bar and melee,
 * and it reuses UB's own AI goals (sonic boom, evoker fangs, illusioner blink, minion summoning) at runtime. On top of
 * that it has Mutant Monsters style moves (ground slam with a seismic wave, grab and throw, roar) and one twist that
 * fits its boss, all described by its {@link MutantUBProfile}.
 */
public class MutantUBBoss extends AbstractUBBoss {

    private static final ResourceLocation BACKSTAB = ResourceLocation.fromNamespaceAndPath(UltimateModCompats.MODID, "mutant_backstab");
    private static final List<Holder<MobEffect>> ROULETTE = List.of(MobEffects.LEVITATION, MobEffects.POISON, MobEffects.WITHER,
            MobEffects.MOVEMENT_SLOWDOWN, MobEffects.BLINDNESS, MobEffects.WEAKNESS, MobEffects.HUNGER, MobEffects.GLOWING);
    private static final int WAVE_LENGTH = 14;

    private final MutantUBProfile profile;
    private final int[] cooldowns = new int[MutantMove.values().length];
    private final Deque<BlockPos> wave = new ArrayDeque<>();
    @Nullable
    private MutantMove move;
    private int moveTick;
    @Nullable
    private LivingEntity grabbed;
    private boolean cloaked;
    private int leapTicks;

    public MutantUBBoss(EntityType<? extends MutantUBBoss> type, Level level, MutantUBProfile profile) {
        super(type, level, profile.mutantId());
        this.profile = profile;
        this.xpReward = 300;
        this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(UBStats.health(profile) * MutantUBProfile.HEALTH_MULTIPLIER);
        this.setHealth(this.getMaxHealth());
        this.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(UBStats.damage(profile) * MutantUBProfile.DAMAGE_MULTIPLIER);
        if (!level.isClientSide) {
            addMutantGoals();
        }
    }

    /** The attributes of a mutant, from its profile's defaults (the constructor then applies the UB config). */
    public static AttributeSupplier.Builder createAttributes(MutantUBProfile profile) {
        return createDefaultBossAttributes()
                .add(Attributes.MAX_HEALTH, profile.baseHealth() * MutantUBProfile.HEALTH_MULTIPLIER)
                .add(Attributes.ATTACK_DAMAGE, profile.baseDamage() * MutantUBProfile.DAMAGE_MULTIPLIER)
                .add(Attributes.MOVEMENT_SPEED, profile.speed())
                .add(Attributes.FOLLOW_RANGE, 64.0D)
                .add(Attributes.ARMOR, 14.0D)
                .add(Attributes.ARMOR_TOUGHNESS, 6.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D)
                .add(Attributes.ATTACK_KNOCKBACK, 1.5D)
                .add(Attributes.STEP_HEIGHT, 1.0D);
    }

    private void addMutantGoals() {
        goalSelector.addGoal(0, new MutantMoveGoal(this, MutantMove.SLAM));
        goalSelector.addGoal(0, new MutantMoveGoal(this, MutantMove.THROW));
        goalSelector.addGoal(0, new MutantMoveGoal(this, MutantMove.ROAR));
        if (profile.twist().active()) {
            goalSelector.addGoal(0, new MutantMoveGoal(this, MutantMove.CAST));
        }
        // The abilities of the base boss, with UB's own goals.
        if (profile.has(Ability.SONIC)) {
            addSonicBoomGoal(2);
        }
        if (profile.has(Ability.CULT_KIT)) {
            addCultGoals(2);
        }
        if (profile.has(Ability.FANGS)) {
            goalSelector.addGoal(2, new EvokerFangsAttackGoal(this));
        }
        if (profile.has(Ability.MINIONS)) {
            goalSelector.addGoal(2, new HerobrineSummonMinionsGoal(this));
        }
        if (profile.has(Ability.DIRT_BREAKER)) {
            goalSelector.addGoal(2, new RemoveBlockGoal(Blocks.DIRT, this, 1.0D, 12));
        }
        if (profile.has(Ability.STROLLER)) {
            goalSelector.addGoal(3, new RandomStrollGoal(this, 0.6D));
        }
    }

    public MutantUBProfile profile() {
        return profile;
    }

    /** The move being played, on both sides, or null. */
    @Nullable
    public MutantMove currentMove() {
        return move;
    }

    public int moveTick() {
        return moveTick;
    }

    // ---------------- Moves ----------------

    boolean canStartMove(MutantMove next) {
        if (move != null || cooldowns[next.ordinal()] > 0 || isDeadOrDying() || leapTicks > 0) {
            return false;
        }
        LivingEntity target = getTarget();
        if (target == null || !target.isAlive() || !getSensing().hasLineOfSight(target)) {
            return false;
        }
        double distance = distanceTo(target);
        return switch (next) {
            case SLAM -> onGround() && distance <= 7.0D && random.nextInt(8) == 0;
            case THROW -> distance <= 3.5D && random.nextInt(5) == 0;
            case ROAR -> distance <= 10.0D && getHealth() < getMaxHealth() * 0.75F && random.nextInt(30) == 0;
            case CAST -> distance >= profile.twist().minRange() && distance <= profile.twist().maxRange() && twistReady()
                    && random.nextInt(15) == 0;
        };
    }

    private boolean twistReady() {
        return switch (profile.twist()) {
            case STEW_FEAST -> getHealth() < getMaxHealth() * 0.6F;
            case HAYMAKER -> onGround();
            default -> true;
        };
    }

    void startMove(MutantMove next) {
        move = next;
        moveTick = 0;
        int cooldown = next == MutantMove.CAST ? profile.twist().cooldown() : next.cooldown();
        if (profile.twist() == Twist.BERSERK && isBerserk()) {
            cooldown /= 2;
        }
        cooldowns[next.ordinal()] = cooldown;
        level().broadcastEntityEvent(this, next.event());
    }

    @Override
    public void handleEntityEvent(byte id) {
        MutantMove event = MutantMove.fromEvent(id);
        if (event != null) {
            move = event;
            moveTick = 0;
        } else {
            super.handleEntityEvent(id);
        }
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (move != null) {
            if (!level().isClientSide) {
                runMove();
            }
            if (++moveTick >= move.duration()) {
                move = null;
                grabbed = null;
            }
        }
        if (level().isClientSide) {
            return;
        }
        for (int i = 0; i < cooldowns.length; i++) {
            if (cooldowns[i] > 0) {
                cooldowns[i]--;
            }
        }
        tickWave();
        tickLeap();
        tickPassiveTwist();
    }

    private void runMove() {
        LivingEntity target = getTarget();
        switch (move) {
            case SLAM -> {
                if (moveTick == move.hitTick()) {
                    slam(target, 0.9F);
                }
            }
            case THROW -> {
                if (moveTick == move.hitTick()) {
                    grab(target);
                } else if (grabbed != null && moveTick > move.hitTick() && moveTick < 15) {
                    holdGrabbed();
                } else if (grabbed != null && moveTick == 15) {
                    throwGrabbed();
                }
            }
            case ROAR -> {
                if (moveTick == move.hitTick()) {
                    roar();
                }
            }
            case CAST -> {
                if (moveTick == move.hitTick() && target != null) {
                    castTwist(target);
                }
            }
        }
    }

    /** Fists into the ground: hurts everything in front and sends a seismic wave toward the target. */
    private void slam(@Nullable LivingEntity target, float factor) {
        Vec3 facing = facing();
        Vec3 center = position().add(facing.scale(2.0D));
        AABB area = new AABB(center.x - 3.0D, getY() - 1.0D, center.z - 3.0D, center.x + 3.0D, getY() + 2.5D, center.z + 3.0D);
        for (LivingEntity victim : level().getEntitiesOfClass(LivingEntity.class, area, this::canHit)) {
            if (victim.hurt(damageSources().mobAttack(this), moveDamage(factor))) {
                victim.setDeltaMovement(victim.getDeltaMovement().add(0.0D, 0.6D, 0.0D));
                victim.hurtMarked = true;
                applyHitEffects(victim);
            }
        }
        playSound(SoundEvents.GENERIC_EXPLODE.value(), 1.2F, 0.6F);
        sendParticles(ParticleTypes.EXPLOSION, center.x, getY() + 0.2D, center.z, 3, 1.0D, 0.1D, 1.0D, 0.0D);
        Vec3 toward = target != null ? target.position().subtract(center).multiply(1.0D, 0.0D, 1.0D) : facing;
        Vec3 step = toward.lengthSqr() < 1.0E-4D ? facing : toward.normalize();
        wave.clear();
        for (int i = 1; i <= WAVE_LENGTH; i++) {
            wave.add(BlockPos.containing(center.x + step.x * i, getY(), center.z + step.z * i));
        }
    }

    /** Moves the seismic wave two blocks per tick, throwing up whatever stands on it. */
    private void tickWave() {
        for (int i = 0; i < 2 && !wave.isEmpty(); i++) {
            BlockPos ground = findGround(wave.poll());
            if (ground == null) {
                continue;
            }
            BlockState state = level().getBlockState(ground);
            sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, state), ground.getX() + 0.5D, ground.getY() + 1.1D,
                    ground.getZ() + 0.5D, 14, 0.3D, 0.1D, 0.3D, 0.15D);
            level().playSound(null, ground, state.getSoundType().getBreakSound(), SoundSource.HOSTILE, 0.8F, 0.7F);
            AABB hit = new AABB(ground.above()).inflate(0.3D, 0.6D, 0.3D);
            for (LivingEntity victim : level().getEntitiesOfClass(LivingEntity.class, hit, this::canHit)) {
                if (victim.hurt(damageSources().mobAttack(this), moveDamage(0.5F))) {
                    victim.setDeltaMovement(victim.getDeltaMovement().add(0.0D, 0.7D, 0.0D));
                    victim.hurtMarked = true;
                }
            }
        }
    }

    @Nullable
    private BlockPos findGround(BlockPos start) {
        for (int dy = 2; dy >= -3; dy--) {
            BlockPos pos = start.offset(0, dy, 0);
            if (!level().getBlockState(pos).getCollisionShape(level(), pos).isEmpty()
                    && level().getBlockState(pos.above()).getCollisionShape(level(), pos.above()).isEmpty()) {
                return pos;
            }
        }
        return null;
    }

    private void grab(@Nullable LivingEntity target) {
        if (target != null && distanceTo(target) <= 4.0D && canHit(target)) {
            grabbed = target;
            target.hurt(damageSources().mobAttack(this), moveDamage(0.3F));
            playSound(SoundEvents.ZOMBIE_ATTACK_IRON_DOOR, 1.0F, 0.6F);
        }
    }

    private void holdGrabbed() {
        if (grabbed == null || !grabbed.isAlive()) {
            grabbed = null;
            return;
        }
        Vec3 hand = position().add(facing().scale(1.6D)).add(0.0D, getBbHeight() * 0.7D, 0.0D);
        grabbed.teleportTo(hand.x, hand.y, hand.z);
        grabbed.setDeltaMovement(Vec3.ZERO);
        grabbed.resetFallDistance();
    }

    private void throwGrabbed() {
        LivingEntity victim = grabbed;
        grabbed = null;
        if (victim == null || !victim.isAlive()) {
            return;
        }
        boolean haymaker = profile.twist() == Twist.HAYMAKER;
        victim.hurt(damageSources().mobAttack(this), moveDamage(haymaker ? 0.9F : 0.7F));
        applyHitEffects(victim);
        Vec3 facing = facing();
        double power = haymaker ? 2.6D : 1.6D;
        victim.setDeltaMovement(facing.x * power, haymaker ? 1.3D : 0.9D, facing.z * power);
        victim.hurtMarked = true;
        playSound(SoundEvents.PLAYER_ATTACK_KNOCKBACK, 1.5F, 0.5F);
    }

    /** Pushes back and weakens everything around; some twists add to it. */
    private void roar() {
        playSound(SoundEvents.RAVAGER_ROAR, 3.0F, 0.5F);
        sendParticles(ParticleTypes.SONIC_BOOM, getX(), getEyeY(), getZ(), 1, 0.0D, 0.0D, 0.0D, 0.0D);
        for (LivingEntity victim : level().getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(8.0D), this::canHit)) {
            Vec3 away = victim.position().subtract(position()).multiply(1.0D, 0.0D, 1.0D);
            if (away.lengthSqr() > 1.0E-4D) {
                away = away.normalize().scale(1.4D);
                victim.setDeltaMovement(victim.getDeltaMovement().add(away.x, 0.4D, away.z));
                victim.hurtMarked = true;
            }
            victim.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 120, 1), this);
            victim.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 120, 1), this);
        }
        addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 100, 0));
        if (profile.twist() == Twist.DARKNESS_ROAR) {
            for (Player player : level().getEntitiesOfClass(Player.class, getBoundingBox().inflate(16.0D), this::canHit)) {
                player.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 200, 0), this);
                player.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 60, 0), this);
            }
        }
    }

    // ---------------- Twists ----------------

    private void castTwist(LivingEntity target) {
        switch (profile.twist()) {
            case TOXIC_CLOUDS -> toxicClouds(target);
            case THUNDER_DEAL -> thunderDeal(target);
            case DREAD_BLINK -> dreadBlink(target);
            case FANG_RING -> fangRing();
            case WEB_TRAP -> webTrap(target);
            case SHADOW_CLOAK -> shadowCloak();
            case ENDER_STALK -> enderStalk(target);
            case WITHER_VOLLEY -> witherVolley(target);
            case STEW_FEAST -> stewFeast();
            case SLOW_FIELD -> slowField();
            case HAYMAKER -> leap(target);
            case ELDER_CURSE -> elderCurse();
            default -> {
            }
        }
    }

    /** Chill: lingering clouds of poison and slowness around the target. */
    private void toxicClouds(LivingEntity target) {
        for (int i = 0; i < 3; i++) {
            AreaEffectCloud cloud = new AreaEffectCloud(level(), target.getX() + (i == 0 ? 0 : random.nextGaussian() * 2.5D),
                    target.getY(), target.getZ() + (i == 0 ? 0 : random.nextGaussian() * 2.5D));
            cloud.setOwner(this);
            cloud.setRadius(3.0F);
            cloud.setRadiusPerTick(-0.005F);
            cloud.setDuration(200);
            cloud.addEffect(new MobEffectInstance(MobEffects.POISON, 100, 1));
            cloud.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 100, 1));
            level().addFreshEntity(cloud);
        }
        playSound(SoundEvents.SPLASH_POTION_BREAK, 1.5F, 0.6F);
    }

    /** Pikachu Empresario: lightning strikes on and around the target. */
    private void thunderDeal(LivingEntity target) {
        for (int i = 0; i < 3; i++) {
            LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(level());
            if (bolt != null) {
                bolt.moveTo(target.getX() + (i == 0 ? 0 : random.nextGaussian() * 3.0D), target.getY(),
                        target.getZ() + (i == 0 ? 0 : random.nextGaussian() * 3.0D));
                bolt.setVisualOnly(true);
                level().addFreshEntity(bolt);
            }
        }
        target.hurt(damageSources().lightningBolt(), moveDamage(0.5F));
        target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 2), this);
    }

    /** Herobrine: vanishes and appears right behind the target to strike it. */
    private void dreadBlink(LivingEntity target) {
        Vec3 back = target.getLookAngle().multiply(1.0D, 0.0D, 1.0D);
        back = back.lengthSqr() < 1.0E-4D ? Vec3.ZERO : back.normalize().scale(-2.0D);
        double fromX = getX();
        double fromY = getY();
        double fromZ = getZ();
        if (randomTeleport(target.getX() + back.x, target.getY(), target.getZ() + back.z, true)) {
            LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(level());
            if (bolt != null) {
                bolt.moveTo(fromX, fromY, fromZ);
                bolt.setVisualOnly(true);
                level().addFreshEntity(bolt);
            }
            playSound(SoundEvents.ENDERMAN_TELEPORT, 1.0F, 0.5F);
            getLookControl().setLookAt(target);
            target.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 60, 0), this);
            if (distanceTo(target) <= 3.5D) {
                doHurtTarget(target);
            }
        }
    }

    /** Herobrine Mage: rings of evoker fangs around itself. */
    private void fangRing() {
        for (int ring = 1; ring <= 3; ring++) {
            double radius = 1.5D * ring;
            int count = 5 * ring + 1;
            for (int i = 0; i < count; i++) {
                float angle = (float) (i * Math.PI * 2.0D / count);
                level().addFreshEntity(new EvokerFangs(level(), getX() + Mth.cos(angle) * radius, getY(),
                        getZ() + Mth.sin(angle) * radius, angle, ring * 3, this));
            }
        }
        playSound(SoundEvents.EVOKER_CAST_SPELL, 1.5F, 0.6F);
    }

    /** Herobrine Builder: builds cobwebs around the target's feet (or just slows it when mob griefing is off). */
    private void webTrap(LivingEntity target) {
        boolean placed = false;
        if (EventHooks.canEntityGrief(level(), this)) {
            BlockPos feet = target.blockPosition();
            for (BlockPos pos : new BlockPos[]{feet, feet.above(), feet.north(), feet.south(), feet.east(), feet.west()}) {
                if (level().getBlockState(pos).isAir() && (pos.equals(feet) || random.nextBoolean())) {
                    level().setBlockAndUpdate(pos, Blocks.COBWEB.defaultBlockState());
                    placed = true;
                }
            }
        }
        if (!placed) {
            target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 80, 3), this);
        }
        playSound(SoundEvents.WOOD_PLACE, 1.5F, 0.6F);
    }

    /** Herobrine Spy: turns invisible; the next melee hit from the shadows deals double damage. */
    private void shadowCloak() {
        addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, 120, 0));
        addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 120, 1));
        cloaked = true;
        sendParticles(ParticleTypes.LARGE_SMOKE, getX(), getY() + 1.5D, getZ(), 30, 0.6D, 1.0D, 0.6D, 0.02D);
        playSound(SoundEvents.ILLUSIONER_MIRROR_MOVE, 1.5F, 0.6F);
    }

    /** Herobrine Stalker: teleports next to a target that tries to get away. */
    private void enderStalk(LivingEntity target) {
        for (int i = 0; i < 16; i++) {
            double x = target.getX() + (random.nextDouble() - 0.5D) * 6.0D;
            double z = target.getZ() + (random.nextDouble() - 0.5D) * 6.0D;
            if (randomTeleport(x, target.getY(), z, true)) {
                playSound(SoundEvents.ENDERMAN_TELEPORT, 1.0F, 0.5F);
                sendParticles(ParticleTypes.PORTAL, getX(), getY() + 1.5D, getZ(), 40, 0.5D, 1.0D, 0.5D, 0.3D);
                return;
            }
        }
    }

    /** SrNadien: a volley of wither skulls. */
    private void witherVolley(LivingEntity target) {
        Vec3 from = getEyePosition();
        for (int i = 0; i < 3; i++) {
            Vec3 aim = target.getEyePosition().subtract(from).normalize()
                    .add(random.nextGaussian() * 0.08D, random.nextGaussian() * 0.04D, random.nextGaussian() * 0.08D);
            WitherSkull skull = new WitherSkull(level(), this, aim);
            skull.setPos(from.x + aim.x, from.y - 0.2D, from.z + aim.z);
            level().addFreshEntity(skull);
        }
        playSound(SoundEvents.WITHER_SHOOT, 1.5F, 0.7F);
    }

    /** Goten: eats a big stew to heal ("Alto guiso"). */
    private void stewFeast() {
        heal(getMaxHealth() * 0.12F);
        addEffect(new MobEffectInstance(MobEffects.REGENERATION, 100, 1));
        sendParticles(new ItemParticleOption(ParticleTypes.ITEM, new ItemStack(Items.SUSPICIOUS_STEW)), getX(), getEyeY(), getZ(), 20,
                0.4D, 0.3D, 0.4D, 0.1D);
        playSound(SoundEvents.GENERIC_EAT, 2.0F, 0.6F);
    }

    /** Troe: everything around slows down to a crawl. */
    private void slowField() {
        for (LivingEntity victim : level().getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(12.0D), this::canHit)) {
            victim.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 120, 3), this);
            victim.addEffect(new MobEffectInstance(MobEffects.DIG_SLOWDOWN, 120, 1), this);
        }
        sendParticles(ParticleTypes.REVERSE_PORTAL, getX(), getY() + 1.0D, getZ(), 80, 6.0D, 0.5D, 6.0D, 0.0D);
        playSound(SoundEvents.BEACON_DEACTIVATE, 2.0F, 0.5F);
    }

    /** Mushashi: leaps at the target and crashes down with a small slam. */
    private void leap(LivingEntity target) {
        Vec3 toward = target.position().subtract(position()).multiply(1.0D, 0.0D, 1.0D);
        if (toward.lengthSqr() < 1.0E-4D) {
            return;
        }
        Vec3 push = toward.normalize().scale(Math.min(1.6D, toward.length() * 0.16D));
        setDeltaMovement(push.x, 0.9D, push.z);
        hasImpulse = true;
        leapTicks = 40;
        playSound(SoundEvents.RAVAGER_STEP, 2.0F, 0.6F);
    }

    private void tickLeap() {
        if (leapTicks > 0) {
            leapTicks--;
            if (leapTicks < 36 && onGround()) {
                leapTicks = 0;
                slam(getTarget(), 0.6F);
            }
        }
    }

    /** Matheu: an elder guardian curse on every player around. */
    private void elderCurse() {
        for (ServerPlayer player : level().getEntitiesOfClass(ServerPlayer.class, getBoundingBox().inflate(32.0D), this::canHit)) {
            player.connection.send(new ClientboundGameEventPacket(ClientboundGameEventPacket.GUARDIAN_ELDER_EFFECT, isSilent() ? 0.0F : 1.0F));
            player.addEffect(new MobEffectInstance(MobEffects.DIG_SLOWDOWN, 600, 2), this);
        }
    }

    private void tickPassiveTwist() {
        if (profile.twist() == Twist.BERSERK && isBerserk() && tickCount % 40 == 0) {
            addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 60, 1));
            addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 60, 1));
            sendParticles(ParticleTypes.ANGRY_VILLAGER, getX(), getEyeY(), getZ(), 3, 0.5D, 0.3D, 0.5D, 0.0D);
        }
        if (cloaked && !hasEffect(MobEffects.INVISIBILITY)) {
            cloaked = false;
        }
    }

    private boolean isBerserk() {
        return getHealth() < getMaxHealth() * 0.5F;
    }

    // ---------------- Combat hooks ----------------

    @Override
    public boolean doHurtTarget(Entity target) {
        AttributeInstance damage = getAttribute(Attributes.ATTACK_DAMAGE);
        boolean backstab = cloaked && damage != null;
        if (backstab) {
            damage.addOrUpdateTransientModifier(new AttributeModifier(BACKSTAB, 1.0D, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
            cloaked = false;
            removeEffect(MobEffects.INVISIBILITY);
        }
        boolean hurt = super.doHurtTarget(target);
        if (backstab) {
            damage.removeModifier(BACKSTAB);
        }
        if (hurt && target instanceof LivingEntity living) {
            applyHitEffects(living);
        }
        return hurt;
    }

    /** The base boss' signature effects one level higher, plus the twist's own on-hit effect. */
    private void applyHitEffects(LivingEntity victim) {
        for (EffectSpec spec : profile.effects()) {
            victim.addEffect(new MobEffectInstance(spec.effect(), spec.duration() * 3 / 2, spec.amplifier() + 1), this);
        }
        if (profile.twist() == Twist.FROST_GRIP && victim.canFreeze()) {
            victim.setTicksFrozen(Math.max(victim.getTicksFrozen(), victim.getTicksRequiredToFreeze() + 120));
            victim.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 100, 2), this);
            sendParticles(ParticleTypes.SNOWFLAKE, victim.getX(), victim.getY() + 1.0D, victim.getZ(), 20, 0.4D, 0.6D, 0.4D, 0.02D);
        }
        if (profile.twist() == Twist.LUCKY_ROULETTE) {
            Holder<MobEffect> effect = ROULETTE.get(random.nextInt(ROULETTE.size()));
            victim.addEffect(new MobEffectInstance(effect, 100, effect == MobEffects.LEVITATION ? 1 : 2), this);
        }
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (profile.has(Ability.ARROW_IMMUNE) && source.getDirectEntity() instanceof AbstractArrow) {
            return false;
        }
        boolean hurt = super.hurt(source, amount);
        if (hurt && profile.twist() == Twist.CACTUS_THORNS && source.getEntity() instanceof LivingEntity attacker
                && source.getDirectEntity() == attacker && attacker != this) {
            attacker.hurt(damageSources().thorns(this), Math.min(amount * 0.3F, 20.0F));
        }
        return hurt;
    }

    /** The Cult Owner's mirror ward sends every projectile back to whoever shot it. */
    @Override
    public ProjectileDeflection deflection(Projectile projectile) {
        if (profile.twist() != Twist.MIRROR_WARD) {
            return super.deflection(projectile);
        }
        return (shot, deflector, random) -> {
            Entity owner = shot.getOwner();
            double speed = Math.max(shot.getDeltaMovement().length(), 0.8D);
            Vec3 back = owner != null ? owner.getEyePosition().subtract(shot.position()).normalize().scale(speed)
                    : shot.getDeltaMovement().scale(-1.0D);
            shot.setDeltaMovement(back);
            shot.hasImpulse = true;
        };
    }

    @Override
    public void die(DamageSource source) {
        super.die(source);
        if (!level().isClientSide && profile.isCommunity()) {
            announceDeath(Component.literal(profile.deathMessage()));
            Item drop = UBStats.communityDrop(profile);
            if (drop != Items.AIR) {
                spawnAtLocation(new ItemStack(drop, 2));
            }
        }
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        return false;
    }

    @Override
    public float getVoicePitch() {
        return 0.55F;
    }

    // ---------------- Helpers ----------------

    private Vec3 facing() {
        return Vec3.directionFromRotation(0.0F, yBodyRot);
    }

    private float moveDamage(float factor) {
        return Mth.clamp((float) getAttributeValue(Attributes.ATTACK_DAMAGE) * factor, 8.0F, 80.0F);
    }

    private boolean canHit(Entity entity) {
        return entity != this && entity.isAlive() && !(entity instanceof AbstractUBBoss) && !isAlliedTo(entity)
                && EntitySelector.NO_CREATIVE_OR_SPECTATOR.test(entity);
    }

    private void sendParticles(ParticleOptions particle, double x, double y, double z, int count, double dx, double dy, double dz,
            double speed) {
        if (level() instanceof ServerLevel server) {
            server.sendParticles(particle, x, y, z, count, dx, dy, dz, speed);
        }
    }
}
