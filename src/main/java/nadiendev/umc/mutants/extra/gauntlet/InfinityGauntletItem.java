package nadiendev.umc.mutants.extra.gauntlet;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Equipable;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * The Infinity Gauntlet, dropped empty by the Mutant Pikachu Empresario; the stones are set in it at the crafting table
 * ({@link InfinityGauntletSocketRecipe}). It is worn in the chestplate slot (drawn on the off-hand arm like a glove with its
 * sleeve) and only works there, with all six stones: the snap key (or right click with an empty main hand) charges it for
 * one second with the arm raised, then it snaps its fingers and every living thing within 15 chunks of the user turns to
 * dust ({@link SnapManager}). Cooldown from the config (default 1 minute). Unbreakable, enchantable like a chestplate, and it protects like four
 * netherite and two diamond armour sets ({@link GauntletProtection}). Held in a hand it does nothing (right click equips it).
 */
public class InfinityGauntletItem extends Item implements Equipable {

    /** Ticks of charge before the snap. */
    public static final int CHARGE_TICKS = 20;
    /** Cooldown after a snap, in ticks (umc.toml, default 1 minute). */
    public static int cooldownTicks() {
        return nadiendev.umc.core.config.CompatSwitches.gauntletCooldownSeconds() * 20;
    }

    public InfinityGauntletItem(Properties properties) {
        super(properties);
    }

    @Override
    public EquipmentSlot getEquipmentSlot() {
        return EquipmentSlot.CHEST;
    }

    @Override
    public Holder<SoundEvent> getEquipSound() {
        return SoundEvents.ARMOR_EQUIP_NETHERITE;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        return this.swapWithEquipmentSlot(this, level, player, hand);
    }

    /** Roughly where the raised hand of {@code entity} is. */
    static Vec3 handPosition(LivingEntity entity) {
        return entity.getEyePosition().add(entity.getLookAngle().scale(0.4)).add(0.0, 0.5, 0.0);
    }

    /** Unbreakable (no durability), but it takes chestplate enchantments (item tags) at the table and the anvil. */
    @Override
    public boolean isEnchantable(ItemStack stack) {
        return stack.getCount() == 1;
    }

    @Override
    public int getEnchantmentValue() {
        return 15;
    }

    @Override
    public boolean isRepairable(ItemStack stack) {
        return false;
    }

    @Override
    public boolean isValidRepairItem(ItemStack stack, ItemStack repairCandidate) {
        return false;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        String key = this.getDescriptionId();
        tooltip.add(Component.translatable(key + ".wear").withStyle(ChatFormatting.AQUA));
        tooltip.add(Component.translatable(key + ".desc").withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable(key + ".desc2", nadiendev.umc.core.config.CompatSwitches.gauntletCooldownSeconds())
                .withStyle(ChatFormatting.DARK_GRAY));
        tooltip.add(Component.translatable(key + ".source").withStyle(ChatFormatting.DARK_GRAY));
        int stones = GauntletItems.stones(stack);
        tooltip.add(Component.translatable(key + ".stones", Integer.bitCount(stones)).withStyle(ChatFormatting.LIGHT_PURPLE));
        for (int i = 0; i < GauntletItems.STONES.length; i++) {
            if ((stones & 1 << i) != 0) {
                tooltip.add(Component.literal(" ").append(Component.translatable("item.umc." + GauntletItems.STONES[i] + "_stone"))
                        .withStyle(GauntletItems.STONE_COLORS[i]));
            }
        }
        tooltip.add(Component.translatable(key + ".protection").withStyle(ChatFormatting.BLUE));
    }
}
