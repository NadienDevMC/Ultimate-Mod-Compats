package nadiendev.umc.mutants.extra.ravagerwarden;

import java.util.List;
import java.util.function.Supplier;
import nadiendev.umc.mutants.MutantsRegistry;
import nadiendev.umc.mutants.endgame.creatures.item.EndgameDropItem;
import nadiendev.umc.mutants.endgame.creatures.item.EndgameTier;
import nadiendev.umc.mutants.extra.ravagerwarden.entity.MutantRavager;
import nadiendev.umc.mutants.extra.ravagerwarden.entity.MutantWarden;
import nadiendev.umc.mutants.extra.ravagerwarden.item.DevastatorMaulItem;
import nadiendev.umc.mutants.extra.ravagerwarden.item.EchoResonatorItem;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.SwordItem;
import net.neoforged.neoforge.common.DeferredSpawnEggItem;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;

/** Entity types, spawn eggs, special drops and unique items of the Mutant Ravager and the Mutant Warden. */
public final class RavagerWardenRegistry {

    /**
     * About twice a vanilla ravager: the hitbox covers the body from the hind legs to the snout (the tail and the horns
     * reach out of it, like the vanilla ravager's head).
     */
    public static final DeferredHolder<EntityType<?>, EntityType<MutantRavager>> MUTANT_RAVAGER = register("mutant_ravager",
            () -> EntityType.Builder.of(MutantRavager::new, MobCategory.MONSTER).sized(3.0F, 3.5F).eyeHeight(2.8F)
                    .passengerAttachments(3.6F).clientTrackingRange(10));
    /** About one and a half vanilla wardens. */
    public static final DeferredHolder<EntityType<?>, EntityType<MutantWarden>> MUTANT_WARDEN = register("mutant_warden",
            () -> EntityType.Builder.of(MutantWarden::new, MobCategory.MONSTER).sized(1.6F, 4.4F).eyeHeight(3.7F)
                    .clientTrackingRange(16).fireImmune());

    public static final DeferredItem<DeferredSpawnEggItem> MUTANT_RAVAGER_EGG = egg("mutant_ravager", MUTANT_RAVAGER::get, 0x5D5650, 0x6A3FA0);
    public static final DeferredItem<DeferredSpawnEggItem> MUTANT_WARDEN_EGG = egg("mutant_warden", MUTANT_WARDEN::get, 0x0E2A33, 0x29DFEB);

    public static final DeferredItem<EndgameDropItem> RAVAGER_HORN = MutantsRegistry.ITEMS.register("mutant_ravager_horn",
            () -> new EndgameDropItem(new Item.Properties().stacksTo(16).rarity(Rarity.EPIC).fireResistant()));
    public static final DeferredItem<EndgameDropItem> WARDEN_HEART = MutantsRegistry.ITEMS.register("mutant_warden_heart",
            () -> new EndgameDropItem(new Item.Properties().stacksTo(16).rarity(Rarity.EPIC).fireResistant()));

    /** A slow, heavy maul (13 damage, 0.9 attacks per second) of the endgame tier. */
    public static final DeferredItem<DevastatorMaulItem> DEVASTATOR_MAUL = MutantsRegistry.ITEMS.register("devastator_maul",
            () -> new DevastatorMaulItem(new Item.Properties().stacksTo(1).rarity(Rarity.EPIC).fireResistant()
                    .attributes(SwordItem.createAttributes(EndgameTier.TUSK, 7, -3.1F))));
    public static final DeferredItem<EchoResonatorItem> ECHO_RESONATOR = MutantsRegistry.ITEMS.register("echo_resonator",
            () -> new EchoResonatorItem(new Item.Properties().stacksTo(1).rarity(Rarity.EPIC).fireResistant().durability(400)));

    private RavagerWardenRegistry() {
    }

    static void load() {
    }

    private static <T extends Entity> DeferredHolder<EntityType<?>, EntityType<T>> register(String name, Supplier<EntityType.Builder<T>> builder) {
        return MutantsRegistry.ENTITY_TYPES.register(name, () -> builder.get().build(name));
    }

    private static DeferredItem<DeferredSpawnEggItem> egg(String mutant, Supplier<EntityType<? extends net.minecraft.world.entity.Mob>> type,
            int base, int spots) {
        return MutantsRegistry.ITEMS.register(mutant + "_spawn_egg", () -> new DeferredSpawnEggItem(type, base, spots, new Item.Properties()));
    }

    /** Creative tab: the eggs, then each special drop followed by the item made from it. */
    static List<ItemStack> tabEntries() {
        return List.of(new ItemStack(MUTANT_RAVAGER_EGG.get()), new ItemStack(MUTANT_WARDEN_EGG.get()),
                new ItemStack(RAVAGER_HORN.get()), new ItemStack(DEVASTATOR_MAUL.get()),
                new ItemStack(WARDEN_HEART.get()), new ItemStack(ECHO_RESONATOR.get()));
    }
}
