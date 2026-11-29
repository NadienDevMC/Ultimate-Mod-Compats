package nadiendev.umc.mutants.bosses.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.io.BufferedInputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.zip.GZIPInputStream;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

/**
 * A triangle mesh split into bones with one looping bone animation, loaded from the compact asset written by
 * {@code tools/modelos/bbmodel_to_umcanim.js} (Blockbench "free" models, which GeckoLib cannot render).
 * <p>
 * Bone transform, exactly as Blockbench previews it:
 * {@code M(bone) = M(parent) * T(pivot - parentPivot + position) * Rz * Ry * Rx}, vertices stored relative to the
 * bone pivot. Rotation signs are already converted to this convention by the converter.
 * <p>
 * Procedural animation (for static models, or on top of the loop): before {@link #pose(float)} a renderer may add extra
 * bone transforms with {@link #rotateBone} / {@link #translateBone}; they are applied in the bone's own frame after its
 * animated rotation, so children follow, and they stay until {@link #clearExtras()}. A model is shared by every entity
 * that uses it, so a renderer that moves bones clears them for every entity it draws. Without extras nothing changes.
 * <p>
 * Not thread safe: the pose buffers are reused on every render call (rendering happens on the render thread only).
 */
public final class AnimatedMeshModel {

    private static final int MAGIC = 0x554D4341;

    /** One texture's triangles of one bone, with precomputed bone-local vertex data. */
    private record Section(int texture, float[] positions, float[] uvs, float[] normals, char[] indices) {
    }

    public final String[] textureNames;
    public final boolean[] emissive;
    private final int[] parents;
    private final float[] pivots;
    private final String[] boneNames;
    private final Section[][] sections;
    public final float length;
    private final float fps;
    private final int frames;
    private final int[] channelBones;
    private final boolean[] channelRotation;
    private final float[][] channelValues;

    private final Matrix4f[] boneMatrices;
    private final float[] rotations;
    private final float[] positions;
    private final Matrix4f vertexMatrix = new Matrix4f();
    private final Matrix3f normalMatrix = new Matrix3f();
    private final Matrix3f boneRotation = new Matrix3f();
    /** Extra bone-local transforms of the procedural animation; null until the first one is set. */
    private final Matrix4f[] extras;
    private final boolean[] hasExtra;
    private final Matrix4f scratch = new Matrix4f();

    private AnimatedMeshModel(DataInputStream in) throws IOException {
        if (in.readInt() != MAGIC || in.readInt() != 1) {
            throw new IOException("Not a UMC animated mesh (version 1)");
        }
        float posScale = in.readFloat();
        int textureCount = in.readInt();
        this.textureNames = new String[textureCount];
        this.emissive = new boolean[textureCount];
        for (int i = 0; i < textureCount; i++) {
            this.textureNames[i] = in.readUTF();
            this.emissive[i] = in.readBoolean();
        }
        int boneCount = in.readInt();
        this.parents = new int[boneCount];
        this.pivots = new float[boneCount * 3];
        this.boneNames = new String[boneCount];
        for (int i = 0; i < boneCount; i++) {
            this.boneNames[i] = in.readUTF();
            this.parents[i] = in.readInt();
            if (this.parents[i] >= i) {
                throw new IOException("Bone " + i + " comes before its parent");
            }
            for (int j = 0; j < 3; j++) {
                this.pivots[i * 3 + j] = in.readFloat();
            }
        }
        this.sections = new Section[boneCount][];
        for (int b = 0; b < boneCount; b++) {
            Section[] list = new Section[in.readInt()];
            for (int s = 0; s < list.length; s++) {
                int texture = in.readByte();
                int vertices = in.readInt();
                float[] pos = new float[vertices * 3];
                float[] uv = new float[vertices * 2];
                float[] normal = new float[vertices * 3];
                for (int v = 0; v < vertices; v++) {
                    for (int j = 0; j < 3; j++) {
                        pos[v * 3 + j] = in.readShort() / posScale;
                    }
                    uv[v * 2] = in.readChar() / 65535.0F;
                    uv[v * 2 + 1] = in.readChar() / 65535.0F;
                    float nx = in.readByte(), ny = in.readByte(), nz = in.readByte();
                    float len = (float) Math.sqrt(nx * nx + ny * ny + nz * nz);
                    if (len < 1.0E-4F) {
                        len = 1.0F;
                        ny = 1.0F;
                    }
                    normal[v * 3] = nx / len;
                    normal[v * 3 + 1] = ny / len;
                    normal[v * 3 + 2] = nz / len;
                }
                char[] indices = new char[in.readInt()];
                for (int i = 0; i < indices.length; i++) {
                    indices[i] = in.readChar();
                }
                list[s] = new Section(texture, pos, uv, normal, indices);
            }
            this.sections[b] = list;
        }
        this.length = in.readFloat();
        this.fps = in.readFloat();
        this.frames = in.readInt();
        int channels = in.readInt();
        this.channelBones = new int[channels];
        this.channelRotation = new boolean[channels];
        this.channelValues = new float[channels][];
        for (int c = 0; c < channels; c++) {
            this.channelBones[c] = in.readInt();
            this.channelRotation[c] = in.readByte() == 0;
            float[] values = new float[this.frames * 3];
            for (int i = 0; i < values.length; i++) {
                values[i] = in.readFloat();
            }
            this.channelValues[c] = values;
        }
        this.boneMatrices = new Matrix4f[boneCount];
        for (int i = 0; i < boneCount; i++) {
            this.boneMatrices[i] = new Matrix4f();
        }
        this.rotations = new float[boneCount * 3];
        this.positions = new float[boneCount * 3];
        this.extras = new Matrix4f[boneCount];
        this.hasExtra = new boolean[boneCount];
    }

    public static AnimatedMeshModel read(InputStream stream) throws IOException {
        try (DataInputStream in = new DataInputStream(new BufferedInputStream(new GZIPInputStream(stream)))) {
            return new AnimatedMeshModel(in);
        }
    }

    public int textureCount() {
        return this.textureNames.length;
    }

    public int boneCount() {
        return this.boneNames.length;
    }

    /** The index of the bone (Blockbench group) called {@code name}, or -1. Names are not unique in every model: first wins. */
    public int boneIndex(String name) {
        for (int i = 0; i < this.boneNames.length; i++) {
            if (this.boneNames[i].equals(name)) {
                return i;
            }
        }
        return -1;
    }

    /** Removes every extra bone transform (the model goes back to its plain loop / rest pose). */
    public void clearExtras() {
        java.util.Arrays.fill(this.hasExtra, false);
    }

    private Matrix4f extra(int bone) {
        if (this.extras[bone] == null) {
            this.extras[bone] = new Matrix4f();
        }
        if (!this.hasExtra[bone]) {
            this.extras[bone].identity();
            this.hasExtra[bone] = true;
        }
        return this.extras[bone];
    }

    /**
     * Turns {@code bone} (radians, applied as Rz * Ry * Rx like the animation) around the joint {@code (jx, jy, jz)}, given
     * in rest-pose model coordinates (Blockbench pixels after the converter's placement). Calls on the same bone compose:
     * the first call is the outermost one, so call a chain from the root down (shoulder, then elbow). Ignored for -1.
     */
    public void rotateBone(int bone, float jx, float jy, float jz, float rx, float ry, float rz) {
        if (bone < 0 || rx == 0.0F && ry == 0.0F && rz == 0.0F) {
            return;
        }
        // The bone frame has its origin on the pivot and (at rest) the model's axes.
        float dx = jx - this.pivots[bone * 3], dy = jy - this.pivots[bone * 3 + 1], dz = jz - this.pivots[bone * 3 + 2];
        this.extra(bone).mul(this.scratch.translation(dx, dy, dz).rotateZ(rz).rotateY(ry).rotateX(rx).translate(-dx, -dy, -dz));
    }

    /** Moves {@code bone} by {@code (x, y, z)} pixels in its own frame (after the earlier extras on it). Ignored for -1. */
    public void translateBone(int bone, float x, float y, float z) {
        if (bone < 0 || x == 0.0F && y == 0.0F && z == 0.0F) {
            return;
        }
        this.extra(bone).translate(x, y, z);
    }

    /** Poses every bone at {@code seconds} (wrapped into the loop), with linear interpolation between frames. */
    public void pose(float seconds) {
        float time = seconds % this.length;
        if (time < 0) {
            time += this.length;
        }
        float frame = Math.min(time * this.fps, this.frames - 1);
        int a = (int) frame;
        int b = Math.min(a + 1, this.frames - 1);
        float f = frame - a;
        java.util.Arrays.fill(this.rotations, 0.0F);
        java.util.Arrays.fill(this.positions, 0.0F);
        for (int c = 0; c < this.channelBones.length; c++) {
            float[] values = this.channelValues[c];
            float[] target = this.channelRotation[c] ? this.rotations : this.positions;
            int bone = this.channelBones[c] * 3;
            for (int j = 0; j < 3; j++) {
                float va = values[a * 3 + j];
                target[bone + j] = va + (values[b * 3 + j] - va) * f;
            }
        }
        for (int i = 0; i < this.parents.length; i++) {
            int p = this.parents[i];
            Matrix4f m = this.boneMatrices[i];
            float px = 0, py = 0, pz = 0;
            if (p < 0) {
                m.identity();
            } else {
                m.set(this.boneMatrices[p]);
                px = this.pivots[p * 3];
                py = this.pivots[p * 3 + 1];
                pz = this.pivots[p * 3 + 2];
            }
            m.translate(this.pivots[i * 3] - px + this.positions[i * 3],
                    this.pivots[i * 3 + 1] - py + this.positions[i * 3 + 1],
                    this.pivots[i * 3 + 2] - pz + this.positions[i * 3 + 2]);
            m.rotateZ(this.rotations[i * 3 + 2]).rotateY(this.rotations[i * 3 + 1]).rotateX(this.rotations[i * 3]);
            if (this.hasExtra[i]) {
                m.mul(this.extras[i]);
            }
        }
    }

    /**
     * Emits the triangles that use {@code texture} with the last {@link #pose(float)}, as quads whose last vertex is
     * repeated (entity render types draw quads). Coordinates are Blockbench pixels, transformed by the pose stack.
     */
    public void render(PoseStack.Pose pose, VertexConsumer consumer, int texture, int color, int light, int overlay) {
        for (int b = 0; b < this.sections.length; b++) {
            Section[] list = this.sections[b];
            if (list.length == 0) {
                continue;
            }
            Matrix4f bone = this.boneMatrices[b];
            Matrix4f m = this.vertexMatrix.set(pose.pose()).mul(bone);
            Matrix3f n = this.normalMatrix.set(pose.normal()).mul(bone.get3x3(this.boneRotation));
            for (Section section : list) {
                if (section.texture != texture) {
                    continue;
                }
                float[] pos = section.positions, uv = section.uvs, nor = section.normals;
                char[] indices = section.indices;
                for (int i = 0; i < indices.length; i += 3) {
                    for (int k = 0; k < 4; k++) {
                        int v = indices[i + Math.min(k, 2)];
                        float x = pos[v * 3], y = pos[v * 3 + 1], z = pos[v * 3 + 2];
                        float nx = nor[v * 3], ny = nor[v * 3 + 1], nz = nor[v * 3 + 2];
                        float tx = n.m00 * nx + n.m10 * ny + n.m20 * nz;
                        float ty = n.m01 * nx + n.m11 * ny + n.m21 * nz;
                        float tz = n.m02 * nx + n.m12 * ny + n.m22 * nz;
                        float len = (float) Math.sqrt(tx * tx + ty * ty + tz * tz);
                        if (len > 1.0E-6F) {
                            tx /= len;
                            ty /= len;
                            tz /= len;
                        }
                        consumer.addVertex(m.m00() * x + m.m10() * y + m.m20() * z + m.m30(),
                                m.m01() * x + m.m11() * y + m.m21() * z + m.m31(),
                                m.m02() * x + m.m12() * y + m.m22() * z + m.m32(),
                                color, uv[v * 2], uv[v * 2 + 1], overlay, light, tx, ty, tz);
                    }
                }
            }
        }
    }
}
