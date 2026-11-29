package nadiendev.umc.mutants.bosses.twilight.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import nadiendev.umc.mutants.bosses.client.MutantBossRenderer;
import nadiendev.umc.mutants.bosses.client.MutantBossesClient;
import nadiendev.umc.mutants.bosses.twilight.TwilightBosses;
import nadiendev.umc.mutants.bosses.twilight.entity.GlacialClone;
import nadiendev.umc.mutants.bosses.twilight.entity.ThrownMjolnir;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.entity.NoopRenderer;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.ItemDisplayContext;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** Client registration of the Twilight Forest mutant bosses (models and renderers). */
public final class TwilightBossesClient {

    public static final ModelLayerLocation NAGA_HEAD = MutantBossesClient.layer("mutant_naga");
    public static final ModelLayerLocation NAGA_RING = new ModelLayerLocation(nadiendev.umc.mutants.bosses.MutantBosses.id("mutant_naga"), "ring");
    public static final ModelLayerLocation LICH = MutantBossesClient.layer("mutant_lich");
    public static final ModelLayerLocation MINOSHROOM = MutantBossesClient.layer("mutant_minoshroom");
    public static final ModelLayerLocation HYDRA = MutantBossesClient.layer("mutant_hydra");
    public static final ModelLayerLocation UR_GHAST = MutantBossesClient.layer("mutant_ur_ghast");
    public static final ModelLayerLocation SNOW_QUEEN = MutantBossesClient.layer("mutant_snow_queen");
    public static final ModelLayerLocation THOR = MutantBossesClient.layer("mutant_thor");

    private TwilightBossesClient() {
    }

    public static void init(IEventBus modBus) {
        modBus.addListener(TwilightBossesClient::layers);
        modBus.addListener(TwilightBossesClient::renderers);
        modBus.addListener(TwilightBossesClient::clientExtensions);
    }

    /** Mutant Mjölnir is drawn with the exact Blockbench mesh. */
    private static void clientExtensions(net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent event) {
        event.registerItem(nadiendev.umc.mutants.bosses.client.MjolnirItemRenderer.EXTENSION, TwilightBosses.MUTANT_MJOLNIR.get());
    }

    private static void layers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(NAGA_HEAD, NagaModels::createHead);
        event.registerLayerDefinition(NAGA_RING, NagaModels::createRing);
        event.registerLayerDefinition(LICH, ArchnecromancerModel::createLayer);
        event.registerLayerDefinition(MINOSHROOM, AbyssalMinotaurModel::createLayer);
        event.registerLayerDefinition(HYDRA, PrimordialHydraModel::createLayer);
        event.registerLayerDefinition(UR_GHAST, CrimsonLeviathanModel::createLayer);
        event.registerLayerDefinition(SNOW_QUEEN, GlacialEmpressModel::createLayer);
        event.registerLayerDefinition(THOR, StormLordModel::createLayer);
    }

    private static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(TwilightBosses.MUTANT_NAGA.get(), NagaRenderer::new);
        event.registerEntityRenderer(TwilightBosses.MUTANT_LICH.get(), context -> new MutantBossRenderer<>(context,
                new ArchnecromancerModel(context.bakeLayer(LICH)), "mutant_lich", 2.0F, 1.0F, true));
        event.registerEntityRenderer(TwilightBosses.MUTANT_MINOSHROOM.get(), context -> new MutantBossRenderer<>(context,
                new AbyssalMinotaurModel(context.bakeLayer(MINOSHROOM)), "mutant_minoshroom", 2.0F, 1.5F, true));
        event.registerEntityRenderer(TwilightBosses.MUTANT_HYDRA.get(), context -> new MutantBossRenderer<>(context,
                new PrimordialHydraModel(context.bakeLayer(HYDRA)), "mutant_hydra", 2.0F, 3.5F, true));
        event.registerEntityRenderer(TwilightBosses.MUTANT_UR_GHAST.get(), context -> new MutantBossRenderer<>(context,
                new CrimsonLeviathanModel(context.bakeLayer(UR_GHAST)), "mutant_ur_ghast", 4.0F, 3.0F, true));
        event.registerEntityRenderer(TwilightBosses.MUTANT_SNOW_QUEEN.get(), context -> new MutantBossRenderer<>(context,
                new GlacialEmpressModel<>(context.bakeLayer(SNOW_QUEEN)), "mutant_snow_queen", 2.0F, 1.0F, true));
        event.registerEntityRenderer(TwilightBosses.GLACIAL_CLONE.get(), context -> new CloneRenderer(context));
        event.registerEntityRenderer(TwilightBosses.MUTANT_THOR.get(), context -> new MutantBossRenderer<>(context,
                new StormLordModel(context.bakeLayer(THOR)), "mutant_thor", 2.0F, 1.5F, true));
        event.registerEntityRenderer(TwilightBosses.NECRO_ORB.get(), NoopRenderer::new);
        event.registerEntityRenderer(TwilightBosses.CARMINITE_GRENADE.get(), context -> new ThrownItemRenderer<>(context, 1.2F, true));
        event.registerEntityRenderer(TwilightBosses.THROWN_MJOLNIR.get(), MjolnirRenderer::new);
    }

    /** The ice clones: the Glacial Empress model, see-through. */
    private static class CloneRenderer extends MutantBossRenderer<GlacialClone, GlacialEmpressModel<GlacialClone>> {
        CloneRenderer(EntityRendererProvider.Context context) {
            super(context, new GlacialEmpressModel<>(context.bakeLayer(SNOW_QUEEN)), "glacial_clone", 1.8F, 0.6F, false);
        }

        @Override
        protected RenderType getRenderType(GlacialClone clone, boolean bodyVisible, boolean translucent, boolean glowing) {
            return RenderType.entityTranslucent(this.getTextureLocation(clone));
        }
    }

    /**
     * A spinning Mjölnir: the item drawn untransformed (NONE), so through MjolnirItemRenderer (exact Blockbench mesh, origin at the grip of the handle), about
     * 1.4 blocks long, tumbling end over end along its flight around a point between the grip and the head.
     */
    private static class MjolnirRenderer extends EntityRenderer<ThrownMjolnir> {
        private final ItemRenderer items;

        MjolnirRenderer(EntityRendererProvider.Context context) {
            super(context);
            this.items = context.getItemRenderer();
        }

        @Override
        public void render(ThrownMjolnir hammer, float yaw, float partialTick, PoseStack poseStack, MultiBufferSource buffers, int light) {
            poseStack.pushPose();
            // Face the flight direction (the projectile never sets its own rotation), then tumble along it.
            net.minecraft.world.phys.Vec3 motion = hammer.getDeltaMovement();
            float heading = motion.horizontalDistanceSqr() > 1.0E-6
                    ? (float) (net.minecraft.util.Mth.atan2(motion.x, motion.z) * (180.0 / Math.PI)) : -yaw;
            poseStack.mulPose(Axis.YP.rotationDegrees(heading));
            poseStack.mulPose(Axis.XP.rotationDegrees((hammer.tickCount + partialTick) * 40.0F));
            poseStack.scale(0.55F, 0.55F, 0.55F);
            poseStack.translate(0.0F, -0.75F, 0.0F);
            this.items.renderStatic(hammer.getItem(), ItemDisplayContext.NONE, light, OverlayTexture.NO_OVERLAY, poseStack, buffers,
                    hammer.level(), hammer.getId());
            poseStack.popPose();
            super.render(hammer, yaw, partialTick, poseStack, buffers, light);
        }

        @Override
        public ResourceLocation getTextureLocation(ThrownMjolnir hammer) {
            return InventoryMenu.BLOCK_ATLAS;
        }
    }
}
