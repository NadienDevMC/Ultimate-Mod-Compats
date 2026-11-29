package nadiendev.umc.mutants.ultimatebosses.client;

import java.util.EnumMap;
import java.util.Map;
import java.util.Locale;
import nadiendev.umc.UltimateModCompats;
import nadiendev.umc.mutants.ultimatebosses.MutantUBProfile;
import nadiendev.umc.mutants.ultimatebosses.MutantUltimateBosses;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** Client registration of the mutant Ultimate Bosses: one model layer per body shape and one renderer per boss. */
public final class MutantUBClient {

    private static final Map<MutantUBProfile.Body, ModelLayerLocation> LAYERS = new EnumMap<>(MutantUBProfile.Body.class);

    static {
        for (MutantUBProfile.Body body : MutantUBProfile.Body.values()) {
            LAYERS.put(body, new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath(UltimateModCompats.MODID,
                    "mutant_ub_" + body.name().toLowerCase(Locale.ROOT)), "main"));
        }
    }

    private MutantUBClient() {
    }

    public static void init(IEventBus modBus) {
        modBus.addListener(MutantUBClient::onLayers);
        modBus.addListener(MutantUBClient::onRenderers);
        modBus.addListener(MutantUBClient::onClientExtensions);
    }

    /** The Thunder Deal Mace is drawn as the Mjölnir (exact Blockbench mesh). */
    private static void onClientExtensions(net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent event) {
        event.registerItem(nadiendev.umc.mutants.bosses.client.MjolnirItemRenderer.EXTENSION,
                nadiendev.umc.mutants.ultimatebosses.endgame.UBEndgame.get(nadiendev.umc.mutants.ultimatebosses.endgame.UBEndgameSpec.PIKACHU_EMPRESARIO));
    }

    static ModelLayerLocation layer(MutantUBProfile.Body body) {
        return LAYERS.get(body);
    }

    private static void onLayers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        LAYERS.forEach((body, layer) -> event.registerLayerDefinition(layer, () -> MutantUBModel.createLayer(body)));
    }

    private static void onRenderers(EntityRenderersEvent.RegisterRenderers event) {
        MutantUltimateBosses.ENTITIES.forEach((profile, type) ->
                event.registerEntityRenderer(type.get(), context -> new MutantUBRenderer(context, profile)));
    }
}
