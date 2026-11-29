package nadiendev.umc.mutants.bosses.twilight.client;

import nadiendev.umc.mutants.bosses.twilight.MutantUrGhast;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

/**
 * The Crimson Leviathan: the cube body of the Ur-Ghast with a hinged face plate over a carminite core and two dozen
 * three-jointed tentacles. The plate swings open when a ghast trap holds it down.
 */
public class CrimsonLeviathanModel extends HierarchicalModel<MutantUrGhast> {

    private static final int GRID = 5;

    private final ModelPart root;
    private final ModelPart body;
    private final ModelPart plate;
    private final ModelPart core;
    private final ModelPart[][] tentacles;

    public CrimsonLeviathanModel(ModelPart root) {
        this.root = root;
        this.body = root.getChild("body");
        this.plate = this.body.getChild("plate");
        this.core = this.body.getChild("core");
        int count = GRID * GRID - 1;
        this.tentacles = new ModelPart[count][3];
        for (int i = 0; i < count; i++) {
            ModelPart part = this.body.getChild("tentacle" + i);
            for (int j = 0; j < 3; j++) {
                this.tentacles[i][j] = part;
                if (j < 2) {
                    part = part.getChild("segment");
                }
            }
        }
    }

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-12.0F, -12.0F, -12.0F, 24, 24, 24) // tex:hide
                .texOffs(32, 72).addBox(-8.0F, -18.0F, -4.0F, 2, 6, 2) // tex:spike
                .texOffs(32, 72).addBox(6.0F, -18.0F, -4.0F, 2, 6, 2) // tex:spike
                .texOffs(32, 72).addBox(-1.0F, -19.0F, 4.0F, 2, 7, 2) // tex:spike
                , PartPose.offset(0.0F, 12.0F, 0.0F));
        body.addOrReplaceChild("core", CubeListBuilder.create()
                .texOffs(96, 0).addBox(-4.0F, -4.0F, -4.0F, 8, 8, 8) // tex:core
                , PartPose.offset(0.0F, 1.0F, -10.0F));
        body.addOrReplaceChild("plate", CubeListBuilder.create()
                .texOffs(0, 48).addBox(-10.0F, 0.0F, -2.0F, 20, 20, 2) // tex:face
                , PartPose.offset(0.0F, -10.0F, -12.0F));
        int index = 0;
        for (int gx = 0; gx < GRID; gx++) {
            for (int gz = 0; gz < GRID; gz++) {
                if (gx == GRID / 2 && gz == GRID / 2) {
                    continue;
                }
                float x = -9.0F + gx * 4.5F;
                float z = -9.0F + gz * 4.5F;
                PartDefinition seg = body.addOrReplaceChild("tentacle" + index, CubeListBuilder.create()
                        .texOffs(0, 72).addBox(-1.0F, 0.0F, -1.0F, 2, 7, 2) // tex:tentacle
                        , PartPose.offset(x, 11.5F, z));
                seg = seg.addOrReplaceChild("segment", CubeListBuilder.create()
                        .texOffs(8, 72).addBox(-1.0F, 0.0F, -1.0F, 2, 7, 2) // tex:tentacle
                        , PartPose.offset(0.0F, 6.5F, 0.0F));
                seg.addOrReplaceChild("segment", CubeListBuilder.create()
                        .texOffs(16, 72).addBox(-0.5F, 0.0F, -0.5F, 1, 6, 1) // tex:tentacle
                        , PartPose.offset(0.0F, 6.5F, 0.0F));
                index++;
            }
        }
        return LayerDefinition.create(mesh, 128, 128);
    }

    @Override
    public ModelPart root() {
        return this.root;
    }

    @Override
    public void setupAnim(MutantUrGhast entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        this.root.getAllParts().forEach(ModelPart::resetPose);
        float t = entity.animation.time(ageInTicks - entity.tickCount);
        boolean trapped = entity.isTrapped();
        this.body.y += Mth.sin(ageInTicks * 0.05F) * 1.0F;
        this.plate.xRot = trapped ? -1.3F : 0.0F;
        this.core.yRot = ageInTicks * (trapped ? 0.2F : 0.03F);
        float writhe = trapped ? 0.6F : entity.animation.is(MutantUrGhast.TEARS) ? 0.35F : 0.15F;
        float speed = trapped ? 0.4F : 0.1F;
        for (int i = 0; i < this.tentacles.length; i++) {
            float length = 0.8F + (i * 37 % 10) / 20.0F;
            for (int j = 0; j < 3; j++) {
                ModelPart seg = this.tentacles[i][j];
                seg.xRot = Mth.sin(ageInTicks * speed + i * 0.7F + j * 0.9F) * writhe;
                seg.zRot = Mth.cos(ageInTicks * speed * 0.8F + i * 1.1F + j) * writhe;
                seg.yScale = length;
            }
        }
        if (entity.animation.is(MutantUrGhast.FIREBALLS)) {
            float shot = Math.max(0.0F, 1.0F - Math.abs((t - 2.0F) % 8.0F - 4.0F) / 4.0F);
            this.body.xRot = -0.1F * shot;
        } else if (entity.animation.is(MutantUrGhast.ABSORB)) {
            this.plate.xRot = -0.6F;
        }
    }
}
