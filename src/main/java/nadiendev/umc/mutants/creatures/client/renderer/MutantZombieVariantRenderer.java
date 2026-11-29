package nadiendev.umc.mutants.creatures.client.renderer;

import fuzs.mutantmonsters.client.init.ClientModRegistry;
import fuzs.mutantmonsters.client.renderer.entity.MutantZombieRenderer;
import fuzs.mutantmonsters.world.entity.mutant.MutantZombie;
import nadiendev.umc.mutants.creatures.client.model.MutantZombieVariantModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

/**
 * The Mutant Monsters Mutant Zombie renderer (scale, offset, death fall, revive and fade) with the variant's own
 * texture and the model that also poses its special attacks.
 */
public class MutantZombieVariantRenderer extends MutantZombieRenderer {

    private final ResourceLocation texture;

    public MutantZombieVariantRenderer(EntityRendererProvider.Context context, ResourceLocation texture) {
        super(context);
        this.model = new MutantZombieVariantModel(context.bakeLayer(ClientModRegistry.MUTANT_ZOMBIE));
        this.texture = texture;
    }

    @Override
    public ResourceLocation getTextureLocation(MutantZombie entity) {
        return this.texture;
    }
}
