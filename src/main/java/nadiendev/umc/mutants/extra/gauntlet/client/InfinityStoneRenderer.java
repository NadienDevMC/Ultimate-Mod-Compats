package nadiendev.umc.mutants.extra.gauntlet.client;

import com.mojang.blaze3d.vertex.PoseStack;
import nadiendev.umc.mutants.bosses.client.StaticMesh;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;

/**
 * Draws an Infinity Stone with the exact mesh of its "LEGO &lt;X&gt; Stone" model and its exact translucent material
 * colour (a 1x1 palette texture). The item model is {@code builtin/entity}; the mesh is centred on its bounding box.
 */
public final class InfinityStoneRenderer extends BlockEntityWithoutLevelRenderer {

    private final StaticMesh.Loader mesh;

    private InfinityStoneRenderer(StaticMesh.Loader mesh) {
        super(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels());
        this.mesh = mesh;
    }

    static IClientItemExtensions extension(StaticMesh.Loader mesh) {
        return new IClientItemExtensions() {
            private InfinityStoneRenderer renderer;

            @Override
            public BlockEntityWithoutLevelRenderer getCustomRenderer() {
                if (this.renderer == null) {
                    this.renderer = new InfinityStoneRenderer(mesh);
                }
                return this.renderer;
            }
        };
    }

    @Override
    public void renderByItem(ItemStack stack, ItemDisplayContext context, PoseStack poseStack, MultiBufferSource buffers, int light, int overlay) {
        StaticMesh loaded = this.mesh.get();
        if (loaded != null) {
            loaded.render(poseStack.last(), buffers, light, overlay, stack.hasFoil());
        }
    }
}
