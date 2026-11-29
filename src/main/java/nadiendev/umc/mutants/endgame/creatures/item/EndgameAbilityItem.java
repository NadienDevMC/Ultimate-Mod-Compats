package nadiendev.umc.mutants.endgame.creatures.item;

import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;

/** A charm or tool whose power is used with right click: described in its tooltip, repaired with netherite ingots. */
public abstract class EndgameAbilityItem extends Item {

    protected EndgameAbilityItem(Properties properties) {
        super(properties);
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
