package nadiendev.umc.mutants.creatures.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import fuzs.mutantmonsters.world.entity.AnimatedEntity;
import fuzs.mutantmonsters.world.entity.EntityAnimation;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;

/**
 * The base of the mutant creature models: Java models built like the Mutant Monsters ones, with every pose written
 * by hand in {@code setupAnim} from the synced animation and its tick.
 */
public abstract class MutantCreatureModel<T extends LivingEntity & AnimatedEntity> extends EntityModel<T> {

    protected static final float PI = Mth.PI;
    protected final ModelPart root;
    protected float partialTick;

    protected MutantCreatureModel(ModelPart root) {
        this.root = root;
    }

    @Override
    public void prepareMobModel(T entity, float limbSwing, float limbSwingAmount, float partialTick) {
        this.partialTick = partialTick;
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int packedLight, int packedOverlay, int color) {
        this.root.render(poseStack, buffer, packedLight, packedOverlay, color);
    }

    /** Puts every part back in the pose of its layer definition, the hunched rest pose. */
    protected void reset() {
        this.root.getAllParts().forEach(part -> {
            part.resetPose();
            part.xScale = 1.0F;
            part.yScale = 1.0F;
            part.zScale = 1.0F;
        });
    }

    /** The common walk and look of the mutants, shared by the models. */
    protected static float walk(float limbSwing, float limbSwingAmount, float speed, float phase) {
        return Mth.sin(limbSwing * speed + phase) * limbSwingAmount;
    }

    /** The tick of the animation with the partial tick, or -1 when {@code animation} is not playing. */
    protected float time(T entity, EntityAnimation animation) {
        return entity.getAnimation() == animation ? entity.getAnimationTick() + this.partialTick : -1.0F;
    }

    /** Eases from 0 at tick {@code from} to 1 at tick {@code to}. */
    protected static float ramp(float time, float from, float to) {
        if (time < from) {
            return 0.0F;
        }
        if (time >= to) {
            return 1.0F;
        }
        return Mth.sin((time - from) / (to - from) * PI * 0.5F);
    }

    /** Rises from 0 to 1 between {@code a} and {@code b}, holds until {@code c} and falls back to 0 at {@code d}. */
    protected static float pose(float time, float a, float b, float c, float d) {
        if (time < 0.0F) {
            return 0.0F;
        }
        if (time < b) {
            return ramp(time, a, b);
        }
        if (time < c) {
            return 1.0F;
        }
        return 1.0F - ramp(time, c, d);
    }

    /** A quick strike: winds up to {@code -1} until {@code hit}, swings to 1 at the hit and settles at {@code end}. */
    protected static float swing(float time, float windup, float hit, float end) {
        if (time < 0.0F) {
            return 0.0F;
        }
        if (time < windup) {
            return -ramp(time, 0.0F, windup);
        }
        if (time < hit) {
            float f = (time - windup) / (hit - windup);
            return -1.0F + 2.0F * f * f;
        }
        return 1.0F - ramp(time, hit, end);
    }

    protected static void rotate(ModelPart part, float x, float y, float z) {
        part.xRot += x;
        part.yRot += y;
        part.zRot += z;
    }

    protected static void set(ModelPart part, float x, float y, float z) {
        part.xRot = x;
        part.yRot = y;
        part.zRot = z;
    }
}
