package nadiendev.umc.mutants.ultimatebosses.entity;

import java.util.function.Supplier;
import nadiendev.umc.mutants.ultimatebosses.MutantUBProfile;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.nadiendev.ultimatebosses.config.UBConfig;

/** Reads the stats and drops of the base bosses from the Ultimate Bosses config, so the mutants follow it. */
final class UBStats {

    private UBStats() {
    }

    /** The configured health of the base boss, or its default when the config is not loaded yet. */
    static double health(MutantUBProfile profile) {
        return read(() -> switch (profile) {
            case CHILL -> UBConfig.CHILL_HEALTH.get();
            case MIGUEL -> UBConfig.MIGUEL_HEALTH.get();
            case PIKACHU_EMPRESARIO -> UBConfig.PIKACHU_HEALTH.get();
            case CULT_LOVATO -> UBConfig.CULT_LOVATO_HEALTH.get();
            case CULT_OWNER -> UBConfig.CULT_OWNER_HEALTH.get();
            case HEROBRINE -> UBConfig.HEROBRINE_HEALTH.get();
            default -> profile.isCommunity() ? UBConfig.COMMUNITY_BOSS_HEALTH.get() : profile.baseHealth();
        }, profile.baseHealth());
    }

    /** The configured damage of the base boss, or its default when the config is not loaded yet. */
    static double damage(MutantUBProfile profile) {
        return read(() -> switch (profile) {
            case CHILL -> (double) UBConfig.CHILL_DAMAGE.get();
            case MIGUEL -> (double) UBConfig.MIGUEL_DAMAGE.get();
            case PIKACHU_EMPRESARIO -> (double) UBConfig.PIKACHU_DAMAGE.get();
            case CULT_LOVATO -> (double) UBConfig.CULT_LOVATO_DAMAGE.get();
            case CULT_OWNER -> (double) UBConfig.CULT_OWNER_DAMAGE.get();
            default -> profile.isCommunity() ? (double) UBConfig.COMMUNITY_BOSS_DAMAGE.get() : profile.baseDamage();
        }, profile.baseDamage());
    }

    /** The configured drop of a community boss, or air. */
    static Item communityDrop(MutantUBProfile profile) {
        String id = read(() -> switch (profile) {
            case SRNADIEN -> UBConfig.SRNADIEN_DROP.get();
            case JOANFO -> UBConfig.JOANFO_DROP.get();
            case GOTEN -> UBConfig.GOTEN_DROP.get();
            case TROE -> UBConfig.TROE_DROP.get();
            case MUSHASHI -> UBConfig.MUSHASHI_DROP.get();
            case ARRIVEDBOG -> UBConfig.ARRIVEDBOG_DROP.get();
            case MATHEU -> UBConfig.MATHEU_DROP.get();
            default -> "";
        }, "");
        ResourceLocation location = ResourceLocation.tryParse(id);
        return location == null ? Items.AIR : BuiltInRegistries.ITEM.get(location);
    }

    private static <T> T read(Supplier<T> value, T fallback) {
        try {
            return value.get();
        } catch (RuntimeException e) {
            return fallback;
        }
    }
}
