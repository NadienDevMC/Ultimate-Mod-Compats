package nadiendev.umc.mutants.bosses.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.logging.LogUtils;
import com.mojang.math.Axis;
import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimplePreparableReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import org.slf4j.Logger;

/**
 * A static textured polygon mesh converted from a Blockbench model by {@code tools/modelos/bbmodel_to_mesh.js}: exact
 * vertices, per-corner UVs and one flat normal per face, one quad list per texture. Its textures are plain entity textures
 * (full resolution, not stitched into an atlas).
 * <p>
 * Version 2 files also split the quads into parts (Blockbench groups with their pivot and parent part), may mark a
 * texture as translucent and carry rotation animations exported from the Blockbench model, so a part can be posed per
 * frame ({@link #render(PoseStack, MultiBufferSource, int, int, boolean, Animation, float)}). Version 1 files load as one
 * root part and draw exactly as before.
 */
public final class StaticMesh {

    private static final int MAGIC = 0x554D434D; // "UMCM"
    private static final int FLOATS_PER_QUAD = 3 + 4 * 5;

    private final RenderType[] renderTypes;
    /** [texture][part] quad data. */
    private final float[][][] quads;
    private final String[] partNames;
    private final int[] partParents;
    private final float[][] pivots;
    private final Map<String, Animation> animations;

    private StaticMesh(RenderType[] renderTypes, float[][][] quads, String[] partNames, int[] partParents, float[][] pivots,
            Map<String, Animation> animations) {
        this.renderTypes = renderTypes;
        this.quads = quads;
        this.partNames = partNames;
        this.partParents = partParents;
        this.pivots = pivots;
        this.animations = animations;
    }

    static StaticMesh read(InputStream stream, String namespace, String textureFolder) throws IOException {
        DataInputStream in = new DataInputStream(stream);
        if (in.readInt() != MAGIC) {
            throw new IOException("Not a static mesh");
        }
        int version = in.readInt();
        if (version != 1 && version != 2) {
            throw new IOException("Unsupported static mesh version " + version);
        }
        String[] partNames = {""};
        int[] partParents = {-1};
        float[][] pivots = {{0.5F, 0.5F, 0.5F}};
        if (version == 2) {
            int parts = in.readInt();
            partNames = new String[parts];
            partParents = new int[parts];
            pivots = new float[parts][3];
            for (int p = 0; p < parts; p++) {
                partNames[p] = in.readUTF();
                partParents[p] = in.readInt();
                if (partParents[p] >= p) {
                    throw new IOException("Part " + partNames[p] + " is listed before its parent");
                }
                for (int i = 0; i < 3; i++) {
                    pivots[p][i] = in.readFloat();
                }
            }
        }
        int textures = in.readInt();
        RenderType[] renderTypes = new RenderType[textures];
        float[][][] quads = new float[textures][partNames.length][];
        for (int t = 0; t < textures; t++) {
            String name = in.readUTF();
            in.readInt(); // width
            in.readInt(); // height
            boolean translucent = version == 2 && (in.readInt() & 1) != 0;
            for (int p = 0; p < partNames.length; p++) {
                float[] data = new float[in.readInt() * FLOATS_PER_QUAD];
                for (int i = 0; i < data.length; i++) {
                    data[i] = in.readFloat();
                }
                quads[t][p] = data;
            }
            ResourceLocation texture = ResourceLocation.fromNamespaceAndPath(namespace, textureFolder + name + ".png");
            renderTypes[t] = translucent ? RenderType.entityTranslucent(texture) : RenderType.entityCutoutNoCull(texture);
        }
        Map<String, Animation> animations = new HashMap<>();
        if (version == 2) {
            int count = in.readInt();
            for (int a = 0; a < count; a++) {
                String name = in.readUTF();
                float length = in.readFloat();
                float[][] keys = new float[partNames.length][];
                int channels = in.readInt();
                for (int c = 0; c < channels; c++) {
                    int part = in.readInt();
                    float[] data = new float[in.readInt() * 4];
                    for (int i = 0; i < data.length; i++) {
                        data[i] = in.readFloat();
                    }
                    keys[part] = data;
                }
                animations.put(name, new Animation(length, keys));
            }
        }
        return new StaticMesh(renderTypes, quads, partNames, partParents, pivots, animations);
    }

    /** An animation of the mesh by name, or {@code null}. */
    @Nullable
    public Animation animation(String name) {
        return this.animations.get(name);
    }

    /** Draws the whole mesh in the current pose, with the enchantment glint when {@code foil}. */
    public void render(PoseStack.Pose pose, MultiBufferSource buffers, int light, int overlay, boolean foil) {
        for (int t = 0; t < this.quads.length; t++) {
            VertexConsumer consumer = ItemRenderer.getFoilBufferDirect(buffers, this.renderTypes[t], false, foil);
            for (float[] data : this.quads[t]) {
                draw(consumer, pose, data, light, overlay);
            }
        }
    }

    /**
     * Draws the mesh with every part posed by {@code animation} at {@code time} seconds (clamped to the animation); a
     * null animation draws the rest pose.
     */
    public void render(PoseStack poseStack, MultiBufferSource buffers, int light, int overlay, boolean foil, @Nullable Animation animation,
            float time) {
        this.render(poseStack, buffers, light, overlay, foil, animation, time, null);
    }

    /**
     * Like {@link #render(PoseStack, MultiBufferSource, int, int, boolean, Animation, float)}, drawing only the parts whose
     * name passes {@code visible} (and whose parent parts pass); a null filter draws every part.
     */
    public void render(PoseStack poseStack, MultiBufferSource buffers, int light, int overlay, boolean foil, @Nullable Animation animation,
            float time, @Nullable Predicate<String> visible) {
        if (animation == null && visible == null) {
            this.render(poseStack.last(), buffers, light, overlay, foil);
            return;
        }
        boolean[] shown = new boolean[this.partNames.length];
        for (int p = 0; p < shown.length; p++) {
            shown[p] = (visible == null || visible.test(this.partNames[p])) && (this.partParents[p] < 0 || shown[this.partParents[p]]);
        }
        float[] rotation = new float[3];
        for (int t = 0; t < this.quads.length; t++) {
            VertexConsumer consumer = ItemRenderer.getFoilBufferDirect(buffers, this.renderTypes[t], false, foil);
            for (int p = 0; p < this.partNames.length; p++) {
                if (this.quads[t][p].length == 0 || !shown[p]) {
                    continue;
                }
                if (animation == null) {
                    draw(consumer, poseStack.last(), this.quads[t][p], light, overlay);
                    continue;
                }
                poseStack.pushPose();
                this.applyChain(poseStack, p, animation, time, rotation);
                draw(consumer, poseStack.last(), this.quads[t][p], light, overlay);
                poseStack.popPose();
            }
        }
    }

    /** Applies the transforms of the part's ancestors, then its own: pivot, rotation Z * Y * X (Blockbench order), back. */
    private void applyChain(PoseStack poseStack, int part, Animation animation, float time, float[] rotation) {
        if (part < 0) {
            return;
        }
        this.applyChain(poseStack, this.partParents[part], animation, time, rotation);
        if (!animation.sample(part, time, rotation)) {
            return;
        }
        float[] pivot = this.pivots[part];
        poseStack.translate(pivot[0], pivot[1], pivot[2]);
        poseStack.mulPose(Axis.ZP.rotationDegrees(rotation[2]));
        poseStack.mulPose(Axis.YP.rotationDegrees(rotation[1]));
        poseStack.mulPose(Axis.XP.rotationDegrees(rotation[0]));
        poseStack.translate(-pivot[0], -pivot[1], -pivot[2]);
    }

    private static void draw(VertexConsumer consumer, PoseStack.Pose pose, float[] data, int light, int overlay) {
        for (int q = 0; q < data.length; q += FLOATS_PER_QUAD) {
            float nx = data[q], ny = data[q + 1], nz = data[q + 2];
            for (int c = q + 3; c < q + FLOATS_PER_QUAD; c += 5) {
                consumer.addVertex(pose, data[c], data[c + 1], data[c + 2])
                        .setColor(-1)
                        .setUv(data[c + 3], data[c + 4])
                        .setOverlay(overlay)
                        .setLight(light)
                        .setNormal(pose, nx, ny, nz);
            }
        }
    }

    /** Linear rotation keyframes per part (degrees), as Blockbench plays them. */
    public static final class Animation {
        private final float length;
        /** [part] -> time, x, y, z per key; null for a part without keys. */
        private final float[][] keys;

        Animation(float length, float[][] keys) {
            this.length = length;
            this.keys = keys;
        }

        public float length() {
            return this.length;
        }

        /** Writes the rotation of {@code part} at {@code time} into {@code out}; false when the part is not animated. */
        boolean sample(int part, float time, float[] out) {
            float[] data = part < this.keys.length ? this.keys[part] : null;
            if (data == null || data.length == 0) {
                return false;
            }
            int last = data.length - 4;
            if (time <= data[0] || last == 0) {
                System.arraycopy(data, 1, out, 0, 3);
                return true;
            }
            if (time >= data[last]) {
                System.arraycopy(data, last + 1, out, 0, 3);
                return true;
            }
            int k = 0;
            while (k + 4 < last && data[k + 4] <= time) {
                k += 4;
            }
            float span = data[k + 4] - data[k];
            float f = span <= 0 ? 1 : (time - data[k]) / span;
            for (int i = 0; i < 3; i++) {
                out[i] = data[k + 1 + i] + (data[k + 5 + i] - data[k + 1 + i]) * f;
            }
            return true;
        }
    }

    /** Client resource reload listener that (re)loads one mesh asset, off the render thread. */
    public static final class Loader extends SimplePreparableReloadListener<Optional<StaticMesh>> {
        private static final Logger LOGGER = LogUtils.getLogger();

        private final ResourceLocation location;
        private final String textureFolder;
        @Nullable
        private volatile StaticMesh mesh;

        /** @param textureFolder path of the textures inside {@code assets/<namespace>/}, ending with '/' */
        public Loader(ResourceLocation location, String textureFolder) {
            this.location = location;
            this.textureFolder = textureFolder;
        }

        /** The loaded mesh, or {@code null} if the asset is missing or broken (logged once per reload). */
        @Nullable
        public StaticMesh get() {
            return this.mesh;
        }

        @Override
        protected Optional<StaticMesh> prepare(ResourceManager manager, ProfilerFiller profiler) {
            Optional<Resource> resource = manager.getResource(this.location);
            if (resource.isEmpty()) {
                LOGGER.error("Missing static mesh {}", this.location);
                return Optional.empty();
            }
            try (InputStream in = resource.get().open()) {
                return Optional.of(StaticMesh.read(in, this.location.getNamespace(), this.textureFolder));
            } catch (Exception e) {
                LOGGER.error("Could not load static mesh {}", this.location, e);
                return Optional.empty();
            }
        }

        @Override
        protected void apply(Optional<StaticMesh> loaded, ResourceManager manager, ProfilerFiller profiler) {
            this.mesh = loaded.orElse(null);
        }
    }
}
