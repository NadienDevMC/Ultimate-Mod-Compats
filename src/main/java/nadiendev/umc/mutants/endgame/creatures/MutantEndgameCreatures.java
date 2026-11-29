package nadiendev.umc.mutants.endgame.creatures;

import nadiendev.umc.mutants.MutantsRegistry;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.common.NeoForge;

/**
 * Endgame gear of the mutant creatures: every mutant (the ten of this mod and the five of Mutant Monsters) drops one
 * special item when a player kills it, and every special item crafts one unique endgame item with a power of its own.
 * The drops of our mutants come from a loot modifier (see the datagen), those of Mutant Monsters from the drops event.
 */
public final class MutantEndgameCreatures {

    private MutantEndgameCreatures() {
    }

    public static void init(IEventBus modBus) {
        EndgameCreatureItems.load();
        MutantsRegistry.addTabEntries(EndgameCreatureItems::tabEntries);
        NeoForge.EVENT_BUS.addListener(EndgameCreatureEvents::onIncomingDamage);
        // Low priority: a vanilla totem or another mod gets the chance to save the player first.
        NeoForge.EVENT_BUS.addListener(EventPriority.LOW, EndgameCreatureEvents::onDeath);
        if (ModList.get().isLoaded("mutantmonsters")) {
            NeoForge.EVENT_BUS.addListener(EndgameCreatureEvents::onMutantMonstersDrops);
        }
        if (FMLEnvironment.dist.isClient()) {
            nadiendev.umc.mutants.endgame.creatures.client.EndgameCreaturesClient.init(modBus);
        }
    }
}
