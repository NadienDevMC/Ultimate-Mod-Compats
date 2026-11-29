package nadiendev.umc.mutants.bosses.client;

import nadiendev.umc.mutants.bosses.BossRegistry;
import nadiendev.umc.mutants.bosses.MutantBosses;
import nadiendev.umc.mutants.bosses.twilight.client.TwilightBossesClient;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent;

/** Client registration of the mutant bosses (models and renderers). Only loaded on the client. */
public final class MutantBossesClient {

    public static final ModelLayerLocation END_HYDRA = layer("mutant_ender_dragon");

    private MutantBossesClient() {
    }

    public static void init(IEventBus modBus, boolean twilightForest) {
        modBus.addListener(MutantBossesClient::layers);
        modBus.addListener(MutantBossesClient::renderers);
        modBus.addListener(MutantBossesClient::reloadListeners);
        if (twilightForest) {
            TwilightBossesClient.init(modBus);
        }
    }

    public static ModelLayerLocation layer(String name) {
        return new ModelLayerLocation(MutantBosses.id(name), "main");
    }

    private static void layers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(END_HYDRA, EndHydraModel::createLayer);
    }

    private static void reloadListeners(RegisterClientReloadListenersEvent event) {
        event.registerReloadListener(MutantWitherRenderer.MODEL);
        event.registerReloadListener(MjolnirItemRenderer.MESH);
    }

    private static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        // The Wither Storm mesh (CC-BY-4.0, bppark) with its own animated mesh renderer.
        event.registerEntityRenderer(BossRegistry.MUTANT_WITHER.get(), MutantWitherRenderer::new);
        event.registerEntityRenderer(BossRegistry.MUTANT_ENDER_DRAGON.get(), context -> new MutantBossRenderer<>(context,
                new EndHydraModel(context.bakeLayer(END_HYDRA)), "mutant_ender_dragon", 2.0F, 3.0F, true));
    }
}
