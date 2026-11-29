package nadiendev.umc.mutants.endgame.creatures.item;

import java.util.List;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Tusk Crusher (Mutant Hoglin): a war axe whose hits toss the target into the air. Right click charges forward like the
 * hoglin, goring and launching everything in the way.
 */
public class TuskCrusherItem extends AxeItem {

    public static final int CHARGE_COOLDOWN = 200;
    public static final float CHARGE_DAMAGE = 12.0F;

    public TuskCrusherItem(Properties properties) {
        super(EndgameTier.TUSK, properties);
    }

    private static void toss(LivingEntity target, Vec3 away, double up, double strength) {
        double resist = 1.0 - target.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.KNOCKBACK_RESISTANCE);
        if (resist <= 0.0) {
            return;
        }
        target.setDeltaMovement(target.getDeltaMovement().add(away.x * strength * resist, up * resist, away.z * strength * resist));
        target.hurtMarked = true;
    }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        Vec3 away = target.position().subtract(attacker.position()).multiply(1.0, 0.0, 1.0);
        toss(target, away.lengthSqr() > 1.0E-4 ? away.normalize() : Vec3.ZERO, 0.45, 0.3);
        return super.hurtEnemy(stack, target, attacker);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        Vec3 look = player.getViewVector(1.0F);
        Vec3 flat = new Vec3(look.x, 0.0, look.z);
        if (flat.lengthSqr() < 1.0E-4) {
            return InteractionResultHolder.pass(stack);
        }
        flat = flat.normalize();
        player.setDeltaMovement(flat.x * 2.1, 0.2, flat.z * 2.1);
        player.hurtMarked = true;
        player.fallDistance = 0.0F;
        if (level instanceof ServerLevel server) {
            Vec3 start = player.position();
            AABB path = new AABB(start, start.add(flat.scale(8.0))).inflate(1.3, 0.5, 1.3).expandTowards(0.0, 1.5, 0.0);
            for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, path, e -> EndgamePowers.isFoe(player, e))) {
                if (target.hurt(player.damageSources().playerAttack(player), CHARGE_DAMAGE)) {
                    toss(target, flat, 0.9, 1.1);
                }
            }
            for (int i = 0; i <= 8; i++) {
                Vec3 at = start.add(flat.scale(i));
                server.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, at.x, at.y + 0.2, at.z, 2, 0.3, 0.1, 0.3, 0.01);
                server.sendParticles(ParticleTypes.CRIT, at.x, at.y + 1.0, at.z, 4, 0.4, 0.4, 0.4, 0.1);
            }
            level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.HOGLIN_ANGRY, SoundSource.PLAYERS, 1.2F, 0.7F);
            level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.RAVAGER_ROAR, SoundSource.PLAYERS, 0.6F, 1.2F);
            EndgamePowers.spend(player, stack, hand, CHARGE_COOLDOWN, 3);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        EndgamePowers.tooltip(this, tooltip);
    }
}
