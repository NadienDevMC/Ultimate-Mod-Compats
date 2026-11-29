package nadiendev.umc.mutants.extra.drownedspider;

import java.util.function.Supplier;
import nadiendev.umc.mutants.MutantsRegistry;
import nadiendev.umc.mutants.extra.drownedspider.block.DecayingWebBlock;
import nadiendev.umc.mutants.extra.drownedspider.entity.MutantDrowned;
import nadiendev.umc.mutants.extra.drownedspider.entity.MutantSpider;
import nadiendev.umc.mutants.extra.drownedspider.entity.MutantTrident;
import nadiendev.umc.mutants.extra.drownedspider.entity.WebShot;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;

/** Entity types and the block of the Mutant Drowned and the Mutant Spider. */
public final class DrownedSpiderTypes {

    public static final DeferredHolder<EntityType<?>, EntityType<MutantDrowned>> MUTANT_DROWNED = register("mutant_drowned",
            () -> EntityType.Builder.of(MutantDrowned::new, MobCategory.MONSTER).sized(1.5F, 2.6F).eyeHeight(2.25F).clientTrackingRange(10));
    public static final DeferredHolder<EntityType<?>, EntityType<MutantSpider>> MUTANT_SPIDER = register("mutant_spider",
            () -> EntityType.Builder.of(MutantSpider::new, MobCategory.MONSTER).sized(2.4F, 1.9F).eyeHeight(1.3F).clientTrackingRange(10));

    /** The trident the Mutant Drowned throws; it flies back to its owner. */
    public static final DeferredHolder<EntityType<?>, EntityType<MutantTrident>> MUTANT_TRIDENT = register("mutant_trident",
            () -> EntityType.Builder.<MutantTrident>of(MutantTrident::new, MobCategory.MISC).sized(0.5F, 0.5F).eyeHeight(0.13F)
                    .clientTrackingRange(4).updateInterval(20));
    /** The sticky web spat by the Mutant Spider and shot by the Broodweaver Spinneret. */
    public static final DeferredHolder<EntityType<?>, EntityType<WebShot>> WEB_SHOT = register("web_shot",
            () -> EntityType.Builder.<WebShot>of(WebShot::new, MobCategory.MISC).sized(0.4F, 0.4F).clientTrackingRange(4).updateInterval(10));

    /** A cobweb that goes away on its own after a few seconds and drops nothing. */
    public static final DeferredBlock<DecayingWebBlock> DECAYING_WEB = MutantsRegistry.BLOCKS.register("decaying_web",
            () -> new DecayingWebBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.COBWEB).noLootTable()));

    private DrownedSpiderTypes() {
    }

    static void load() {
    }

    private static <T extends Entity> DeferredHolder<EntityType<?>, EntityType<T>> register(String name, Supplier<EntityType.Builder<T>> builder) {
        return MutantsRegistry.ENTITY_TYPES.register(name, () -> builder.get().build(name));
    }
}
