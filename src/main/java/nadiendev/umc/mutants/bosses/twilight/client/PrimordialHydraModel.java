package nadiendev.umc.mutants.bosses.twilight.client;

import nadiendev.umc.mutants.bosses.twilight.MutantHydra;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/**
 * The Primordial Hydra: the heavy, spined body of the Twilight Forest hydra with nine neck slots. Like the End Hydra the
 * necks are laid every frame from the shoulders to the heads, which sit on their hitboxes; a cut head shows a short
 * bleeding stump, a cauterized one nothing.
 */
public class PrimordialHydraModel extends HierarchicalModel<MutantHydra> {

    private static final float PX = 8.0F;
    private static final int NECK = 6;
    private static final int TAIL = 5;

    private final ModelPart root;
    private final ModelPart body;
    private final ModelPart[] heads = new ModelPart[MutantHydra.SLOTS];
    private final ModelPart[] jaws = new ModelPart[MutantHydra.SLOTS];
    private final ModelPart[][] necks = new ModelPart[MutantHydra.SLOTS][NECK];
    private final ModelPart[] legs = new ModelPart[4];
    private final ModelPart[] tail = new ModelPart[TAIL];

    public PrimordialHydraModel(ModelPart root) {
        this.root = root;
        this.body = root.getChild("body");
        for (int i = 0; i < MutantHydra.SLOTS; i++) {
            this.heads[i] = root.getChild("head" + i);
            this.jaws[i] = this.heads[i].getChild("jaw");
            for (int j = 0; j < NECK; j++) {
                this.necks[i][j] = root.getChild("neck" + i + "_" + j);
            }
        }
        for (int i = 0; i < 4; i++) {
            this.legs[i] = this.body.getChild("leg" + i);
        }
        ModelPart part = this.body.getChild("tail");
        for (int i = 0; i < TAIL; i++) {
            this.tail[i] = part;
            if (i < TAIL - 1) {
                part = part.getChild("tail");
            }
        }
    }

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-20.0F, -12.0F, -22.0F, 40, 24, 44) // tex:scales
                .texOffs(80, 68).addBox(-1.0F, -20.0F, -14.0F, 2, 8, 6) // tex:spike
                .texOffs(80, 68).addBox(-1.0F, -20.0F, -4.0F, 2, 8, 6) // tex:spike
                .texOffs(80, 68).addBox(-1.0F, -20.0F, 6.0F, 2, 8, 6) // tex:spike
                .texOffs(80, 68).addBox(-1.0F, -20.0F, 16.0F, 2, 8, 6) // tex:spike
                , PartPose.offset(0.0F, 4.0F, 0.0F));
        float[][] legs = {{16, 10, -14}, {-16, 10, -14}, {16, 10, 14}, {-16, 10, 14}};
        for (int i = 0; i < 4; i++) {
            body.addOrReplaceChild("leg" + i, CubeListBuilder.create()
                    .texOffs(0, 68).mirror(i % 2 == 1).addBox(-5.0F, 0.0F, -5.0F, 10, 10, 10) // tex:scales
                    , PartPose.offset(legs[i][0], legs[i][1], legs[i][2]));
        }
        PartDefinition tail = body.addOrReplaceChild("tail", CubeListBuilder.create()
                .texOffs(40, 68).addBox(-5.0F, -5.0F, 0.0F, 10, 10, 10) // tex:scales
                , PartPose.offset(0.0F, 4.0F, 21.0F));
        for (int i = 1; i < TAIL; i++) {
            tail = tail.addOrReplaceChild("tail", CubeListBuilder.create()
                    .texOffs(40, 68).addBox(-5.0F, -5.0F, 0.0F, 10, 10, 10) // tex:scales
                    , PartPose.offset(0.0F, 0.0F, 9.0F));
        }
        for (int i = 0; i < MutantHydra.SLOTS; i++) {
            PartDefinition head = root.addOrReplaceChild("head" + i, CubeListBuilder.create()
                    .texOffs(0, 120).addBox(-6.0F, -6.0F, -6.0F, 12, 10, 12) // tex:skull
                    .texOffs(48, 120).addBox(-4.0F, -3.0F, -16.0F, 8, 5, 10) // tex:skull
                    .texOffs(120, 120).addBox(-5.0F, -11.0F, 1.0F, 2, 6, 2) // tex:spike
                    .texOffs(120, 120).mirror().addBox(3.0F, -11.0F, 1.0F, 2, 6, 2) // tex:spike
                    , PartPose.ZERO);
            head.addOrReplaceChild("jaw", CubeListBuilder.create()
                    .texOffs(84, 120).addBox(-4.0F, 0.0F, -10.0F, 8, 3, 10) // tex:belly
                    , PartPose.offset(0.0F, 2.0F, -6.0F));
            for (int j = 0; j < NECK; j++) {
                root.addOrReplaceChild("neck" + i + "_" + j, CubeListBuilder.create()
                        .texOffs(0, 100).addBox(-3.5F, -3.5F, -3.0F, 7, 7, 6) // tex:scales
                        , PartPose.ZERO);
            }
        }
        return LayerDefinition.create(mesh, 256, 256);
    }

    @Override
    public ModelPart root() {
        return this.root;
    }

    @Override
    public void setupAnim(MutantHydra entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        this.root.getAllParts().forEach(ModelPart::resetPose);
        float partial = ageInTicks - entity.tickCount;
        float t = entity.animation.time(partial);
        this.body.y += Mth.sin(ageInTicks * 0.05F) * 0.5F;
        for (int i = 0; i < 4; i++) {
            this.legs[i].xRot = Mth.cos(limbSwing * 0.4F + (i == 0 || i == 3 ? 0 : Mth.PI)) * limbSwingAmount * 0.6F;
        }
        for (int i = 0; i < TAIL; i++) {
            this.tail[i].yRot = Mth.sin(ageInTicks * 0.06F - i * 0.6F) * 0.15F;
            this.tail[i].xRot = 0.05F;
        }
        for (int i = 0; i < MutantHydra.SLOTS; i++) {
            boolean alive = entity.isAlive(i);
            boolean stump = entity.isStump(i);
            Vec3 off = entity.headOffset(i, partial);
            float hx = (float) off.x * PX;
            float hy = 24.0F - (float) off.y * PX;
            float hz = -(float) off.z * PX;
            float angle = (-64.0F + i * 16.0F) * Mth.DEG_TO_RAD;
            float sx = Mth.sin(angle) * 14.0F;
            float sy = -4.0F;
            float sz = -18.0F + Math.abs(Mth.sin(angle)) * 6.0F;
            ModelPart head = this.heads[i];
            head.setPos(hx, hy, hz);
            head.visible = alive;
            head.yRot = netHeadYaw * Mth.DEG_TO_RAD * 0.5F + angle * 0.5F;
            head.xRot = headPitch * Mth.DEG_TO_RAD * 0.5F;
            float jaw = 0.1F + Mth.sin(ageInTicks * 0.1F + i) * 0.06F;
            if (entity.attackHead() == i) {
                if (entity.animation.is(MutantHydra.BREATH)) {
                    jaw = 0.8F;
                } else if (entity.animation.is(MutantHydra.BOMB)) {
                    jaw = t < 12 ? t / 12.0F : 0.2F;
                } else if (entity.animation.is(MutantHydra.BITE)) {
                    jaw = t < 8 ? t / 8.0F : Math.max(0.0F, 1.0F - (t - 8.0F) / 3.0F);
                }
            }
            this.jaws[i].xRot = jaw;
            float dx = hx - sx;
            float dy = hy - sy;
            float dz = (hz + 5.0F) - sz;
            float yaw = (float) Mth.atan2(-dx, -dz);
            float pitch = (float) Mth.atan2(dy, Math.sqrt(dx * dx + dz * dz));
            int shown = alive ? NECK : stump ? NECK : 0;
            for (int j = 0; j < NECK; j++) {
                ModelPart neck = this.necks[i][j];
                float f = (j + 0.5F) / NECK;
                neck.setPos(sx + dx * f, sy + dy * f + Mth.sin(f * Mth.PI) * -4.0F, sz + dz * f);
                neck.yRot = yaw;
                neck.xRot = pitch;
                neck.visible = j < shown;
                neck.xScale = neck.yScale = 1.0F - f * 0.2F;
            }
        }
    }
}
