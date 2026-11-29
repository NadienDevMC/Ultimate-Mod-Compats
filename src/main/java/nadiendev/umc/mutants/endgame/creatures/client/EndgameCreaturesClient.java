package nadiendev.umc.mutants.endgame.creatures.client;

import nadiendev.umc.mutants.endgame.creatures.EndgameCreatureItems;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;

/** Client side of the endgame items: the draw animation of the Marrow Longbow (same properties as the vanilla bow). */
public final class EndgameCreaturesClient {

    private EndgameCreaturesClient() {
    }

    public static void init(IEventBus modBus) {
        modBus.addListener(EndgameCreaturesClient::onClientSetup);
    }

    private static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            Item bow = EndgameCreatureItems.MARROW_LONGBOW.get();
            ItemProperties.register(bow, ResourceLocation.withDefaultNamespace("pull"), (stack, level, entity, seed) ->
                    entity == null || entity.getUseItem() != stack ? 0.0F
                            : (stack.getUseDuration(entity) - entity.getUseItemRemainingTicks()) / 20.0F);
            ItemProperties.register(bow, ResourceLocation.withDefaultNamespace("pulling"), (stack, level, entity, seed) ->
                    entity != null && entity.isUsingItem() && entity.getUseItem() == stack ? 1.0F : 0.0F);
        });
    }
}
