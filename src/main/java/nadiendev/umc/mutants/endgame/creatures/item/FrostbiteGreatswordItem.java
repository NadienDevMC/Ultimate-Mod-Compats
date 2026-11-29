package nadiendev.umc.mutants.endgame.creatures.item;

import java.util.List;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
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
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * Frostbite Greatsword (Mutant Frozen Zombie): every hit freezes the target a little more; a target frozen solid takes
 * 60% more from the next hit, which shatters the ice (see the events). Right click breathes a freezing blizzard.
 */
public class FrostbiteGreatswordItem extends SwordItem {

    public static final int BLIZZARD_COOLDOWN = 280;
    public static final float SHATTER_MULTIPLIER = 1.6F;
    private static final double BLIZZARD_RANGE = 8.0;

    public FrostbiteGreatswordItem(Properties properties) {
        super(EndgameTier.FROST, properties);
    }

    /** Adds frost to an entity without letting it pile up forever. */
    public static void freeze(LivingEntity target, int ticks) {
        int cap = target.getTicksRequiredToFreeze() + 80;
        target.setTicksFrozen(Math.min(cap, Math.max(target.getTicksFrozen(), 0) + ticks));
    }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        freeze(target, 90);
        target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 1), attacker);
        return super.hurtEnemy(stack, target, attacker);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level instanceof ServerLevel server) {
            Vec3 eye = player.getEyePosition();
            Vec3 look = player.getViewVector(1.0F);
            for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(BLIZZARD_RANGE),
                    e -> EndgamePowers.isFoe(player, e))) {
                Vec3 to = target.getBoundingBox().getCenter().subtract(eye);
                double distance = to.length();
                if (distance > BLIZZARD_RANGE || distance < 1.0E-3 || to.normalize().dot(look) < 0.55 || !player.hasLineOfSight(target)) {
                    continue;
                }
                if (target.hurt(player.damageSources().playerAttack(player), 5.0F)) {
                    freeze(target, 220);
                    target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 100, 2), player);
                }
            }
            for (int i = 1; i <= 8; i++) {
                Vec3 at = eye.add(look.scale(i));
                double spread = 0.15 * i;
                server.sendParticles(ParticleTypes.SNOWFLAKE, at.x, at.y, at.z, 8, spread, spread, spread, 0.02);
                server.sendParticles(ParticleTypes.ITEM_SNOWBALL, at.x, at.y, at.z, 3, spread, spread, spread, 0.02);
            }
            level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.POWDER_SNOW_BREAK, SoundSource.PLAYERS, 1.5F, 0.6F);
            level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.BREEZE_WIND_CHARGE_BURST.value(), SoundSource.PLAYERS, 0.8F, 0.7F);
            EndgamePowers.spend(player, stack, hand, BLIZZARD_COOLDOWN, 3);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        EndgamePowers.tooltip(this, tooltip);
    }
}
