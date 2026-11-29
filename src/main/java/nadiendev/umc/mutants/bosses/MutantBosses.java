package nadiendev.umc.mutants.bosses;

import java.util.ArrayList;
import java.util.List;
import nadiendev.umc.UltimateModCompats;
import nadiendev.umc.mutants.MutantsRegistry;
import nadiendev.umc.mutants.bosses.client.MutantBossesClient;
import nadiendev.umc.mutants.bosses.dragon.MutantEnderDragon;
import nadiendev.umc.mutants.bosses.twilight.TwilightBosses;
import nadiendev.umc.mutants.bosses.wither.MutantWither;
import nadiendev.umc.mutants.replacement.MutantReplacement;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;

/** The mutant bosses: the Mutant Wither and the Mutant Ender Dragon, and with Twilight Forest the mutants of its bosses and Mutant Thor. */
public final class MutantBosses {

    private MutantBosses() {
    }

    public static void init(IEventBus modBus, boolean twilightForest) {
        BossRegistry.load();
        // The Twilight Forest part adds armor materials to the same register, so it goes first.
        if (twilightForest) {
            TwilightBosses.init(modBus);
        }
        BossRegistry.ARMOR_MATERIALS.register(modBus);
        modBus.addListener(MutantBosses::attributes);
        NeoForge.EVENT_BUS.register(BossEvents.class);
        registerReplacements();
        MutantsRegistry.addTabEntries(() -> {
            List<ItemStack> stacks = new ArrayList<>();
            for (Item item : BossRegistry.tabItems()) {
                stacks.add(new ItemStack(item));
            }
            if (twilightForest) {
                stacks.addAll(TwilightBosses.tabItems());
            }
            return stacks;
        });
        if (FMLEnvironment.dist.isClient()) {
            MutantBossesClient.init(modBus, twilightForest);
        }
    }

    private static void attributes(EntityAttributeCreationEvent event) {
        event.put(BossRegistry.MUTANT_WITHER.get(), MutantWither.createAttributes().build());
        event.put(BossRegistry.MUTANT_ENDER_DRAGON.get(), MutantEnderDragon.createAttributes().build());
    }

    private static void registerReplacements() {
        MutantReplacement.register(ResourceLocation.withDefaultNamespace("wither"), id("mutant_wither"));
        // The End Hydra keeps the UUID of the dragon it replaces: the dragon fight stored that UUID, so it keeps
        // following the mutant (boss bar, no second dragon, portal and egg on death).
        MutantReplacement.register(ResourceLocation.withDefaultNamespace("ender_dragon"), mob -> mob.level().dimension() == Level.END,
                (level, original) -> {
                    Entity mutant = MutantReplacement.spawnInPlace(level, original, id("mutant_ender_dragon"));
                    if (mutant != null) {
                        mutant.setUUID(original.getUUID());
                    }
                    return mutant;
                });
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(UltimateModCompats.MODID, path);
    }
}
