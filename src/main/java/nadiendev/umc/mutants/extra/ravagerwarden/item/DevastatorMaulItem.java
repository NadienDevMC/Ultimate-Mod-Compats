package nadiendev.umc.mutants.extra.ravagerwarden.item;

import java.util.List;
import nadiendev.umc.mutants.endgame.creatures.item.EndgamePowers;
import nadiendev.umc.mutants.endgame.creatures.item.EndgameTier;
import nadiendev.umc.mutants.extra.ravagerwarden.RavagerWardenRegistry;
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
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

/**
 * Devastator Maul (Mutant Ravager): a slow, heavy maul whose blows knock shields out of the target's hands. Right click
 * lets out the ravager's war roar: every foe within 7 blocks takes 8 damage, is thrown back and stunned (Slowness IV for
 * 3 s, Weakness for 5 s). Stunned foes take 30% more from the maul's blows. Cooldown: 15 s.
 */
public class DevastatorMaulItem extends SwordItem {

    public static final int ROAR_COOLDOWN = 300;
    public static final float ROAR_DAMAGE = 8.0F;
    private static final double RADIUS = 7.0;
    /** Set while the roar hurts, so its own damage is not boosted like a blow (server thread only). */
    private static boolean roaring;

    public DevastatorMaulItem(Properties properties) {
        super(EndgameTier.TUSK, properties);
    }

    @Override
    public boolean canDisableShield(ItemStack stack, ItemStack shield, LivingEntity entity, LivingEntity attacker) {
        return true;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level instanceof ServerLevel server) {
            Vec3 center = player.position();
            for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(RADIUS),
                    e -> EndgamePowers.isFoe(player, e) && e.distanceToSqr(player) <= RADIUS * RADIUS)) {
                roaring = true;
                try {
                    target.hurt(player.damageSources().playerAttack(player), ROAR_DAMAGE);
                } finally {
                    roaring = false;
                }
                Vec3 away = target.position().subtract(center).multiply(1.0, 0.0, 1.0);
                away = away.lengthSqr() < 1.0E-4 ? player.getViewVector(1.0F).multiply(1.0, 0.0, 1.0) : away.normalize();
                double resist = 1.0 - target.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE);
                target.setDeltaMovement(target.getDeltaMovement().add(away.x * 1.8 * resist, 0.45 * resist, away.z * 1.8 * resist));
                target.hurtMarked = true;
                target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 3), player);
                target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 100, 0), player);
            }
            Vec3 mouth = player.getEyePosition().add(player.getViewVector(1.0F).scale(1.5));
            server.sendParticles(ParticleTypes.SONIC_BOOM, mouth.x, mouth.y, mouth.z, 1, 0.0, 0.0, 0.0, 0.0);
            server.sendParticles(ParticleTypes.POOF, center.x, center.y + 1.0, center.z, 40, 2.5, 0.6, 2.5, 0.1);
            level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.RAVAGER_ROAR, SoundSource.PLAYERS, 2.0F, 0.8F);
            EndgamePowers.spend(player, stack, hand, ROAR_COOLDOWN, 4);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    /** Blows of the maul hit 30% harder on a stunned (slowed) target. */
    public static void onIncomingDamage(LivingIncomingDamageEvent event) {
        if (!roaring && event.getSource().getDirectEntity() instanceof Player player && event.getSource().getEntity() == player
                && player.getMainHandItem().is(RavagerWardenRegistry.DEVASTATOR_MAUL.get())
                && event.getEntity().hasEffect(MobEffects.MOVEMENT_SLOWDOWN)) {
            event.setAmount(event.getAmount() * 1.3F);
        }
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        EndgamePowers.tooltip(this, tooltip);
    }
}
