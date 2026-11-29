package nadiendev.umc.mutants.bosses.twilight.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import nadiendev.umc.mutants.bosses.client.MutantBossRenderer;
import nadiendev.umc.mutants.bosses.common.BossPart;
import nadiendev.umc.mutants.bosses.twilight.MutantNaga;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;

/** Draws the Titanic Serpent's head like any boss, then each of its ring hitboxes with the ring model. */
public class NagaRenderer extends MutantBossRenderer<MutantNaga, NagaModels.Head> {

    private final NagaModels.Ring ring;

    public NagaRenderer(EntityRendererProvider.Context context) {
        super(context, new NagaModels.Head(context.bakeLayer(TwilightBossesClient.NAGA_HEAD)), "mutant_naga", 2.0F, 2.0F, true);
        this.ring = new NagaModels.Ring(context.bakeLayer(TwilightBossesClient.NAGA_RING));
    }

    @Override
    public void render(MutantNaga naga, float yaw, float partialTick, PoseStack poseStack, MultiBufferSource buffers, int light) {
        super.render(naga, yaw, partialTick, poseStack, buffers, light);
        double x = Mth.lerp(partialTick, naga.xo, naga.getX());
        double y = Mth.lerp(partialTick, naga.yo, naga.getY());
        double z = Mth.lerp(partialTick, naga.zo, naga.getZ());
        int overlay = LivingEntityRenderer.getOverlayCoords(naga, 0.0F);
        RenderType type = RenderType.entityCutoutNoCull(this.getTextureLocation(naga));
        this.ring.setupAnim(naga, 0, 0, naga.tickCount + partialTick, 0, 0);
        for (int i = 0; i < MutantNaga.RINGS; i++) {
            BossPart part = naga.ring(i);
            poseStack.pushPose();
            poseStack.translate(Mth.lerp(partialTick, part.xo, part.getX()) - x, Mth.lerp(partialTick, part.yo, part.getY()) - y,
                    Mth.lerp(partialTick, part.zo, part.getZ()) - z);
            poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - part.getYRot()));
            float size = 2.0F * (1.0F - i * 0.025F);
            poseStack.scale(-size, -size, size);
            poseStack.translate(0.0F, -1.501F, 0.0F);
            this.ring.renderToBuffer(poseStack, buffers.getBuffer(type), light, overlay == 0 ? OverlayTexture.NO_OVERLAY : overlay, 0xFFFFFFFF);
            poseStack.popPose();
        }
    }
}
