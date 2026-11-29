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
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * Vinelash Whip (Mutant Jungle Zombie): right click lashes out a vine up to 24 blocks. A creature caught is dragged to
 * your feet; a block caught pulls you to it like a grappling hook (with a moment of slow falling to land safely).
 */
public class VinelashWhipItem extends EndgameAbilityItem {

    public static final int COOLDOWN = 50;
    private static final double RANGE = 24.0;

    public VinelashWhipItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        HitResult hit = EndgamePowers.aim(player, RANGE);
        if (hit.getType() == HitResult.Type.MISS) {
            return InteractionResultHolder.fail(stack);
        }
        if (hit instanceof EntityHitResult entityHit && !EndgamePowers.isFoe(player, entityHit.getEntity())) {
            return InteractionResultHolder.fail(stack);
        }
        Vec3 eye = player.getEyePosition();
        Vec3 point = hit.getLocation();
        if (hit instanceof EntityHitResult entityHit) {
            if (level instanceof ServerLevel) {
                LivingEntity target = (LivingEntity) entityHit.getEntity();
                Vec3 pull = player.position().subtract(target.position());
                double distance = pull.length();
                double resist = 1.0 - target.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.KNOCKBACK_RESISTANCE) * 0.5;
                Vec3 velocity = pull.normalize().scale(Math.min(2.4, 0.35 + distance * 0.11) * resist).add(0.0, 0.35, 0.0);
                target.hurt(player.damageSources().playerAttack(player), 4.0F);
                target.setDeltaMovement(velocity);
                target.hurtMarked = true;
                target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 1), player);
            }
        } else {
            Vec3 pull = point.subtract(player.position());
            double distance = pull.length();
            Vec3 velocity = pull.normalize().scale(Math.min(2.6, 0.5 + distance * 0.12)).add(0.0, 0.35, 0.0);
            player.setDeltaMovement(velocity);
            player.hurtMarked = true;
            player.resetFallDistance();
            if (!level.isClientSide) {
                player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 40, 0, false, false, true));
            }
        }
        if (level instanceof ServerLevel server) {
            Vec3 line = point.subtract(eye);
            int steps = (int) Math.max(2, line.length() * 2);
            for (int i = 0; i <= steps; i++) {
                Vec3 at = eye.add(line.scale(i / (double) steps));
                server.sendParticles(ParticleTypes.COMPOSTER, at.x, at.y - 0.2, at.z, 1, 0.02, 0.02, 0.02, 0.0);
            }
            level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.FISHING_BOBBER_THROW, SoundSource.PLAYERS, 1.0F, 0.6F);
            level.playSound(null, point.x, point.y, point.z, SoundEvents.CAVE_VINES_BREAK, SoundSource.PLAYERS, 1.0F, 0.8F);
            EndgamePowers.spend(player, stack, hand, COOLDOWN, 1);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }
}
