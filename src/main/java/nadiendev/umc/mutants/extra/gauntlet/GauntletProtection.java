package nadiendev.umc.mutants.extra.gauntlet;

import nadiendev.umc.UltimateModCompats;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.CombatRules;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.damagesource.DamageContainer;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

/**
 * The worn gauntlet protects like four full netherite sets and two full diamond sets together: armour 4 x 20 + 2 x 20 =
 * 120, toughness 4 x 12 + 2 x 8 = 64, knockback resistance 4 x 0.4 = 1.6 (capped at 1).
 * <p>
 * The vanilla attributes are clamped (armour 30, toughness 20), so the chestplate slot modifiers give those caps (armour
 * 30, toughness 20, knockback resistance 1) and the rest is applied here: the ARMOR reduction of the damage container
 * becomes the vanilla formula ({@link CombatRules#getDamageAfterAbsorb}, with the breach enchantment and its 80% cap)
 * run with the full totals instead of the clamped values. The larger of the two reductions is kept, so nothing is applied
 * twice, and damage that bypasses armour is left alone.
 */
public final class GauntletProtection {

    public static final float ARMOR = 4 * 20 + 2 * 20;
    public static final float TOUGHNESS = 4 * 12 + 2 * 8;

    private GauntletProtection() {
    }

    static ItemAttributeModifiers attributes() {
        return ItemAttributeModifiers.builder()
                .add(Attributes.ARMOR, modifier("armor", 30.0), EquipmentSlotGroup.CHEST)
                .add(Attributes.ARMOR_TOUGHNESS, modifier("armor_toughness", 20.0), EquipmentSlotGroup.CHEST)
                .add(Attributes.KNOCKBACK_RESISTANCE, modifier("knockback_resistance", 1.0), EquipmentSlotGroup.CHEST)
                .build();
    }

    private static AttributeModifier modifier(String name, double amount) {
        return new AttributeModifier(ResourceLocation.fromNamespaceAndPath(UltimateModCompats.MODID, "infinity_gauntlet." + name), amount,
                AttributeModifier.Operation.ADD_VALUE);
    }

    static void register(IEventBus bus) {
        bus.addListener(GauntletProtection::onIncomingDamage);
    }

    private static void onIncomingDamage(LivingIncomingDamageEvent event) {
        LivingEntity entity = event.getEntity();
        DamageSource source = event.getSource();
        if (entity.level().isClientSide || source.is(DamageTypeTags.BYPASSES_ARMOR)
                || !(entity.getItemBySlot(EquipmentSlot.CHEST).getItem() instanceof InfinityGauntletItem)) {
            return;
        }
        event.addReductionModifier(DamageContainer.Reduction.ARMOR, (container, reduction) -> {
            float damage = container.getNewDamage();
            float armor = Math.max(ARMOR, entity.getArmorValue());
            float toughness = Math.max(TOUGHNESS, (float) entity.getAttributeValue(Attributes.ARMOR_TOUGHNESS));
            float full = damage - CombatRules.getDamageAfterAbsorb(entity, damage, source, armor, toughness);
            return Math.max(reduction, full);
        });
    }
}
