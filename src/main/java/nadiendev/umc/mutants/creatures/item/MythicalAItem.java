package nadiendev.umc.mutants.creatures.item;

import java.util.List;
import nadiendev.umc.mutants.creatures.mutation.Mutations;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

/**
 * Mythical A: a gentle mutagen. Used on an iron golem, a wolf or an axolotl it turns it into its mutant, which stays
 * friendly to whoever used it: the golem befriends you, the wolf and the axolotl become your companions.
 */
public class MythicalAItem extends MutationItem {

    public MythicalAItem(Properties properties) {
        super(Mutations.Kind.FRIENDLY, false, properties);
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return true;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable(this.getDescriptionId() + ".desc").withStyle(ChatFormatting.GRAY));
    }
}
