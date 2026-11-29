package nadiendev.umc.mutants.endgame.creatures.item;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.ExplosionDamageCalculator;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * Detonation Rod (Mutant Creeper): right click sets off a creeper blast where you aim, up to 32 blocks away. It does
 * not break blocks and spares you, other players and your pets.
 */
public class DetonationRodItem extends EndgameAbilityItem {

    public static final int COOLDOWN = 200;
    private static final float POWER = 3.5F;

    public DetonationRodItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        HitResult hit = EndgamePowers.aim(player, 32.0);
        if (hit.getType() == HitResult.Type.MISS) {
            return InteractionResultHolder.fail(stack);
        }
        if (level instanceof ServerLevel) {
            Vec3 at = hit.getLocation();
            if (at.distanceToSqr(player.position()) < 9.0) {
                return InteractionResultHolder.fail(stack);
            }
            ExplosionDamageCalculator spare = new ExplosionDamageCalculator() {
                @Override
                public boolean shouldDamageEntity(Explosion explosion, Entity entity) {
                    return !EndgamePowers.isAlly(player, entity) && super.shouldDamageEntity(explosion, entity);
                }

                @Override
                public float getKnockbackMultiplier(Entity entity) {
                    return EndgamePowers.isAlly(player, entity) ? 0.0F : super.getKnockbackMultiplier(entity);
                }
            };
            level.playSound(null, at.x, at.y, at.z, SoundEvents.CREEPER_PRIMED, SoundSource.PLAYERS, 1.0F, 0.5F);
            level.explode(player, player.damageSources().explosion(player, player), spare, at.x, at.y, at.z, POWER, false,
                    Level.ExplosionInteraction.NONE);
            EndgamePowers.spend(player, stack, hand, COOLDOWN, 1);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }
}
