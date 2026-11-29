package nadiendev.umc.mutants.bosses.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import javax.annotation.Nullable;
import nadiendev.umc.UltimateModCompats;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Mob;

/**
 * The renderer of the mutant bosses: one model scaled up like Mutant Monsters does, with an optional glowing layer
 * ({@code <texture>_glow.png}) for eyes, cores and runes. Bosses do not flip over when they die.
 */
public class MutantBossRenderer<T extends Mob, M extends EntityModel<T>> extends MobRenderer<T, M> {

    private final ResourceLocation texture;
    private final float scale;

    public MutantBossRenderer(EntityRendererProvider.Context context, M model, String texture, float scale, float shadow, boolean glow) {
        super(context, model, shadow);
        this.texture = texture(texture);
        this.scale = scale;
        if (glow) {
            this.addLayer(new GlowLayer<>(this, texture(texture + "_glow")));
        }
    }

    public static ResourceLocation texture(String name) {
        return ResourceLocation.fromNamespaceAndPath(UltimateModCompats.MODID, "textures/entity/mutant/" + name + ".png");
    }

    @Override
    public ResourceLocation getTextureLocation(T entity) {
        return this.texture;
    }

    @Override
    protected void scale(T entity, PoseStack poseStack, float partialTick) {
        poseStack.scale(this.scale, this.scale, this.scale);
    }

    @Override
    protected float getFlipDegrees(T entity) {
        return 0.0F;
    }

    /** Draws the model again with an emissive texture. */
    public static class GlowLayer<T extends Mob, M extends EntityModel<T>> extends RenderLayer<T, M> {

        private final RenderType renderType;

        public GlowLayer(RenderLayerParent<T, M> parent, ResourceLocation texture) {
            super(parent);
            this.renderType = RenderType.eyes(texture);
        }

        @Override
        public void render(PoseStack poseStack, MultiBufferSource buffers, int light, T entity, float limbSwing, float limbSwingAmount,
                           float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
            if (entity.isInvisible()) {
                return;
            }
            VertexConsumer consumer = buffers.getBuffer(this.renderType);
            this.getParentModel().renderToBuffer(poseStack, consumer, 0xF00000, OverlayTexture.NO_OVERLAY, glowColor(entity));
        }

        /** Dims the glow while the boss dies. */
        protected int glowColor(@Nullable T entity) {
            if (entity == null || entity.deathTime <= 0) {
                return 0xFFFFFFFF;
            }
            int a = Math.max(0, 255 - entity.deathTime * 4);
            return a << 24 | 0xFFFFFF;
        }
    }
}
