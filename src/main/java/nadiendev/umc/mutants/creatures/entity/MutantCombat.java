package nadiendev.umc.mutants.creatures.entity;

import fuzs.mutantmonsters.world.level.SeismicWave;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Attack helpers shared by the mutant creatures: arcs in front, areas, knockback and seismic waves. */
public final class MutantCombat {

    private MutantCombat() {
    }

    /** Whether {@code attacker} may hurt {@code victim} with an area attack. */
    public static boolean canHarm(Mob attacker, Entity victim) {
        if (victim == attacker || !(victim instanceof LivingEntity living) || !living.isAlive() || attacker.isAlliedTo(victim)) {
            return false;
        }
        if (!EntitySelector.NO_CREATIVE_OR_SPECTATOR.test(victim)) {
            return false;
        }
        if (victim == attacker.getTarget()) {
            return true;
        }
        if (attacker instanceof OwnableEntity ownable && ownable.getOwnerUUID() != null) {
            // Friendly mutants never hit players or what their owner owns.
            if (victim instanceof Player || victim instanceof OwnableEntity other && ownable.getOwnerUUID().equals(other.getOwnerUUID())) {
                return false;
            }
            return victim instanceof Enemy;
        }
        if (attacker instanceof Enemy) {
            return !(victim instanceof Enemy) && victim.getType() != attacker.getType();
        }
        return victim instanceof Enemy;
    }

    /** Every living entity in front of {@code attacker}, up to {@code reach} blocks and within {@code halfAngle} degrees. */
    public static List<LivingEntity> inFront(Mob attacker, double reach, float halfAngle) {
        List<LivingEntity> hit = new ArrayList<>();
        Vec3 look = Vec3.directionFromRotation(0.0F, attacker.getYRot());
        AABB box = attacker.getBoundingBox().inflate(reach, 1.0, reach);
        for (LivingEntity living : attacker.level().getEntitiesOfClass(LivingEntity.class, box, e -> canHarm(attacker, e))) {
            Vec3 to = living.position().subtract(attacker.position());
            Vec3 flat = new Vec3(to.x, 0.0, to.z);
            double distance = flat.length() - living.getBbWidth() * 0.5 - attacker.getBbWidth() * 0.5;
            if (distance > reach) {
                continue;
            }
            if (flat.lengthSqr() < 1.0E-4 || Math.toDegrees(Math.acos(Mth.clamp(flat.normalize().dot(look), -1.0, 1.0))) <= halfAngle) {
                hit.add(living);
            }
        }
        return hit;
    }

    /** Every living entity around {@code center} within {@code radius} that {@code attacker} may harm. */
    public static List<LivingEntity> around(Mob attacker, Vec3 center, double radius) {
        AABB box = new AABB(center, center).inflate(radius, radius * 0.6 + 1.0, radius);
        return attacker.level().getEntitiesOfClass(LivingEntity.class, box,
                e -> canHarm(attacker, e) && e.position().distanceToSqr(center) <= radius * radius);
    }

    /** Hurts every entity in front of the attacker and runs {@code onHit} for those that took damage. */
    public static int strike(Mob attacker, double reach, float halfAngle, float damage, Consumer<LivingEntity> onHit) {
        int count = 0;
        for (LivingEntity living : inFront(attacker, reach, halfAngle)) {
            if (living.hurt(attacker.damageSources().mobAttack(attacker), damage)) {
                onHit.accept(living);
                count++;
            }
        }
        return count;
    }

    /** Pushes {@code entity} away from {@code from} and up, syncing the motion of players. */
    public static void knock(Entity entity, Vec3 from, double strength, double up) {
        Vec3 away = entity.position().subtract(from);
        away = new Vec3(away.x, 0.0, away.z);
        if (away.lengthSqr() < 1.0E-4) {
            away = new Vec3(0.0, 0.0, 1.0);
        }
        double resistance = entity instanceof LivingEntity living ? 1.0 - living.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE) * 0.5 : 1.0;
        away = away.normalize().scale(strength * resistance);
        entity.setDeltaMovement(entity.getDeltaMovement().add(away.x, up * resistance, away.z));
        entity.hurtMarked = true;
        sync(entity);
    }

    /** Sends the motion of a player right away, like Mutant Monsters does after its throws. */
    public static void sync(Entity entity) {
        if (entity instanceof ServerPlayer player) {
            player.connection.send(new ClientboundSetEntityMotionPacket(entity));
        }
    }

    /** Particles on the server, seen by everyone around. */
    public static void particles(Entity entity, ParticleOptions particle, Vec3 at, int count, double spread, double speed) {
        if (entity.level() instanceof ServerLevel level) {
            level.sendParticles(particle, at.x, at.y, at.z, count, spread, spread * 0.5, spread, speed);
        }
    }

    /** Mutant Monsters seismic waves from {@code start} blocks in front of {@code mob} to {@code length} blocks further. */
    public static void waves(Mob mob, List<SeismicWave> list, double dirX, double dirZ, double start, double length) {
        int x = Mth.floor(mob.getX() + dirX * start);
        int y = Mth.floor(mob.getBoundingBox().minY);
        int z = Mth.floor(mob.getZ() + dirZ * start);
        int x1 = Mth.floor(mob.getX() + dirX * (start + length));
        int z1 = Mth.floor(mob.getZ() + dirZ * (start + length));
        SeismicWave.createWaves(mob.level(), list, x, z, x1, z1, y);
    }

    /** Waves towards the target of {@code mob}, or straight ahead without one. */
    public static void wavesAtTarget(Mob mob, List<SeismicWave> list, double start, double length) {
        Vec3 dir = mob.getTarget() != null ? mob.getTarget().position().subtract(mob.position()) : Vec3.directionFromRotation(0.0F, mob.getYRot());
        dir = new Vec3(dir.x, 0.0, dir.z);
        if (dir.lengthSqr() < 1.0E-4) {
            dir = Vec3.directionFromRotation(0.0F, mob.getYRot());
        }
        dir = dir.normalize();
        waves(mob, list, dir.x, dir.z, start, length);
    }

    /** Waves in every direction around the mob. */
    public static void ring(Mob mob, List<SeismicWave> list, double radius) {
        for (int i = 0; i < 8; i++) {
            double angle = Math.PI * 2.0 * i / 8.0;
            waves(mob, list, Math.cos(angle), Math.sin(angle), 1.5, radius);
        }
    }

    /** Runs one wave per tick: breaks the ground and hurts what stands on it. */
    public static void tickWaves(Mob mob, List<SeismicWave> list, float damage, Consumer<LivingEntity> onHit) {
        if (list.isEmpty()) {
            return;
        }
        SeismicWave wave = list.remove(0);
        wave.affectBlocks(mob.level(), mob);
        AABB box = new AABB(wave.getX(), wave.getY() + 1.0, wave.getZ(), wave.getX() + 1.0, wave.getY() + 2.0, wave.getZ() + 1.0);
        if (wave.isFirst()) {
            box = box.inflate(0.6, 0.4, 0.6);
        }
        for (Entity entity : mob.level().getEntities(mob, box, e -> canHarm(mob, e))) {
            if (entity.hurt(mob.damageSources().mobAttack(mob), wave.isFirst() ? damage * 1.3F : damage)) {
                onHit.accept((LivingEntity) entity);
            }
            knock(entity, mob.position(), 0.3, 0.1);
        }
    }
}
