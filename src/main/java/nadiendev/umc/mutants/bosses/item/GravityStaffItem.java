package nadiendev.umc.mutants.bosses.item;

import java.util.List;
import nadiendev.umc.mutants.bosses.common.BossFx;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Gravity Staff, made from the core of the Void Colossus. Hold use to lift the creatures you look at and pull them in
 * front of you; let go to hurl them where you look. Sneak and use to push everything around you away.
 */
public class GravityStaffItem extends Item {

    public GravityStaffItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.isShiftKeyDown()) {
            if (!level.isClientSide) {
                for (Entity entity : level.getEntities(player, player.getBoundingBox().inflate(8.0), e -> e instanceof LivingEntity && e.isAlive())) {
                    Vec3 push = entity.position().subtract(player.position()).normalize().scale(2.2);
                    entity.push(push.x, 0.7, push.z);
                    entity.hurtMarked = true;
                }
                BossFx.groundRing(level, player.position(), 4.0);
                level.playSound(null, player.blockPosition(), SoundEvents.WARDEN_SONIC_BOOM, SoundSource.PLAYERS, 1.0F, 1.4F);
                stack.hurtAndBreak(5, player, LivingEntity.getSlotForHand(hand));
            }
            player.getCooldowns().addCooldown(this, 60);
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
        }
        player.startUsingItem(hand);
        return InteractionResultHolder.consume(stack);
    }

    /** The point in front of the holder where lifted creatures float. */
    private static Vec3 holdPoint(LivingEntity user) {
        return user.getEyePosition().add(user.getLookAngle().scale(4.0));
    }

    @Override
    public void onUseTick(Level level, LivingEntity user, ItemStack stack, int remaining) {
        if (level.isClientSide) {
            return;
        }
        Vec3 eye = user.getEyePosition();
        Vec3 look = user.getLookAngle();
        Vec3 hold = holdPoint(user);
        AABB area = user.getBoundingBox().expandTowards(look.scale(16.0)).inflate(3.0);
        for (Entity entity : level.getEntities(user, area, e -> e instanceof LivingEntity && e.isAlive())) {
            Vec3 to = entity.position().add(0, entity.getBbHeight() / 2, 0).subtract(eye);
            if (to.length() < 18.0 && to.normalize().dot(look) > 0.9) {
                Vec3 dir = hold.subtract(entity.position());
                entity.setDeltaMovement(dir.scale(0.25));
                entity.fallDistance = 0.0F;
                entity.hurtMarked = true;
            }
        }
        if (level instanceof ServerLevel server && remaining % 2 == 0) {
            server.sendParticles(ParticleTypes.REVERSE_PORTAL, hold.x, hold.y, hold.z, 6, 0.5, 0.5, 0.5, 0.02);
        }
        if (remaining % 20 == 0) {
            stack.hurtAndBreak(1, user, EquipmentSlot.MAINHAND);
        }
    }

    @Override
    public void releaseUsing(ItemStack stack, Level level, LivingEntity user, int timeLeft) {
        if (level.isClientSide) {
            return;
        }
        Vec3 hold = holdPoint(user);
        Vec3 look = user.getLookAngle();
        for (Entity entity : level.getEntities(user, new AABB(hold, hold).inflate(3.0), e -> e instanceof LivingEntity && e.isAlive())) {
            entity.setDeltaMovement(look.scale(2.6).add(0, 0.3, 0));
            entity.hurtMarked = true;
        }
        level.playSound(null, user.blockPosition(), SoundEvents.ENDER_DRAGON_FLAP, SoundSource.PLAYERS, 1.0F, 1.5F);
        if (user instanceof Player player) {
            player.getCooldowns().addCooldown(this, 30);
        }
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity entity) {
        return 72000;
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.BOW;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("item.umc.gravity_staff.desc").withStyle(ChatFormatting.GRAY));
    }
}
