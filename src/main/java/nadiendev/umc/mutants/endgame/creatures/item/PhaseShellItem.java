package nadiendev.umc.mutants.endgame.creatures.item;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/**
 * Phase Shell (Mutant Shulker): right click blinks up to 16 blocks where you look, like the shulker's blink. Sneak and
 * right click for a levitation pulse that lifts every foe around and lets them fall.
 */
public class PhaseShellItem extends EndgameAbilityItem {

    public static final int BLINK_COOLDOWN = 120;
    public static final int PULSE_COOLDOWN = 300;
    private static final double RANGE = 16.0;

    public PhaseShellItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level instanceof ServerLevel server) {
            if (player.isShiftKeyDown()) {
                this.pulse(server, player);
                EndgamePowers.spend(player, stack, hand, PULSE_COOLDOWN, 2);
            } else {
                if (!this.blink(server, player)) {
                    return InteractionResultHolder.fail(stack);
                }
                EndgamePowers.spend(player, stack, hand, BLINK_COOLDOWN, 1);
            }
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    private void pulse(ServerLevel level, Player player) {
        for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(7.0),
                e -> EndgamePowers.isFoe(player, e) && e.distanceToSqr(player) <= 49.0)) {
            target.hurt(player.damageSources().playerAttack(player), 3.0F);
            target.addEffect(new MobEffectInstance(MobEffects.LEVITATION, 50, 1), player);
        }
        level.sendParticles(ParticleTypes.END_ROD, player.getX(), player.getY() + 1.0, player.getZ(), 60, 3.5, 0.6, 3.5, 0.05);
        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.SHULKER_SHOOT, SoundSource.PLAYERS, 1.2F, 0.6F);
    }

    /** Teleports the player to the farthest free spot along its look, up to 16 blocks. False if there is none. */
    private boolean blink(ServerLevel level, Player player) {
        Vec3 eye = player.getEyePosition();
        Vec3 look = player.getViewVector(1.0F);
        BlockHitResult hit = level.clip(new ClipContext(eye, eye.add(look.scale(RANGE)), ClipContext.Block.COLLIDER,
                ClipContext.Fluid.NONE, player));
        Vec3 point = hit.getLocation();
        double distance = point.distanceTo(eye);
        for (double back = 0.5; back < distance; back += 0.5) {
            Vec3 at = eye.add(look.scale(distance - back));
            for (double drop : new double[]{player.getEyeHeight(), 0.0, player.getEyeHeight() * 0.5}) {
                Vec3 feet = at.subtract(0.0, drop, 0.0);
                if (level.noCollision(player, player.getBoundingBox().move(feet.subtract(player.position())))) {
                    Vec3 from = player.position();
                    level.sendParticles(ParticleTypes.PORTAL, from.x, from.y + 1.0, from.z, 40, 0.4, 0.8, 0.4, 0.3);
                    player.teleportTo(feet.x, feet.y, feet.z);
                    player.resetFallDistance();
                    level.sendParticles(ParticleTypes.REVERSE_PORTAL, feet.x, feet.y + 1.0, feet.z, 40, 0.4, 0.8, 0.4, 0.1);
                    level.playSound(null, from.x, from.y, from.z, SoundEvents.SHULKER_TELEPORT, SoundSource.PLAYERS, 1.0F, 1.0F);
                    level.playSound(null, feet.x, feet.y, feet.z, SoundEvents.SHULKER_TELEPORT, SoundSource.PLAYERS, 1.0F, 1.2F);
                    return true;
                }
            }
        }
        return false;
    }
}
