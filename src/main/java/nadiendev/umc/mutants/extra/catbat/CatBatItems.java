package nadiendev.umc.mutants.extra.catbat;

import java.util.ArrayList;
import java.util.List;
import nadiendev.umc.mutants.MutantsRegistry;
import nadiendev.umc.mutants.endgame.creatures.item.EndgameDropItem;
import nadiendev.umc.mutants.endgame.creatures.item.EndgameTier;
import nadiendev.umc.mutants.extra.catbat.item.NightwingScepterItem;
import nadiendev.umc.mutants.extra.catbat.item.ProwlerClawsItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.SwordItem;
import net.neoforged.neoforge.common.DeferredSpawnEggItem;
import net.neoforged.neoforge.registries.DeferredItem;

/** Spawn eggs, special drops and unique endgame items of the Mutant Cat and the Mutant Bat. */
public final class CatBatItems {

    /** Netherite-like tier of the Prowler Claws: fast and sharp, repaired with netherite ingots. */
    public static final EndgameTier CLAWS_TIER = new EndgameTier(2600, 9.0F, 5.0F, 18);

    public static final DeferredItem<DeferredSpawnEggItem> MUTANT_CAT_SPAWN_EGG = MutantsRegistry.ITEMS.register("mutant_cat_spawn_egg",
            () -> new DeferredSpawnEggItem(CatBatTypes.MUTANT_CAT, 0xF2EEE8, 0xE89AAE, new Item.Properties()));
    public static final DeferredItem<DeferredSpawnEggItem> MUTANT_BAT_SPAWN_EGG = MutantsRegistry.ITEMS.register("mutant_bat_spawn_egg",
            () -> new DeferredSpawnEggItem(CatBatTypes.MUTANT_BAT, 0x6B4A2E, 0xD9B98A, new Item.Properties()));

    public static final DeferredItem<EndgameDropItem> MUTANT_CAT_CLAW = MutantsRegistry.ITEMS.register("mutant_cat_claw",
            () -> new EndgameDropItem(new Item.Properties().stacksTo(16).rarity(Rarity.EPIC).fireResistant()));
    public static final DeferredItem<EndgameDropItem> MUTANT_BAT_WING = MutantsRegistry.ITEMS.register("mutant_bat_wing",
            () -> new EndgameDropItem(new Item.Properties().stacksTo(16).rarity(Rarity.EPIC).fireResistant()));

    public static final DeferredItem<ProwlerClawsItem> PROWLER_CLAWS = MutantsRegistry.ITEMS.register("prowler_claws",
            () -> new ProwlerClawsItem(CLAWS_TIER, unique().attributes(SwordItem.createAttributes(CLAWS_TIER, 3, -2.0F))));
    public static final DeferredItem<NightwingScepterItem> NIGHTWING_SCEPTER = MutantsRegistry.ITEMS.register("nightwing_scepter",
            () -> new NightwingScepterItem(unique().durability(450)));

    private CatBatItems() {
    }

    static void load() {
    }

    private static Item.Properties unique() {
        return new Item.Properties().stacksTo(1).rarity(Rarity.EPIC).fireResistant();
    }

    /** The creative tab: the eggs, then each drop followed by the item made from it. */
    static List<ItemStack> tabEntries() {
        List<ItemStack> stacks = new ArrayList<>();
        stacks.add(new ItemStack(MUTANT_CAT_SPAWN_EGG.get()));
        stacks.add(new ItemStack(MUTANT_BAT_SPAWN_EGG.get()));
        stacks.add(new ItemStack(MUTANT_CAT_CLAW.get()));
        stacks.add(new ItemStack(PROWLER_CLAWS.get()));
        stacks.add(new ItemStack(MUTANT_BAT_WING.get()));
        stacks.add(new ItemStack(NIGHTWING_SCEPTER.get()));
        return stacks;
    }
}
