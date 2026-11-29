package nadiendev.umc.mutants.creatures.client.renderer;

import fuzs.mutantmonsters.client.renderer.entity.BodyPartRenderer;
import fuzs.mutantmonsters.client.renderer.entity.MutantSkeletonRenderer;
import fuzs.mutantmonsters.world.entity.MutantSkeletonBodyPart;
import fuzs.mutantmonsters.world.entity.mutant.MutantSkeleton;
import nadiendev.umc.UltimateModCompats;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

/** The Mutant Monsters Mutant Skeleton renderer (model, animations, crossbow) with the charred wither texture. */
public class MutantWitherSkeletonRenderer extends MutantSkeletonRenderer {

    public static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(UltimateModCompats.MODID,
            "textures/entity/mutant_wither_skeleton.png");

    public MutantWitherSkeletonRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public ResourceLocation getTextureLocation(MutantSkeleton entity) {
        return TEXTURE;
    }

    /** The bones a Mutant Wither Skeleton shatters into, drawn with the same texture. */
    public static class Part extends BodyPartRenderer {

        public Part(EntityRendererProvider.Context context) {
            super(context);
        }

        @Override
        public ResourceLocation getTextureLocation(MutantSkeletonBodyPart entity) {
            return TEXTURE;
        }
    }
}
