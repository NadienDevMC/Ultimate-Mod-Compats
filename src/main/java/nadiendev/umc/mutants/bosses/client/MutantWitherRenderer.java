package nadiendev.umc.mutants.bosses.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import nadiendev.umc.UltimateModCompats;
import nadiendev.umc.mutants.bosses.wither.MutantWither;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/**
 * Renders the Mutant Wither ("El Coloso del Vacio") with the animated Wither Storm mesh, always playing its loop.
 * <p>
 * Model: "Wither Storm Boss" by bppark (https://sketchfab.com/3d-models/wither-storm-boss-ee1b6a720d3148a69958e58b08c00b6a),
 * licensed under CC-BY-4.0. Converted with {@code tools/modelos/bbmodel_to_umcanim.js}.
 */
public class MutantWitherRenderer extends EntityRenderer<MutantWither> {

    public static final AnimatedMeshLoader MODEL = new AnimatedMeshLoader(
            ResourceLocation.fromNamespaceAndPath(UltimateModCompats.MODID, "models/entity/wither_storm.bin"));

    /** Blockbench pixels -> blocks: 0.65 / 16 gives a model about 5.8 blocks wide and 5 blocks tall. */
    private static final float SCALE = 0.65F / 16.0F;
    /** Lowest point of the animated mesh and the centre of its body, in Blockbench pixels. */
    private static final float BOTTOM_Y = 60.0F, CENTER_X = 4.0F, CENTER_Z = 15.0F;

    private ResourceLocation[] textures = new ResourceLocation[0];

    public MutantWitherRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 2.5F;
    }

    @Override
    public void render(MutantWither entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource buffers, int light) {
        AnimatedMeshModel model = MODEL.get();
        if (model != null && !entity.isInvisible()) {
            if (this.textures.length != model.textureCount()) {
                this.textures = new ResourceLocation[model.textureCount()];
                for (int i = 0; i < this.textures.length; i++) {
                    this.textures[i] = ResourceLocation.fromNamespaceAndPath(UltimateModCompats.MODID,
                            "textures/entity/wither_storm/" + model.textureNames[i] + ".png");
                }
            }
            poseStack.pushPose();
            // The mesh faces +Z, the direction an entity with yaw 0 looks at.
            poseStack.mulPose(Axis.YP.rotationDegrees(-Mth.rotLerp(partialTick, entity.yBodyRotO, entity.yBodyRot)));
            poseStack.scale(SCALE, SCALE, SCALE);
            poseStack.translate(-CENTER_X, -BOTTOM_Y, -CENTER_Z);
            model.pose((entity.tickCount + partialTick) / 20.0F);
            int overlay = LivingEntityRenderer.getOverlayCoords(entity, 0.0F);
            int glowAlpha = entity.deathTime <= 0 ? 255 : Math.max(0, 255 - entity.deathTime * 4);
            PoseStack.Pose pose = poseStack.last();
            for (int t = 0; t < this.textures.length; t++) {
                if (model.emissive[t]) {
                    if (glowAlpha > 0) {
                        model.render(pose, buffers.getBuffer(RenderType.entityTranslucentEmissive(this.textures[t])), t,
                                glowAlpha << 24 | 0xFFFFFF, LightTexture.FULL_BRIGHT, overlay);
                    }
                } else {
                    model.render(pose, buffers.getBuffer(RenderType.entityCutoutNoCull(this.textures[t])), t, 0xFFFFFFFF, light, overlay);
                }
            }
            poseStack.popPose();
        }
        super.render(entity, entityYaw, partialTick, poseStack, buffers, light);
    }

    @Override
    public boolean shouldRender(MutantWither entity, Frustum frustum, double camX, double camY, double camZ) {
        if (!entity.shouldRender(camX, camY, camZ)) {
            return false;
        }
        // The tentacles reach well outside the 3 x 5 hitbox.
        return entity.noCulling || frustum.isVisible(entity.getBoundingBoxForCulling().inflate(3.0, 1.5, 3.0));
    }

    @Override
    public ResourceLocation getTextureLocation(MutantWither entity) {
        return this.textures.length > 0 ? this.textures[0]
                : ResourceLocation.fromNamespaceAndPath(UltimateModCompats.MODID, "textures/entity/wither_storm/material_0_basecolor_tiled9x9.png");
    }
}
