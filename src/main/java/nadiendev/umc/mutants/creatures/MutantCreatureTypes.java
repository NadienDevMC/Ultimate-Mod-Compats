package nadiendev.umc.mutants.creatures;

import java.util.function.Supplier;
import nadiendev.umc.mutants.MutantsRegistry;
import nadiendev.umc.mutants.creatures.entity.IceChunk;
import nadiendev.umc.mutants.creatures.entity.MutantAxolotl;
import nadiendev.umc.mutants.creatures.entity.MutantBlaze;
import nadiendev.umc.mutants.creatures.entity.MutantFrozenZombie;
import nadiendev.umc.mutants.creatures.entity.MutantHoglin;
import nadiendev.umc.mutants.creatures.entity.MutantHusk;
import nadiendev.umc.mutants.creatures.entity.MutantIronGolem;
import nadiendev.umc.mutants.creatures.entity.MutantJungleZombie;
import nadiendev.umc.mutants.creatures.entity.MutantShulker;
import nadiendev.umc.mutants.creatures.entity.MutantWitherSkeleton;
import nadiendev.umc.mutants.creatures.entity.MutantWitherSkeletonPart;
import nadiendev.umc.mutants.creatures.entity.MutantWolf;
import nadiendev.umc.mutants.creatures.entity.ThrownFormulaY;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.neoforge.registries.DeferredHolder;

/** The entity types of the mutant creatures and their projectiles. */
public final class MutantCreatureTypes {

    public static final DeferredHolder<EntityType<?>, EntityType<MutantWitherSkeleton>> MUTANT_WITHER_SKELETON = register("mutant_wither_skeleton",
            () -> EntityType.Builder.of(MutantWitherSkeleton::new, MobCategory.MONSTER).sized(1.2F, 3.6F).eyeHeight(3.25F).fireImmune().clientTrackingRange(10));
    /** The charred bones a Mutant Wither Skeleton shatters into: the Mutant Monsters body part with our texture. */
    public static final DeferredHolder<EntityType<?>, EntityType<MutantWitherSkeletonPart>> MUTANT_WITHER_SKELETON_PART = register("mutant_wither_skeleton_part",
            () -> EntityType.Builder.<MutantWitherSkeletonPart>of(MutantWitherSkeletonPart::new, MobCategory.MISC).fireImmune().clientTrackingRange(4).updateInterval(10).sized(0.7F, 0.7F));
    public static final DeferredHolder<EntityType<?>, EntityType<MutantBlaze>> MUTANT_BLAZE = register("mutant_blaze",
            () -> EntityType.Builder.of(MutantBlaze::new, MobCategory.MONSTER).sized(1.6F, 3.2F).fireImmune().clientTrackingRange(10));
    public static final DeferredHolder<EntityType<?>, EntityType<MutantShulker>> MUTANT_SHULKER = register("mutant_shulker",
            () -> EntityType.Builder.of(MutantShulker::new, MobCategory.MONSTER).sized(1.8F, 2.4F).clientTrackingRange(10));
    public static final DeferredHolder<EntityType<?>, EntityType<MutantHusk>> MUTANT_HUSK = register("mutant_husk",
            () -> EntityType.Builder.of(MutantHusk::new, MobCategory.MONSTER).sized(1.8F, 3.2F).eyeHeight(2.8F).clientTrackingRange(10));
    public static final DeferredHolder<EntityType<?>, EntityType<MutantHoglin>> MUTANT_HOGLIN = register("mutant_hoglin",
            () -> EntityType.Builder.of(MutantHoglin::new, MobCategory.MONSTER).sized(2.2F, 2.2F).clientTrackingRange(10));
    public static final DeferredHolder<EntityType<?>, EntityType<MutantFrozenZombie>> MUTANT_FROZEN_ZOMBIE = register("mutant_frozen_zombie",
            () -> EntityType.Builder.of(MutantFrozenZombie::new, MobCategory.MONSTER).sized(1.8F, 3.2F).eyeHeight(2.8F).clientTrackingRange(10));
    public static final DeferredHolder<EntityType<?>, EntityType<MutantJungleZombie>> MUTANT_JUNGLE_ZOMBIE = register("mutant_jungle_zombie",
            () -> EntityType.Builder.of(MutantJungleZombie::new, MobCategory.MONSTER).sized(1.8F, 3.2F).eyeHeight(2.8F).clientTrackingRange(10));
    public static final DeferredHolder<EntityType<?>, EntityType<MutantIronGolem>> MUTANT_IRON_GOLEM = register("mutant_iron_golem",
            () -> EntityType.Builder.of(MutantIronGolem::new, MobCategory.MISC).sized(2.2F, 4.2F).clientTrackingRange(10));
    public static final DeferredHolder<EntityType<?>, EntityType<MutantWolf>> MUTANT_WOLF = register("mutant_wolf",
            () -> EntityType.Builder.of(MutantWolf::new, MobCategory.CREATURE).sized(1.6F, 1.9F).clientTrackingRange(10));
    public static final DeferredHolder<EntityType<?>, EntityType<MutantAxolotl>> MUTANT_AXOLOTL = register("mutant_axolotl",
            () -> EntityType.Builder.of(MutantAxolotl::new, MobCategory.CREATURE).sized(1.8F, 1.0F).clientTrackingRange(10));

    public static final DeferredHolder<EntityType<?>, EntityType<IceChunk>> ICE_CHUNK = register("ice_chunk",
            () -> EntityType.Builder.<IceChunk>of(IceChunk::new, MobCategory.MISC).sized(0.6F, 0.6F).clientTrackingRange(4).updateInterval(10));
    public static final DeferredHolder<EntityType<?>, EntityType<ThrownFormulaY>> FORMULA_Y = register("formula_y",
            () -> EntityType.Builder.<ThrownFormulaY>of(ThrownFormulaY::new, MobCategory.MISC).sized(0.25F, 0.25F).clientTrackingRange(4).updateInterval(10));

    private MutantCreatureTypes() {
    }

    /** Loads the class, so every type is in the register before it is attached to the mod bus. */
    static void load() {
    }

    private static <T extends Entity> DeferredHolder<EntityType<?>, EntityType<T>> register(String name, Supplier<EntityType.Builder<T>> builder) {
        return MutantsRegistry.ENTITY_TYPES.register(name, () -> builder.get().build(name));
    }
}
