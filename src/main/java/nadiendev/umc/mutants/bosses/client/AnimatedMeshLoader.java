package nadiendev.umc.mutants.bosses.client;

import com.mojang.logging.LogUtils;
import java.io.InputStream;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimplePreparableReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import org.slf4j.Logger;

/** Client resource reload listener that (re)loads one {@link AnimatedMeshModel} asset, off the render thread. */
public final class AnimatedMeshLoader extends SimplePreparableReloadListener<Optional<AnimatedMeshModel>> {

    private static final Logger LOGGER = LogUtils.getLogger();

    private final ResourceLocation location;
    @Nullable
    private volatile AnimatedMeshModel model;

    public AnimatedMeshLoader(ResourceLocation location) {
        this.location = location;
    }

    /** The loaded model, or {@code null} if the asset is missing or broken (the error is logged once per reload). */
    @Nullable
    public AnimatedMeshModel get() {
        return this.model;
    }

    @Override
    protected Optional<AnimatedMeshModel> prepare(ResourceManager manager, ProfilerFiller profiler) {
        Optional<Resource> resource = manager.getResource(this.location);
        if (resource.isEmpty()) {
            LOGGER.error("Missing animated mesh {}", this.location);
            return Optional.empty();
        }
        try (InputStream in = resource.get().open()) {
            return Optional.of(AnimatedMeshModel.read(in));
        } catch (Exception e) {
            LOGGER.error("Could not load animated mesh {}", this.location, e);
            return Optional.empty();
        }
    }

    @Override
    protected void apply(Optional<AnimatedMeshModel> loaded, ResourceManager manager, ProfilerFiller profiler) {
        this.model = loaded.orElse(null);
    }
}
