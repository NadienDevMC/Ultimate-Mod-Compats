package nadiendev.umc.mutants.extra.drownedspider;

import java.util.List;
import nadiendev.umc.mutants.MutantsRegistry;
import nadiendev.umc.mutants.endgame.creatures.item.EndgameDropItem;
import nadiendev.umc.mutants.extra.drownedspider.item.BroodweaverSpinneretItem;
import nadiendev.umc.mutants.extra.drownedspider.item.RiptideGlaiveItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.SwordItem;
import net.neoforged.neoforge.common.DeferredSpawnEggItem;
import net.neoforged.neoforge.registries.DeferredItem;

/** Spawn eggs, special drops and unique endgame items of the Mutant Drowned and the Mutant Spider. */
public final class DrownedSpiderItems {

    public static final DeferredItem<DeferredSpawnEggItem> MUTANT_DROWNED_SPAWN_EGG = MutantsRegistry.ITEMS.register("mutant_drowned_spawn_egg",
            () -> new DeferredSpawnEggItem(DrownedSpiderTypes.MUTANT_DROWNED, 0x2E7A6E, 0x8FD6C2, new Item.Properties()));
    public static final DeferredItem<DeferredSpawnEggItem> MUTANT_SPIDER_SPAWN_EGG = MutantsRegistry.ITEMS.register("mutant_spider_spawn_egg",
            () -> new DeferredSpawnEggItem(DrownedSpiderTypes.MUTANT_SPIDER, 0x2A2026, 0xB01E2E, new Item.Properties()));

    /** Special drop of the Mutant Drowned: 0.1% chance when a player kills it. */
    public static final DeferredItem<EndgameDropItem> TIDAL_CORE = MutantsRegistry.ITEMS.register("mutant_tidal_core",
            () -> new EndgameDropItem(new Item.Properties().stacksTo(16).rarity(Rarity.EPIC).fireResistant()));
    /** Special drop of the Mutant Spider: 0.1% chance when a player kills it. */
    public static final DeferredItem<EndgameDropItem> VENOM_SAC = MutantsRegistry.ITEMS.register("mutant_venom_sac",
            () -> new EndgameDropItem(new Item.Properties().stacksTo(16).rarity(Rarity.EPIC).fireResistant()));

    /** Riptide Glaive (Mutant Drowned): 10 damage polearm with a Riptide dash that works out of water. */
    public static final DeferredItem<RiptideGlaiveItem> RIPTIDE_GLAIVE = MutantsRegistry.ITEMS.register("riptide_glaive",
            () -> new RiptideGlaiveItem(new Item.Properties().stacksTo(1).rarity(Rarity.EPIC).fireResistant()
                    .attributes(SwordItem.createAttributes(RiptideGlaiveItem.TIER, 4, -2.8F))));
    /** Broodweaver Spinneret (Mutant Spider): shoots trapping webs, and lets you climb walls while held. */
    public static final DeferredItem<BroodweaverSpinneretItem> BROODWEAVER_SPINNERET = MutantsRegistry.ITEMS.register("broodweaver_spinneret",
            () -> new BroodweaverSpinneretItem(new Item.Properties().stacksTo(1).rarity(Rarity.EPIC).fireResistant().durability(500)));

    private DrownedSpiderItems() {
    }

    static void load() {
    }

    /** The stacks of the Mutants tab: the eggs, then each drop followed by the item made from it. */
    static List<ItemStack> tabEntries() {
        return List.of(new ItemStack(MUTANT_DROWNED_SPAWN_EGG.get()), new ItemStack(MUTANT_SPIDER_SPAWN_EGG.get()),
                new ItemStack(TIDAL_CORE.get()), new ItemStack(RIPTIDE_GLAIVE.get()),
                new ItemStack(VENOM_SAC.get()), new ItemStack(BROODWEAVER_SPINNERET.get()));
    }
}
