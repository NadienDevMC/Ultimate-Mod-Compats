package nadiendev.umc.mutants;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import nadiendev.umc.UltimateModCompats;
import nadiendev.umc.core.config.CompatSwitches;
import nadiendev.umc.mutants.bosses.MutantBosses;
import nadiendev.umc.mutants.creatures.MutantCreatures;
import nadiendev.umc.mutants.replacement.MutantReplacement;
import nadiendev.umc.mutants.ultimatebosses.MutantUltimateBosses;
import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * The new mutants for Mutant Monsters: the creatures and bosses of the mutant guide, the mutants of the Twilight Forest
 * bosses (only with Twilight Forest) and of the Ultimate Bosses bosses (only with Ultimate Bosses). Every part registers
 * its entries into the shared registers here from its {@code init}.
 */
public final class MutantsRegistry {

    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(UltimateModCompats.MODID);
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(UltimateModCompats.MODID);
    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES =
            DeferredRegister.create(Registries.ENTITY_TYPE, UltimateModCompats.MODID);
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, UltimateModCompats.MODID);
    public static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(Registries.SOUND_EVENT, UltimateModCompats.MODID);
    public static final DeferredRegister.DataComponents COMPONENTS =
            DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, UltimateModCompats.MODID);

    /** Chance of every special drop of a mutant (and of the Infinity Stones): 0.1% per kill by a player. */
    public static final float SPECIAL_DROP_CHANCE = 0.001F;

    private static final List<Supplier<List<ItemStack>>> TAB_ENTRIES = new ArrayList<>();

    private MutantsRegistry() {
    }

    public static void register(IEventBus modBus) {
        if (!CompatSwitches.enabled(CompatSwitches.MUTANTS)) {
            return;
        }
        MutantReplacement.init(modBus);
        nadiendev.umc.mutants.scaling.MutantScaling.init();
        MutantCreatures.init(modBus);
        nadiendev.umc.mutants.endgame.creatures.MutantEndgameCreatures.init(modBus);
        nadiendev.umc.mutants.extra.ravagerwarden.MutantRavagerWarden.init(modBus);
        nadiendev.umc.mutants.extra.catbat.MutantCatBat.init(modBus);
        nadiendev.umc.mutants.extra.drownedspider.DrownedSpiderMutants.init(modBus);
        nadiendev.umc.mutants.extra.gauntlet.InfinityGauntlet.init(modBus);
        MutantBosses.init(modBus, ModList.get().isLoaded("twilightforest"));
        if (ModList.get().isLoaded("ultimatebosses")) {
            MutantUltimateBosses.init(modBus);
        }
        if (net.neoforged.fml.loading.FMLEnvironment.dist.isClient()) {
            nadiendev.umc.mutants.armor3d.client.Armor3DClient.init(modBus);
        }
        ITEMS.register(modBus);
        BLOCKS.register(modBus);
        ENTITY_TYPES.register(modBus);
        BLOCK_ENTITIES.register(modBus);
        SOUNDS.register(modBus);
        COMPONENTS.register(modBus);
    }

    public static void addTabEntries(Supplier<List<ItemStack>> entries) {
        TAB_ENTRIES.add(entries);
    }

    public static List<ItemStack> tabEntries() {
        List<ItemStack> all = new ArrayList<>();
        for (Supplier<List<ItemStack>> entries : TAB_ENTRIES) {
            all.addAll(entries.get());
        }
        return all;
    }
}
