package nadiendev.umc.mutants.extra.gauntlet.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import nadiendev.umc.mutants.bosses.client.StaticMesh;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.PlayerSkin;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RenderHandEvent;

/**
 * The Infinity Gauntlet is worn in the chestplate slot and drawn on the player's off-hand arm (the left arm of a
 * right-handed player), with the arm inside it, following the arm pose. Third person: a layer on both player models;
 * first person: the vanilla bare off-hand arm with the glove around it, while the off hand is empty. The mesh is
 * a right glove; on the left arm it is drawn mirrored, so it is a left glove.
 */
public final class GauntletWornRenderer {

    /**
     * The arm goes inside the glove: at 1.2 the hollow palm and cuff enclose the 4 x 4 pixel arm (checked with a software
     * render from the front, back, both sides and above: no skin shows through the glove, only inside the cuff opening).
     * The middle of the palm is at the end of the arm (the player's hand), the cuff opening a little above the shoulder
     * and the fingers past the hand.
     */
    private static final float SCALE = 1.2F;
    /** Arm-space position (pixels from the shoulder pivot) of the middle of the palm; X is towards the outside of the arm. */
    private static final float PALM_OUT = 0.9F;
    private static final float PALM_Y = 10.0F;
    private static final float PALM_Z = 0.3F;

    private GauntletWornRenderer() {
    }

    static void addLayers(EntityRenderersEvent.AddLayers event) {
        for (PlayerSkin.Model skin : event.getSkins()) {
            EntityRenderer<? extends net.minecraft.world.entity.player.Player> renderer = event.getSkin(skin);
            if (renderer instanceof PlayerRenderer player) {
                player.addLayer(new Layer(player));
            }
        }
    }

    /**
     * Draws the glove in the space of an arm model part (origin at the shoulder pivot, +Y down the arm): fingers down past
     * the hand, back of the hand outwards, thumb forwards, the arm inside it.
     */
    static void drawOnArm(PoseStack poseStack, MultiBufferSource buffers, int light, ItemStack stack, HumanoidArm arm) {
        StaticMesh mesh = GauntletClient.GAUNTLET.get();
        if (mesh == null) {
            return;
        }
        float side = arm == HumanoidArm.RIGHT ? 1.0F : -1.0F;
        poseStack.pushPose();
        poseStack.translate(-side * PALM_OUT / 16.0F, PALM_Y / 16.0F, PALM_Z / 16.0F);
        poseStack.mulPose(Axis.YP.rotationDegrees(-90.0F * side));
        poseStack.scale(SCALE * side, SCALE, SCALE);
        poseStack.translate(-0.5F, -0.5F, -0.5F);
        InfinityGauntletRenderer.drawMesh(mesh, stack, poseStack, buffers, light, OverlayTexture.NO_OVERLAY);
        poseStack.popPose();
    }

    /** First person: the bare off-hand arm (vanilla transforms) inside the gauntlet, raised while charging and snapping. */
    static void onRenderHand(RenderHandEvent event) {
        AbstractClientPlayer player = Minecraft.getInstance().player;
        ItemStack stack = player == null ? null : GauntletClient.worn(player);
        if (stack == null || event.getHand() != InteractionHand.OFF_HAND || !event.getItemStack().isEmpty() || player.isInvisible()) {
            return;
        }
        event.setCanceled(true);
        HumanoidArm arm = GauntletClient.wornArm(player);
        PoseStack poseStack = event.getPoseStack();
        float raise = GauntletClient.raise(stack, event.getPartialTick());
        float swing = event.getSwingProgress();
        float equip = event.getEquipProgress();
        float f = arm == HumanoidArm.RIGHT ? 1.0F : -1.0F;
        poseStack.pushPose();
        poseStack.translate(-f * 0.25F * raise, 0.3F * raise, 0.0F);
        // ItemInHandRenderer.renderPlayerArm
        float f1 = Mth.sqrt(swing);
        poseStack.translate(f * (-0.3F * Mth.sin(f1 * Mth.PI) + 0.64000005F), 0.4F * Mth.sin(f1 * Mth.PI * 2.0F) - 0.6F + equip * -0.6F,
                -0.4F * Mth.sin(swing * Mth.PI) - 0.71999997F);
        poseStack.mulPose(Axis.YP.rotationDegrees(f * 45.0F));
        poseStack.mulPose(Axis.YP.rotationDegrees(f * Mth.sin(f1 * Mth.PI) * 70.0F));
        poseStack.mulPose(Axis.ZP.rotationDegrees(f * Mth.sin(swing * swing * Mth.PI) * -20.0F));
        poseStack.translate(f * -1.0F, 3.6F, 3.5F);
        poseStack.mulPose(Axis.ZP.rotationDegrees(f * 120.0F));
        poseStack.mulPose(Axis.XP.rotationDegrees(200.0F));
        poseStack.mulPose(Axis.YP.rotationDegrees(f * -135.0F));
        poseStack.translate(f * 5.6F, 0.0F, 0.0F);
        PlayerRenderer renderer = (PlayerRenderer) Minecraft.getInstance().getEntityRenderDispatcher().getRenderer(player);
        if (arm == HumanoidArm.RIGHT) {
            renderer.renderRightHand(poseStack, event.getMultiBufferSource(), event.getPackedLight(), player);
        } else {
            renderer.renderLeftHand(poseStack, event.getMultiBufferSource(), event.getPackedLight(), player);
        }
        PlayerModel<AbstractClientPlayer> model = renderer.getModel();
        (arm == HumanoidArm.RIGHT ? model.rightArm : model.leftArm).translateAndRotate(poseStack);
        drawOnArm(poseStack, event.getMultiBufferSource(), event.getPackedLight(), stack, arm);
        poseStack.popPose();
    }

    /** Third person: the glove on the off-hand arm while the gauntlet is worn in the chestplate slot. */
    private static final class Layer extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {

        Layer(RenderLayerParent<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> parent) {
            super(parent);
        }

        @Override
        public void render(PoseStack poseStack, MultiBufferSource buffers, int light, AbstractClientPlayer player, float limbSwing,
                float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
            if (player.isInvisible()) {
                return;
            }
            ItemStack stack = GauntletClient.worn(player);
            if (stack == null) {
                return;
            }
            HumanoidArm arm = GauntletClient.wornArm(player);
            ModelPart part = arm == HumanoidArm.RIGHT ? this.getParentModel().rightArm : this.getParentModel().leftArm;
            poseStack.pushPose();
            part.translateAndRotate(poseStack);
            drawOnArm(poseStack, buffers, light, stack, arm);
            poseStack.popPose();
        }
    }
}
