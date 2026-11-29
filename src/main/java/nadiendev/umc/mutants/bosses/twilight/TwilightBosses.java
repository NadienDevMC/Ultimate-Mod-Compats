package nadiendev.umc.mutants.bosses.twilight;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.function.Supplier;
import nadiendev.umc.UltimateModCompats;
import nadiendev.umc.mutants.MutantsRegistry;
import nadiendev.umc.mutants.bosses.BossRegistry;
import nadiendev.umc.mutants.bosses.item.DescribedArmorItem;
import nadiendev.umc.mutants.bosses.item.DescribedItem;
import nadiendev.umc.mutants.bosses.twilight.entity.CarminiteGrenade;
import nadiendev.umc.mutants.bosses.twilight.entity.GlacialClone;
import nadiendev.umc.mutants.bosses.twilight.entity.NecroOrb;
import nadiendev.umc.mutants.bosses.twilight.entity.ThrownMjolnir;
import nadiendev.umc.mutants.bosses.twilight.item.TwilightBossItems;
import nadiendev.umc.mutants.replacement.MutantReplacement;
import net.minecraft.Util;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import twilightforest.block.BossSpawnerBlock;
import twilightforest.entity.EnforcedHomePoint;

/** The mutants of the Twilight Forest bosses and Mutant Thor, with their loot. Only loaded when Twilight Forest is. */
public final class TwilightBosses {

    public static final DeferredRegister<MobEffect> EFFECTS = DeferredRegister.create(Registries.MOB_EFFECT, UltimateModCompats.MODID);

    public static final DeferredHolder<MobEffect, MobEffect> PARALYSIS = EFFECTS.register("paralysis", ParalysisEffect::new);

    public static final DeferredHolder<EntityType<?>, EntityType<MutantNaga>> MUTANT_NAGA = boss("mutant_naga", MutantNaga::new, 3.0F, 2.5F);
    public static final DeferredHolder<EntityType<?>, EntityType<MutantLich>> MUTANT_LICH = boss("mutant_lich", MutantLich::new, 1.4F, 3.6F);
    public static final DeferredHolder<EntityType<?>, EntityType<MutantMinoshroom>> MUTANT_MINOSHROOM = boss("mutant_minoshroom", MutantMinoshroom::new, 2.0F, 4.0F);
    public static final DeferredHolder<EntityType<?>, EntityType<MutantHydra>> MUTANT_HYDRA = boss("mutant_hydra", MutantHydra::new, 6.0F, 4.5F);
    public static final DeferredHolder<EntityType<?>, EntityType<MutantUrGhast>> MUTANT_UR_GHAST = boss("mutant_ur_ghast", MutantUrGhast::new, 6.0F, 6.0F);
    public static final DeferredHolder<EntityType<?>, EntityType<MutantSnowQueen>> MUTANT_SNOW_QUEEN = boss("mutant_snow_queen", MutantSnowQueen::new, 1.4F, 3.2F);
    public static final DeferredHolder<EntityType<?>, EntityType<MutantThor>> MUTANT_THOR = boss("mutant_thor", MutantThor::new, 1.8F, 4.6F);
    public static final DeferredHolder<EntityType<?>, EntityType<GlacialClone>> GLACIAL_CLONE = MutantsRegistry.ENTITY_TYPES.register("glacial_clone",
            () -> EntityType.Builder.of(GlacialClone::new, MobCategory.MONSTER).sized(1.0F, 2.6F).clientTrackingRange(10).build("glacial_clone"));
    public static final DeferredHolder<EntityType<?>, EntityType<NecroOrb>> NECRO_ORB = MutantsRegistry.ENTITY_TYPES.register("necro_orb",
            () -> EntityType.Builder.<NecroOrb>of(NecroOrb::new, MobCategory.MISC).sized(0.8F, 0.8F).clientTrackingRange(8).updateInterval(2).build("necro_orb"));
    public static final DeferredHolder<EntityType<?>, EntityType<CarminiteGrenade>> CARMINITE_GRENADE = MutantsRegistry.ENTITY_TYPES.register("carminite_grenade",
            () -> EntityType.Builder.<CarminiteGrenade>of(CarminiteGrenade::new, MobCategory.MISC).sized(0.4F, 0.4F).clientTrackingRange(8).updateInterval(5).build("carminite_grenade"));
    public static final DeferredHolder<EntityType<?>, EntityType<ThrownMjolnir>> THROWN_MJOLNIR = MutantsRegistry.ENTITY_TYPES.register("thrown_mjolnir",
            () -> EntityType.Builder.<ThrownMjolnir>of(ThrownMjolnir::new, MobCategory.MISC).sized(0.8F, 0.8F).clientTrackingRange(8).updateInterval(1).build("thrown_mjolnir"));

    public static final Holder<ArmorMaterial> ETERNAL_WINTER_MATERIAL = material("eternal_winter", 4, 0, 0, 0, 3.0F, () -> Ingredient.of(net.minecraft.world.item.Items.PACKED_ICE));
    public static final Holder<ArmorMaterial> THUNDER_GOD_MATERIAL = material("thunder_god", 0, 10, 0, 0, 4.0F, () -> Ingredient.of(net.minecraft.world.item.Items.NETHERITE_INGOT));

    public static final DeferredBlock<Block> MUTANT_THOR_TROPHY_BLOCK = MutantsRegistry.BLOCKS.register("mutant_thor_trophy",
            () -> new ThorTrophyBlock(BlockBehaviour.Properties.of().strength(1.0F).sound(SoundType.BONE_BLOCK).noOcclusion()));

    public static final DeferredItem<Item> MUTANT_NAGA_FANG = MutantsRegistry.ITEMS.register("mutant_naga_fang",
            () -> new TwilightBossItems.NagaFang(Tiers.NETHERITE, new Item.Properties().rarity(Rarity.EPIC).fireResistant()
                    .attributes(SwordItem.createAttributes(Tiers.NETHERITE, 6, -2.8F))));
    public static final DeferredItem<Item> SCEPTER_OF_THE_MUTANT_LEGION = MutantsRegistry.ITEMS.register("scepter_of_the_mutant_legion",
            () -> new TwilightBossItems.LegionScepter(new Item.Properties().rarity(Rarity.EPIC).fireResistant().durability(800)));
    public static final DeferredItem<Item> MINOSHROOM_SEISMIC_AXE = MutantsRegistry.ITEMS.register("minoshroom_seismic_axe",
            () -> new TwilightBossItems.SeismicAxe(Tiers.NETHERITE, new Item.Properties().rarity(Rarity.EPIC).fireResistant()
                    .attributes(AxeItem.createAttributes(Tiers.NETHERITE, 7.0F, -3.1F))));
    public static final DeferredItem<Item> MUTANT_HYDRA_MEAT = MutantsRegistry.ITEMS.register("mutant_hydra_meat",
            () -> new TwilightBossItems.HydraMeat(new Item.Properties().rarity(Rarity.EPIC).stacksTo(1)
                    .food(new FoodProperties.Builder().nutrition(10).saturationModifier(1.2F).alwaysEdible().build())));
    public static final DeferredItem<Item> NINE_MAW_BOW = MutantsRegistry.ITEMS.register("nine_maw_bow",
            () -> new TwilightBossItems.NineMawBow(new Item.Properties().rarity(Rarity.EPIC).fireResistant().durability(1200)));
    public static final DeferredItem<Item> LEVIATHAN_TEAR = MutantsRegistry.ITEMS.register("leviathan_tear",
            () -> new DescribedItem(new Item.Properties().rarity(Rarity.RARE).fireResistant(), false));
    public static final DeferredItem<Item> CARMINITE_CANNON = MutantsRegistry.ITEMS.register("carminite_cannon",
            () -> new TwilightBossItems.CarminiteCannon(new Item.Properties().rarity(Rarity.EPIC).fireResistant().durability(900)));
    public static final DeferredItem<Item> CROWN_OF_ETERNAL_WINTER = MutantsRegistry.ITEMS.register("crown_of_eternal_winter",
            () -> new DescribedArmorItem(ETERNAL_WINTER_MATERIAL, ArmorItem.Type.HELMET,
                    new Item.Properties().rarity(Rarity.EPIC).fireResistant().durability(ArmorItem.Type.HELMET.getDurability(40)), "item.umc.crown_of_eternal_winter.desc"));
    public static final DeferredItem<Item> MUTANT_MJOLNIR = MutantsRegistry.ITEMS.register("thor_mace",
            () -> new TwilightBossItems.Mjolnir(Tiers.NETHERITE, new Item.Properties().rarity(Rarity.EPIC).fireResistant()
                    .attributes(SwordItem.createAttributes(Tiers.NETHERITE, 9, -3.0F))));
    public static final DeferredItem<Item> HEART_OF_THE_STORM = MutantsRegistry.ITEMS.register("heart_of_the_storm",
            () -> new DescribedItem(new Item.Properties().rarity(Rarity.EPIC).fireResistant().stacksTo(1), true));
    public static final DeferredItem<Item> THUNDER_GOD_CHESTPLATE = MutantsRegistry.ITEMS.register("thunder_god_chestplate",
            () -> new DescribedArmorItem(THUNDER_GOD_MATERIAL, ArmorItem.Type.CHESTPLATE,
                    new Item.Properties().rarity(Rarity.EPIC).fireResistant().durability(ArmorItem.Type.CHESTPLATE.getDurability(45)), "item.umc.thunder_god_chestplate.desc"));
    // The special drop of each Twilight Forest mutant (killed by a player); each one forges that mutant's unique item.
    public static final DeferredItem<Item> TITANIC_SERPENT_SCALE = special("titanic_serpent_scale");
    public static final DeferredItem<Item> ARCHNECROMANCER_PHYLACTERY = special("archnecromancer_phylactery");
    public static final DeferredItem<Item> ABYSSAL_MINOTAUR_HORN = special("abyssal_minotaur_horn");
    public static final DeferredItem<Item> PRIMORDIAL_HYDRA_FANG = special("primordial_hydra_fang");
    public static final DeferredItem<Item> EVERFROST_HEART = special("everfrost_heart");
    public static final DeferredItem<BlockItem> MUTANT_THOR_TROPHY = MutantsRegistry.ITEMS.registerSimpleBlockItem(MUTANT_THOR_TROPHY_BLOCK,
            new Item.Properties().rarity(Rarity.EPIC));

    private static final List<DeferredItem<Item>> EGGS = List.of(
            BossRegistry.egg("mutant_naga_spawn_egg", MUTANT_NAGA, 0x1F4D18, 0x9ACD32),
            BossRegistry.egg("mutant_lich_spawn_egg", MUTANT_LICH, 0x2B1A3D, 0xE0C35A),
            BossRegistry.egg("mutant_minoshroom_spawn_egg", MUTANT_MINOSHROOM, 0x6E2B1E, 0x9E8E9E),
            BossRegistry.egg("mutant_hydra_spawn_egg", MUTANT_HYDRA, 0x14202E, 0x3FA0FF),
            BossRegistry.egg("mutant_ur_ghast_spawn_egg", MUTANT_UR_GHAST, 0xD9D2CF, 0xB0102A),
            BossRegistry.egg("mutant_snow_queen_spawn_egg", MUTANT_SNOW_QUEEN, 0xDCF3FF, 0x5AB4E8),
            BossRegistry.egg("mutant_thor_spawn_egg", MUTANT_THOR, 0x4A4F57, 0xFFD94A));

    private TwilightBosses() {
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(UltimateModCompats.MODID, path);
    }

    private static DeferredItem<Item> special(String id) {
        return MutantsRegistry.ITEMS.register(id, () -> new DescribedItem(new Item.Properties().rarity(Rarity.EPIC).fireResistant().stacksTo(16), true));
    }

    private static <T extends Mob> DeferredHolder<EntityType<?>, EntityType<T>> boss(String id, EntityType.EntityFactory<T> factory, float width, float height) {
        return MutantsRegistry.ENTITY_TYPES.register(id, () -> EntityType.Builder.of(factory, MobCategory.MONSTER).sized(width, height)
                .fireImmune().clientTrackingRange(16).build(id));
    }

    private static Holder<ArmorMaterial> material(String id, int helmet, int chest, int legs, int boots, float toughness, Supplier<Ingredient> repair) {
        return BossRegistry.ARMOR_MATERIALS.register(id, () -> new ArmorMaterial(Util.make(new EnumMap<>(ArmorItem.Type.class), map -> {
            map.put(ArmorItem.Type.HELMET, helmet);
            map.put(ArmorItem.Type.CHESTPLATE, chest);
            map.put(ArmorItem.Type.LEGGINGS, legs);
            map.put(ArmorItem.Type.BOOTS, boots);
            map.put(ArmorItem.Type.BODY, chest);
        }), 20, SoundEvents.ARMOR_EQUIP_NETHERITE, repair, List.of(new ArmorMaterial.Layer(id(id))), toughness, 0.1F));
    }

    public static void init(IEventBus modBus) {
        EFFECTS.register(modBus);
        modBus.addListener(TwilightBosses::attributes);
        NeoForge.EVENT_BUS.register(TwilightEvents.class);
        NeoForge.EVENT_BUS.addListener(ThorArena::onPlayerTick);
        replace("naga", "mutant_naga");
        replace("lich", "mutant_lich");
        replace("minoshroom", "mutant_minoshroom");
        replace("hydra", "mutant_hydra");
        replace("ur_ghast", "mutant_ur_ghast");
        replace("snow_queen", "mutant_snow_queen");
    }

    /**
     * A Twilight Forest boss spawned by its boss spawner may come out as its mutant. The mutant keeps the home point
     * (the spawner position), which gives it the same landmark to conquer and the same arena; it removes the spawner
     * on its first tick, and its loot table rolls the original loot too, so progression items and the trophy still drop.
     * Lich clones and other copies have no spawner under their home point and are never replaced.
     */
    private static void replace(String original, String mutant) {
        ResourceLocation mutantId = id(mutant);
        MutantReplacement.register(ResourceLocation.fromNamespaceAndPath("twilightforest", original), mob -> {
            if (!(mob instanceof EnforcedHomePoint home)) {
                return false;
            }
            GlobalPos pos = home.getRestrictionPoint();
            return pos != null && mob.level().getBlockState(pos.pos()).getBlock() instanceof BossSpawnerBlock;
        }, (level, mob) -> {
            Entity entity = MutantReplacement.spawnInPlace(level, mob, mutantId);
            if (entity instanceof MutantTFBoss boss && mob instanceof EnforcedHomePoint home) {
                boss.setRestrictionPoint(home.getRestrictionPoint());
            }
            return entity;
        });
    }

    private static void attributes(EntityAttributeCreationEvent event) {
        event.put(MUTANT_NAGA.get(), MutantNaga.createAttributes().build());
        event.put(MUTANT_LICH.get(), MutantLich.createAttributes().build());
        event.put(MUTANT_MINOSHROOM.get(), MutantMinoshroom.createAttributes().build());
        event.put(MUTANT_HYDRA.get(), MutantHydra.createAttributes().build());
        event.put(MUTANT_UR_GHAST.get(), MutantUrGhast.createAttributes().build());
        event.put(MUTANT_SNOW_QUEEN.get(), MutantSnowQueen.createAttributes().build());
        event.put(MUTANT_THOR.get(), MutantThor.createAttributes().build());
        event.put(GLACIAL_CLONE.get(), GlacialClone.createAttributes().build());
    }

    public static List<ItemStack> tabItems() {
        List<ItemStack> stacks = new ArrayList<>();
        for (Supplier<? extends Item> item : List.<Supplier<? extends Item>>of(TITANIC_SERPENT_SCALE,
                ARCHNECROMANCER_PHYLACTERY, ABYSSAL_MINOTAUR_HORN, PRIMORDIAL_HYDRA_FANG, EVERFROST_HEART, MUTANT_NAGA_FANG, SCEPTER_OF_THE_MUTANT_LEGION, MINOSHROOM_SEISMIC_AXE,
                MUTANT_HYDRA_MEAT, NINE_MAW_BOW, LEVIATHAN_TEAR, CARMINITE_CANNON, CROWN_OF_ETERNAL_WINTER, MUTANT_MJOLNIR,
                HEART_OF_THE_STORM, THUNDER_GOD_CHESTPLATE, MUTANT_THOR_TROPHY)) {
            stacks.add(new ItemStack(item.get()));
        }
        for (DeferredItem<Item> egg : EGGS) {
            stacks.add(new ItemStack(egg.get()));
        }
        return stacks;
    }
}
