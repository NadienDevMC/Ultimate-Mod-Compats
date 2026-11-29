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
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * Alpha Howl Horn (Mutant Wolf): right click howls like the pack leader. You, nearby players and your pets get
 * Strength II and Speed II; nearby monsters are weakened, slowed and marked with Glowing.
 */
public class AlphaHowlHornItem extends EndgameAbilityItem {

    public static final int COOLDOWN = 1200;
    private static final double RADIUS = 16.0;

    public AlphaHowlHornItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level instanceof ServerLevel server) {
            for (LivingEntity living : level.getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(RADIUS),
                    e -> e.isAlive() && e.distanceToSqr(player) <= RADIUS * RADIUS)) {
                if (EndgamePowers.isAlly(player, living)) {
                    living.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 240, 1), player);
                    living.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 240, 1), player);
                } else if (living instanceof Enemy && EndgamePowers.isFoe(player, living)) {
                    living.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 160, 1), player);
                    living.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 160, 0), player);
                    living.addEffect(new MobEffectInstance(MobEffects.GLOWING, 160, 0), player);
                }
            }
            server.sendParticles(ParticleTypes.SONIC_BOOM, player.getX(), player.getEyeY(), player.getZ(), 1, 0.0, 0.0, 0.0, 0.0);
            server.sendParticles(ParticleTypes.NOTE, player.getX(), player.getY() + 2.2, player.getZ(), 8, 0.6, 0.3, 0.6, 1.0);
            level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.WOLF_HOWL, SoundSource.PLAYERS, 3.0F, 0.6F);
            level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.RAVAGER_ROAR, SoundSource.PLAYERS, 1.0F, 1.4F);
            EndgamePowers.spend(player, stack, hand, COOLDOWN, 1);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }
}
