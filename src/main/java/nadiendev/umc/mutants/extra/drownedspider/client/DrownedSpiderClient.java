package nadiendev.umc.mutants.extra.drownedspider.client;

import com.mojang.blaze3d.vertex.PoseStack;
import nadiendev.umc.mutants.extra.drownedspider.DrownedSpiderTypes;
import nadiendev.umc.mutants.extra.drownedspider.entity.MutantDrowned;
import nadiendev.umc.mutants.extra.drownedspider.entity.MutantSpider;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.SpiderModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.client.renderer.entity.ThrownTridentRenderer;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/**
 * Renderers of the Mutant Drowned, the Mutant Spider and their projectiles. The mutants use their Blockbench models
 * through GeckoLib; GeckoLib is optional for this mod, so without it they fall back to a scaled-up vanilla drowned and
 * spider (no GeckoLib class is touched in that case).
 */
public final class DrownedSpiderClient {

    private DrownedSpiderClient() {
    }

    public static void init(IEventBus modBus) {
        modBus.addListener(DrownedSpiderClient::onRenderers);
    }

    private static void onRenderers(EntityRenderersEvent.RegisterRenderers event) {
        if (ModList.get().isLoaded("geckolib")) {
            DrownedSpiderGeo.register(event);
        } else {
            event.registerEntityRenderer(DrownedSpiderTypes.MUTANT_DROWNED.get(), FallbackDrowned::new);
            event.registerEntityRenderer(DrownedSpiderTypes.MUTANT_SPIDER.get(), FallbackSpider::new);
        }
        event.registerEntityRenderer(DrownedSpiderTypes.MUTANT_TRIDENT.get(), ThrownTridentRenderer::new);
        event.registerEntityRenderer(DrownedSpiderTypes.WEB_SHOT.get(), context -> new ThrownItemRenderer<>(context, 1.4F, false));
    }

    /** Without GeckoLib: the vanilla drowned, one and a half times bigger. */
    private static final class FallbackDrowned extends HumanoidMobRenderer<MutantDrowned, HumanoidModel<MutantDrowned>> {

        private static final ResourceLocation TEXTURE = ResourceLocation.withDefaultNamespace("textures/entity/zombie/drowned.png");

        FallbackDrowned(EntityRendererProvider.Context context) {
            super(context, new HumanoidModel<>(context.bakeLayer(ModelLayers.DROWNED)), 0.9F);
        }

        @Override
        protected void scale(MutantDrowned entity, PoseStack pose, float partialTick) {
            pose.scale(1.4F, 1.4F, 1.4F);
        }

        @Override
        public ResourceLocation getTextureLocation(MutantDrowned entity) {
            return TEXTURE;
        }
    }

    /** Without GeckoLib: the vanilla spider, almost twice as big. */
    private static final class FallbackSpider extends MobRenderer<MutantSpider, SpiderModel<MutantSpider>> {

        private static final ResourceLocation TEXTURE = ResourceLocation.withDefaultNamespace("textures/entity/spider/spider.png");

        FallbackSpider(EntityRendererProvider.Context context) {
            super(context, new SpiderModel<>(context.bakeLayer(ModelLayers.SPIDER)), 1.4F);
        }

        @Override
        protected void scale(MutantSpider entity, PoseStack pose, float partialTick) {
            pose.scale(1.8F, 1.8F, 1.8F);
        }

        @Override
        public ResourceLocation getTextureLocation(MutantSpider entity) {
            return TEXTURE;
        }
    }
}
