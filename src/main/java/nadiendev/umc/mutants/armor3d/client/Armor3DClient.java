package nadiendev.umc.mutants.armor3d.client;

import nadiendev.umc.UltimateModCompats;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;

/**
 * Registers the mesh-drawn 3D armors (the Royal Guard armor, {@code armor3d/royal_guard.umcmesh}): End Hydra set,
 * Thunder God Chestplate and Crown of Eternal Winter. The GeckoLib armors need nothing here (GeckoLib draws them
 * itself, see {@code Armor3DGeoItems}). Items that are not registered (their compat is off) are skipped. If the mesh
 * cannot be loaded the pieces keep their flat armor layer.
 */
public final class Armor3DClient {

    private static final ResourceLocation ROYAL_GUARD_TEXTURE =
            ResourceLocation.fromNamespaceAndPath(UltimateModCompats.MODID, "textures/armor3d/royal_guard.png");
    private static final String ROYAL_GUARD_MESH = "armor3d/royal_guard.umcmesh";

    private static MeshArmorModel.Mesh royalGuard;
    private static boolean royalGuardLoaded;

    private Armor3DClient() {
    }

    public static void init(IEventBus modBus) {
        modBus.addListener(Armor3DClient::clientExtensions);
    }

    private static void clientExtensions(RegisterClientExtensionsEvent event) {
        register(event, "end_hydra_helmet", Piece.HEAD);
        register(event, "crown_of_eternal_winter", Piece.HEAD);
        register(event, "end_hydra_chestplate", Piece.CHEST);
        register(event, "thunder_god_chestplate", Piece.CHEST);
        register(event, "end_hydra_leggings", Piece.LEGS);
        register(event, "end_hydra_boots", Piece.BOOTS);
    }

    private static void register(RegisterClientExtensionsEvent event, String id, Piece piece) {
        Item item = BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath(UltimateModCompats.MODID, id));
        if (item != Items.AIR) {
            event.registerItem(new RoyalGuard(piece), item);
        }
    }

    private static MeshArmorModel.Mesh royalGuardMesh() {
        if (!royalGuardLoaded) {
            royalGuardLoaded = true;
            royalGuard = MeshArmorModel.Mesh.load(ROYAL_GUARD_MESH);
        }
        return royalGuard;
    }

    private enum Piece {
        HEAD, CHEST, LEGS, BOOTS
    }

    /**
     * The Royal Guard has no separate boots: its greaves cover the lower legs. The leggings wear them; the boots wear
     * them too, but only when the End Hydra Leggings are not worn (so they are never drawn twice).
     */
    private static final class RoyalGuard implements IClientItemExtensions {

        private final Piece piece;
        private MeshArmorModel model;

        private RoyalGuard(Piece piece) {
            this.piece = piece;
        }

        @Override
        public HumanoidModel<?> getHumanoidArmorModel(LivingEntity entity, ItemStack stack, EquipmentSlot slot, HumanoidModel<?> original) {
            MeshArmorModel.Mesh mesh = royalGuardMesh();
            if (mesh == null) {
                return original;
            }
            if (this.model == null) {
                this.model = new MeshArmorModel(mesh, ROYAL_GUARD_TEXTURE);
            }
            return switch (this.piece) {
                case HEAD -> this.model.prepare(stack, MeshArmorModel.HEAD);
                case CHEST -> this.model.prepare(stack, MeshArmorModel.BODY, MeshArmorModel.RIGHT_ARM, MeshArmorModel.LEFT_ARM);
                case LEGS -> this.model.prepare(stack, MeshArmorModel.RIGHT_LEG, MeshArmorModel.LEFT_LEG);
                case BOOTS -> wearsRoyalGuardLeggings(entity)
                        ? this.model.prepare(stack)
                        : this.model.prepare(stack, MeshArmorModel.RIGHT_LEG, MeshArmorModel.LEFT_LEG);
            };
        }

        private static boolean wearsRoyalGuardLeggings(LivingEntity entity) {
            ItemStack legs = entity.getItemBySlot(EquipmentSlot.LEGS);
            return !legs.isEmpty() && BuiltInRegistries.ITEM.getKey(legs.getItem())
                    .equals(ResourceLocation.fromNamespaceAndPath(UltimateModCompats.MODID, "end_hydra_leggings"));
        }
    }
}
