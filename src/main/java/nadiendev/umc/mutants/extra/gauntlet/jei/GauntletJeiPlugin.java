package nadiendev.umc.mutants.extra.gauntlet.jei;

import java.util.ArrayList;
import java.util.List;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.RecipeTypes;
import mezz.jei.api.ingredients.subtypes.ISubtypeInterpreter;
import mezz.jei.api.ingredients.subtypes.UidContext;
import mezz.jei.api.registration.IExtraIngredientRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import mezz.jei.api.registration.ISubtypeRegistration;
import nadiendev.umc.UltimateModCompats;
import nadiendev.umc.core.config.CompatSwitches;
import nadiendev.umc.mutants.extra.gauntlet.GauntletItems;
import net.minecraft.core.NonNullList;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.ShapelessRecipe;

/**
 * JEI support of the Infinity Gauntlet: the stones set in a gauntlet make it a different JEI entry (the empty and the full
 * gauntlet are both listed), display-only crafting examples of the stone-setting recipe (the real one is the special
 * {@code umc:infinity_gauntlet_socket}), and info pages for the gauntlet and each stone.
 */
@JeiPlugin
public class GauntletJeiPlugin implements IModPlugin {

    private static final ResourceLocation UID = ResourceLocation.fromNamespaceAndPath(UltimateModCompats.MODID, "infinity_gauntlet");

    @Override
    public ResourceLocation getPluginUid() {
        return UID;
    }

    private static boolean active() {
        return CompatSwitches.enabled(CompatSwitches.MUTANTS);
    }

    private static ItemStack gauntlet(int stones) {
        ItemStack stack = new ItemStack(GauntletItems.INFINITY_GAUNTLET.get());
        if (stones != 0) {
            stack.set(GauntletItems.STONES_SET.get(), stones);
        }
        return stack;
    }

    @Override
    public void registerItemSubtypes(ISubtypeRegistration registration) {
        if (!active()) {
            return;
        }
        registration.registerSubtypeInterpreter(GauntletItems.INFINITY_GAUNTLET.get(), new ISubtypeInterpreter<>() {
            @Override
            public Object getSubtypeData(ItemStack stack, UidContext context) {
                return GauntletItems.stones(stack);
            }

            @Override
            public String getLegacyStringSubtypeInfo(ItemStack stack, UidContext context) {
                return Integer.toString(GauntletItems.stones(stack));
            }
        });
    }

    @Override
    public void registerExtraIngredients(IExtraIngredientRegistration registration) {
        if (active()) {
            registration.addExtraItemStacks(List.of(gauntlet(0), gauntlet(GauntletItems.ALL_STONES)));
        }
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        if (!active()) {
            return;
        }
        List<RecipeHolder<CraftingRecipe>> examples = new ArrayList<>();
        for (int i = 0; i < GauntletItems.STONES.length; i++) {
            examples.add(example("socket_" + GauntletItems.STONES[i], gauntlet(1 << i), new ItemStack(GauntletItems.STONE_ITEMS.get(i).get())));
        }
        List<ItemStack> all = new ArrayList<>();
        for (int i = 0; i < GauntletItems.STONES.length; i++) {
            all.add(new ItemStack(GauntletItems.STONE_ITEMS.get(i).get()));
        }
        examples.add(example("socket_all", gauntlet(GauntletItems.ALL_STONES), all.toArray(ItemStack[]::new)));
        registration.addRecipes(RecipeTypes.CRAFTING, examples);

        registration.addItemStackInfo(List.of(gauntlet(0), gauntlet(GauntletItems.ALL_STONES)),
                Component.translatable("jei.umc.infinity_gauntlet.info"));
        for (int i = 0; i < GauntletItems.STONES.length; i++) {
            registration.addIngredientInfo(GauntletItems.STONE_ITEMS.get(i).get(),
                    Component.translatable("jei.umc." + GauntletItems.STONES[i] + "_stone.info"));
        }
    }

    /** An empty gauntlet and {@code stones} in the grid give {@code result} (display only). */
    private static RecipeHolder<CraftingRecipe> example(String id, ItemStack result, ItemStack... stones) {
        NonNullList<Ingredient> ingredients = NonNullList.create();
        ingredients.add(Ingredient.of(gauntlet(0)));
        for (ItemStack stone : stones) {
            ingredients.add(Ingredient.of(stone));
        }
        return new RecipeHolder<>(ResourceLocation.fromNamespaceAndPath(UltimateModCompats.MODID, "jei/infinity_gauntlet/" + id),
                new ShapelessRecipe("", CraftingBookCategory.EQUIPMENT, result, ingredients));
    }
}
