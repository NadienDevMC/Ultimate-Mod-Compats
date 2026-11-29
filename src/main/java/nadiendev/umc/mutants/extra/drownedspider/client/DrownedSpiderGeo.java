package nadiendev.umc.mutants.extra.drownedspider.client;

import nadiendev.umc.UltimateModCompats;
import nadiendev.umc.mutants.extra.drownedspider.DrownedSpiderTypes;
import nadiendev.umc.mutants.extra.drownedspider.entity.MutantDrowned;
import nadiendev.umc.mutants.extra.drownedspider.entity.MutantSpider;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import software.bernie.geckolib.animatable.GeoAnimatable;
import software.bernie.geckolib.animatable.GeoReplacedEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.animation.PlayState;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.constant.DataTickets;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.model.data.EntityModelData;
import software.bernie.geckolib.renderer.GeoReplacedEntityRenderer;
import software.bernie.geckolib.util.GeckoLibUtil;

/**
 * GeckoLib rendering of the Mutant Drowned and the Mutant Spider. The entities themselves know nothing of GeckoLib (it
 * is optional): each one is drawn by a {@link GeoReplacedEntityRenderer} with a stand-in animatable, and the animation
 * controllers read the synced action of the entity being drawn. Only loaded when GeckoLib is installed.
 *
 * <p>Assets: {@code geo/entity/<id>.geo.json}, {@code animations/entity/<id>.animation.json} and
 * {@code textures/entity/geo/<id>.png}, made by {@code tools/modelos/bbmodel_to_geckolib_drowned_spider.js}.
 */
final class DrownedSpiderGeo {

    private DrownedSpiderGeo() {
    }

    static void register(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(DrownedSpiderTypes.MUTANT_DROWNED.get(),
                context -> new Renderer<MutantDrowned, DrownedAnimatable>(context, new DrownedModel(), new DrownedAnimatable(), 1.0F));
        event.registerEntityRenderer(DrownedSpiderTypes.MUTANT_SPIDER.get(),
                context -> new Renderer<MutantSpider, SpiderAnimatable>(context, new SpiderModel(), new SpiderAnimatable(), 1.6F));
    }

    private static final class Renderer<E extends Entity, T extends GeoAnimatable> extends GeoReplacedEntityRenderer<E, T> {

        Renderer(EntityRendererProvider.Context context, GeoModel<T> model, T animatable, float shadow) {
            super(context, model, animatable);
            this.shadowRadius = shadow;
        }
    }

    // -- Shared --------------------------------------------------------------------------------------------------------

    private abstract static class MutantModel<T extends GeoAnimatable> extends GeoModel<T> {

        private final ResourceLocation model;
        private final ResourceLocation animation;
        private final ResourceLocation texture;

        MutantModel(String id) {
            this.model = ResourceLocation.fromNamespaceAndPath(UltimateModCompats.MODID, "geo/entity/" + id + ".geo.json");
            this.animation = ResourceLocation.fromNamespaceAndPath(UltimateModCompats.MODID, "animations/entity/" + id + ".animation.json");
            this.texture = ResourceLocation.fromNamespaceAndPath(UltimateModCompats.MODID, "textures/entity/geo/" + id + ".png");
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

        /** Turns the head bone after the look of the entity, on top of the animation. */
        void look(AnimationState<T> state, float maxYaw, float scale) {
            GeoBone head = this.getAnimationProcessor().getBone("head");
            EntityModelData data = state.getData(DataTickets.ENTITY_MODEL_DATA);
            if (head != null && data != null) {
                head.setRotX(head.getRotX() + data.headPitch() * scale * Mth.DEG_TO_RAD);
                head.setRotY(head.getRotY() + Mth.clamp(data.netHeadYaw(), -maxYaw, maxYaw) * scale * Mth.DEG_TO_RAD);
            }
        }
    }

    /** A stand-in animatable for one entity type; GeckoLib keeps one animation state per entity id. */
    private abstract static class MutantAnimatable implements GeoReplacedEntity {

        private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

        @Override
        public AnimatableInstanceCache getAnimatableInstanceCache() {
            return this.cache;
        }

        /** Stops the controller and makes sure the next animation starts from its beginning. */
        static <A extends GeoAnimatable> PlayState stop(AnimationState<A> state) {
            state.getController().forceAnimationReset();
            return PlayState.STOP;
        }
    }

    // -- Mutant Drowned ------------------------------------------------------------------------------------------------

    private static final class DrownedAnimatable extends MutantAnimatable {

        // The animations keep the names they have in the Blockbench model.
        private static final RawAnimation IDLE = RawAnimation.begin().thenLoop("animation.Enderman_mutant.general");
        private static final RawAnimation WALK = RawAnimation.begin().thenLoop("animation.Zombie_mutant.walk");
        private static final RawAnimation SMASH = RawAnimation.begin().thenPlay("animation.Zombie_mutant.smash");
        private static final RawAnimation ROAR = RawAnimation.begin().thenPlay("animation.Zombie_mutant.roar");

        @Override
        public EntityType<?> getReplacingEntityType() {
            return DrownedSpiderTypes.MUTANT_DROWNED.get();
        }

        @Override
        public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
            controllers.add(new AnimationController<>(this, "movement", 5, state -> {
                if (!(state.getData(DataTickets.ENTITY) instanceof MutantDrowned drowned)) {
                    return PlayState.STOP;
                }
                if (state.isMoving()) {
                    state.setControllerSpeed(drowned.isInWater() ? 0.7F : 1.0F);
                    return state.setAndContinue(WALK);
                }
                state.setControllerSpeed(1.0F);
                return state.setAndContinue(IDLE);
            }));
            controllers.add(new AnimationController<>(this, "special", 3, state -> {
                if (!(state.getData(DataTickets.ENTITY) instanceof MutantDrowned drowned)) {
                    return PlayState.STOP;
                }
                return switch (drowned.getAction()) {
                    case MutantDrowned.SMASH -> {
                        state.setControllerSpeed(1.0F);
                        yield state.setAndContinue(SMASH);
                    }
                    case MutantDrowned.ROAR -> {
                        state.setControllerSpeed((float) MutantDrowned.ROAR_SPEED);
                        yield state.setAndContinue(ROAR);
                    }
                    default -> stop(state);
                };
            }));
        }
    }

    private static final class DrownedModel extends MutantModel<DrownedAnimatable> {

        DrownedModel() {
            super("mutant_drowned");
        }

        @Override
        public void setCustomAnimations(DrownedAnimatable animatable, long instanceId, AnimationState<DrownedAnimatable> state) {
            if (!(state.getData(DataTickets.ENTITY) instanceof MutantDrowned drowned)) {
                return;
            }
            GeoBone trident = this.getAnimationProcessor().getBone("tridentR");
            if (trident != null) {
                trident.setHidden(drowned.isTridentOut());
            }
            GeoBone arm = this.getAnimationProcessor().getBone("Arm");
            if (arm != null) {
                float partial = state.getPartialTick();
                // Melee blows swing the trident arm; the throw raises it over the head and brings it down.
                float swing = drowned.getAttackAnim(partial);
                float raise = Mth.sin(swing * Mth.PI) * 1.4F;
                if (drowned.getAction() == MutantDrowned.THROW) {
                    float progress = Math.min(1.0F, (drowned.getActionTick() + partial) / MutantDrowned.THROW_TICKS);
                    raise = Math.max(raise, Mth.sin(progress * Mth.PI) * 2.4F);
                }
                arm.setRotX(arm.getRotX() - raise);
            }
            if (!drowned.isActing()) {
                this.look(state, 45.0F, 0.8F);
            }
        }
    }

    // -- Mutant Spider -------------------------------------------------------------------------------------------------

    private static final class SpiderAnimatable extends MutantAnimatable {

        private static final RawAnimation IDLE = RawAnimation.begin().thenLoop("animation.mutant_spider.idle");
        private static final RawAnimation WALK = RawAnimation.begin().thenLoop("animation.mutant_spider.walk");
        private static final RawAnimation ATTACK = RawAnimation.begin().thenPlay("animation.mutant_spider.attack");
        private static final RawAnimation LEAP = RawAnimation.begin().thenPlay("animation.mutant_spider.leap");
        private static final RawAnimation WEB = RawAnimation.begin().thenPlay("animation.mutant_spider.web");

        @Override
        public EntityType<?> getReplacingEntityType() {
            return DrownedSpiderTypes.MUTANT_SPIDER.get();
        }

        @Override
        public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
            controllers.add(new AnimationController<>(this, "movement", 4, state -> {
                if (!(state.getData(DataTickets.ENTITY) instanceof MutantSpider spider)) {
                    return PlayState.STOP;
                }
                if (state.isMoving() || spider.isClimbing()) {
                    state.setControllerSpeed(Mth.clamp(state.getLimbSwingAmount() * 2.5F, 0.7F, 1.8F));
                    return state.setAndContinue(WALK);
                }
                state.setControllerSpeed(1.0F);
                return state.setAndContinue(IDLE);
            }));
            controllers.add(new AnimationController<>(this, "special", 2, state -> {
                if (!(state.getData(DataTickets.ENTITY) instanceof MutantSpider spider)) {
                    return PlayState.STOP;
                }
                switch (spider.getAction()) {
                    case MutantSpider.LEAP:
                        return state.setAndContinue(LEAP);
                    case MutantSpider.WEB:
                        return state.setAndContinue(WEB);
                    default:
                        break;
                }
                int bite = spider.getBiteTicks();
                if (bite > 0) {
                    if (bite == MutantSpider.BITE_TICKS) {
                        // A new bite: start the animation over.
                        state.getController().forceAnimationReset();
                    }
                    return state.setAndContinue(ATTACK);
                }
                return stop(state);
            }));
        }
    }

    private static final class SpiderModel extends MutantModel<SpiderAnimatable> {

        SpiderModel() {
            super("mutant_spider");
        }

        @Override
        public void setCustomAnimations(SpiderAnimatable animatable, long instanceId, AnimationState<SpiderAnimatable> state) {
            if (state.getData(DataTickets.ENTITY) instanceof MutantSpider spider && !spider.isActing()) {
                this.look(state, 30.0F, 0.6F);
            }
        }
    }
}
