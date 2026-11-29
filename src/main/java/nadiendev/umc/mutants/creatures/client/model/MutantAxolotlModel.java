package nadiendev.umc.mutants.creatures.client.model;

import nadiendev.umc.mutants.creatures.entity.MutantAxolotl;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

/**
 * Mutant Axolotl: a long heavy axolotl with a wide head, a jaw that opens, two pairs of side gills over a crest gill,
 * sprawled legs with thick forelegs and a long finned tail that whips.
 */
public class MutantAxolotlModel extends MutantCreatureModel<MutantAxolotl> {

    private final ModelPart body;
    private final ModelPart head;
    private final ModelPart jaw;
    private final ModelPart topGill;
    private final ModelPart gill1;
    private final ModelPart gill2;
    private final ModelPart gill3;
    private final ModelPart gill4;
    private final ModelPart[] legs = new ModelPart[4];
    private final ModelPart[] forelegs = new ModelPart[4];
    private final ModelPart tail1;
    private final ModelPart tail2;

    public MutantAxolotlModel(ModelPart root) {
        super(root);
        this.body = root.getChild("body");
        this.head = this.body.getChild("head");
        this.jaw = this.head.getChild("jaw");
        this.topGill = this.head.getChild("top_gill");
        this.gill1 = this.head.getChild("gill1");
        this.gill2 = this.head.getChild("gill2");
        this.gill3 = this.head.getChild("gill3");
        this.gill4 = this.head.getChild("gill4");
        for (int i = 0; i < 4; i++) {
            this.legs[i] = this.body.getChild("leg" + i);
            this.forelegs[i] = this.legs[i].getChild("foreleg" + i);
        }
        this.tail1 = this.body.getChild("tail1");
        this.tail2 = this.tail1.getChild("tail2");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-6.0F, -4.0F, -9.0F, 12.0F, 8.0F, 18.0F), PartPose.offset(0.0F, 15.0F, 0.0F));
        PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 26).addBox(-7.0F, -4.0F, -8.0F, 14.0F, 8.0F, 8.0F), PartPose.offset(0.0F, -0.5F, -9.0F));
        head.addOrReplaceChild("jaw", CubeListBuilder.create().texOffs(44, 26).addBox(-6.5F, 0.0F, -7.0F, 13.0F, 2.0F, 7.0F), PartPose.offset(0.0F, 2.5F, -0.5F));
        head.addOrReplaceChild("top_gill", CubeListBuilder.create().texOffs(60, 0).addBox(-7.0F, -6.0F, 0.0F, 14.0F, 6.0F, 0.0F), PartPose.offsetAndRotation(0.0F, -4.0F, -1.0F, -0.2F, 0.0F, 0.0F));
        head.addOrReplaceChild("gill1", CubeListBuilder.create().texOffs(88, 0).addBox(-5.0F, -7.0F, 0.0F, 5.0F, 7.0F, 0.0F), PartPose.offsetAndRotation(-7.0F, 0.0F, -1.5F, 0.0F, 0.4F, -0.3F));
        head.addOrReplaceChild("gill2", CubeListBuilder.create().texOffs(88, 0).mirror().addBox(0.0F, -7.0F, 0.0F, 5.0F, 7.0F, 0.0F), PartPose.offsetAndRotation(7.0F, 0.0F, -1.5F, 0.0F, -0.4F, 0.3F));
        head.addOrReplaceChild("gill3", CubeListBuilder.create().texOffs(88, 0).addBox(-5.0F, -7.0F, 0.0F, 5.0F, 7.0F, 0.0F), PartPose.offsetAndRotation(-7.0F, 3.0F, -1.5F, 0.0F, 0.4F, -1.3F));
        head.addOrReplaceChild("gill4", CubeListBuilder.create().texOffs(88, 0).mirror().addBox(0.0F, -7.0F, 0.0F, 5.0F, 7.0F, 0.0F), PartPose.offsetAndRotation(7.0F, 3.0F, -1.5F, 0.0F, -0.4F, 1.3F));
        for (int i = 0; i < 4; i++) {
            boolean left = i % 2 == 0;
            boolean front = i < 2;
            CubeListBuilder leg = CubeListBuilder.create().texOffs(98, 0);
            CubeListBuilder foreleg = CubeListBuilder.create().texOffs(110, 0);
            if (!left) {
                leg.mirror();
                foreleg.mirror();
            }
            PartDefinition legPart = body.addOrReplaceChild("leg" + i, leg.addBox(-1.5F, 0.0F, -1.5F, 3.0F, 7.0F, 3.0F),
                    PartPose.offsetAndRotation(left ? -6.0F : 6.0F, 2.0F, front ? -5.0F : 6.0F, 0.0F, 0.0F, left ? 1.0F : -1.0F));
            legPart.addOrReplaceChild("foreleg" + i, foreleg.addBox(-2.0F, 0.0F, -2.0F, 4.0F, 5.0F, 4.0F),
                    PartPose.offsetAndRotation(0.0F, 6.5F, 0.0F, 0.0F, 0.0F, left ? -0.9F : 0.9F));
        }
        PartDefinition tail1 = body.addOrReplaceChild("tail1", CubeListBuilder.create().texOffs(0, 42).addBox(-2.0F, -3.0F, 0.0F, 4.0F, 6.0F, 10.0F), PartPose.offset(0.0F, -1.0F, 9.0F));
        tail1.addOrReplaceChild("tail2", CubeListBuilder.create().texOffs(28, 42).addBox(-1.5F, -2.0F, 0.0F, 3.0F, 4.0F, 8.0F), PartPose.offset(0.0F, 0.0F, 10.0F));
        tail1.addOrReplaceChild("fin", CubeListBuilder.create().texOffs(84, 26).addBox(0.0F, -5.0F, -1.0F, 0.0F, 10.0F, 18.0F), PartPose.ZERO);
        return LayerDefinition.create(mesh, 128, 64);
    }

    @Override
    public void setupAnim(MutantAxolotl entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        this.reset();
        boolean swimming = entity.isInWater();
        float bite = this.time(entity, MutantAxolotl.BITE);
        float whip = this.time(entity, MutantAxolotl.TAIL_WHIP);
        float dead = this.time(entity, MutantAxolotl.PLAY_DEAD);
        float gillWave = Mth.sin(ageInTicks * (swimming ? 0.3F : 0.12F));
        this.topGill.xRot += gillWave * 0.15F;
        this.gill1.yRot += gillWave * 0.2F;
        this.gill2.yRot -= gillWave * 0.2F;
        this.gill3.yRot -= gillWave * 0.15F;
        this.gill4.yRot += gillWave * 0.15F;
        if (dead >= 0.0F) {
            float roll = pose(dead, 0.0F, 10.0F, 145.0F, 160.0F);
            this.body.zRot += roll * PI * 0.5F;
            this.body.y += roll * 1.0F;
            for (ModelPart leg : this.legs) {
                leg.zRot *= 1.0F - roll * 0.6F;
            }
            this.tail1.yRot += roll * 0.3F;
            this.jaw.xRot += roll * 0.3F;
            return;
        }
        if (swimming) {
            float swim = Mth.sin(ageInTicks * 0.33F) * Math.max(0.3F, limbSwingAmount);
            this.body.yRot += swim * 0.08F;
            this.tail1.yRot -= swim * 0.5F;
            this.tail2.yRot -= swim * 0.7F;
            this.head.yRot += swim * 0.1F;
            for (int i = 0; i < 4; i++) {
                ModelPart leg = this.legs[i];
                leg.xRot += 1.2F;
                leg.zRot *= 0.4F;
            }
        } else {
            float walk = Mth.cos(limbSwing * 0.8F) * limbSwingAmount;
            this.body.yRot += walk * 0.1F;
            this.tail1.yRot -= walk * 0.4F + Mth.sin(ageInTicks * 0.08F) * 0.08F;
            this.tail2.yRot -= walk * 0.3F;
            this.legs[0].xRot += walk * 0.9F;
            this.legs[3].xRot += walk * 0.9F;
            this.legs[1].xRot -= walk * 0.9F;
            this.legs[2].xRot -= walk * 0.9F;
        }
        if (bite >= 0.0F) {
            float open = pose(bite, 0.0F, 4.0F, 4.0F, 6.0F);
            float snap = pose(bite, 4.0F, 6.0F, 8.0F, 14.0F);
            this.jaw.xRot += open * 0.9F;
            this.head.xRot -= open * 0.3F;
            this.head.z -= snap * 2.0F;
        } else if (whip >= 0.0F) {
            float wind = pose(whip, 0.0F, 7.0F, 7.0F, 10.0F);
            float sweep = pose(whip, 7.0F, 11.0F, 13.0F, 22.0F);
            this.body.yRot += wind * 0.5F - sweep * 1.2F;
            this.tail1.yRot += wind * 0.8F - sweep * 1.0F;
            this.tail2.yRot += wind * 0.6F - sweep * 0.9F;
            this.head.yRot -= wind * 0.3F - sweep * 0.5F;
        }
        this.head.yRot += netHeadYaw * Mth.DEG_TO_RAD * 0.5F;
        this.head.xRot += headPitch * Mth.DEG_TO_RAD * 0.5F;
        this.jaw.xRot += (Mth.sin(ageInTicks * 0.05F) * 0.5F + 0.5F) * 0.08F;
    }
}
