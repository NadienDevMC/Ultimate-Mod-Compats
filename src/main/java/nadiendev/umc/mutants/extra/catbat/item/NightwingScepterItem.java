package nadiendev.umc.mutants.extra.catbat.item;

import nadiendev.umc.mutants.endgame.creatures.item.EndgameAbilityItem;
import nadiendev.umc.mutants.endgame.creatures.item.EndgamePowers;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * Nightwing Scepter (Mutant Bat). Right click: Sonic Screech, every foe within 10 blocks takes 8 magic damage, is
 * blinded, slowed and pushed back, and you heal 2 health per foe hit (up to 10). Sneak and right click: Echolocation,
 * every creature within 48 blocks glows for 10 seconds and you get Night Vision for 30 seconds. While held, Darkness
 * and Blindness never reach you.
 */
public class NightwingScepterItem extends EndgameAbilityItem {

    public static final int SCREECH_COOLDOWN = 200;
    public static final int ECHO_COOLDOWN = 600;
    private static final double SCREECH_RADIUS = 10.0;
    private static final double ECHO_RADIUS = 48.0;

    public NightwingScepterItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level instanceof ServerLevel server) {
            if (player.isShiftKeyDown()) {
                this.echolocate(server, player);
                EndgamePowers.spend(player, stack, hand, ECHO_COOLDOWN, 1);
            } else {
                this.screech(server, player);
                EndgamePowers.spend(player, stack, hand, SCREECH_COOLDOWN, 1);
            }
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    private void screech(ServerLevel level, Player player) {
        int hit = 0;
        for (LivingEntity living : level.getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(SCREECH_RADIUS),
                e -> e.distanceToSqr(player) <= SCREECH_RADIUS * SCREECH_RADIUS && EndgamePowers.isFoe(player, e))) {
            if (living.hurt(level.damageSources().indirectMagic(player, player), 8.0F)) {
                hit++;
            }
            living.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 100, 0), player);
            living.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 100, 1), player);
            Vec3 away = living.position().subtract(player.position());
            away = new Vec3(away.x, 0.0, away.z);
            if (away.lengthSqr() > 1.0E-4) {
                away = away.normalize();
                living.push(away.x * 1.0, 0.3, away.z * 1.0);
                living.hurtMarked = true;
            }
        }
        if (hit > 0) {
            player.heal(Math.min(10.0F, hit * 2.0F));
        }
        Vec3 eye = player.getEyePosition();
        level.sendParticles(ParticleTypes.SONIC_BOOM, eye.x, eye.y, eye.z, 1, 0.0, 0.0, 0.0, 0.0);
        for (int i = 0; i < 16; i++) {
            double angle = Math.PI * 2.0 * i / 16.0;
            level.sendParticles(ParticleTypes.SONIC_BOOM, player.getX() + Math.cos(angle) * 4.0, player.getY() + 1.0,
                    player.getZ() + Math.sin(angle) * 4.0, 1, 0.0, 0.0, 0.0, 0.0);
        }
        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.BAT_AMBIENT, SoundSource.PLAYERS, 3.0F, 0.5F);
        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.WARDEN_SONIC_BOOM, SoundSource.PLAYERS, 0.6F, 1.6F);
    }

    private void echolocate(ServerLevel level, Player player) {
        for (LivingEntity living : level.getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(ECHO_RADIUS),
                e -> e != player && e.isAlive() && e.distanceToSqr(player) <= ECHO_RADIUS * ECHO_RADIUS)) {
            living.addEffect(new MobEffectInstance(MobEffects.GLOWING, 200, 0), player);
        }
        player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 600, 0, false, false, true));
        level.sendParticles(ParticleTypes.SCULK_CHARGE_POP, player.getX(), player.getY() + 1.0, player.getZ(), 40, 2.0, 1.0, 2.0, 0.1);
        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.BAT_TAKEOFF, SoundSource.PLAYERS, 2.0F, 0.6F);
        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.SCULK_CLICKING, SoundSource.PLAYERS, 2.0F, 0.8F);
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
        if (!level.isClientSide && entity instanceof Player player && (selected || player.getOffhandItem() == stack)) {
            if (player.hasEffect(MobEffects.DARKNESS)) {
                player.removeEffect(MobEffects.DARKNESS);
            }
            if (player.hasEffect(MobEffects.BLINDNESS)) {
                player.removeEffect(MobEffects.BLINDNESS);
            }
        }
    }
}
