package nadiendev.umc.mutants.endgame.creatures.item;

import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** Helpers shared by the endgame items of the mutant creatures: tooltips, aiming, who counts as a foe, cooldowns. */
public final class EndgamePowers {

    private EndgamePowers() {
    }

    /**
     * Adds the description lines {@code <item key>.desc.0}, {@code .desc.1}... (the datagen splits the text in lines that
     * fit a tooltip). Tooltips are only built on the client, where the language is loaded.
     */
    public static void tooltip(Item item, List<Component> tooltip) {
        String base = item.getDescriptionId() + ".desc.";
        for (int line = 0; line < 12 && Language.getInstance().has(base + line); line++) {
            tooltip.add(Component.translatable(base + line).withStyle(line == 0 ? ChatFormatting.GOLD : ChatFormatting.GRAY));
        }
    }

    /** What the player is aiming at within {@code range}: the first living entity, else the block, else thin air. */
    public static HitResult aim(Player player, double range) {
        Vec3 eye = player.getEyePosition();
        Vec3 look = player.getViewVector(1.0F);
        Vec3 end = eye.add(look.scale(range));
        BlockHitResult block = player.level().clip(new ClipContext(eye, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
        Vec3 blockEnd = block.getLocation();
        AABB box = player.getBoundingBox().expandTowards(look.scale(range)).inflate(1.0);
        EntityHitResult entity = ProjectileUtil.getEntityHitResult(player, eye, blockEnd, box,
                e -> e instanceof LivingEntity && e != player && e.isPickable() && !e.isSpectator(), eye.distanceToSqr(blockEnd));
        return entity != null ? entity : block;
    }

    /**
     * Whether an area power of {@code player} may hit {@code entity}: living, not the player, not another player, not one of
     * its pets or team mates and not an armor stand.
     */
    public static boolean isFoe(Player player, @Nullable Entity entity) {
        if (!(entity instanceof LivingEntity living) || entity == player || !living.isAlive() || entity instanceof Player
                || entity instanceof ArmorStand) {
            return false;
        }
        if (entity instanceof OwnableEntity ownable && player.getUUID().equals(ownable.getOwnerUUID())) {
            return false;
        }
        return !entity.isAlliedTo(player);
    }

    /** Whether {@code entity} is on the side of {@code player}: itself, other players, its pets and team mates. */
    public static boolean isAlly(Player player, Entity entity) {
        if (entity == player || entity instanceof Player) {
            return true;
        }
        if (entity instanceof OwnableEntity ownable && player.getUUID().equals(ownable.getOwnerUUID())) {
            return true;
        }
        return entity.isAlliedTo(player);
    }

    /** Puts the item on cooldown, wears it and counts the use. */
    public static void spend(Player player, ItemStack stack, @Nullable InteractionHand hand, int cooldownTicks, int wear) {
        Item item = stack.getItem();
        player.getCooldowns().addCooldown(item, cooldownTicks);
        player.awardStat(Stats.ITEM_USED.get(item));
        if (wear > 0 && !player.getAbilities().instabuild) {
            if (hand != null) {
                stack.hurtAndBreak(wear, player, LivingEntity.getSlotForHand(hand));
            } else if (player.level() instanceof net.minecraft.server.level.ServerLevel level) {
                stack.hurtAndBreak(wear, level, player instanceof net.minecraft.server.level.ServerPlayer sp ? sp : null, broken -> {
                });
            }
        }
    }
}
