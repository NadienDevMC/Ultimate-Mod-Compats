package nadiendev.umc.mutants.armor3d;

import java.util.function.Consumer;
import nadiendev.umc.mutants.endgame.creatures.item.EndgameArmorItem;
import nadiendev.umc.mutants.ultimatebosses.endgame.UBEndgameItems;
import net.minecraft.core.Holder;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.Item;
import net.neoforged.fml.loading.FMLEnvironment;
import software.bernie.geckolib.animatable.GeoItem;
import software.bernie.geckolib.animatable.client.GeoRenderProvider;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.util.GeckoLibUtil;

/**
 * The GeckoLib versions of the 3D mutant armor items. Only loaded when GeckoLib is installed (see {@link Armor3D}).
 * The armors are static (no animation controllers); GeckoLib draws the geo model in place of the flat armor layer and
 * makes every bone follow the wearer's body part.
 */
final class Armor3DGeoItems {

    private Armor3DGeoItems() {
    }

    static EndgameArmorItem endgame(String model, ArmorItem.Type type, Item.Properties properties, String texture, int armor, float toughness,
            float knockback, double maxHealth, boolean enderMask) {
        return new Endgame(model, type, properties, texture, armor, toughness, knockback, maxHealth, enderMask);
    }

    static UBEndgameItems.Armor ub(String model, Holder<ArmorMaterial> material, ArmorItem.Type type, Item.Properties properties) {
        return new UltimateBosses(model, material, type, properties);
    }

    private static void renderer(String model, Consumer<GeoRenderProvider> consumer) {
        if (FMLEnvironment.dist.isClient()) {
            consumer.accept(nadiendev.umc.mutants.armor3d.client.Armor3DGeoRender.provider(model));
        }
    }

    private static final class Endgame extends EndgameArmorItem implements GeoItem {

        private final String model;
        private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

        Endgame(String model, Type type, Properties properties, String texture, int armor, float toughness, float knockback,
                double maxHealth, boolean enderMask) {
            super(type, properties, texture, armor, toughness, knockback, maxHealth, enderMask);
            this.model = model;
        }

        @Override
        public void createGeoRenderer(Consumer<GeoRenderProvider> consumer) {
            renderer(this.model, consumer);
        }

        @Override
        public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        }

        @Override
        public AnimatableInstanceCache getAnimatableInstanceCache() {
            return this.cache;
        }
    }

    private static final class UltimateBosses extends UBEndgameItems.Armor implements GeoItem {

        private final String model;
        private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

        UltimateBosses(String model, Holder<ArmorMaterial> material, Type type, Properties properties) {
            super(material, type, properties);
            this.model = model;
        }

        @Override
        public void createGeoRenderer(Consumer<GeoRenderProvider> consumer) {
            renderer(this.model, consumer);
        }

        @Override
        public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        }

        @Override
        public AnimatableInstanceCache getAnimatableInstanceCache() {
            return this.cache;
        }
    }
}
