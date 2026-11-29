package nadiendev.umc.mutants.ultimatebosses.client;

import com.mojang.blaze3d.vertex.PoseStack;
import nadiendev.umc.UltimateModCompats;
import nadiendev.umc.mutants.ultimatebosses.MutantUBProfile;
import nadiendev.umc.mutants.ultimatebosses.entity.MutantUBBoss;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

/** Renders one mutant Ultimate Bosses boss with its body shape and its mutant skin. */
public class MutantUBRenderer extends MobRenderer<MutantUBBoss, MutantUBModel> {

    private final MutantUBProfile profile;
    private final ResourceLocation texture;

    public MutantUBRenderer(EntityRendererProvider.Context context, MutantUBProfile profile) {
        super(context, new MutantUBModel(context.bakeLayer(MutantUBClient.layer(profile.body())), profile.body()), 1.0F * profile.scale());
        this.profile = profile;
        this.texture = texture(profile);
    }

    /** {@code umc:textures/entity/ultimatebosses/mutant_<boss>.png} */
    public static ResourceLocation texture(MutantUBProfile profile) {
        return ResourceLocation.fromNamespaceAndPath(UltimateModCompats.MODID, "textures/entity/ultimatebosses/" + profile.mutantId() + ".png");
    }

    @Override
    public ResourceLocation getTextureLocation(MutantUBBoss entity) {
        return texture;
    }

    @Override
    protected void scale(MutantUBBoss entity, PoseStack poseStack, float partialTick) {
        float scale = profile.scale();
        poseStack.scale(scale, scale, scale);
    }

    @Override
    protected float getFlipDegrees(MutantUBBoss entity) {
        return 80.0F;
    }
}
