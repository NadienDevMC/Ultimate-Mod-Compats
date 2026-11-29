package nadiendev.umc.mutants.extra.catbat;

import nadiendev.umc.mutants.MutantsRegistry;
import nadiendev.umc.mutants.extra.catbat.entity.MutantBat;
import nadiendev.umc.mutants.extra.catbat.entity.MutantCat;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.neoforge.registries.DeferredHolder;

/** The entity types of the Mutant Cat and the Mutant Bat. */
public final class CatBatTypes {

    public static final DeferredHolder<EntityType<?>, EntityType<MutantCat>> MUTANT_CAT = MutantsRegistry.ENTITY_TYPES.register("mutant_cat",
            () -> EntityType.Builder.of(MutantCat::new, MobCategory.CREATURE).sized(1.5F, 2.2F).eyeHeight(1.9F).clientTrackingRange(10)
                    .build("mutant_cat"));
    public static final DeferredHolder<EntityType<?>, EntityType<MutantBat>> MUTANT_BAT = MutantsRegistry.ENTITY_TYPES.register("mutant_bat",
            () -> EntityType.Builder.of(MutantBat::new, MobCategory.MONSTER).sized(1.2F, 2.2F).eyeHeight(1.8F).clientTrackingRange(10)
                    .build("mutant_bat"));

    private CatBatTypes() {
    }

    static void load() {
    }
}
