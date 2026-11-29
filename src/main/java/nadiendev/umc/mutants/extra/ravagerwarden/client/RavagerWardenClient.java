package nadiendev.umc.mutants.extra.ravagerwarden.client;

import nadiendev.umc.mutants.extra.ravagerwarden.RavagerWardenRegistry;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent;

/** Client registration of the Mutant Ravager and the Mutant Warden: their mesh loaders and renderers. */
public final class RavagerWardenClient {

    private RavagerWardenClient() {
    }

    public static void init(IEventBus modBus) {
        modBus.addListener(RavagerWardenClient::reloadListeners);
        modBus.addListener(RavagerWardenClient::renderers);
    }

    private static void reloadListeners(RegisterClientReloadListenersEvent event) {
        event.registerReloadListener(MutantRavagerRenderer.MODEL);
        event.registerReloadListener(MutantWardenRenderer.MODEL);
    }

    private static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(RavagerWardenRegistry.MUTANT_RAVAGER.get(), MutantRavagerRenderer::new);
        event.registerEntityRenderer(RavagerWardenRegistry.MUTANT_WARDEN.get(), MutantWardenRenderer::new);
    }
}
