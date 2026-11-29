package nadiendev.umc.mutants.ultimatebosses;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import nadiendev.umc.UltimateModCompats;
import nadiendev.umc.mutants.MutantsRegistry;
import nadiendev.umc.mutants.replacement.MutantReplacement;
import nadiendev.umc.mutants.ultimatebosses.client.MutantUBClient;
import nadiendev.umc.mutants.ultimatebosses.endgame.UBEndgame;
import nadiendev.umc.mutants.ultimatebosses.entity.MutantUBBoss;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.common.DeferredSpawnEggItem;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;

/** The mutant version of every boss of Ultimate Bosses. Only loaded when Ultimate Bosses is installed. */
public final class MutantUltimateBosses {

    public static final Map<MutantUBProfile, DeferredHolder<EntityType<?>, EntityType<MutantUBBoss>>> ENTITIES =
            new EnumMap<>(MutantUBProfile.class);
    public static final Map<MutantUBProfile, DeferredItem<DeferredSpawnEggItem>> SPAWN_EGGS = new EnumMap<>(MutantUBProfile.class);
    public static final Map<MutantUBProfile, DeferredItem<Item>> CORES = new EnumMap<>(MutantUBProfile.class);

    private MutantUltimateBosses() {
    }

    public static void init(IEventBus modBus) {
        for (MutantUBProfile profile : MutantUBProfile.values()) {
            register(profile);
        }
        UBEndgame.init(modBus);
        nadiendev.umc.mutants.ultimatebosses.endgame.UBWanderingTrades.init();
        modBus.addListener(MutantUltimateBosses::onAttributes);
        MutantsRegistry.addTabEntries(MutantUltimateBosses::tabEntries);
        if (FMLEnvironment.dist.isClient()) {
            MutantUBClient.init(modBus);
        }
    }

    private static void register(MutantUBProfile profile) {
        boolean slender = profile.body() == MutantUBProfile.Body.SLENDER;
        DeferredHolder<EntityType<?>, EntityType<MutantUBBoss>> type = MutantsRegistry.ENTITY_TYPES.register(profile.mutantId(),
                () -> EntityType.Builder.<MutantUBBoss>of((entityType, level) -> new MutantUBBoss(entityType, level, profile),
                                MobCategory.MONSTER)
                        .sized((slender ? 1.2F : 1.6F) * profile.scale(), (slender ? 3.2F : 2.9F) * profile.scale())
                        .fireImmune()
                        .clientTrackingRange(10)
                        .build(UltimateModCompats.MODID + ":" + profile.mutantId()));
        ENTITIES.put(profile, type);
        SPAWN_EGGS.put(profile, MutantsRegistry.ITEMS.register(profile.eggId(),
                () -> new DeferredSpawnEggItem(type, profile.eggBackground(), profile.eggHighlight(), new Item.Properties())));
        CORES.put(profile, MutantsRegistry.ITEMS.register(profile.coreId(),
                () -> new Item(new Item.Properties().rarity(Rarity.EPIC).fireResistant())));
        MutantReplacement.register(ResourceLocation.fromNamespaceAndPath("ultimatebosses", profile.baseId()),
                ResourceLocation.fromNamespaceAndPath(UltimateModCompats.MODID, profile.mutantId()));
    }

    private static void onAttributes(EntityAttributeCreationEvent event) {
        ENTITIES.forEach((profile, type) -> event.put(type.get(), MutantUBBoss.createAttributes(profile).build()));
    }

    private static List<ItemStack> tabEntries() {
        List<ItemStack> stacks = new ArrayList<>();
        for (MutantUBProfile profile : MutantUBProfile.values()) {
            stacks.add(new ItemStack(SPAWN_EGGS.get(profile).get()));
        }
        for (MutantUBProfile profile : MutantUBProfile.values()) {
            stacks.add(new ItemStack(CORES.get(profile).get()));
        }
        stacks.addAll(UBEndgame.tabEntries());
        return stacks;
    }
}
