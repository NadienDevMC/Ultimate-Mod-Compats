package nadiendev.umc.mutants.bosses.common;

import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.EventHooks;

/** Small helpers shared by the bosses: shockwaves, pulls, particles and block breaking. */
public final class BossFx {

    private BossFx() {
    }

    /** Living entities around {@code center} that {@code attacker} may hurt. */
    public static List<LivingEntity> victims(Entity attacker, Vec3 center, double radius) {
        AABB box = new AABB(center, center).inflate(radius);
        return attacker.level().getEntitiesOfClass(LivingEntity.class, box, target -> canHit(attacker, target)
                && target.distanceToSqr(center) <= radius * radius);
    }

    public static boolean canHit(Entity attacker, LivingEntity target) {
        if (target == attacker || !target.isAlive() || target.isAlliedTo(attacker) || attacker.isPassengerOfSameVehicle(target)) {
            return false;
        }
        if (target instanceof Player player && (player.isCreative() || player.isSpectator())) {
            return false;
        }
        if (target.getType() == attacker.getType()) {
            return false;
        }
        return !(attacker instanceof Mob mob && target instanceof Mob other && other.getTarget() != mob && mob.getTarget() != other
                && other.getType().getCategory() == mob.getType().getCategory() && !(other instanceof net.minecraft.world.entity.animal.IronGolem));
    }

    /**
     * A ring shockwave: hurts and launches everything around {@code center}, with an optional effect, and throws up the
     * block particles of the ground.
     */
    public static void shockwave(LivingEntity attacker, Vec3 center, double radius, float damage, double launch,
                                 @Nullable MobEffectInstance effect, DamageSource source) {
        for (LivingEntity target : victims(attacker, center, radius)) {
            if (target.hurt(source, damage)) {
                Vec3 push = target.position().subtract(center).multiply(1, 0, 1);
                push = push.lengthSqr() < 1.0E-4 ? new Vec3(0, 0, 0) : push.normalize().scale(launch);
                target.push(push.x, launch * 0.6 + 0.2, push.z);
                target.hurtMarked = true;
                if (effect != null) {
                    target.addEffect(new MobEffectInstance(effect), attacker);
                }
            }
        }
        groundRing(attacker.level(), center, radius);
    }

    /** Block particles in a ring on the ground. */
    public static void groundRing(Level level, Vec3 center, double radius) {
        if (!(level instanceof ServerLevel server)) {
            return;
        }
        int points = Mth.clamp((int) (radius * 8), 8, 96);
        for (int i = 0; i < points; i++) {
            double angle = Math.PI * 2 * i / points;
            double x = center.x + Math.cos(angle) * radius;
            double z = center.z + Math.sin(angle) * radius;
            BlockPos ground = BlockPos.containing(x, center.y - 0.5, z);
            BlockState state = level.getBlockState(ground);
            if (state.isAir()) {
                ground = ground.below();
                state = level.getBlockState(ground);
            }
            if (!state.isAir()) {
                server.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, state), x, ground.getY() + 1.1, z, 3, 0.2, 0.1, 0.2, 0.15);
            }
        }
    }

    /** Pushes {@code entity} toward {@code to}. */
    public static void pull(Entity entity, Vec3 to, double strength) {
        Vec3 dir = to.subtract(entity.position());
        if (dir.lengthSqr() < 1.0E-4) {
            return;
        }
        Vec3 motion = dir.normalize().scale(strength);
        entity.setDeltaMovement(entity.getDeltaMovement().scale(0.6).add(motion));
        entity.hurtMarked = true;
        entity.fallDistance = 0.0F;
        if (entity instanceof ServerPlayer player) {
            player.connection.send(new net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket(player));
        }
    }

    /** Particles along a straight line. */
    public static void line(Level level, ParticleOptions particle, Vec3 from, Vec3 to, double step) {
        if (!(level instanceof ServerLevel server)) {
            return;
        }
        Vec3 dir = to.subtract(from);
        int count = Math.max(1, (int) (dir.length() / step));
        for (int i = 0; i <= count; i++) {
            Vec3 p = from.add(dir.scale((double) i / count));
            server.sendParticles(particle, p.x, p.y, p.z, 1, 0.05, 0.05, 0.05, 0.0);
        }
    }

    public static void burst(Level level, ParticleOptions particle, Vec3 at, int count, double spread, double speed) {
        if (level instanceof ServerLevel server) {
            server.sendParticles(particle, at.x, at.y, at.z, count, spread, spread, spread, speed);
        }
    }

    public static boolean griefing(Mob mob) {
        return EventHooks.canEntityGrief(mob.level(), mob);
    }

    /** Breaks the blocks inside {@code box} that are not harder than {@code maxHardness}; returns how many broke. */
    public static int breakBlocks(Mob mob, AABB box, float maxHardness, boolean drop) {
        if (!griefing(mob)) {
            return 0;
        }
        Level level = mob.level();
        int broken = 0;
        for (BlockPos pos : BlockPos.betweenClosed(Mth.floor(box.minX), Mth.floor(box.minY), Mth.floor(box.minZ),
                Mth.floor(box.maxX), Mth.floor(box.maxY), Mth.floor(box.maxZ))) {
            BlockState state = level.getBlockState(pos);
            if (state.isAir()) {
                continue;
            }
            float hardness = state.getDestroySpeed(level, pos);
            if (hardness >= 0 && hardness <= maxHardness && state.getFluidState().isEmpty()
                    && EventHooks.onEntityDestroyBlock(mob, pos, state)) {
                level.destroyBlock(pos, drop && broken % 3 == 0, mob);
                broken++;
            }
        }
        return broken;
    }

    /** A lightning bolt at {@code pos}; a visual one only shows and sounds. */
    public static void lightning(ServerLevel level, Vec3 pos, boolean visualOnly, @Nullable Entity cause) {
        LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(level);
        if (bolt != null) {
            bolt.moveTo(pos.x, pos.y, pos.z);
            bolt.setVisualOnly(visualOnly);
            if (cause instanceof ServerPlayer player) {
                bolt.setCause(player);
            }
            level.addFreshEntity(bolt);
        }
    }

    /** The ground height below {@code pos}, searching down {@code depth} blocks. */
    public static double groundY(Level level, Vec3 pos, int depth) {
        BlockPos.MutableBlockPos cursor = BlockPos.containing(pos).mutable();
        for (int i = 0; i < depth; i++) {
            if (!level.getBlockState(cursor.below()).getCollisionShape(level, cursor.below()).isEmpty()) {
                return cursor.getY();
            }
            cursor.move(0, -1, 0);
        }
        return pos.y;
    }

    /** Horizontal unit vector for a yaw in degrees (the way Minecraft entities face). */
    public static Vec3 forward(float yawDegrees) {
        float rad = yawDegrees * Mth.DEG_TO_RAD;
        return new Vec3(-Mth.sin(rad), 0, Mth.cos(rad));
    }
}
