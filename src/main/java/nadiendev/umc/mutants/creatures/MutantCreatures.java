package nadiendev.umc.mutants.creatures;

import java.util.function.Predicate;
import nadiendev.umc.mutants.MutantsRegistry;
import nadiendev.umc.mutants.creatures.entity.MutantAxolotl;
import nadiendev.umc.mutants.creatures.entity.MutantBlaze;
import nadiendev.umc.mutants.creatures.entity.MutantFrozenZombie;
import nadiendev.umc.mutants.creatures.entity.MutantHoglin;
import nadiendev.umc.mutants.creatures.entity.MutantHusk;
import nadiendev.umc.mutants.creatures.entity.MutantIronGolem;
import nadiendev.umc.mutants.creatures.entity.MutantJungleZombie;
import nadiendev.umc.mutants.creatures.entity.MutantShulker;
import nadiendev.umc.mutants.creatures.entity.MutantWitherSkeleton;
import nadiendev.umc.mutants.creatures.entity.MutantWolf;
import nadiendev.umc.mutants.creatures.item.MutationItem;
import nadiendev.umc.mutants.creatures.mutation.Mutations;
import nadiendev.umc.mutants.replacement.MutantReplacement;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Mob;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;

/** The mutant creatures of the mutant guide, the mutation items and the friendly mutants. */
public final class MutantCreatures {

    private MutantCreatures() {
    }

    public static void init(IEventBus modBus) {
        MutantCreatureTypes.load();
        MutantCreatureItems.load();
        MutantsRegistry.addTabEntries(MutantCreatureItems::tabEntries);
        modBus.addListener(MutantCreatures::onAttributes);
        NeoForge.EVENT_BUS.addListener(Mutations::onServerTick);
        NeoForge.EVENT_BUS.addListener(Mutations::onServerStarted);
        NeoForge.EVENT_BUS.addListener(MutationItem::onEntityInteract);
        // Mutant Wither Skeleton: its blows and arrows wither.
        NeoForge.EVENT_BUS.addListener(MutantWitherSkeleton::onLivingDamage);
        // Husk, frozen and jungle mutants: what their blows do on top of the Mutant Zombie damage.
        NeoForge.EVENT_BUS.addListener(nadiendev.umc.mutants.creatures.entity.MutantZombieVariant::onLivingDamage);
        registerMutations();
        if (FMLEnvironment.dist.isClient()) {
            nadiendev.umc.mutants.creatures.client.MutantCreaturesClient.init(modBus);
        }
    }

    /** Which mob becomes which mutant, with the items and with the 1% replacement. */
    private static void registerMutations() {
        hostile(id("minecraft", "wither_skeleton"), mob -> true, "mutant_wither_skeleton");
        hostile(id("minecraft", "blaze"), mob -> true, "mutant_blaze");
        hostile(id("minecraft", "shulker"), mob -> true, "mutant_shulker");
        hostile(id("minecraft", "husk"), mob -> true, "mutant_husk");
        hostile(id("minecraft", "hoglin"), mob -> true, "mutant_hoglin");
        hostile(id("minecraft", "zombie"), Mutations::isCold, "mutant_frozen_zombie");
        hostile(id("minecraft", "zombie"), Mutations::isJungle, "mutant_jungle_zombie");
        // Dungeons Mobs is optional: its zombies are matched by id only.
        hostile(id("dungeons_mobs", "frozen_zombie"), mob -> true, "mutant_frozen_zombie");
        hostile(id("dungeons_mobs", "jungle_zombie"), mob -> true, "mutant_jungle_zombie");
        friendly(id("minecraft", "iron_golem"), "mutant_iron_golem");
        friendly(id("minecraft", "wolf"), "mutant_wolf");
        friendly(id("minecraft", "axolotl"), "mutant_axolotl");
    }

    private static void hostile(ResourceLocation base, Predicate<Mob> condition, String mutant) {
        Mutations.rule(base, condition, Mutations.Kind.HOSTILE, umc(mutant));
        MutantReplacement.register(base, condition, umc(mutant));
    }

    private static void friendly(ResourceLocation base, String mutant) {
        // Tamed or named mobs are never replaced by a wild mutant.
        Predicate<Mob> wild = mob -> !mob.hasCustomName() && !(mob instanceof net.minecraft.world.entity.TamableAnimal tamable && tamable.isTame())
                && !(mob instanceof net.minecraft.world.entity.animal.IronGolem golem && golem.isPlayerCreated());
        Mutations.rule(base, mob -> true, Mutations.Kind.FRIENDLY, umc(mutant));
        MutantReplacement.register(base, wild, umc(mutant));
    }

    private static void onAttributes(EntityAttributeCreationEvent event) {
        event.put(MutantCreatureTypes.MUTANT_WITHER_SKELETON.get(), MutantWitherSkeleton.createAttributes().build());
        event.put(MutantCreatureTypes.MUTANT_BLAZE.get(), MutantBlaze.createAttributes().build());
        event.put(MutantCreatureTypes.MUTANT_SHULKER.get(), MutantShulker.createAttributes().build());
        event.put(MutantCreatureTypes.MUTANT_HUSK.get(), MutantHusk.createAttributes().build());
        event.put(MutantCreatureTypes.MUTANT_HOGLIN.get(), MutantHoglin.createAttributes().build());
        event.put(MutantCreatureTypes.MUTANT_FROZEN_ZOMBIE.get(), MutantFrozenZombie.createAttributes().build());
        event.put(MutantCreatureTypes.MUTANT_JUNGLE_ZOMBIE.get(), MutantJungleZombie.createAttributes().build());
        event.put(MutantCreatureTypes.MUTANT_IRON_GOLEM.get(), MutantIronGolem.createAttributes().build());
        event.put(MutantCreatureTypes.MUTANT_WOLF.get(), MutantWolf.createAttributes().build());
        event.put(MutantCreatureTypes.MUTANT_AXOLOTL.get(), MutantAxolotl.createAttributes().build());
    }

    private static ResourceLocation id(String namespace, String path) {
        return ResourceLocation.fromNamespaceAndPath(namespace, path);
    }

    private static ResourceLocation umc(String path) {
        return ResourceLocation.fromNamespaceAndPath("umc", path);
    }
}
