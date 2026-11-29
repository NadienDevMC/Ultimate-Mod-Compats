package nadiendev.umc.mutants.extra.ravagerwarden;

import nadiendev.umc.mutants.MutantsRegistry;
import nadiendev.umc.mutants.creatures.mutation.Mutations;
import nadiendev.umc.mutants.extra.ravagerwarden.entity.MutantRavager;
import nadiendev.umc.mutants.extra.ravagerwarden.entity.MutantWarden;
import nadiendev.umc.mutants.replacement.MutantReplacement;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;

/**
 * Mutant Ravager and Mutant Warden: two mini-bosses with a boss bar, the meshes of "Elite Titan Cameraman"
 * (https://sketchfab.com/uTCAMERAMAN, CC-BY-4.0) drawn with UMC's own mesh renderer and animated in code.
 * <p>
 * Both replace their vanilla mob 1% of the time (raid ravagers too, see {@link RaidMutants}), can be made with Compound Z,
 * drop one special item when a player kills them, and that item crafts one unique endgame item.
 */
public final class MutantRavagerWarden {

    private MutantRavagerWarden() {
    }

    public static void init(IEventBus modBus) {
        RavagerWardenRegistry.load();
        MutantsRegistry.addTabEntries(RavagerWardenRegistry::tabEntries);
        modBus.addListener(MutantRavagerWarden::onAttributes);
        RaidMutants.init();
        NeoForge.EVENT_BUS.addListener(nadiendev.umc.mutants.extra.ravagerwarden.item.EchoResonatorItem::onPlayerTick);
        NeoForge.EVENT_BUS.addListener(nadiendev.umc.mutants.extra.ravagerwarden.item.DevastatorMaulItem::onIncomingDamage);

        ResourceLocation ravager = ResourceLocation.withDefaultNamespace("ravager");
        ResourceLocation warden = ResourceLocation.withDefaultNamespace("warden");
        ResourceLocation mutantRavager = ResourceLocation.fromNamespaceAndPath("umc", "mutant_ravager");
        ResourceLocation mutantWarden = ResourceLocation.fromNamespaceAndPath("umc", "mutant_warden");
        // Raid ravagers are spawned as an event (never rolled by MutantReplacement): RaidMutants rolls them itself.
        MutantReplacement.register(ravager, mutantRavager);
        // The Mutant Warden always digs out of the ground when it spawns (see MutantWarden#finalizeSpawn).
        MutantReplacement.register(warden, mutantWarden);
        Mutations.rule(ravager, mob -> true, Mutations.Kind.HOSTILE, mutantRavager);
        Mutations.rule(warden, mob -> true, Mutations.Kind.HOSTILE, mutantWarden);

        if (FMLEnvironment.dist.isClient()) {
            nadiendev.umc.mutants.extra.ravagerwarden.client.RavagerWardenClient.init(modBus);
        }
    }

    private static void onAttributes(EntityAttributeCreationEvent event) {
        event.put(RavagerWardenRegistry.MUTANT_RAVAGER.get(), MutantRavager.createMutantAttributes().build());
        event.put(RavagerWardenRegistry.MUTANT_WARDEN.get(), MutantWarden.createMutantAttributes().build());
    }
}
