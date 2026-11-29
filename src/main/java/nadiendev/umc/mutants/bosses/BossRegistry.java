package nadiendev.umc.mutants.bosses;

import java.util.EnumMap;
import java.util.List;
import java.util.function.Supplier;
import nadiendev.umc.UltimateModCompats;
import nadiendev.umc.mutants.MutantsRegistry;
import nadiendev.umc.mutants.bosses.dragon.MutantEnderDragon;
import nadiendev.umc.mutants.bosses.item.DescribedArmorItem;
import nadiendev.umc.mutants.bosses.item.DescribedItem;
import nadiendev.umc.mutants.bosses.item.GravityStaffItem;
import nadiendev.umc.mutants.bosses.item.MutantStarItem;
import nadiendev.umc.mutants.bosses.wither.MutantWither;
import net.minecraft.Util;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.common.DeferredSpawnEggItem;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/** The entities, items and armor materials of the Mutant Wither and the Mutant Ender Dragon. */
public final class BossRegistry {

    /** Armor materials of the mutant bosses (also used by the Twilight Forest part). */
    public static final DeferredRegister<ArmorMaterial> ARMOR_MATERIALS = DeferredRegister.create(Registries.ARMOR_MATERIAL, UltimateModCompats.MODID);

    public static final DeferredHolder<EntityType<?>, EntityType<MutantWither>> MUTANT_WITHER = MutantsRegistry.ENTITY_TYPES.register("mutant_wither",
            () -> EntityType.Builder.of(MutantWither::new, MobCategory.MONSTER).sized(3.0F, 5.0F).fireImmune()
                    .clientTrackingRange(16).build("mutant_wither"));
    public static final DeferredHolder<EntityType<?>, EntityType<MutantEnderDragon>> MUTANT_ENDER_DRAGON = MutantsRegistry.ENTITY_TYPES.register("mutant_ender_dragon",
            () -> EntityType.Builder.of(MutantEnderDragon::new, MobCategory.MONSTER).sized(5.0F, 3.5F).fireImmune()
                    .clientTrackingRange(20).build("mutant_ender_dragon"));

    public static final Holder<ArmorMaterial> END_HYDRA_MATERIAL = ARMOR_MATERIALS.register("end_hydra", () -> new ArmorMaterial(
            Util.make(new EnumMap<>(ArmorItem.Type.class), map -> {
                map.put(ArmorItem.Type.BOOTS, 4);
                map.put(ArmorItem.Type.LEGGINGS, 7);
                map.put(ArmorItem.Type.CHESTPLATE, 9);
                map.put(ArmorItem.Type.HELMET, 4);
                map.put(ArmorItem.Type.BODY, 12);
            }), 18, SoundEvents.ARMOR_EQUIP_NETHERITE, () -> Ingredient.of(BossRegistry.END_HYDRA_SCALE.get()),
            List.of(new ArmorMaterial.Layer(ResourceLocation.fromNamespaceAndPath(UltimateModCompats.MODID, "end_hydra"))), 3.5F, 0.15F));

    public static final DeferredItem<Item> WITHERED_STORM_CORE = MutantsRegistry.ITEMS.register("withered_storm_core",
            () -> new DescribedItem(new Item.Properties().rarity(Rarity.EPIC).fireResistant().stacksTo(16), true));
    public static final DeferredItem<Item> GRAVITY_STAFF = MutantsRegistry.ITEMS.register("gravity_staff",
            () -> new GravityStaffItem(new Item.Properties().rarity(Rarity.EPIC).fireResistant().durability(750)));
    public static final DeferredItem<Item> MUTANT_STAR = MutantsRegistry.ITEMS.register("mutant_star",
            () -> new MutantStarItem(new Item.Properties().rarity(Rarity.EPIC).fireResistant().stacksTo(16)));
    public static final DeferredItem<Item> END_HYDRA_SCALE = MutantsRegistry.ITEMS.register("end_hydra_scale",
            () -> new DescribedItem(new Item.Properties().rarity(Rarity.RARE).fireResistant(), false));
    public static final DeferredItem<Item> THREE_HEADED_DRACONIC_HEART = MutantsRegistry.ITEMS.register("three_headed_draconic_heart",
            () -> new DescribedItem(new Item.Properties().rarity(Rarity.EPIC).fireResistant().stacksTo(1), true));
    public static final DeferredItem<Item> END_HYDRA_HELMET = armor("end_hydra_helmet", ArmorItem.Type.HELMET);
    public static final DeferredItem<Item> END_HYDRA_CHESTPLATE = armor("end_hydra_chestplate", ArmorItem.Type.CHESTPLATE);
    public static final DeferredItem<Item> END_HYDRA_LEGGINGS = armor("end_hydra_leggings", ArmorItem.Type.LEGGINGS);
    public static final DeferredItem<Item> END_HYDRA_BOOTS = armor("end_hydra_boots", ArmorItem.Type.BOOTS);

    public static final DeferredItem<Item> MUTANT_WITHER_SPAWN_EGG = egg("mutant_wither_spawn_egg", MUTANT_WITHER, 0x141414, 0x5B2C8F);
    public static final DeferredItem<Item> MUTANT_ENDER_DRAGON_SPAWN_EGG = egg("mutant_ender_dragon_spawn_egg", MUTANT_ENDER_DRAGON, 0x1C1022, 0xE040FB);

    private BossRegistry() {
    }

    /** Forces the class to load, so the holders above are registered. */
    static void load() {
    }

    private static DeferredItem<Item> armor(String id, ArmorItem.Type type) {
        return MutantsRegistry.ITEMS.register(id, () -> new DescribedArmorItem(END_HYDRA_MATERIAL, type,
                new Item.Properties().rarity(Rarity.EPIC).fireResistant().durability(type.getDurability(40)), "item.umc.end_hydra_armor.desc"));
    }

    /** A spawn egg for one of the mutant bosses. */
    public static DeferredItem<Item> egg(String id, Supplier<? extends EntityType<? extends Mob>> type, int base, int spots) {
        return MutantsRegistry.ITEMS.register(id, () -> new DeferredSpawnEggItem(type, base, spots, new Item.Properties()));
    }

    static List<Item> tabItems() {
        return List.of(WITHERED_STORM_CORE.get(), GRAVITY_STAFF.get(), MUTANT_STAR.get(), END_HYDRA_SCALE.get(),
                THREE_HEADED_DRACONIC_HEART.get(), END_HYDRA_HELMET.get(), END_HYDRA_CHESTPLATE.get(), END_HYDRA_LEGGINGS.get(),
                END_HYDRA_BOOTS.get(), MUTANT_WITHER_SPAWN_EGG.get(), MUTANT_ENDER_DRAGON_SPAWN_EGG.get());
    }
}
