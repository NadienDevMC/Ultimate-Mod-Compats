package nadiendev.umc.mutants.bosses.client;

import com.mojang.blaze3d.vertex.PoseStack;
import nadiendev.umc.UltimateModCompats;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;

/**
 * Draws the Mjölnir from the user's Blockbench model ({@code mjolnir_thors_hammer.bbmodel}) with its exact mesh and the
 * original full-resolution textures. Used by Mutant Mjölnir and the Thunder Deal Mace (and the thrown hammer, through the
 * item renderer). The item models are {@code builtin/entity} with the display transforms; the mesh origin (block centre)
 * is the grip of the handle.
 */
public final class MjolnirItemRenderer extends BlockEntityWithoutLevelRenderer {

    public static final StaticMesh.Loader MESH = new StaticMesh.Loader(
            ResourceLocation.fromNamespaceAndPath(UltimateModCompats.MODID, "models/entity/mutant_mjolnir.bin"), "textures/entity/mutant_mjolnir/");

    /** The client extension to register on every item drawn as this hammer. */
    public static final IClientItemExtensions EXTENSION = new IClientItemExtensions() {
        @Override
        public BlockEntityWithoutLevelRenderer getCustomRenderer() {
            return instance();
        }
    };

    private static MjolnirItemRenderer instance;

    private MjolnirItemRenderer() {
        super(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels());
    }

    private static MjolnirItemRenderer instance() {
        if (instance == null) {
            instance = new MjolnirItemRenderer();
        }
        return instance;
    }

    @Override
    public void renderByItem(ItemStack stack, ItemDisplayContext context, PoseStack poseStack, MultiBufferSource buffers, int light, int overlay) {
        StaticMesh mesh = MESH.get();
        if (mesh != null) {
            mesh.render(poseStack.last(), buffers, light, overlay, stack.hasFoil());
        }
    }
}
