package nadiendev.umc.mutants.extra.catbat.client;

import nadiendev.umc.mutants.extra.catbat.CatBatTypes;
import nadiendev.umc.mutants.extra.catbat.entity.MutantBat;
import nadiendev.umc.mutants.extra.catbat.entity.MutantCat;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

/** GeckoLib renderers of the Mutant Cat and the Mutant Bat, from the converted Blockbench models. */
public final class CatBatClient {

    /** The cat model is the size of a small cat; the mutant is drawn twice as big. */
    private static final float CAT_SCALE = 2.0F;
    private static final float BAT_SCALE = 1.05F;

    private CatBatClient() {
    }

    public static void init(IEventBus modBus) {
        modBus.addListener(CatBatClient::onRenderers);
    }

    private static void onRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(CatBatTypes.MUTANT_CAT.get(), context -> {
            GeoEntityRenderer<MutantCat> renderer = new GeoEntityRenderer<>(context, new CatBatGeoModel<MutantCat>("mutant_cat", "head")) {
                {
                    this.shadowRadius = 0.9F;
                }
            };
            return renderer.withScale(CAT_SCALE);
        });
        event.registerEntityRenderer(CatBatTypes.MUTANT_BAT.get(), context -> {
            GeoEntityRenderer<MutantBat> renderer = new GeoEntityRenderer<>(context, new CatBatGeoModel<MutantBat>("mutant_bat", "skull")) {
                {
                    this.shadowRadius = 0.7F;
                }
            };
            return renderer.withScale(BAT_SCALE);
        });
    }
}
