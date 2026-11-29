package nadiendev.umc.mutants.creatures.client;

import nadiendev.umc.UltimateModCompats;
import nadiendev.umc.mutants.creatures.MutantCreatureTypes;
import nadiendev.umc.mutants.creatures.client.model.MutantAxolotlModel;
import nadiendev.umc.mutants.creatures.client.model.MutantBlazeModel;
import nadiendev.umc.mutants.creatures.client.model.MutantHoglinModel;
import nadiendev.umc.mutants.creatures.client.model.MutantIronGolemModel;
import nadiendev.umc.mutants.creatures.client.model.MutantShulkerModel;
import nadiendev.umc.mutants.creatures.client.model.MutantWolfModel;
import nadiendev.umc.mutants.creatures.client.renderer.MutantCreatureRenderer;
import nadiendev.umc.mutants.creatures.client.renderer.MutantWitherSkeletonRenderer;
import nadiendev.umc.mutants.creatures.client.renderer.MutantZombieVariantRenderer;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** The models and renderers of the mutant creatures, registered on the client only. */
public final class MutantCreaturesClient {

    public static final ModelLayerLocation BLAZE = layer("mutant_blaze");
    public static final ModelLayerLocation SHULKER = layer("mutant_shulker");
    public static final ModelLayerLocation HOGLIN = layer("mutant_hoglin");
    public static final ModelLayerLocation IRON_GOLEM = layer("mutant_iron_golem");
    public static final ModelLayerLocation WOLF = layer("mutant_wolf");
    public static final ModelLayerLocation AXOLOTL = layer("mutant_axolotl");

    private MutantCreaturesClient() {
    }

    public static void init(IEventBus modBus) {
        modBus.addListener(MutantCreaturesClient::onLayers);
        modBus.addListener(MutantCreaturesClient::onRenderers);
    }

    private static void onLayers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(BLAZE, MutantBlazeModel::createBodyLayer);
        event.registerLayerDefinition(SHULKER, MutantShulkerModel::createBodyLayer);
        event.registerLayerDefinition(HOGLIN, MutantHoglinModel::createBodyLayer);
        event.registerLayerDefinition(IRON_GOLEM, MutantIronGolemModel::createBodyLayer);
        event.registerLayerDefinition(WOLF, MutantWolfModel::createBodyLayer);
        event.registerLayerDefinition(AXOLOTL, MutantAxolotlModel::createBodyLayer);
    }

    private static void onRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(MutantCreatureTypes.MUTANT_WITHER_SKELETON.get(), MutantWitherSkeletonRenderer::new);
        event.registerEntityRenderer(MutantCreatureTypes.MUTANT_WITHER_SKELETON_PART.get(), MutantWitherSkeletonRenderer.Part::new);
        event.registerEntityRenderer(MutantCreatureTypes.MUTANT_BLAZE.get(), context -> new MutantCreatureRenderer<>(context,
                new MutantBlazeModel(context.bakeLayer(BLAZE)), texture("mutant_blaze"), 1.3F, 0.9F).fullBright());
        event.registerEntityRenderer(MutantCreatureTypes.MUTANT_SHULKER.get(), context -> new MutantCreatureRenderer<>(context,
                new MutantShulkerModel(context.bakeLayer(SHULKER)), texture("mutant_shulker"), 1.2F, 1.0F));
        event.registerEntityRenderer(MutantCreatureTypes.MUTANT_HUSK.get(), context -> new MutantZombieVariantRenderer(context, texture("mutant_husk")));
        event.registerEntityRenderer(MutantCreatureTypes.MUTANT_HOGLIN.get(), context -> new MutantCreatureRenderer<>(context,
                new MutantHoglinModel(context.bakeLayer(HOGLIN)), texture("mutant_hoglin"), 1.0F, 1.2F));
        event.registerEntityRenderer(MutantCreatureTypes.MUTANT_FROZEN_ZOMBIE.get(), context -> new MutantZombieVariantRenderer(context, texture("mutant_frozen_zombie")));
        event.registerEntityRenderer(MutantCreatureTypes.MUTANT_JUNGLE_ZOMBIE.get(), context -> new MutantZombieVariantRenderer(context, texture("mutant_jungle_zombie")));
        event.registerEntityRenderer(MutantCreatureTypes.MUTANT_IRON_GOLEM.get(), context -> new MutantCreatureRenderer<>(context,
                new MutantIronGolemModel(context.bakeLayer(IRON_GOLEM)), texture("mutant_iron_golem"), 1.3F, 1.3F));
        event.registerEntityRenderer(MutantCreatureTypes.MUTANT_WOLF.get(), context -> new MutantCreatureRenderer<>(context,
                new MutantWolfModel(context.bakeLayer(WOLF)), texture("mutant_wolf"), 1.05F, 0.9F));
        event.registerEntityRenderer(MutantCreatureTypes.MUTANT_AXOLOTL.get(), context -> new MutantCreatureRenderer<>(context,
                new MutantAxolotlModel(context.bakeLayer(AXOLOTL)), texture("mutant_axolotl"), 1.4F, 0.9F));
        event.registerEntityRenderer(MutantCreatureTypes.ICE_CHUNK.get(), context -> new ThrownItemRenderer<>(context, 1.5F, false));
        event.registerEntityRenderer(MutantCreatureTypes.FORMULA_Y.get(), ThrownItemRenderer::new);
    }

    private static ModelLayerLocation layer(String name) {
        return new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath(UltimateModCompats.MODID, name), "main");
    }

    private static ResourceLocation texture(String name) {
        return ResourceLocation.fromNamespaceAndPath(UltimateModCompats.MODID, "textures/entity/" + name + ".png");
    }
}
