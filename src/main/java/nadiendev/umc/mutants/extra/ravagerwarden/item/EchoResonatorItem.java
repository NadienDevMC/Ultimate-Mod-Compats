package nadiendev.umc.mutants.extra.ravagerwarden.item;

import java.util.List;
import nadiendev.umc.mutants.endgame.creatures.item.EndgameAbilityItem;
import nadiendev.umc.mutants.endgame.creatures.item.EndgamePowers;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/**
 * Echo Resonator (Mutant Warden): hold right click for one second to charge it like the warden, release to fire a sonic
 * boom 24 blocks ahead (stopped by walls). It pierces every foe on the line for 16 damage that ignores armor and pushes
 * them away. Cooldown: 8 s. Held in either hand, Darkness cannot touch you.
 */
public class EchoResonatorItem extends EndgameAbilityItem {

    public static final int CHARGE_TICKS = 20;
    public static final int COOLDOWN = 160;
    public static final float DAMAGE = 16.0F;
    private static final double RANGE = 24.0;

    public EchoResonatorItem(Properties properties) {
        super(properties);
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.SPEAR;
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity entity) {
        return 72000;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        player.startUsingItem(hand);
        if (!level.isClientSide) {
            level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.WARDEN_SONIC_CHARGE, SoundSource.PLAYERS, 1.0F, 1.3F);
        }
        return InteractionResultHolder.consume(stack);
    }

    @Override
    public void onUseTick(Level level, LivingEntity entity, ItemStack stack, int remaining) {
        int charged = this.getUseDuration(stack, entity) - remaining;
        if (level instanceof ServerLevel server && charged <= CHARGE_TICKS && charged % 3 == 0) {
            Vec3 at = entity.getEyePosition().add(entity.getViewVector(1.0F).scale(0.8));
            server.sendParticles(ParticleTypes.SCULK_SOUL, at.x, at.y - 0.2, at.z, 1, 0.15, 0.15, 0.15, 0.01);
        }
    }

    @Override
    public void releaseUsing(ItemStack stack, Level level, LivingEntity entity, int remaining) {
        if (!(entity instanceof Player player) || !(level instanceof ServerLevel server)
                || this.getUseDuration(stack, entity) - remaining < CHARGE_TICKS) {
            return;
        }
        Vec3 from = player.getEyePosition();
        Vec3 look = player.getViewVector(1.0F);
        Vec3 to = level.clip(new ClipContext(from, from.add(look.scale(RANGE)), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player)).getLocation();
        double length = to.distanceTo(from);
        for (int i = 1; i <= (int) length; i++) {
            Vec3 at = from.add(look.scale(i));
            server.sendParticles(ParticleTypes.SONIC_BOOM, at.x, at.y, at.z, 1, 0.0, 0.0, 0.0, 0.0);
        }
        AABB area = new AABB(from, to).inflate(1.0);
        for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, area, e -> EndgamePowers.isFoe(player, e))) {
            if (target.getBoundingBox().inflate(0.5).clip(from, to).isEmpty()) {
                continue;
            }
            if (target.hurt(server.damageSources().sonicBoom(player), DAMAGE)) {
                double resist = 1.0 - target.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE);
                target.push(look.x * 1.5 * resist, 0.3 * resist, look.z * 1.5 * resist);
                target.hurtMarked = true;
            }
        }
        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.WARDEN_SONIC_BOOM, SoundSource.PLAYERS, 2.0F, 1.2F);
        EndgamePowers.spend(player, stack, player.getUsedItemHand(), COOLDOWN, 1);
    }

    /** Held in either hand, the resonator keeps Darkness away. */
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        if (!player.level().isClientSide && player.tickCount % 5 == 0 && player.hasEffect(MobEffects.DARKNESS)
                && (player.getMainHandItem().getItem() instanceof EchoResonatorItem || player.getOffhandItem().getItem() instanceof EchoResonatorItem)) {
            player.removeEffect(MobEffects.DARKNESS);
        }
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, net.minecraft.world.item.TooltipFlag flag) {
        EndgamePowers.tooltip(this, tooltip);
    }
}
