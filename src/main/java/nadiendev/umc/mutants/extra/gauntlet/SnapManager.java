package nadiendev.umc.mutants.extra.gauntlet;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.UUID;
import nadiendev.umc.core.config.CompatSwitches;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import org.joml.Vector3f;

/**
 * The charges and snaps in progress. Timeline after the charge (in ticks): 0 the finger animation starts (0.6 s, synced by the snap
 * time component), 7 the flick: click, spell sound and a white flash; 10 the dust starts. Every living entity of the
 * user's level within {@link #RADIUS} blocks horizontally (15 chunks) is collected once (only loaded entities exist) and
 * killed nearest first, {@link #PER_TICK} per tick, so a crowded area does not freeze the server.
 */
public final class SnapManager {

    /** 15 chunks. */
    public static final double RADIUS = 15 * 16;
    static final int FLICK_TICK = 7;
    static final int DUST_TICK = 10;
    static final int PER_TICK = 40;
    private static final DustParticleOptions DUST = new DustParticleOptions(new Vector3f(0.38F, 0.29F, 0.2F), 1.6F);

    private static final List<Snap> SNAPS = new ArrayList<>();
    private static final List<Charge> CHARGES = new ArrayList<>();

    private SnapManager() {
    }

    static void register(IEventBus bus) {
        bus.addListener(SnapManager::onLevelTick);
        bus.addListener(SnapManager::onServerStopping);
    }

    /**
     * The snap key (or right click with an empty main hand) of {@code player}: with the gauntlet worn in the chestplate
     * slot, all six stones and no cooldown, it starts the one second charge; otherwise it says why on the action bar.
     */
    static void tryCharge(ServerPlayer player) {
        ItemStack stack = player.getItemBySlot(EquipmentSlot.CHEST);
        if (!(stack.getItem() instanceof InfinityGauntletItem item) || !player.isAlive() || player.isSpectator()) {
            return;
        }
        int stones = Integer.bitCount(GauntletItems.stones(stack));
        if (stones < GauntletItems.STONES.length) {
            player.displayClientMessage(Component.translatable(item.getDescriptionId() + ".missing", stones).withStyle(ChatFormatting.RED), true);
            return;
        }
        if (player.getCooldowns().isOnCooldown(item)) {
            player.displayClientMessage(Component.translatable(item.getDescriptionId() + ".cooldown").withStyle(ChatFormatting.RED), true);
            return;
        }
        for (Charge charge : CHARGES) {
            if (charge.user.equals(player.getUUID())) {
                return;
            }
        }
        ServerLevel level = player.serverLevel();
        stack.set(GauntletItems.CHARGE_TIME.get(), level.getGameTime());
        CHARGES.add(new Charge(level, player.getUUID(), level.getGameTime()));
        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.BEACON_POWER_SELECT, SoundSource.PLAYERS, 1.0F, 1.4F);
    }

    /** The end of the charge: the snap starts (animation, cooldown) and the dust is scheduled. */
    private static void snap(ServerPlayer player, ItemStack stack) {
        ServerLevel level = player.serverLevel();
        stack.remove(GauntletItems.CHARGE_TIME.get());
        stack.set(GauntletItems.SNAP_TIME.get(), level.getGameTime());
        if (InfinityGauntletItem.cooldownTicks() > 0) {
            player.getCooldowns().addCooldown(stack.getItem(), InfinityGauntletItem.cooldownTicks());
        }
        player.awardStat(Stats.ITEM_USED.get(stack.getItem()));
        schedule(level, player);
    }

    /** One tick of the charges of {@code level}: sparks, then the snap, or cancelled if the gauntlet was taken off. */
    private static void tickCharges(ServerLevel level) {
        for (Iterator<Charge> it = CHARGES.iterator(); it.hasNext(); ) {
            Charge charge = it.next();
            if (charge.level != level) {
                continue;
            }
            ServerPlayer player = level.getPlayerByUUID(charge.user) instanceof ServerPlayer p ? p : null;
            ItemStack stack = player == null ? ItemStack.EMPTY : player.getItemBySlot(EquipmentSlot.CHEST);
            Long start = stack.get(GauntletItems.CHARGE_TIME.get());
            if (player == null || !player.isAlive() || !(stack.getItem() instanceof InfinityGauntletItem) || start == null || start != charge.start) {
                if (start != null) {
                    stack.remove(GauntletItems.CHARGE_TIME.get());
                }
                it.remove();
                continue;
            }
            long age = level.getGameTime() - charge.start;
            if (age % 2 == 0) {
                Vec3 hand = InfinityGauntletItem.handPosition(player);
                level.sendParticles(ParticleTypes.END_ROD, hand.x, hand.y, hand.z, 3, 0.25, 0.2, 0.25, 0.02);
            }
            if (age >= InfinityGauntletItem.CHARGE_TICKS) {
                it.remove();
                snap(player, stack);
            }
        }
    }

    static void schedule(ServerLevel level, Player user) {
        SNAPS.add(new Snap(level, user.getUUID(), user.position(), level.getGameTime()));
    }

    private static void onServerStopping(ServerStoppingEvent event) {
        SNAPS.clear();
        CHARGES.clear();
    }

    private static void onLevelTick(LevelTickEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel level)) {
            return;
        }
        if (!CHARGES.isEmpty()) {
            tickCharges(level);
        }
        if (SNAPS.isEmpty()) {
            return;
        }
        for (Iterator<Snap> it = SNAPS.iterator(); it.hasNext(); ) {
            Snap snap = it.next();
            if (snap.level != level) {
                continue;
            }
            long age = level.getGameTime() - snap.start;
            Entity user = level.getEntity(snap.user);
            if (user != null) {
                snap.centre = user.position();
            }
            if (age == FLICK_TICK) {
                flick(level, user, snap.centre);
            }
            if (age >= DUST_TICK && snap.tick(level, user)) {
                it.remove();
            }
        }
    }

    /** The click of the fingers: sounds and the white flash around the user. */
    private static void flick(ServerLevel level, Entity user, Vec3 centre) {
        Vec3 hand = user instanceof LivingEntity living ? InfinityGauntletItem.handPosition(living) : centre.add(0, 2, 0);
        level.playSound(null, hand.x, hand.y, hand.z, SoundEvents.NOTE_BLOCK_HAT.value(), SoundSource.PLAYERS, 2.0F, 2.0F);
        level.playSound(null, hand.x, hand.y, hand.z, SoundEvents.ILLUSIONER_CAST_SPELL, SoundSource.PLAYERS, 4.0F, 0.5F);
        level.playSound(null, hand.x, hand.y, hand.z, SoundEvents.BEACON_DEACTIVATE, SoundSource.PLAYERS, 2.0F, 0.6F);
        level.sendParticles(ParticleTypes.FLASH, hand.x, hand.y, hand.z, 3, 0.1, 0.1, 0.1, 0.0);
        level.sendParticles(ParticleTypes.END_ROD, hand.x, hand.y, hand.z, 80, 0.2, 0.2, 0.2, 0.35);
        level.sendParticles(ParticleTypes.WHITE_ASH, centre.x, centre.y + 1.0, centre.z, 300, 4.0, 2.0, 4.0, 0.05);
    }

    /** Whether the snap of {@code user} kills {@code entity}. */
    static boolean canKill(Entity entity, Entity user, UUID userId, boolean killPlayers) {
        if (!(entity instanceof LivingEntity living) || entity == user || entity.getUUID().equals(userId) || !living.isAlive()
                || living instanceof ArmorStand || living.isInvulnerable()) {
            return false;
        }
        if (living instanceof Player player) {
            return killPlayers && !player.isCreative() && !player.isSpectator();
        }
        return true;
    }

    /** Turns {@code victim} to dust: ash particles, then a kill that ignores armour, invulnerability frames and totems. */
    static void disintegrate(ServerLevel level, LivingEntity victim) {
        double w = victim.getBbWidth() * 0.5, h = victim.getBbHeight() * 0.5;
        int amount = (int) Math.min(120, 20 + 40 * w * h);
        level.sendParticles(DUST, victim.getX(), victim.getY() + h, victim.getZ(), amount, w, h, w, 0.02);
        level.sendParticles(ParticleTypes.ASH, victim.getX(), victim.getY() + h, victim.getZ(), amount, w, h, w, 0.02);
        level.sendParticles(ParticleTypes.SMOKE, victim.getX(), victim.getY() + h, victim.getZ(), amount / 4, w, h, w, 0.01);
        level.playSound(null, victim.getX(), victim.getY(), victim.getZ(), SoundEvents.SAND_BREAK, SoundSource.NEUTRAL, 1.0F, 0.6F);
        victim.hurt(victim.damageSources().genericKill(), Float.MAX_VALUE);
        if (victim.isAlive()) {
            // Bosses with phases or their own damage rules.
            victim.kill();
        }
        if (victim.isAlive()) {
            victim.setHealth(0.0F);
        }
    }

    private record Charge(ServerLevel level, UUID user, long start) {
    }

    private static final class Snap {
        final ServerLevel level;
        final UUID user;
        final long start;
        Vec3 centre;
        ArrayDeque<LivingEntity> victims;

        Snap(ServerLevel level, UUID user, Vec3 centre, long start) {
            this.level = level;
            this.user = user;
            this.centre = centre;
            this.start = start;
        }

        /** One tick of dust; true when everyone collected is gone. */
        boolean tick(ServerLevel level, Entity user) {
            if (this.victims == null) {
                boolean killPlayers = CompatSwitches.gauntletKillsPlayers();
                List<LivingEntity> found = new ArrayList<>();
                double r2 = RADIUS * RADIUS;
                for (Entity entity : level.getAllEntities()) {
                    double dx = entity.getX() - this.centre.x, dz = entity.getZ() - this.centre.z;
                    if (dx * dx + dz * dz <= r2 && canKill(entity, user, this.user, killPlayers)) {
                        found.add((LivingEntity) entity);
                    }
                }
                found.sort(Comparator.comparingDouble(e -> e.distanceToSqr(this.centre)));
                this.victims = new ArrayDeque<>(found);
            }
            for (int i = 0; i < PER_TICK && !this.victims.isEmpty(); i++) {
                LivingEntity victim = this.victims.poll();
                if (victim.isAlive() && !victim.isRemoved() && victim.level() == level) {
                    disintegrate(level, victim);
                }
            }
            return this.victims.isEmpty();
        }
    }
}
