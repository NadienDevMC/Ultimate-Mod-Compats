package nadiendev.umc.mutants.extra.gauntlet;

import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;

/**
 * Sets Infinity Stones in a gauntlet at the crafting table: one gauntlet and one or more stones anywhere in the grid
 * (nothing else) give the same gauntlet, with its damage and every other data kept, and those stones added. A stone the
 * gauntlet already has, or the same stone twice, does not match.
 */
public class InfinityGauntletSocketRecipe extends CustomRecipe {

    public InfinityGauntletSocketRecipe(CraftingBookCategory category) {
        super(category);
    }

    @Override
    public boolean matches(CraftingInput input, Level level) {
        return !this.assemble(input, null).isEmpty();
    }

    @Override
    public ItemStack assemble(CraftingInput input, HolderLookup.Provider registries) {
        ItemStack gauntlet = ItemStack.EMPTY;
        int added = 0;
        for (int i = 0; i < input.size(); i++) {
            ItemStack stack = input.getItem(i);
            if (stack.isEmpty()) {
                continue;
            }
            if (stack.getItem() instanceof InfinityGauntletItem) {
                if (!gauntlet.isEmpty()) {
                    return ItemStack.EMPTY;
                }
                gauntlet = stack;
                continue;
            }
            int stone = GauntletItems.stoneIndex(stack);
            if (stone < 0 || (added & 1 << stone) != 0) {
                return ItemStack.EMPTY;
            }
            added |= 1 << stone;
        }
        if (gauntlet.isEmpty() || added == 0 || (GauntletItems.stones(gauntlet) & added) != 0) {
            return ItemStack.EMPTY;
        }
        ItemStack result = gauntlet.copyWithCount(1);
        result.set(GauntletItems.STONES_SET.get(), GauntletItems.stones(gauntlet) | added);
        return result;
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return width * height >= 2;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return GauntletItems.SOCKET_RECIPE.get();
    }
}
