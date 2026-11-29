package nadiendev.umc.mutants.scaling;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;

/**
 * How many times each player (or FTB Teams party) has killed each kind of mutant, stored with the world. The count stops
 * at {@link MutantScaling#MAX_LEVEL}.
 */
public final class MutantScalingData extends SavedData {

    private static final String NAME = "umc_mutant_scaling";

    private final Map<UUID, Map<ResourceLocation, Integer>> kills = new HashMap<>();

    public static MutantScalingData get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(
                new SavedData.Factory<>(MutantScalingData::new, MutantScalingData::load, null), NAME);
    }

    public int level(UUID owner, @Nullable ResourceLocation type) {
        if (type == null) {
            return 0;
        }
        return kills.getOrDefault(owner, Map.of()).getOrDefault(type, 0);
    }

    public void addKill(UUID owner, @Nullable ResourceLocation type) {
        if (type == null) {
            return;
        }
        Map<ResourceLocation, Integer> counts = kills.computeIfAbsent(owner, key -> new HashMap<>());
        int current = counts.getOrDefault(type, 0);
        if (current < MutantScaling.MAX_LEVEL) {
            counts.put(type, current + 1);
            setDirty();
        }
    }

    private static MutantScalingData load(CompoundTag tag, HolderLookup.Provider registries) {
        MutantScalingData data = new MutantScalingData();
        CompoundTag owners = tag.getCompound("kills");
        for (String owner : owners.getAllKeys()) {
            CompoundTag types = owners.getCompound(owner);
            Map<ResourceLocation, Integer> counts = new HashMap<>();
            for (String type : types.getAllKeys()) {
                ResourceLocation id = ResourceLocation.tryParse(type);
                if (id != null) {
                    counts.put(id, Math.min(MutantScaling.MAX_LEVEL, types.getInt(type)));
                }
            }
            data.kills.put(UUID.fromString(owner), counts);
        }
        return data;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        CompoundTag owners = new CompoundTag();
        kills.forEach((owner, counts) -> {
            CompoundTag types = new CompoundTag();
            counts.forEach((type, count) -> types.putInt(type.toString(), count));
            owners.put(owner.toString(), types);
        });
        tag.put("kills", owners);
        return tag;
    }
}
