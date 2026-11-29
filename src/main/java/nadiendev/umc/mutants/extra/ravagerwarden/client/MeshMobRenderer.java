package nadiendev.umc.mutants.extra.ravagerwarden.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import nadiendev.umc.UltimateModCompats;
import nadiendev.umc.mutants.bosses.client.AnimatedMeshLoader;
import nadiendev.umc.mutants.bosses.client.AnimatedMeshModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Mob;

/**
 * Draws a static Blockbench mesh ({@link AnimatedMeshModel}, written by {@code tools/modelos/bbmodel_to_umcanim.js}) for
 * a mob and animates it in code: every frame the subclass turns named bones ({@link #animate}) on top of the rest pose.
 * The mesh faces +Z and stands on y = 0 at the entity's position (the converter's {@code --center} / {@code --yaw}).
 */
public abstract class MeshMobRenderer<T extends Mob> extends EntityRenderer<T> {

    private final AnimatedMeshLoader loader;
    private final String textureFolder;
    /** Blockbench pixels to blocks. */
    private final float scale;
    private final String[] boneNames;
    private ResourceLocation[] textures = new ResourceLocation[0];
    private AnimatedMeshModel bonesOf;
    /** Index of every name of {@link #boneNames} in the loaded model (-1 when missing). */
    protected int[] bones = new int[0];

    protected MeshMobRenderer(EntityRendererProvider.Context context, AnimatedMeshLoader loader, String textureFolder, float scale,
            float shadow, String... boneNames) {
        super(context);
        this.loader = loader;
        this.textureFolder = textureFolder;
        this.scale = scale;
        this.boneNames = boneNames;
        this.shadowRadius = shadow;
    }

    /**
     * Sets this frame's procedural pose: bone turns on {@code model} (indices from {@link #bones}) and, in Blockbench
     * pixels, whole-body moves on {@code poseStack}. {@code age} is ticks plus partial tick.
     */
    protected abstract void animate(T entity, AnimatedMeshModel model, PoseStack poseStack, float partialTick, float age);

    /** The render type of texture {@code index} (by default the opaque cutout entity type). */
    protected RenderType renderType(AnimatedMeshModel model, int index, ResourceLocation texture) {
        return RenderType.entityCutoutNoCull(texture);
    }

    /** The colour (ARGB) of texture {@code index}. */
    protected int color(T entity, AnimatedMeshModel model, int index, float partialTick) {
        return 0xFFFFFFFF;
    }

    /** The packed light of texture {@code index}. */
    protected int light(T entity, AnimatedMeshModel model, int index, int light) {
        return light;
    }

    @Override
    public void render(T entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource buffers, int light) {
        AnimatedMeshModel model = this.loader.get();
        if (model != null && !entity.isInvisible()) {
            this.resolve(model);
            float age = entity.tickCount + partialTick;
            poseStack.pushPose();
            poseStack.mulPose(Axis.YP.rotationDegrees(-Mth.rotLerp(partialTick, entity.yBodyRotO, entity.yBodyRot)));
            if (entity.deathTime > 0) {
                // The vanilla death fall, sideways.
                float fall = Math.min(1.0F, Mth.sqrt((entity.deathTime + partialTick - 1.0F) / 20.0F * 1.6F));
                poseStack.mulPose(Axis.ZP.rotationDegrees(fall * 90.0F));
            }
            poseStack.scale(this.scale, this.scale, this.scale);
            model.clearExtras();
            try {
                this.animate(entity, model, poseStack, partialTick, age);
                model.pose(0.0F);
            } finally {
                model.clearExtras();
            }
            int overlay = LivingEntityRenderer.getOverlayCoords(entity, 0.0F);
            PoseStack.Pose pose = poseStack.last();
            for (int t = 0; t < this.textures.length; t++) {
                model.render(pose, buffers.getBuffer(this.renderType(model, t, this.textures[t])), t,
                        this.color(entity, model, t, partialTick), this.light(entity, model, t, light), overlay);
            }
            poseStack.popPose();
        }
        super.render(entity, entityYaw, partialTick, poseStack, buffers, light);
    }

    private void resolve(AnimatedMeshModel model) {
        if (this.textures.length != model.textureCount() || this.bonesOf != model) {
            this.textures = new ResourceLocation[model.textureCount()];
            for (int i = 0; i < this.textures.length; i++) {
                this.textures[i] = ResourceLocation.fromNamespaceAndPath(UltimateModCompats.MODID,
                        "textures/entity/" + this.textureFolder + "/" + model.textureNames[i] + ".png");
            }
            this.bones = new int[this.boneNames.length];
            for (int i = 0; i < this.bones.length; i++) {
                this.bones[i] = model.boneIndex(this.boneNames[i]);
            }
            this.bonesOf = model;
        }
    }

    @Override
    public boolean shouldRender(T entity, Frustum frustum, double camX, double camY, double camZ) {
        if (!entity.shouldRender(camX, camY, camZ)) {
            return false;
        }
        return entity.noCulling || frustum.isVisible(entity.getBoundingBoxForCulling());
    }

    @Override
    public ResourceLocation getTextureLocation(T entity) {
        return this.textures.length > 0 ? this.textures[0]
                : ResourceLocation.fromNamespaceAndPath(UltimateModCompats.MODID, "textures/entity/" + this.textureFolder + "/missing.png");
    }

    // ------------------------------------------------------------------------------------------------------- helpers

    /** Turns {@code poseStack} (in Blockbench pixels) by {@code rx} (radians) around the X axis through {@code (0, y, z)}. */
    protected static void pitchAround(PoseStack poseStack, float y, float z, float rx) {
        if (rx != 0.0F) {
            poseStack.translate(0.0F, y, z);
            poseStack.mulPose(Axis.XP.rotation(rx));
            poseStack.translate(0.0F, -y, -z);
        }
    }

    /** {@code 0} to {@code 1} as {@code t} goes from {@code from} to {@code to}, eased in and out. */
    protected static float ramp(float t, float from, float to) {
        float x = Mth.clamp((t - from) / (to - from), 0.0F, 1.0F);
        return x * x * (3.0F - 2.0F * x);
    }

    /** Head yaw relative to the body, in radians, clamped to {@code limit} degrees. */
    protected static float headYaw(Mob entity, float partialTick, float limit) {
        float yaw = Mth.wrapDegrees(Mth.rotLerp(partialTick, entity.yHeadRotO, entity.yHeadRot)
                - Mth.rotLerp(partialTick, entity.yBodyRotO, entity.yBodyRot));
        return Mth.clamp(yaw, -limit, limit) * Mth.DEG_TO_RAD;
    }

    protected static float headPitch(Mob entity, float partialTick) {
        return Mth.lerp(partialTick, entity.xRotO, entity.getXRot()) * Mth.DEG_TO_RAD;
    }
}
