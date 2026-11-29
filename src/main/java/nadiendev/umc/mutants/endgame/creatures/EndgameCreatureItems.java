package nadiendev.umc.mutants.endgame.creatures;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import nadiendev.umc.mutants.MutantsRegistry;
import nadiendev.umc.mutants.armor3d.Armor3D;
import nadiendev.umc.mutants.endgame.creatures.item.AlphaHowlHornItem;
import nadiendev.umc.mutants.endgame.creatures.item.AvalancheCannonItem;
import nadiendev.umc.mutants.endgame.creatures.item.DetonationRodItem;
import nadiendev.umc.mutants.endgame.creatures.item.EndgameArmorItem;
import nadiendev.umc.mutants.endgame.creatures.item.EndgameDropItem;
import nadiendev.umc.mutants.endgame.creatures.item.EndgameTier;
import nadiendev.umc.mutants.endgame.creatures.item.FrostbiteGreatswordItem;
import nadiendev.umc.mutants.endgame.creatures.item.InfernoGauntletItem;
import nadiendev.umc.mutants.endgame.creatures.item.LifebloomCharmItem;
import nadiendev.umc.mutants.endgame.creatures.item.MarrowLongbowItem;
import nadiendev.umc.mutants.endgame.creatures.item.PhaseShellItem;
import nadiendev.umc.mutants.endgame.creatures.item.QuicksandScepterItem;
import nadiendev.umc.mutants.endgame.creatures.item.RevenantTotemItem;
import nadiendev.umc.mutants.endgame.creatures.item.TuskCrusherItem;
import nadiendev.umc.mutants.endgame.creatures.item.VinelashWhipItem;
import nadiendev.umc.mutants.endgame.creatures.item.WitherbaneCleaverItem;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.SwordItem;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * The special drop of every mutant creature (ours and the five of Mutant Monsters) and the unique endgame item crafted
 * from it.
 */
public final class EndgameCreatureItems {

    /** Special drops, in the order of the creative tab. */
    public static final List<DeferredItem<? extends Item>> DROPS = new ArrayList<>();
    /** Unique items, in the order of the creative tab. */
    public static final List<DeferredItem<? extends Item>> UNIQUES = new ArrayList<>();

    // Special drops of the mutant creatures of this mod.
    public static final DeferredItem<EndgameDropItem> WITHER_SKELETON_BLADE = drop("mutant_wither_skeleton_blade");
    public static final DeferredItem<EndgameDropItem> BLAZE_CORE = drop("mutant_blaze_core");
    public static final DeferredItem<EndgameDropItem> SHULKER_PEARL = drop("mutant_shulker_pearl");
    public static final DeferredItem<EndgameDropItem> HUSK_SANDHEART = drop("mutant_husk_sandheart");
    public static final DeferredItem<EndgameDropItem> HOGLIN_TUSK = drop("mutant_hoglin_tusk");
    public static final DeferredItem<EndgameDropItem> PERMAFROST_CORE = drop("mutant_permafrost_core");
    public static final DeferredItem<EndgameDropItem> OVERGROWN_VINE = drop("mutant_overgrown_vine");
    public static final DeferredItem<EndgameDropItem> TITAN_CORE = drop("mutant_titan_core");
    public static final DeferredItem<EndgameDropItem> ALPHA_FANG = drop("mutant_alpha_fang");
    public static final DeferredItem<EndgameDropItem> REGENERATIVE_GILL = drop("mutant_regenerative_gill");
    // Special drops of the mutants of Mutant Monsters.
    public static final DeferredItem<EndgameDropItem> UNDYING_HEART = drop("undying_mutant_heart");
    public static final DeferredItem<EndgameDropItem> SKELETON_MARROW = drop("mutant_skeleton_marrow");
    public static final DeferredItem<EndgameDropItem> CREEPER_CORE = drop("unstable_creeper_core");
    public static final DeferredItem<EndgameDropItem> ENDERSOUL_CORE = drop("endersoul_core");
    public static final DeferredItem<EndgameDropItem> MUTANT_SNOWCORE = drop("mutant_snowcore");

    // Unique items.
    public static final DeferredItem<WitherbaneCleaverItem> WITHERBANE_CLEAVER = unique("witherbane_cleaver",
            p -> new WitherbaneCleaverItem(p.attributes(SwordItem.createAttributes(EndgameTier.CLEAVER, 4, -2.4F))));
    public static final DeferredItem<InfernoGauntletItem> INFERNO_GAUNTLET = unique("inferno_gauntlet",
            p -> new InfernoGauntletItem(p.durability(750)));
    public static final DeferredItem<PhaseShellItem> PHASE_SHELL = unique("phase_shell", p -> new PhaseShellItem(p.durability(300)));
    public static final DeferredItem<QuicksandScepterItem> QUICKSAND_SCEPTER = unique("quicksand_scepter",
            p -> new QuicksandScepterItem(p.durability(300)));
    public static final DeferredItem<TuskCrusherItem> TUSK_CRUSHER = unique("tusk_crusher",
            p -> new TuskCrusherItem(p.attributes(AxeItem.createAttributes(EndgameTier.TUSK, 6.0F, -3.0F))));
    public static final DeferredItem<FrostbiteGreatswordItem> FROSTBITE_GREATSWORD = unique("frostbite_greatsword",
            p -> new FrostbiteGreatswordItem(p.attributes(SwordItem.createAttributes(EndgameTier.FROST, 5, -2.7F))));
    public static final DeferredItem<VinelashWhipItem> VINELASH_WHIP = unique("vinelash_whip", p -> new VinelashWhipItem(p.durability(500)));
    public static final DeferredItem<EndgameArmorItem> TITAN_CHESTPLATE = unique("titan_chestplate",
            p -> Armor3D.endgameArmor(Armor3D.GOLDEN_PROTECTOR, ArmorItem.Type.CHESTPLATE, p.durability(ArmorItem.Type.CHESTPLATE.getDurability(45)), "titan_layer_1",
                    10, 4.0F, 0.4F, 4.0, false));
    public static final DeferredItem<AlphaHowlHornItem> ALPHA_HOWL_HORN = unique("alpha_howl_horn", p -> new AlphaHowlHornItem(p.durability(64)));
    public static final DeferredItem<LifebloomCharmItem> LIFEBLOOM_CHARM = unique("lifebloom_charm", p -> new LifebloomCharmItem(p.durability(16)));
    public static final DeferredItem<RevenantTotemItem> REVENANT_TOTEM = unique("revenant_totem", p -> new RevenantTotemItem(p.durability(6)));
    public static final DeferredItem<MarrowLongbowItem> MARROW_LONGBOW = unique("marrow_longbow", p -> new MarrowLongbowItem(p.durability(1800)));
    public static final DeferredItem<DetonationRodItem> DETONATION_ROD = unique("detonation_rod", p -> new DetonationRodItem(p.durability(250)));
    public static final DeferredItem<EndgameArmorItem> ENDERSOUL_CROWN = unique("endersoul_crown",
            p -> Armor3D.endgameArmor(Armor3D.NETHER_FORTRESS, ArmorItem.Type.HELMET, p.durability(ArmorItem.Type.HELMET.getDurability(45)), "endersoul_layer_1",
                    4, 3.5F, 0.1F, 0.0, true));
    public static final DeferredItem<AvalancheCannonItem> AVALANCHE_CANNON = unique("avalanche_cannon",
            p -> new AvalancheCannonItem(p.durability(600)));

    private EndgameCreatureItems() {
    }

    static void load() {
    }

    private static DeferredItem<EndgameDropItem> drop(String id) {
        DeferredItem<EndgameDropItem> item = MutantsRegistry.ITEMS.register(id,
                () -> new EndgameDropItem(new Item.Properties().stacksTo(16).rarity(Rarity.EPIC).fireResistant()));
        DROPS.add(item);
        return item;
    }

    private static <T extends Item> DeferredItem<T> unique(String id, Function<Item.Properties, T> factory) {
        DeferredItem<T> item = MutantsRegistry.ITEMS.register(id,
                () -> factory.apply(new Item.Properties().stacksTo(1).rarity(Rarity.EPIC).fireResistant()));
        UNIQUES.add(item);
        return item;
    }

    /** The stacks of the creative tab: every drop followed by the item made from it. */
    static List<ItemStack> tabEntries() {
        List<ItemStack> stacks = new ArrayList<>();
        for (int i = 0; i < DROPS.size(); i++) {
            stacks.add(new ItemStack(DROPS.get(i).get()));
            stacks.add(new ItemStack(UNIQUES.get(i).get()));
        }
        return stacks;
    }
}
