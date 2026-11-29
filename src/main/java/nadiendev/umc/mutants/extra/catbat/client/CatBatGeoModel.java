package nadiendev.umc.mutants.extra.catbat.client;

import nadiendev.umc.UltimateModCompats;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import software.bernie.geckolib.animatable.GeoAnimatable;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.constant.DataTickets;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.model.data.EntityModelData;

/**
 * GeckoLib model of a converted Blockbench mutant: {@code geo/entity/<name>.geo.json},
 * {@code animations/entity/<name>.animation.json} and {@code textures/entity/geo/<name>.png}. The head bone also
 * follows where the mob looks, on top of its animation.
 */
public class CatBatGeoModel<T extends GeoAnimatable> extends GeoModel<T> {

    private final ResourceLocation model;
    private final ResourceLocation animation;
    private final ResourceLocation texture;
    private final String headBone;

    public CatBatGeoModel(String name, String headBone) {
        this.model = ResourceLocation.fromNamespaceAndPath(UltimateModCompats.MODID, "geo/entity/" + name + ".geo.json");
        this.animation = ResourceLocation.fromNamespaceAndPath(UltimateModCompats.MODID, "animations/entity/" + name + ".animation.json");
        this.texture = ResourceLocation.fromNamespaceAndPath(UltimateModCompats.MODID, "textures/entity/geo/" + name + ".png");
        this.headBone = headBone;
    }

    @Override
    public ResourceLocation getModelResource(T animatable) {
        return this.model;
    }

    @Override
    public ResourceLocation getTextureResource(T animatable) {
        return this.texture;
    }

    @Override
    public ResourceLocation getAnimationResource(T animatable) {
        return this.animation;
    }

    @Override
    public void setCustomAnimations(T animatable, long instanceId, AnimationState<T> animationState) {
        super.setCustomAnimations(animatable, instanceId, animationState);
        GeoBone head = this.getAnimationProcessor().getBone(this.headBone);
        EntityModelData data = animationState.getData(DataTickets.ENTITY_MODEL_DATA);
        if (head != null && data != null) {
            head.setRotX(head.getRotX() + Mth.clamp(data.headPitch(), -40.0F, 40.0F) * Mth.DEG_TO_RAD);
            head.setRotY(head.getRotY() + Mth.clamp(data.netHeadYaw(), -60.0F, 60.0F) * Mth.DEG_TO_RAD);
        }
    }
}
