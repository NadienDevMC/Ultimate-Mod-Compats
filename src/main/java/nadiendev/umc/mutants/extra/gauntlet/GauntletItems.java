package nadiendev.umc.mutants.extra.gauntlet;

import com.mojang.serialization.Codec;
import java.util.ArrayList;
import java.util.List;
import nadiendev.umc.UltimateModCompats;
import nadiendev.umc.mutants.MutantsRegistry;
import nadiendev.umc.mutants.bosses.item.DescribedItem;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.component.Unbreakable;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SimpleCraftingRecipeSerializer;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/** The Infinity Gauntlet, the six Infinity Stones, their data components and the recipe that sets the stones. */
public final class GauntletItems {

    /** The six stones; the index is the bit of the stone in {@link #STONES_SET}. */
    public static final String[] STONES = {"space", "mind", "reality", "power", "time", "soul"};
    /** Tooltip colour of each stone. */
    public static final ChatFormatting[] STONE_COLORS = {ChatFormatting.BLUE, ChatFormatting.YELLOW, ChatFormatting.RED,
            ChatFormatting.DARK_PURPLE, ChatFormatting.GREEN, ChatFormatting.GOLD};
    public static final int ALL_STONES = (1 << STONES.length) - 1;

    static final DeferredRegister<RecipeSerializer<?>> RECIPE_SERIALIZERS =
            DeferredRegister.create(Registries.RECIPE_SERIALIZER, UltimateModCompats.MODID);

    /** Game time of the last snap of a gauntlet: synced to every client, it drives the finger animation and the flash. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Long>> SNAP_TIME =
            MutantsRegistry.COMPONENTS.registerComponentType("infinity_gauntlet_snap",
                    builder -> builder.persistent(Codec.LONG).networkSynchronized(ByteBufCodecs.VAR_LONG));
    /** Game time when the worn gauntlet started charging a snap (cleared when it snaps or is cancelled); drives the raised arm. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Long>> CHARGE_TIME =
            MutantsRegistry.COMPONENTS.registerComponentType("infinity_gauntlet_charge",
                    builder -> builder.networkSynchronized(ByteBufCodecs.VAR_LONG));
    /** The stones set in a gauntlet, one bit per stone of {@link #STONES}. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> STONES_SET =
            MutantsRegistry.COMPONENTS.registerComponentType("infinity_gauntlet_stones",
                    builder -> builder.persistent(Codec.INT).networkSynchronized(ByteBufCodecs.VAR_INT));

    /** Unbreakable, worn in the chestplate slot with the armour attributes at their caps (see GauntletProtection). */
    public static final DeferredItem<InfinityGauntletItem> INFINITY_GAUNTLET = MutantsRegistry.ITEMS.register("infinity_gauntlet",
            () -> new InfinityGauntletItem(new Item.Properties().rarity(Rarity.EPIC).fireResistant().stacksTo(1)
                    .component(DataComponents.UNBREAKABLE, new Unbreakable(true))
                    .attributes(GauntletProtection.attributes())));

    public static final List<DeferredItem<Item>> STONE_ITEMS = new ArrayList<>();

    static {
        for (String stone : STONES) {
            STONE_ITEMS.add(MutantsRegistry.ITEMS.register(stone + "_stone",
                    () -> new DescribedItem(new Item.Properties().rarity(Rarity.EPIC).fireResistant().stacksTo(1), false)));
        }
    }

    public static final DeferredHolder<RecipeSerializer<?>, SimpleCraftingRecipeSerializer<InfinityGauntletSocketRecipe>> SOCKET_RECIPE =
            RECIPE_SERIALIZERS.register("infinity_gauntlet_socket", () -> new SimpleCraftingRecipeSerializer<>(InfinityGauntletSocketRecipe::new));

    private GauntletItems() {
    }

    static void load() {
    }

    /** The stones set in {@code stack}, one bit per stone. */
    public static int stones(ItemStack stack) {
        return stack.getOrDefault(STONES_SET.get(), 0) & ALL_STONES;
    }

    /** The index of {@code stack}'s stone in {@link #STONES}, or -1 if it is not a stone. */
    public static int stoneIndex(ItemStack stack) {
        for (int i = 0; i < STONE_ITEMS.size(); i++) {
            if (stack.is(STONE_ITEMS.get(i).get())) {
                return i;
            }
        }
        return -1;
    }

    static List<ItemStack> tabEntries() {
        List<ItemStack> stacks = new ArrayList<>();
        for (DeferredItem<Item> stone : STONE_ITEMS) {
            stacks.add(new ItemStack(stone.get()));
        }
        stacks.add(new ItemStack(INFINITY_GAUNTLET.get()));
        ItemStack full = new ItemStack(INFINITY_GAUNTLET.get());
        full.set(STONES_SET.get(), ALL_STONES);
        stacks.add(full);
        return stacks;
    }
}
