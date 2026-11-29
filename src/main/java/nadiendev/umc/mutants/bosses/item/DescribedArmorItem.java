package nadiendev.umc.mutants.bosses.item;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

/** An armor piece whose special power is told by its {@code .desc} line; the power itself lives in event handlers. */
public class DescribedArmorItem extends ArmorItem {

    private final String descKey;

    public DescribedArmorItem(Holder<ArmorMaterial> material, Type type, Properties properties, String descKey) {
        super(material, type, properties);
        this.descKey = descKey;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable(this.descKey).withStyle(ChatFormatting.GRAY));
    }
}
