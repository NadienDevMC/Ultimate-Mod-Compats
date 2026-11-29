package nadiendev.umc.mutants.extra.catbat;

import java.util.function.Predicate;
import nadiendev.umc.mutants.MutantsRegistry;
import nadiendev.umc.mutants.creatures.mutation.Mutations;
import nadiendev.umc.mutants.extra.catbat.entity.MutantBat;
import nadiendev.umc.mutants.extra.catbat.entity.MutantCat;
import nadiendev.umc.mutants.replacement.MutantReplacement;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.TamableAnimal;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;

/**
 * Mutant Cat and Mutant Bat. Both are rendered with GeckoLib from the Blockbench models, so they only exist when
 * GeckoLib is installed (it is an optional dependency of the mod). Each one replaces its base mob 1% of the time, has a
 * spawn egg, a special drop and a unique endgame item made from it.
 */
public final class MutantCatBat {

    private MutantCatBat() {
    }

    /** Whether the two mutants are registered: Mutant Monsters (checked by the caller) and GeckoLib are needed. */
    public static boolean available() {
        return ModList.get().isLoaded("geckolib");
    }

    public static void init(IEventBus modBus) {
        if (!available()) {
            return;
        }
        CatBatTypes.load();
        CatBatItems.load();
        MutantsRegistry.addTabEntries(CatBatItems::tabEntries);
        modBus.addListener(MutantCatBat::onAttributes);
        CatBatEvents.register(NeoForge.EVENT_BUS);
        registerMutations();
        if (FMLEnvironment.dist.isClient()) {
            nadiendev.umc.mutants.extra.catbat.client.CatBatClient.init(modBus);
        }
    }

    /** Which mob becomes which mutant: with the mutation items and with the 1% replacement. */
    private static void registerMutations() {
        // Tamed or named cats never turn into a wild mutant; Mythical A turns them into a companion instead.
        Predicate<Mob> wild = mob -> !mob.hasCustomName() && !(mob instanceof TamableAnimal tamable && tamable.isTame());
        for (String base : new String[]{"cat", "ocelot"}) {
            Mutations.rule(id("minecraft", base), mob -> true, Mutations.Kind.FRIENDLY, umc("mutant_cat"));
            MutantReplacement.register(id("minecraft", base), wild, umc("mutant_cat"));
        }
        Mutations.rule(id("minecraft", "bat"), mob -> true, Mutations.Kind.HOSTILE, umc("mutant_bat"));
        MutantReplacement.register(id("minecraft", "bat"), umc("mutant_bat"));
    }

    private static void onAttributes(EntityAttributeCreationEvent event) {
        event.put(CatBatTypes.MUTANT_CAT.get(), MutantCat.createAttributes().build());
        event.put(CatBatTypes.MUTANT_BAT.get(), MutantBat.createAttributes().build());
    }

    private static ResourceLocation id(String namespace, String path) {
        return ResourceLocation.fromNamespaceAndPath(namespace, path);
    }

    private static ResourceLocation umc(String path) {
        return ResourceLocation.fromNamespaceAndPath("umc", path);
    }
}
