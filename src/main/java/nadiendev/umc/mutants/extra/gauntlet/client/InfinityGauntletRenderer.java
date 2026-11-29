package nadiendev.umc.mutants.extra.gauntlet.client;

import com.mojang.blaze3d.vertex.PoseStack;
import nadiendev.umc.mutants.bosses.client.StaticMesh;
import nadiendev.umc.mutants.extra.gauntlet.GauntletItems;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;

/**
 * Draws the Infinity Gauntlet with the exact mesh of the source model and its original 512x512 texture (the gems of the
 * texture are separate parts: only the stones set in the gauntlet are drawn, an empty socket shows the bare socket). For
 * 0.6 s after a snap the hand, thumb and fingers follow the "snap" animation of {@code infinity_gauntlet_rigged.bbmodel}
 * (exported into the mesh file). Used for the item (GUI, ground, frames, held) and for the gauntlet worn on the arm
 * ({@link GauntletWornRenderer}). The item model is {@code builtin/entity}; the mesh origin is the middle of the palm.
 */
public final class InfinityGauntletRenderer extends BlockEntityWithoutLevelRenderer {

    public static final IClientItemExtensions EXTENSION = new IClientItemExtensions() {
        @Override
        public BlockEntityWithoutLevelRenderer getCustomRenderer() {
            return instance();
        }
    };

    private static InfinityGauntletRenderer instance;

    private InfinityGauntletRenderer() {
        super(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels());
    }

    private static InfinityGauntletRenderer instance() {
        if (instance == null) {
            instance = new InfinityGauntletRenderer();
        }
        return instance;
    }

    @Override
    public void renderByItem(ItemStack stack, ItemDisplayContext context, PoseStack poseStack, MultiBufferSource buffers, int light, int overlay) {
        StaticMesh mesh = GauntletClient.GAUNTLET.get();
        if (mesh != null) {
            drawMesh(mesh, stack, poseStack, buffers, light, overlay);
        }
    }

    /** The mesh in the current pose (mesh space 0..1), with the snap animation and only the gems of the stones set. */
    static void drawMesh(StaticMesh mesh, ItemStack stack, PoseStack poseStack, MultiBufferSource buffers, int light, int overlay) {
        StaticMesh.Animation snap = mesh.animation("snap");
        float t = GauntletClient.snapSeconds(stack);
        boolean playing = snap != null && t >= 0.0F && t <= snap.length();
        int stones = GauntletItems.stones(stack);
        mesh.render(poseStack, buffers, light, overlay, stack.hasFoil(), playing ? snap : null, t, part -> {
            if (!part.startsWith("gem_")) {
                return true;
            }
            for (int i = 0; i < GauntletItems.STONES.length; i++) {
                if (part.equals("gem_" + GauntletItems.STONES[i])) {
                    return (stones & 1 << i) != 0;
                }
            }
            return true;
        });
    }
}
