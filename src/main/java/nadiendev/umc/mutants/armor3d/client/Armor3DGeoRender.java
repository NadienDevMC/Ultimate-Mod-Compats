package nadiendev.umc.mutants.armor3d.client;

import javax.annotation.Nullable;
import nadiendev.umc.UltimateModCompats;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import software.bernie.geckolib.animatable.GeoAnimatable;
import software.bernie.geckolib.animatable.GeoItem;
import software.bernie.geckolib.animatable.client.GeoRenderProvider;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.GeoArmorRenderer;

/**
 * Client side of the GeckoLib 3D armors: a {@link GeoArmorRenderer} per model, reading
 * {@code geo/armor3d/<model>.geo.json} and {@code textures/armor3d/<model>.png} (exported from Blockbench; bones
 * armorHead / armorBody / armorRightArm / armorLeftArm / armorRightLeg / armorLeftLeg on the vanilla pivots). GeckoLib
 * shows only the bones of the slot the piece is worn in.
 */
public final class Armor3DGeoRender {

    private Armor3DGeoRender() {
    }

    public static GeoRenderProvider provider(String model) {
        return new GeoRenderProvider() {
            private GeoArmorRenderer<?> renderer;

            @Override
            public <T extends LivingEntity> HumanoidModel<?> getGeoArmorRenderer(@Nullable T livingEntity, ItemStack itemStack,
                    @Nullable EquipmentSlot equipmentSlot, @Nullable HumanoidModel<T> original) {
                if (this.renderer == null) {
                    this.renderer = create(model);
                }
                return this.renderer;
            }
        };
    }

    private static <T extends Item & GeoItem> GeoArmorRenderer<T> create(String model) {
        return new GeoArmorRenderer<>(new Model<T>(model));
    }

    private static final class Model<T extends GeoAnimatable> extends GeoModel<T> {

        private static final ResourceLocation ANIMATION = id("animations/armor3d/armor3d.animation.json");
        private final ResourceLocation geo;
        private final ResourceLocation texture;

        Model(String model) {
            this.geo = id("geo/armor3d/" + model + ".geo.json");
            this.texture = id("textures/armor3d/" + model + ".png");
        }

        private static ResourceLocation id(String path) {
            return ResourceLocation.fromNamespaceAndPath(UltimateModCompats.MODID, path);
        }

        @Override
        public ResourceLocation getModelResource(T animatable) {
            return this.geo;
        }

        @Override
        public ResourceLocation getTextureResource(T animatable) {
            return this.texture;
        }

        @Override
        public ResourceLocation getAnimationResource(T animatable) {
            return ANIMATION;
        }
    }
}
