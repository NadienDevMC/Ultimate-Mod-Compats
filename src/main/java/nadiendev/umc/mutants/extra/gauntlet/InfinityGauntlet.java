package nadiendev.umc.mutants.extra.gauntlet;

import nadiendev.umc.mutants.MutantsRegistry;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.level.block.DispenserBlock;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.common.NeoForge;

/**
 * The Infinity Gauntlet (exact mesh of "Infinity Gauntlet (Textured) (No Rig)" by CAPTAAINR, CC-BY-4.0, with a snap
 * animation made in Blockbench) and the six Infinity Stones ("LEGO &lt;X&gt; Stone" by hotstar, CC-BY-4.0), dropped by
 * mutants. Part of the mutants (Mutant Monsters).
 */
public final class InfinityGauntlet {

    private InfinityGauntlet() {
    }

    public static void init(IEventBus modBus) {
        GauntletItems.load();
        GauntletItems.RECIPE_SERIALIZERS.register(modBus);
        MutantsRegistry.addTabEntries(GauntletItems::tabEntries);
        modBus.addListener(GauntletNetwork::register);
        modBus.addListener(InfinityGauntlet::commonSetup);
        SnapManager.register(NeoForge.EVENT_BUS);
        GauntletStoneDrops.register(NeoForge.EVENT_BUS);
        GauntletProtection.register(NeoForge.EVENT_BUS);
        if (FMLEnvironment.dist.isClient()) {
            nadiendev.umc.mutants.extra.gauntlet.client.GauntletClient.init(modBus);
        }
    }

    /** Dispensers put the gauntlet on like a chestplate. */
    private static void commonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> DispenserBlock.registerBehavior(GauntletItems.INFINITY_GAUNTLET.get(), ArmorItem.DISPENSE_ITEM_BEHAVIOR));
    }
}
