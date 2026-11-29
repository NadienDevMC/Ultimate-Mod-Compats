package nadiendev.umc.mutants.endgame.creatures.item;

import java.util.List;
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
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Witherbane Cleaver (Mutant Wither Skeleton): hits wither the target, blows from behind deal 50% more (see the events),
 * and right click lunges forward slashing everything in the way.
 */
public class WitherbaneCleaverItem extends SwordItem {

    public static final int LUNGE_COOLDOWN = 120;
    public static final float LUNGE_DAMAGE = 10.0F;
    public static final float BACKSTAB_MULTIPLIER = 1.5F;

    public WitherbaneCleaverItem(Properties properties) {
        super(EndgameTier.CLEAVER, properties);
    }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        target.addEffect(new MobEffectInstance(MobEffects.WITHER, 100, 1), attacker);
        return super.hurtEnemy(stack, target, attacker);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        Vec3 look = player.getViewVector(1.0F);
        Vec3 flat = new Vec3(look.x, 0.0, look.z).normalize();
        if (flat.lengthSqr() < 1.0E-4) {
            return InteractionResultHolder.pass(stack);
        }
        player.setDeltaMovement(flat.x * 1.7, 0.3, flat.z * 1.7);
        player.hurtMarked = true;
        player.fallDistance = 0.0F;
        if (level instanceof ServerLevel server) {
            Vec3 start = player.position();
            AABB path = new AABB(start, start.add(flat.scale(6.0))).inflate(1.2, 1.0, 1.2).expandTowards(0.0, 1.0, 0.0);
            for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, path, e -> EndgamePowers.isFoe(player, e))) {
                if (target.hurt(player.damageSources().playerAttack(player), LUNGE_DAMAGE)) {
                    target.addEffect(new MobEffectInstance(MobEffects.WITHER, 100, 1), player);
                }
            }
            for (int i = 0; i <= 6; i++) {
                Vec3 at = start.add(flat.scale(i)).add(0.0, 1.0, 0.0);
                server.sendParticles(ParticleTypes.SWEEP_ATTACK, at.x, at.y, at.z, 1, 0.0, 0.0, 0.0, 0.0);
                server.sendParticles(ParticleTypes.SMOKE, at.x, at.y, at.z, 4, 0.3, 0.3, 0.3, 0.01);
            }
            level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.WITHER_SKELETON_AMBIENT, SoundSource.PLAYERS, 1.0F, 0.6F);
            level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, 1.0F, 0.8F);
            EndgamePowers.spend(player, stack, hand, LUNGE_COOLDOWN, 2);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        EndgamePowers.tooltip(this, tooltip);
    }
}
