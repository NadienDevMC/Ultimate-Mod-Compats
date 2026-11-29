package nadiendev.umc.mutants.creatures;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import nadiendev.umc.mutants.MutantsRegistry;
import nadiendev.umc.mutants.creatures.item.CompoundZItem;
import nadiendev.umc.mutants.creatures.item.FormulaYItem;
import nadiendev.umc.mutants.creatures.item.MythicalAItem;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.neoforged.neoforge.common.DeferredSpawnEggItem;
import net.neoforged.neoforge.registries.DeferredItem;

/** The mutation items and the spawn eggs of the mutant creatures. */
public final class MutantCreatureItems {

    public static final DeferredItem<FormulaYItem> FORMULA_Y = MutantsRegistry.ITEMS.register("formula_y",
            () -> new FormulaYItem(new Item.Properties().stacksTo(16).rarity(Rarity.UNCOMMON)));
    public static final DeferredItem<CompoundZItem> COMPOUND_Z = MutantsRegistry.ITEMS.register("compound_z",
            () -> new CompoundZItem(new Item.Properties().stacksTo(16).rarity(Rarity.RARE)));
    public static final DeferredItem<MythicalAItem> MYTHICAL_A = MutantsRegistry.ITEMS.register("mythical_a",
            () -> new MythicalAItem(new Item.Properties().stacksTo(16).rarity(Rarity.EPIC)));

    /** The ids of the spawn eggs, in the order of the creative tab. */
    public static final List<DeferredItem<DeferredSpawnEggItem>> SPAWN_EGGS = new ArrayList<>();

    static {
        egg("mutant_wither_skeleton", MutantCreatureTypes.MUTANT_WITHER_SKELETON::get, 0x1B1B1B, 0x4A4A4A);
        egg("mutant_blaze", MutantCreatureTypes.MUTANT_BLAZE::get, 0xE0A30F, 0x6B2A00);
        egg("mutant_shulker", MutantCreatureTypes.MUTANT_SHULKER::get, 0x8E648E, 0x3C2A45);
        egg("mutant_husk", MutantCreatureTypes.MUTANT_HUSK::get, 0x7A6A48, 0xC9B27A);
        egg("mutant_hoglin", MutantCreatureTypes.MUTANT_HOGLIN::get, 0xA45E44, 0x5E3424);
        egg("mutant_frozen_zombie", MutantCreatureTypes.MUTANT_FROZEN_ZOMBIE::get, 0x6E9EB8, 0xDDF2FF);
        egg("mutant_jungle_zombie", MutantCreatureTypes.MUTANT_JUNGLE_ZOMBIE::get, 0x3F6B2A, 0x6E4A2A);
        egg("mutant_iron_golem", MutantCreatureTypes.MUTANT_IRON_GOLEM::get, 0xC9C2B8, 0x5E8A3A);
        egg("mutant_wolf", MutantCreatureTypes.MUTANT_WOLF::get, 0xC8C3BA, 0x5A4C3E);
        egg("mutant_axolotl", MutantCreatureTypes.MUTANT_AXOLOTL::get, 0xF0A0C8, 0x8C2E5A);
    }

    private MutantCreatureItems() {
    }

    static void load() {
    }

    private static void egg(String mutant, Supplier<EntityType<? extends Mob>> type, int base, int spots) {
        SPAWN_EGGS.add(MutantsRegistry.ITEMS.register(mutant + "_spawn_egg", () -> new DeferredSpawnEggItem(type, base, spots, new Item.Properties())));
    }

    /** The stacks of the creative tab: the mutation items, then the eggs. */
    static List<ItemStack> tabEntries() {
        List<ItemStack> stacks = new ArrayList<>();
        stacks.add(new ItemStack(FORMULA_Y.get()));
        stacks.add(new ItemStack(COMPOUND_Z.get()));
        stacks.add(new ItemStack(MYTHICAL_A.get()));
        for (DeferredItem<DeferredSpawnEggItem> egg : SPAWN_EGGS) {
            stacks.add(new ItemStack(egg.get()));
        }
        return stacks;
    }
}
