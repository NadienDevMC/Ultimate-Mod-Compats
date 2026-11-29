package nadiendev.umc.mutants.endgame.creatures.item;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.SmallFireball;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * Inferno Gauntlet (Mutant Blaze): right click hurls a fan of three blaze fireballs. Held in either hand it keeps the
 * wearer immune to fire.
 */
public class InfernoGauntletItem extends EndgameAbilityItem {

    public static final int COOLDOWN = 24;

    public InfernoGauntletItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide) {
            Vec3 look = player.getViewVector(1.0F);
            for (int i = -1; i <= 1; i++) {
                Vec3 direction = look.yRot((float) Math.toRadians(9.0 * i));
                SmallFireball fireball = new SmallFireball(level, player, direction);
                fireball.setPos(player.getX() + direction.x * 0.6, player.getEyeY() - 0.15, player.getZ() + direction.z * 0.6);
                fireball.setDeltaMovement(direction.normalize().scale(1.2));
                level.addFreshEntity(fireball);
            }
            level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.BLAZE_SHOOT, SoundSource.PLAYERS, 1.0F, 0.8F);
            EndgamePowers.spend(player, stack, hand, COOLDOWN, 1);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
        if (level.isClientSide || !(entity instanceof Player player) || level.getGameTime() % 20 != 0) {
            return;
        }
        if (player.getMainHandItem() == stack || player.getOffhandItem() == stack) {
            player.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 60, 0, true, false, true));
        }
    }
}
