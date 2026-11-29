package nadiendev.umc.mutants.creatures.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import fuzs.mutantmonsters.client.renderer.entity.AlternateMobRenderer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Mob;

/**
 * Renders a mutant creature with the Mutant Monsters renderer: a fixed texture, a scale, a slow sideways death fall and
 * optionally full brightness for the burning ones.
 */
public class MutantCreatureRenderer<T extends Mob, M extends EntityModel<T>> extends AlternateMobRenderer<T, M> {

    private final ResourceLocation texture;
    private final float scale;
    private boolean fullBright;

    public MutantCreatureRenderer(EntityRendererProvider.Context context, M model, ResourceLocation texture, float scale, float shadow) {
        super(context, model, shadow);
        this.texture = texture;
        this.scale = scale;
    }

    /** Makes the mutant ignore the light around it, like blazes. */
    public MutantCreatureRenderer<T, M> fullBright() {
        this.fullBright = true;
        return this;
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
    protected int getBlockLightLevel(T entity, BlockPos pos) {
        return this.fullBright ? 15 : super.getBlockLightLevel(entity, pos);
    }

    @Override
    protected void setupRotations(T entity, PoseStack poseStack, float ageInTicks, float rotationYaw, float partialTick, float scale) {
        if (entity.deathTime > 0) {
            // Big mutants topple slowly, like the Mutant Monsters ones.
            poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - rotationYaw));
            float fall = Mth.sqrt(Math.min(1.0F, (entity.deathTime + partialTick - 1.0F) / 20.0F * 1.6F));
            poseStack.mulPose(Axis.ZP.rotationDegrees(fall * this.getFlipDegrees(entity)));
        } else {
            super.setupRotations(entity, poseStack, ageInTicks, rotationYaw, partialTick, scale);
        }
    }

    @Override
    protected float getFlipDegrees(T entity) {
        return 80.0F;
    }
}
