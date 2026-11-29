package nadiendev.umc.mutants.bosses.dragon;

import java.util.ArrayList;
import java.util.List;
import javax.annotation.Nullable;
import nadiendev.umc.mutants.bosses.common.BossFx;
import nadiendev.umc.mutants.bosses.common.BossPart;
import nadiendev.umc.mutants.bosses.common.MultipartBoss;
import nadiendev.umc.mutants.bosses.common.MutantBossMob;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.DragonFireball;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.dimension.end.EndDragonFight;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.entity.PartEntity;

/**
 * Mutant Ender Dragon, "The End Hydra": a dragon that walks and flies with three cracked heads. The body cannot be hurt
 * while a head lives; every head has its own health bar, and a head left alone below half health regrows fast. It dies
 * once its three heads are cut off. In the End it takes the place of the dragon of the dragon fight, so the portal, the
 * gateway and the egg still appear.
 */
public class MutantEnderDragon extends MutantBossMob implements MultipartBoss {

    public static final int BREATH = 1, FIREBALLS = 2, BITE = 3, ROAR = 4;
    public static final float HEAD_HEALTH = 150.0F;
    public static final int HEADS = 3;

    @SuppressWarnings("unchecked")
    private static final EntityDataAccessor<Float>[] HEAD_HP = new EntityDataAccessor[]{
            SynchedEntityData.defineId(MutantEnderDragon.class, EntityDataSerializers.FLOAT),
            SynchedEntityData.defineId(MutantEnderDragon.class, EntityDataSerializers.FLOAT),
            SynchedEntityData.defineId(MutantEnderDragon.class, EntityDataSerializers.FLOAT)};
    private static final EntityDataAccessor<Boolean> FLYING = SynchedEntityData.defineId(MutantEnderDragon.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> ATTACK_HEAD = SynchedEntityData.defineId(MutantEnderDragon.class, EntityDataSerializers.INT);

    private final BossPart[] heads = new BossPart[HEADS];
    private final BossPart[] tail = new BossPart[2];
    private final BossPart[] parts;
    private final ServerBossEvent[] headBars = new ServerBossEvent[HEADS];
    private final int[] lastHeadHurt = new int[HEADS];
    private int attackCooldown = 40;
    private int modeTimer = 300;
    private float orbit;
    private boolean dying;
    @Nullable
    private EndCrystal crystal;
    @Nullable
    private EnderDragon fightProxy;

    public MutantEnderDragon(EntityType<? extends Monster> type, Level level) {
        super(type, level, BossEvent.BossBarColor.PINK);
        List<BossPart> all = new ArrayList<>();
        for (int i = 0; i < HEADS; i++) {
            this.heads[i] = new BossPart(this, "head", i, 2.2F, 2.2F);
            all.add(this.heads[i]);
            this.headBars[i] = new ServerBossEvent(Component.translatable("entity.umc.mutant_ender_dragon.head." + i),
                    BossEvent.BossBarColor.PURPLE, BossEvent.BossBarOverlay.NOTCHED_10);
        }
        for (int i = 0; i < this.tail.length; i++) {
            this.tail[i] = new BossPart(this, "tail", i, 2.0F, 2.0F);
            all.add(this.tail[i]);
        }
        this.parts = all.toArray(new BossPart[0]);
        this.setId(ENTITY_COUNTER.getAndAdd(this.parts.length + 1) + 1);
        this.noCulling = true;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, HEAD_HEALTH * HEADS)
                .add(Attributes.ARMOR, 10.0)
                .add(Attributes.ATTACK_DAMAGE, 20.0)
                .add(Attributes.MOVEMENT_SPEED, 0.3)
                .add(Attributes.FOLLOW_RANGE, 96.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0)
                .add(Attributes.STEP_HEIGHT, 2.0);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        for (EntityDataAccessor<Float> hp : HEAD_HP) {
            builder.define(hp, HEAD_HEALTH);
        }
        builder.define(FLYING, true);
        builder.define(ATTACK_HEAD, 1);
    }

    @Override
    protected void registerGoals() {
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, false));
    }

    @Override
    public void setId(int id) {
        super.setId(id);
        for (int i = 0; i < this.parts.length; i++) {
            this.parts[i].setId(id + i + 1);
        }
    }

    @Override
    public boolean isMultipartEntity() {
        return true;
    }

    @Override
    public PartEntity<?>[] getParts() {
        return this.parts;
    }

    public float headHealth(int head) {
        return this.entityData.get(HEAD_HP[head]);
    }

    public boolean isHeadAlive(int head) {
        return this.headHealth(head) > 0.0F;
    }

    public int headsAlive() {
        int alive = 0;
        for (int i = 0; i < HEADS; i++) {
            if (this.isHeadAlive(i)) {
                alive++;
            }
        }
        return alive;
    }

    public boolean isFlying() {
        return this.entityData.get(FLYING);
    }

    public int attackHead() {
        return this.entityData.get(ATTACK_HEAD);
    }

    /**
     * Where head {@code i} is, in blocks from the feet: x to the right, y up, z forward. The model uses the same numbers,
     * so the hitboxes sit on the drawn heads.
     */
    public Vec3 headOffset(int i, float partialTick) {
        float age = this.tickCount + partialTick;
        double side = (i - 1) * 2.4;
        double forward = 4.2 + (i == 1 ? 0.6 : 0.0);
        double up = 3.4 + 0.3 * Mth.sin(age * 0.1F + i * 2.0F);
        if (!this.animation.isIdle() && this.attackHead() == i) {
            float t = this.animation.time(partialTick);
            float lunge = this.animation.is(BITE) ? Mth.sin(Mth.clamp(t / 14.0F, 0, 1) * Mth.PI) * 2.2F
                    : Mth.clamp(t / 8.0F, 0, 1) * 0.9F;
            forward += lunge;
            up -= lunge * 0.5;
        }
        return new Vec3(side, up, forward);
    }

    private Vec3 toWorld(Vec3 local) {
        Vec3 fwd = BossFx.forward(this.yBodyRot);
        Vec3 right = BossFx.forward(this.yBodyRot + 90.0F).scale(-1);
        return this.position().add(right.scale(local.x)).add(0, local.y, 0).add(fwd.scale(local.z));
    }

    /** The world position of the middle of head {@code i}. */
    public Vec3 headPos(int i) {
        return this.toWorld(this.headOffset(i, 0.0F));
    }

    @Override
    public void aiStep() {
        if (!this.level().isClientSide && this.isAlive()) {
            this.move();
        }
        super.aiStep();
        for (int i = 0; i < HEADS; i++) {
            Vec3 pos = this.headPos(i).subtract(0, 1.1, 0);
            if (this.tickCount <= 1) {
                this.heads[i].snap(pos);
            } else {
                this.heads[i].place(pos);
            }
        }
        for (int i = 0; i < this.tail.length; i++) {
            Vec3 pos = this.toWorld(new Vec3(0, 1.0, -4.2 - i * 2.4));
            this.tail[i].place(pos);
        }
        if (this.level().isClientSide) {
            for (int i = 0; i < HEADS; i++) {
                if (this.isHeadAlive(i) && this.random.nextInt(4) == 0) {
                    Vec3 p = this.headPos(i);
                    this.level().addParticle(ParticleTypes.DRAGON_BREATH, p.x, p.y, p.z, 0, 0.02, 0);
                }
            }
        }
    }

    private void move() {
        LivingEntity target = this.target();
        if (this.isFlying()) {
            this.setNoGravity(true);
            Vec3 goal;
            if (target != null) {
                this.orbit += 0.025F;
                goal = target.position().add(Mth.cos(this.orbit) * 14.0, 9.0, Mth.sin(this.orbit) * 14.0);
            } else {
                goal = this.position().add(0, Math.max(0, 70 - this.getY()) * 0.05, 0);
            }
            goal = this.keepNearPortal(goal);
            Vec3 dir = goal.subtract(this.position());
            Vec3 motion = this.getDeltaMovement().scale(0.85);
            if (dir.lengthSqr() > 1.0) {
                motion = motion.add(dir.normalize().scale(0.09));
            }
            this.setDeltaMovement(motion);
            float wantYaw;
            if (target != null && !this.animation.isIdle()) {
                wantYaw = (float) (Mth.atan2(target.getZ() - this.getZ(), target.getX() - this.getX()) * Mth.RAD_TO_DEG) - 90.0F;
            } else {
                wantYaw = (float) (Mth.atan2(motion.z, motion.x) * Mth.RAD_TO_DEG) - 90.0F;
            }
            this.setYRot(Mth.approachDegrees(this.getYRot(), wantYaw, 6.0F));
            this.yBodyRot = this.getYRot();
            this.yHeadRot = this.getYRot();
        } else {
            this.setNoGravity(false);
            if (target != null && !this.animation.isIdle()) {
                float wantYaw = (float) (Mth.atan2(target.getZ() - this.getZ(), target.getX() - this.getX()) * Mth.RAD_TO_DEG) - 90.0F;
                this.setYRot(Mth.approachDegrees(this.getYRot(), wantYaw, 8.0F));
                this.yBodyRot = this.getYRot();
            }
        }
    }

    /** Inside the dragon fight the mutant stays around the exit portal, so the fight never loses its dragon. */
    private Vec3 keepNearPortal(Vec3 goal) {
        if (this.inDragonFight() && new Vec3(goal.x, 0, goal.z).length() > 90.0) {
            return new Vec3(goal.x * 0.5, Math.max(goal.y, 70.0), goal.z * 0.5);
        }
        return goal;
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        this.setHealth(Math.max(1.0F, this.totalHeadHealth()));
        this.regrowHeads();
        this.tickHeadBars();
        this.tickCrystal();
        this.tickDragonFight();
        LivingEntity target = this.target();
        if (--this.modeTimer <= 0 && this.animation.isIdle()) {
            boolean fly = !this.isFlying();
            this.entityData.set(FLYING, fly);
            this.modeTimer = fly ? 360 + this.random.nextInt(120) : 260 + this.random.nextInt(120);
            if (fly) {
                this.setDeltaMovement(this.getDeltaMovement().add(0, 1.0, 0));
                this.playSound(SoundEvents.ENDER_DRAGON_FLAP, 5.0F, 0.6F);
            }
        }
        if (!this.isFlying() && target != null && this.animation.isIdle() && this.tickCount % 10 == 0) {
            if (this.distanceTo(target) > 7.0) {
                this.getNavigation().moveTo(target, 1.1);
            } else {
                this.getNavigation().stop();
            }
        }
        if (this.attackCooldown > 0) {
            this.attackCooldown--;
        }
        switch (this.animation.id()) {
            case BREATH -> this.tickBreath(target);
            case FIREBALLS -> this.tickFireballs(target);
            case BITE -> this.tickBite(target);
            case ROAR -> {
                if (this.animation.tick() >= 30) {
                    this.finish(10);
                }
            }
            default -> this.chooseAttack(target);
        }
        if (this.isFlying() && this.tickCount % 18 == 0) {
            this.playSound(SoundEvents.ENDER_DRAGON_FLAP, 4.0F, 0.7F + this.random.nextFloat() * 0.2F);
        }
    }

    private float totalHeadHealth() {
        float total = 0.0F;
        for (int i = 0; i < HEADS; i++) {
            total += Math.max(0.0F, this.headHealth(i));
        }
        return total;
    }

    private void regrowHeads() {
        for (int i = 0; i < HEADS; i++) {
            float hp = this.headHealth(i);
            if (hp > 0.0F && hp < HEAD_HEALTH && this.tickCount - this.lastHeadHurt[i] > 80
                    && (hp < HEAD_HEALTH * 0.5F || this.tickCount % 4 == 0)) {
                this.entityData.set(HEAD_HP[i], Math.min(HEAD_HEALTH, hp + (hp < HEAD_HEALTH * 0.5F ? 1.5F : 0.5F)));
                if (this.tickCount % 5 == 0) {
                    Vec3 p = this.headPos(i);
                    BossFx.burst(this.level(), ParticleTypes.HAPPY_VILLAGER, p, 3, 0.8, 0.0);
                }
            }
        }
    }

    private void tickHeadBars() {
        for (int i = 0; i < HEADS; i++) {
            this.headBars[i].setProgress(Math.max(0.0F, this.headHealth(i) / HEAD_HEALTH));
            this.headBars[i].setVisible(this.isHeadAlive(i));
        }
    }

    private void tickCrystal() {
        if (this.level().dimension() != Level.END) {
            return;
        }
        if (this.crystal != null && !this.crystal.isAlive()) {
            this.crystal = null;
        }
        if (this.crystal == null && this.tickCount % 10 == 0) {
            this.crystal = this.level().getEntitiesOfClass(EndCrystal.class, this.getBoundingBox().inflate(32.0)).stream()
                    .min((a, b) -> Double.compare(a.distanceToSqr(this), b.distanceToSqr(this))).orElse(null);
        }
        if (this.crystal != null) {
            this.crystal.setBeamTarget(BlockPos.containing(this.position().add(0, 2, 0)));
            for (int i = 0; i < HEADS; i++) {
                float hp = this.headHealth(i);
                if (hp > 0.0F && hp < HEAD_HEALTH) {
                    this.entityData.set(HEAD_HP[i], Math.min(HEAD_HEALTH, hp + 0.25F));
                }
            }
        }
    }

    @Nullable
    private EndDragonFight dragonFight() {
        return this.level() instanceof ServerLevel server && server.dimension() == Level.END ? server.getDragonFight() : null;
    }

    private boolean inDragonFight() {
        EndDragonFight fight = this.dragonFight();
        return fight != null && this.getUUID().equals(fight.getDragonUUID());
    }

    /**
     * Keeps the dragon fight pointed at this mutant: a stand-in dragon with this UUID and health reports to the fight
     * every tick, so it never spawns another dragon and it finishes normally when the mutant dies.
     */
    @Nullable
    private EnderDragon proxy() {
        EndDragonFight fight = this.dragonFight();
        if (fight == null || !this.getUUID().equals(fight.getDragonUUID())) {
            return null;
        }
        if (this.fightProxy == null) {
            this.fightProxy = EntityType.ENDER_DRAGON.create(this.level());
            if (this.fightProxy == null) {
                return null;
            }
            this.fightProxy.setUUID(this.getUUID());
            this.fightProxy.getAttribute(Attributes.MAX_HEALTH).setBaseValue(this.getMaxHealth());
        }
        this.fightProxy.setCustomName(this.getDisplayName());
        this.fightProxy.setHealth(this.getHealth());
        return this.fightProxy;
    }

    private void tickDragonFight() {
        EnderDragon proxy = this.proxy();
        if (proxy != null) {
            this.dragonFight().updateDragon(proxy);
        }
    }

    @Override
    protected boolean showsBossBar() {
        return !this.inDragonFight();
    }

    private void chooseAttack(@Nullable LivingEntity target) {
        if (target == null || this.attackCooldown > 0 || this.headsAlive() == 0) {
            return;
        }
        int head = this.randomAliveHead();
        this.entityData.set(ATTACK_HEAD, head);
        double dist = this.headPos(head).distanceTo(target.position().add(0, target.getBbHeight() / 2, 0));
        if (dist < 6.5) {
            this.animation.play(BITE);
        } else if (this.random.nextBoolean() && dist < 18) {
            this.animation.play(BREATH);
        } else {
            this.animation.play(FIREBALLS);
        }
    }

    private int randomAliveHead() {
        int[] alive = new int[HEADS];
        int count = 0;
        for (int i = 0; i < HEADS; i++) {
            if (this.isHeadAlive(i)) {
                alive[count++] = i;
            }
        }
        return count == 0 ? 1 : alive[this.random.nextInt(count)];
    }

    private void finish(int cooldown) {
        this.animation.stop();
        this.attackCooldown = cooldown + Math.max(0, (this.headsAlive() - 1) * -5);
    }

    private void tickBreath(@Nullable LivingEntity target) {
        int t = this.animation.tick();
        int head = this.attackHead();
        if (!this.isHeadAlive(head)) {
            this.finish(10);
            return;
        }
        Vec3 mouth = this.headPos(head);
        if (target != null && t >= 10 && t <= 40) {
            Vec3 aim = target.position().add(0, target.getBbHeight() / 2, 0).subtract(mouth).normalize();
            if (this.level() instanceof ServerLevel server) {
                for (int i = 1; i < 12; i += 2) {
                    Vec3 p = mouth.add(aim.scale(i));
                    server.sendParticles(ParticleTypes.DRAGON_BREATH, p.x, p.y, p.z, 4, 0.15 * i / 3, 0.15 * i / 3, 0.15 * i / 3, 0.01);
                }
            }
            if (t % 5 == 0) {
                for (LivingEntity victim : BossFx.victims(this, mouth, 13.0)) {
                    Vec3 to = victim.position().add(0, victim.getBbHeight() / 2, 0).subtract(mouth);
                    if (to.normalize().dot(aim) > 0.88) {
                        victim.hurt(this.damageSources().indirectMagic(this, this), 4.0F);
                        victim.addEffect(new MobEffectInstance(MobEffects.POISON, 80, 1), this);
                    }
                }
            }
            if (t == 10) {
                this.playSound(SoundEvents.ENDER_DRAGON_GROWL, 5.0F, 0.8F);
            }
        }
        if (t == 40 && target != null) {
            AreaEffectCloud acid = new AreaEffectCloud(this.level(), target.getX(), target.getY(), target.getZ());
            acid.setOwner(this);
            acid.setParticle(ParticleTypes.DRAGON_BREATH);
            acid.setRadius(3.5F);
            acid.setDuration(160);
            acid.setRadiusPerTick(-0.01F);
            acid.addEffect(new MobEffectInstance(MobEffects.HARM, 1, 1));
            this.level().addFreshEntity(acid);
        }
        if (t >= 50) {
            this.finish(30);
        }
    }

    private void tickFireballs(@Nullable LivingEntity target) {
        int t = this.animation.tick();
        int head = this.attackHead();
        if (target != null && this.isHeadAlive(head) && (t == 10 || t == 16 || t == 22)) {
            Vec3 mouth = this.headPos(head);
            Vec3 aim = target.position().add(0, target.getBbHeight() / 2, 0).subtract(mouth).normalize();
            DragonFireball ball = new DragonFireball(this.level(), this, aim);
            ball.moveTo(mouth.x, mouth.y, mouth.z, 0, 0);
            this.level().addFreshEntity(ball);
            this.playSound(SoundEvents.ENDER_DRAGON_SHOOT, 4.0F, 0.8F);
        }
        if (t >= 30) {
            this.finish(30);
        }
    }

    private void tickBite(@Nullable LivingEntity target) {
        int t = this.animation.tick();
        int head = this.attackHead();
        if (t == 8 && this.isHeadAlive(head)) {
            Vec3 mouth = this.headPos(head);
            for (LivingEntity victim : BossFx.victims(this, mouth, 3.5)) {
                victim.hurt(this.damageSources().mobAttack(this), (float) this.getAttributeValue(Attributes.ATTACK_DAMAGE));
                Vec3 push = victim.position().subtract(this.position()).normalize();
                victim.push(push.x * 1.2, 0.5, push.z * 1.2);
            }
            this.playSound(SoundEvents.EVOKER_FANGS_ATTACK, 3.0F, 0.5F);
        }
        if (t >= 20) {
            this.finish(20);
        }
    }

    @Override
    public boolean hurtPart(BossPart part, DamageSource source, float amount) {
        if (part.name.equals("tail") || this.dying) {
            if (part.name.equals("tail")) {
                this.playSound(SoundEvents.ANVIL_LAND, 1.0F, 1.6F);
            }
            return false;
        }
        int i = part.index;
        if (!this.isHeadAlive(i) || this.tickCount - this.lastHeadHurt[i] < 10 && amount < 30.0F) {
            return false;
        }
        if (source.getEntity() instanceof MutantEnderDragon || source.is(DamageTypeTags.IS_FALL)) {
            return false;
        }
        this.lastHeadHurt[i] = this.tickCount;
        if (source.getEntity() instanceof LivingEntity attacker && attacker != this) {
            this.setLastHurtByMob(attacker);
            if (attacker instanceof Player player) {
                this.setLastHurtByPlayer(player);
            }
        }
        float hp = this.headHealth(i) - amount;
        this.entityData.set(HEAD_HP[i], Math.max(0.0F, hp));
        this.playSound(SoundEvents.ENDER_DRAGON_HURT, 3.0F, 0.8F + i * 0.2F);
        this.hurtTime = 10;
        this.level().broadcastDamageEvent(this, source);
        if (hp <= 0.0F) {
            this.decapitate(i, source);
        }
        return true;
    }

    private void decapitate(int i, DamageSource source) {
        Vec3 p = this.headPos(i);
        BossFx.burst(this.level(), ParticleTypes.EXPLOSION_EMITTER, p, 1, 0.0, 0.0);
        BossFx.burst(this.level(), ParticleTypes.DRAGON_BREATH, p, 60, 1.0, 0.1);
        this.playSound(SoundEvents.ENDER_DRAGON_GROWL, 6.0F, 0.5F);
        this.headBars[i].setVisible(false);
        if (this.headsAlive() == 0) {
            this.dying = true;
            this.setHealth(1.0F);
            super.hurt(source, Float.MAX_VALUE);
        } else {
            this.animation.play(ROAR);
            this.entityData.set(ATTACK_HEAD, this.randomAliveHead());
        }
    }

    @Override
    public boolean isPartActive(BossPart part) {
        return !part.name.equals("head") || this.isHeadAlive(part.index);
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (this.headsAlive() > 0 && !source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            if (source.getEntity() instanceof Player && this.tickCount % 5 == 0) {
                this.playSound(SoundEvents.SHIELD_BLOCK, 2.0F, 0.5F);
            }
            return false;
        }
        return super.hurt(source, amount);
    }

    @Override
    public void die(DamageSource source) {
        super.die(source);
        EnderDragon proxy = this.proxy();
        if (proxy != null) {
            proxy.setHealth(0.0F);
            this.dragonFight().setDragonKilled(proxy);
        }
        for (ServerBossEvent bar : this.headBars) {
            bar.removeAllPlayers();
        }
        if (this.level() instanceof ServerLevel server) {
            ExperienceOrb.award(server, this.position(), 6000);
        }
    }

    @Override
    protected void tickDeath() {
        this.deathTime++;
        this.setDeltaMovement(0, 0.08, 0);
        this.setNoGravity(true);
        if (this.level() instanceof ServerLevel server && this.deathTime % 4 == 0) {
            server.sendParticles(ParticleTypes.EXPLOSION_EMITTER, this.getX() + this.random.nextGaussian() * 3,
                    this.getY() + 2 + this.random.nextGaussian() * 2, this.getZ() + this.random.nextGaussian() * 3, 1, 0, 0, 0, 0);
        }
        if (this.deathTime == 1) {
            this.playSound(SoundEvents.ENDER_DRAGON_DEATH, 6.0F, 0.7F);
        }
        if (this.deathTime >= 80 && !this.level().isClientSide && !this.isRemoved()) {
            this.remove(RemovalReason.KILLED);
        }
    }

    @Override
    public void startSeenByPlayer(ServerPlayer player) {
        super.startSeenByPlayer(player);
        for (ServerBossEvent bar : this.headBars) {
            bar.addPlayer(player);
        }
    }

    @Override
    public void stopSeenByPlayer(ServerPlayer player) {
        super.stopSeenByPlayer(player);
        for (ServerBossEvent bar : this.headBars) {
            bar.removePlayer(player);
        }
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        for (int i = 0; i < HEADS; i++) {
            tag.putFloat("Head" + i, this.headHealth(i));
        }
        tag.putBoolean("Flying", this.isFlying());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        for (int i = 0; i < HEADS; i++) {
            if (tag.contains("Head" + i)) {
                this.entityData.set(HEAD_HP[i], tag.getFloat("Head" + i));
            }
        }
        this.entityData.set(FLYING, tag.getBoolean("Flying"));
    }

    @Override
    public boolean canBeAffected(MobEffectInstance effect) {
        return false;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.ENDER_DRAGON_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.ENDER_DRAGON_HURT;
    }

    @Override
    protected float getSoundVolume() {
        return 5.0F;
    }

    @Override
    public boolean fireImmune() {
        return true;
    }

    @Override
    public boolean canAttack(LivingEntity target) {
        return target.canBeSeenAsEnemy();
    }

    @Override
    protected void checkFallDamage(double y, boolean onGround, net.minecraft.world.level.block.state.BlockState state, BlockPos pos) {
    }

    @Override
    public boolean isPickable() {
        return true;
    }

    @Override
    public net.minecraft.world.phys.AABB getBoundingBoxForCulling() {
        return this.getBoundingBox().inflate(8.0);
    }

    @Override
    protected boolean shouldDespawnInPeaceful() {
        return false;
    }

    @Override
    public void checkDespawn() {
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        return super.doHurtTarget(target);
    }
}
