package nadiendev.umc.mutants.bosses.item;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

/**
 * Mutant Star, a stronger nether star. It works as beacon payment and as a pocket beacon: carried anywhere in the
 * inventory it gives its holder and the players near them Strength, Resistance, Haste and Regeneration.
 */
public class MutantStarItem extends Item {

    public static final double RADIUS = 12.0;

    public MutantStarItem(Properties properties) {
        super(properties);
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
        if (level.isClientSide || !(entity instanceof Player holder) || level.getGameTime() % 80 != 0) {
            return;
        }
        if (holder.getInventory().findSlotMatchingItem(stack) != slot && holder.getInventory().findSlotMatchingItem(stack) >= 0) {
            return;
        }
        for (Player player : level.getEntitiesOfClass(Player.class, holder.getBoundingBox().inflate(RADIUS))) {
            player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 220, 0, true, true));
            player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 220, 0, true, true));
            player.addEffect(new MobEffectInstance(MobEffects.DIG_SPEED, 220, 1, true, true));
            player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 220, 0, true, true));
        }
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return true;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("item.umc.mutant_star.desc").withStyle(ChatFormatting.GRAY));
    }
}
