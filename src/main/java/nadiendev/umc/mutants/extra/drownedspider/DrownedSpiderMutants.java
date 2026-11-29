package nadiendev.umc.mutants.extra.drownedspider;

import java.util.function.Predicate;
import nadiendev.umc.mutants.MutantsRegistry;
import nadiendev.umc.mutants.creatures.mutation.Mutations;
import nadiendev.umc.mutants.extra.drownedspider.entity.MutantDrowned;
import nadiendev.umc.mutants.extra.drownedspider.entity.MutantSpider;
import nadiendev.umc.mutants.extra.drownedspider.item.BroodweaverSpinneretItem;
import nadiendev.umc.mutants.extra.drownedspider.item.RiptideGlaiveItem;
import nadiendev.umc.mutants.replacement.MutantReplacement;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Mob;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;

/**
 * The Mutant Drowned and the Mutant Spider: their entities, the trident and web projectiles, the decaying web, the
 * spawn eggs, the endgame drop and unique item of each, the 1% replacement of drowned and spiders and the Formula Y
 * mutation. Rendered with GeckoLib when it is installed (with a plain vanilla model otherwise).
 */
public final class DrownedSpiderMutants {

    private DrownedSpiderMutants() {
    }

    public static void init(IEventBus modBus) {
        DrownedSpiderTypes.load();
        DrownedSpiderItems.load();
        MutantsRegistry.addTabEntries(DrownedSpiderItems::tabEntries);
        modBus.addListener(DrownedSpiderMutants::onAttributes);
        NeoForge.EVENT_BUS.addListener(RiptideGlaiveItem::onIncomingDamage);
        NeoForge.EVENT_BUS.addListener(RiptideGlaiveItem::onPlayerTick);
        NeoForge.EVENT_BUS.addListener(BroodweaverSpinneretItem::onPlayerTick);
        mutation(id("minecraft", "drowned"), "mutant_drowned");
        mutation(id("minecraft", "spider"), "mutant_spider");
        if (FMLEnvironment.dist.isClient()) {
            nadiendev.umc.mutants.extra.drownedspider.client.DrownedSpiderClient.init(modBus);
        }
    }

    /** {@code base} may appear as its mutant (1%) and mutates into it with Formula Y or Compound Z. Babies never do. */
    private static void mutation(ResourceLocation base, String mutant) {
        Predicate<Mob> adult = mob -> !mob.isBaby();
        ResourceLocation id = id("umc", mutant);
        Mutations.rule(base, adult, Mutations.Kind.HOSTILE, id);
        MutantReplacement.register(base, adult, id);
    }

    private static void onAttributes(EntityAttributeCreationEvent event) {
        event.put(DrownedSpiderTypes.MUTANT_DROWNED.get(), MutantDrowned.createAttributes().build());
        event.put(DrownedSpiderTypes.MUTANT_SPIDER.get(), MutantSpider.createAttributes().build());
    }

    private static ResourceLocation id(String namespace, String path) {
        return ResourceLocation.fromNamespaceAndPath(namespace, path);
    }
}
