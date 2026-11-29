package nadiendev.umc.mutants.endgame.creatures.item;

import java.util.List;
import nadiendev.umc.UltimateModCompats;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.EnderMan;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ArmorMaterials;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.ItemAttributeModifiers;

/**
 * A mutant armor piece: netherite based, with its own stats and worn texture. Its powers live in the events (the
 * Titan Chestplate throws back melee attackers, the Endersoul Crown dodges attacks by teleporting).
 */
public class EndgameArmorItem extends ArmorItem {

    private final String texture;
    private final boolean enderMask;
    private final ItemAttributeModifiers modifiers;

    /**
     * @param texture   the worn texture, {@code umc:textures/models/armor/<texture>.png}
     * @param maxHealth extra max health (half hearts)
     */
    public EndgameArmorItem(Type type, Properties properties, String texture, int armor, float toughness, float knockback,
            double maxHealth, boolean enderMask) {
        super(ArmorMaterials.NETHERITE, type, properties);
        this.texture = texture;
        this.enderMask = enderMask;
        EquipmentSlotGroup group = EquipmentSlotGroup.bySlot(type.getSlot());
        ResourceLocation id = ResourceLocation.fromNamespaceAndPath(UltimateModCompats.MODID, "armor." + texture);
        ItemAttributeModifiers.Builder builder = ItemAttributeModifiers.builder();
        add(builder, Attributes.ARMOR, id, armor, group);
        add(builder, Attributes.ARMOR_TOUGHNESS, id, toughness, group);
        add(builder, Attributes.KNOCKBACK_RESISTANCE, id, knockback, group);
        add(builder, Attributes.MAX_HEALTH, id, maxHealth, group);
        this.modifiers = builder.build();
    }

    private static void add(ItemAttributeModifiers.Builder builder, Holder<Attribute> attribute, ResourceLocation id, double amount,
            EquipmentSlotGroup group) {
        if (amount != 0.0) {
            builder.add(attribute, new AttributeModifier(id, amount, AttributeModifier.Operation.ADD_VALUE), group);
        }
    }

    @Override
    public ItemAttributeModifiers getDefaultAttributeModifiers() {
        return this.modifiers;
    }

    @Override
    public ResourceLocation getArmorTexture(ItemStack stack, Entity entity, EquipmentSlot slot, ArmorMaterial.Layer layer, boolean innerModel) {
        return ResourceLocation.fromNamespaceAndPath(UltimateModCompats.MODID, "textures/models/armor/" + this.texture + ".png");
    }

    @Override
    public boolean isEnderMask(ItemStack stack, Player player, EnderMan enderMan) {
        return this.enderMask || super.isEnderMask(stack, player, enderMan);
    }

    @Override
    public boolean isValidRepairItem(ItemStack stack, ItemStack repair) {
        return repair.is(Items.NETHERITE_INGOT);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        EndgamePowers.tooltip(this, tooltip);
    }
}
