package nadiendev.umc.mutants.armor3d.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.zip.GZIPInputStream;
import java.io.BufferedInputStream;
import nadiendev.umc.UltimateModCompats;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

/**
 * An armor piece drawn as a triangle mesh (models GeckoLib cannot draw because they are not made of boxes), written by
 * {@code tools/modelos/gltf_armor_to_mesh.js}: per body part (head, body, right arm, left arm, right leg, left leg) the
 * triangles in that part's ModelPart frame, so each part simply follows the wearer's pose (NeoForge copies the part
 * poses and visibility of the armor layer's model onto this one before drawing it). It has its own texture, not the
 * armor material's one, so it ignores the buffer the armor layer passes and draws in its own render type (with the
 * enchantment glint when the stack has it), once per worn piece and frame.
 */
public final class MeshArmorModel extends HumanoidModel<LivingEntity> {

    public static final int HEAD = 0, BODY = 1, RIGHT_ARM = 2, LEFT_ARM = 3, RIGHT_LEG = 4, LEFT_LEG = 5;

    private final Mesh mesh;
    private final ResourceLocation texture;
    private final boolean[] parts = new boolean[6];
    private ItemStack stack = ItemStack.EMPTY;
    private boolean armed;

    public MeshArmorModel(Mesh mesh, ResourceLocation texture) {
        super(LayerDefinition.create(HumanoidModel.createMesh(CubeDeformation.NONE, 0.0F), 64, 32).bakeRoot());
        this.mesh = mesh;
        this.texture = texture;
    }

    /** Called for every piece about to be drawn: the parts it shows and the stack (for the glint). */
    public MeshArmorModel prepare(ItemStack stack, int... shown) {
        java.util.Arrays.fill(this.parts, false);
        for (int part : shown) {
            this.parts[part] = true;
        }
        this.stack = stack;
        this.armed = true;
        return this;
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer ignored, int light, int overlay, int color) {
        // The armor layer calls this once per material layer, then for the trim and the glint: draw only the first time.
        if (!this.armed) {
            return;
        }
        this.armed = false;
        MultiBufferSource buffers = Minecraft.getInstance().renderBuffers().bufferSource();
        VertexConsumer consumer = ItemRenderer.getArmorFoilBuffer(buffers, RenderType.armorCutoutNoCull(this.texture), this.stack.hasFoil());
        ModelPart[] modelParts = {this.head, this.body, this.rightArm, this.leftArm, this.rightLeg, this.leftLeg};
        for (int i = 0; i < modelParts.length; i++) {
            if (this.parts[i] && modelParts[i].visible) {
                poseStack.pushPose();
                if (this.young) {
                    // Same baby scaling as the vanilla humanoid model (AgeableListModel).
                    if (i == HEAD) {
                        poseStack.scale(0.75F, 0.75F, 0.75F);
                        poseStack.translate(0.0F, 1.0F, 0.0F);
                    } else {
                        poseStack.scale(0.5F, 0.5F, 0.5F);
                        poseStack.translate(0.0F, 1.5F, 0.0F);
                    }
                }
                modelParts[i].translateAndRotate(poseStack);
                this.mesh.draw(i, poseStack.last(), consumer, light, overlay, color);
                poseStack.popPose();
            }
        }
    }

    /** The triangles of each body part, in pixels (x y z), normals and UVs. */
    public static final class Mesh {

        private static final org.slf4j.Logger LOGGER = com.mojang.logging.LogUtils.getLogger();
        private static final int MAGIC = 0x554D4133;
        private final float[][] parts;

        private Mesh(float[][] parts) {
            this.parts = parts;
        }

        public static Mesh read(InputStream stream) throws IOException {
            try (DataInputStream in = new DataInputStream(new BufferedInputStream(new GZIPInputStream(stream)))) {
                if (in.readInt() != MAGIC || in.readInt() != 1) {
                    throw new IOException("Not a UMC armor mesh (version 1)");
                }
                int count = in.readInt();
                float[][] parts = new float[count][];
                for (int p = 0; p < count; p++) {
                    float[] data = new float[in.readInt() * 8];
                    for (int i = 0; i < data.length; i++) {
                        data[i] = in.readFloat();
                    }
                    parts[p] = data;
                }
                return new Mesh(parts);
            }
        }

        /** Loads {@code umc:<path>} from the resource packs, or null (logged) if it is missing or broken. */
        public static Mesh load(String path) {
            ResourceLocation id = ResourceLocation.fromNamespaceAndPath(UltimateModCompats.MODID, path);
            try (InputStream stream = Minecraft.getInstance().getResourceManager().open(id)) {
                return read(stream);
            } catch (IOException | RuntimeException e) {
                LOGGER.error("Could not load the armor mesh {}", id, e);
                return null;
            }
        }

        void draw(int part, PoseStack.Pose pose, VertexConsumer consumer, int light, int overlay, int color) {
            if (part >= this.parts.length) {
                return;
            }
            float[] d = this.parts[part];
            // The entity render types draw quads: each triangle is sent as a quad with its last corner repeated.
            for (int t = 0; t < d.length; t += 24) {
                for (int k = 0; k < 4; k++) {
                    int v = t + Math.min(k, 2) * 8;
                    consumer.addVertex(pose, d[v] / 16.0F, d[v + 1] / 16.0F, d[v + 2] / 16.0F)
                            .setColor(color)
                            .setUv(d[v + 6], d[v + 7])
                            .setOverlay(overlay)
                            .setLight(light)
                            .setNormal(pose, d[v + 3], d[v + 4], d[v + 5]);
                }
            }
        }
    }
}
