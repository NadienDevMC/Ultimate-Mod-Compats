package nadiendev.umc.mutants.ultimatebosses.endgame;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import nadiendev.umc.UltimateModCompats;
import nadiendev.umc.mutants.MutantsRegistry;
import net.minecraft.Util;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * The unique end-game item of every mutant Ultimate Bosses boss, crafted from its core. Only loaded when Ultimate
 * Bosses is installed (from {@code MutantUltimateBosses.init}).
 */
public final class UBEndgame {

    public static final DeferredRegister<ArmorMaterial> ARMOR_MATERIALS = DeferredRegister.create(Registries.ARMOR_MATERIAL, UltimateModCompats.MODID);

    public static final Holder<ArmorMaterial> MIRROR_WARD = material(UBEndgameSpec.MIRROR_WARD_MATERIAL, 9, 3.5F, 0.1F);
    public static final Holder<ArmorMaterial> HEROBRINE_CROWN = material(UBEndgameSpec.HEROBRINE_MATERIAL, 4, 3.5F, 0.1F);
    public static final Holder<ArmorMaterial> CACTUS_THORN = material(UBEndgameSpec.CACTUS_THORN_MATERIAL, 7, 3.0F, 0.1F);

    public static final Map<UBEndgameSpec, DeferredItem<Item>> ITEMS = new EnumMap<>(UBEndgameSpec.class);

    private UBEndgame() {
    }

    public static void init(IEventBus modBus) {
        for (UBEndgameSpec spec : UBEndgameSpec.values()) {
            ITEMS.put(spec, MutantsRegistry.ITEMS.register(spec.id(), () -> create(spec)));
        }
        ARMOR_MATERIALS.register(modBus);
        NeoForge.EVENT_BUS.register(UBEndgameEvents.class);
    }

    public static Item get(UBEndgameSpec spec) {
        return ITEMS.get(spec).get();
    }

    /** The creative tab entries: every end-game item, in boss order. */
    public static List<ItemStack> tabEntries() {
        List<ItemStack> stacks = new ArrayList<>();
        for (UBEndgameSpec spec : UBEndgameSpec.values()) {
            stacks.add(new ItemStack(get(spec)));
        }
        return stacks;
    }

    private static Item.Properties props() {
        return new Item.Properties().rarity(Rarity.EPIC).fireResistant();
    }

    private static Item.Properties charm(int durability) {
        return props().durability(durability);
    }

    private static Item create(UBEndgameSpec spec) {
        return switch (spec) {
            case CHILL -> new UBEndgameItems.ChillToxinFlask(charm(250));
            case MIGUEL -> new UBEndgameItems.DarkRoarHorn(charm(200));
            case PIKACHU_EMPRESARIO -> new UBEndgameItems.ThunderDealMace(Tiers.NETHERITE,
                    props().attributes(SwordItem.createAttributes(Tiers.NETHERITE, 7, -3.2F)));
            case CULT_LOVATO -> new UBEndgameItems.FrostsongStaff(charm(600));
            case CULT_OWNER -> nadiendev.umc.mutants.armor3d.Armor3D.ubArmor(nadiendev.umc.mutants.armor3d.Armor3D.NETHER_FORTRESS, MIRROR_WARD, ArmorItem.Type.CHESTPLATE,
                    props().durability(ArmorItem.Type.CHESTPLATE.getDurability(40)));
            case HEROBRINE -> nadiendev.umc.mutants.armor3d.Armor3D.ubArmor(nadiendev.umc.mutants.armor3d.Armor3D.GOLDEN_PROTECTOR, HEROBRINE_CROWN, ArmorItem.Type.HELMET,
                    props().durability(ArmorItem.Type.HELMET.getDurability(40)));
            case HEROBRINE_WARRIOR -> new UBEndgameItems.BerserkerGreataxe(Tiers.NETHERITE,
                    props().attributes(AxeItem.createAttributes(Tiers.NETHERITE, 6.0F, -3.0F)));
            case HEROBRINE_MAGE -> new UBEndgameItems.FangRingGrimoire(charm(400));
            case HEROBRINE_BUILDER -> new UBEndgameItems.WreckingHammer(Tiers.NETHERITE,
                    props().attributes(PickaxeItem.createAttributes(Tiers.NETHERITE, 3.0F, -3.0F)));
            case HEROBRINE_SPY -> new UBEndgameItems.ShadowCloak(charm(120));
            case HEROBRINE_STALKER -> new UBEndgameItems.StalkerEnderFang(Tiers.NETHERITE,
                    props().attributes(SwordItem.createAttributes(Tiers.NETHERITE, 4, -2.2F)));
            case SRNADIEN -> new UBEndgameItems.PomecaWitherStaff(charm(600));
            case JOANFO -> new UBEndgameItems.LuckyRouletteCharm(charm(100));
            case GOTEN -> new UBEndgameItems.AltoGuisoPot(charm(64));
            case TROE -> new UBEndgameItems.ChronoClock(charm(150));
            case MUSHASHI -> new UBEndgameItems.HaymakerScythe(Tiers.NETHERITE,
                    props().attributes(SwordItem.createAttributes(Tiers.NETHERITE, 5, -2.8F)));
            case ARRIVEDBOG -> nadiendev.umc.mutants.armor3d.Armor3D.ubArmor(nadiendev.umc.mutants.armor3d.Armor3D.INVADERLING, CACTUS_THORN, ArmorItem.Type.LEGGINGS,
                    props().durability(ArmorItem.Type.LEGGINGS.getDurability(40)));
            case MATHEU -> new UBEndgameItems.ElderTideSpear(Tiers.NETHERITE,
                    props().attributes(SwordItem.createAttributes(Tiers.NETHERITE, 5, -2.6F)));
        };
    }

    /** An armor material with one piece of {@code defense}; it only differs from netherite in its look and power. */
    private static Holder<ArmorMaterial> material(String id, int defense, float toughness, float knockback) {
        return ARMOR_MATERIALS.register(id, () -> new ArmorMaterial(Util.make(new EnumMap<>(ArmorItem.Type.class), map -> {
            for (ArmorItem.Type type : ArmorItem.Type.values()) {
                map.put(type, defense);
            }
        }), 15, SoundEvents.ARMOR_EQUIP_NETHERITE, () -> Ingredient.of(net.minecraft.world.item.Items.NETHERITE_INGOT),
                List.of(new ArmorMaterial.Layer(ResourceLocation.fromNamespaceAndPath(UltimateModCompats.MODID, id))), toughness, knockback));
    }
}
