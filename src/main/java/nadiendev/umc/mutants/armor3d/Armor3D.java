package nadiendev.umc.mutants.armor3d;

import nadiendev.umc.mutants.endgame.creatures.item.EndgameArmorItem;
import nadiendev.umc.mutants.ultimatebosses.endgame.UBEndgameItems;
import net.minecraft.core.Holder;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.Item;
import net.neoforged.fml.ModList;

/**
 * The mutant armors worn as 3D models (the CC-BY Sketchfab armors converted in Blockbench, see {@code tools/modelos}).
 * <ul>
 *   <li>Box models (Golden Protector of the Forge, Nether Fortress, Invaderling) are GeckoLib armor models
 *   ({@code geo/armor3d/<model>.geo.json}). GeckoLib is optional: with it these items are created as GeckoLib items
 *   ({@link Armor3DGeoItems}); without it they are the plain items and keep their flat armor layer.</li>
 *   <li>The Royal Guard (a polygon mesh, not boxes) is drawn by {@code client.MeshArmorModel} without GeckoLib.</li>
 * </ul>
 * The GeckoLib classes are only touched through {@link Armor3DGeoItems}, after the check, so the mod still loads
 * without GeckoLib.
 */
public final class Armor3D {

    /** GeckoLib armor models, by {@code geo/armor3d/<id>.geo.json}. */
    public static final String GOLDEN_PROTECTOR = "golden_protector";
    public static final String NETHER_FORTRESS = "nether_fortress";
    public static final String INVADERLING = "invaderling";

    private Armor3D() {
    }

    public static boolean geckolib() {
        return ModList.get().isLoaded("geckolib");
    }

    /** An {@link EndgameArmorItem} drawn with the GeckoLib model {@code model} when GeckoLib is installed. */
    public static EndgameArmorItem endgameArmor(String model, ArmorItem.Type type, Item.Properties properties, String texture, int armor,
            float toughness, float knockback, double maxHealth, boolean enderMask) {
        if (geckolib()) {
            return Armor3DGeoItems.endgame(model, type, properties, texture, armor, toughness, knockback, maxHealth, enderMask);
        }
        return new EndgameArmorItem(type, properties, texture, armor, toughness, knockback, maxHealth, enderMask);
    }

    /** An Ultimate Bosses end-game armor piece drawn with the GeckoLib model {@code model} when GeckoLib is installed. */
    public static UBEndgameItems.Armor ubArmor(String model, Holder<ArmorMaterial> material, ArmorItem.Type type, Item.Properties properties) {
        if (geckolib()) {
            return Armor3DGeoItems.ub(model, material, type, properties);
        }
        return new UBEndgameItems.Armor(material, type, properties);
    }
}
