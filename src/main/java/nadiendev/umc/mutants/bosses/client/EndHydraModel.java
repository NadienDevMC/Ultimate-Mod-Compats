package nadiendev.umc.mutants.bosses.client;

import nadiendev.umc.mutants.bosses.dragon.MutantEnderDragon;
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
 * The End Hydra: the shape of the Ender Dragon (long body, bat wings, four legs, a chain tail) with three necks. The
 * necks are laid between the shoulders and the heads every frame, and the heads sit where the entity puts their
 * hitboxes, so what you see is what you hit.
 */
public class EndHydraModel extends HierarchicalModel<MutantEnderDragon> {

    /** Model pixels per block: the renderer draws this model at twice its size. */
    public static final float PX = 8.0F;
    private static final int NECK = 5;
    private static final int TAIL = 8;

    private final ModelPart root;
    private final ModelPart body;
    private final ModelPart[] heads = new ModelPart[3];
    private final ModelPart[] jaws = new ModelPart[3];
    private final ModelPart[][] necks = new ModelPart[3][NECK];
    private final ModelPart leftWing;
    private final ModelPart leftWingTip;
    private final ModelPart rightWing;
    private final ModelPart rightWingTip;
    private final ModelPart[] thighs = new ModelPart[4];
    private final ModelPart[] shins = new ModelPart[4];
    private final ModelPart[] tail = new ModelPart[TAIL];

    public EndHydraModel(ModelPart root) {
        this.root = root;
        this.body = root.getChild("body");
        for (int i = 0; i < 3; i++) {
            this.heads[i] = root.getChild("head" + i);
            this.jaws[i] = this.heads[i].getChild("jaw");
            for (int j = 0; j < NECK; j++) {
                this.necks[i][j] = root.getChild("neck" + i + "_" + j);
            }
        }
        this.leftWing = this.body.getChild("left_wing");
        this.leftWingTip = this.leftWing.getChild("tip");
        this.rightWing = this.body.getChild("right_wing");
        this.rightWingTip = this.rightWing.getChild("tip");
        String[] legs = {"front_left", "front_right", "back_left", "back_right"};
        for (int i = 0; i < 4; i++) {
            this.thighs[i] = this.body.getChild(legs[i] + "_leg");
            this.shins[i] = this.thighs[i].getChild("shin");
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
                .texOffs(0, 0).addBox(-12.0F, -10.0F, -20.0F, 24, 20, 40) // tex:scales
                .texOffs(128, 0).addBox(-1.0F, -16.0F, -14.0F, 2, 6, 6) // tex:spike
                .texOffs(128, 0).addBox(-1.0F, -16.0F, -2.0F, 2, 6, 6) // tex:spike
                .texOffs(128, 0).addBox(-1.0F, -16.0F, 10.0F, 2, 6, 6) // tex:spike
                , PartPose.offset(0.0F, -1.6F, 0.0F));
        for (int i = 0; i < 3; i++) {
            PartDefinition head = root.addOrReplaceChild("head" + i, CubeListBuilder.create()
                    .texOffs(0, 76).addBox(-6.0F, -6.0F, -6.0F, 12, 10, 12) // tex:skull
                    .texOffs(48, 76).addBox(-4.0F, -3.0F, -18.0F, 8, 5, 12) // tex:skull
                    .texOffs(128, 76).addBox(-5.0F, -12.0F, 0.0F, 2, 6, 2) // tex:spike
                    .texOffs(128, 76).mirror().addBox(3.0F, -12.0F, 0.0F, 2, 6, 2) // tex:spike
                    , PartPose.ZERO);
            head.addOrReplaceChild("jaw", CubeListBuilder.create()
                    .texOffs(88, 76).addBox(-4.0F, 0.0F, -12.0F, 8, 3, 12) // tex:skull
                    , PartPose.offset(0.0F, 2.0F, -6.0F));
            for (int j = 0; j < NECK; j++) {
                root.addOrReplaceChild("neck" + i + "_" + j, CubeListBuilder.create()
                        .texOffs(0, 60).addBox(-4.0F, -4.0F, -3.0F, 8, 8, 6) // tex:scales
                        .texOffs(144, 0).addBox(-1.0F, -7.0F, -1.0F, 2, 3, 2) // tex:spike
                        , PartPose.ZERO);
            }
        }
        PartDefinition leftWing = body.addOrReplaceChild("left_wing", CubeListBuilder.create()
                .texOffs(0, 100).addBox(0.0F, -2.0F, -2.0F, 28, 4, 4) // tex:bone
                .texOffs(64, 100).addBox(0.0F, 0.0F, 2.0F, 28, 0, 24) // tex:membrane
                , PartPose.offset(12.0F, -8.0F, -8.0F));
        leftWing.addOrReplaceChild("tip", CubeListBuilder.create()
                .texOffs(0, 124).addBox(0.0F, -1.5F, -1.5F, 24, 3, 3) // tex:bone
                .texOffs(0, 132).addBox(0.0F, 0.0F, 1.5F, 24, 0, 24) // tex:membrane
                , PartPose.offset(28.0F, 0.0F, 0.0F));
        PartDefinition rightWing = body.addOrReplaceChild("right_wing", CubeListBuilder.create()
                .texOffs(0, 100).mirror().addBox(-28.0F, -2.0F, -2.0F, 28, 4, 4) // tex:bone
                .texOffs(64, 100).mirror().addBox(-28.0F, 0.0F, 2.0F, 28, 0, 24) // tex:membrane
                , PartPose.offset(-12.0F, -8.0F, -8.0F));
        rightWing.addOrReplaceChild("tip", CubeListBuilder.create()
                .texOffs(0, 124).mirror().addBox(-24.0F, -1.5F, -1.5F, 24, 3, 3) // tex:bone
                .texOffs(0, 132).mirror().addBox(-24.0F, 0.0F, 1.5F, 24, 0, 24) // tex:membrane
                , PartPose.offset(-28.0F, 0.0F, 0.0F));
        addLeg(body, "front_left", 9.0F, -14.0F, false, 168, 100, 6, 5);
        addLeg(body, "front_right", -9.0F, -14.0F, true, 168, 100, 6, 5);
        addLeg(body, "back_left", 10.0F, 14.0F, false, 96, 132, 7, 6);
        addLeg(body, "back_right", -10.0F, 14.0F, true, 96, 132, 7, 6);
        PartDefinition tail = body.addOrReplaceChild("tail", CubeListBuilder.create()
                .texOffs(200, 0).addBox(-4.0F, -4.0F, 0.0F, 8, 8, 8) // tex:scales
                , PartPose.offset(0.0F, -2.0F, 20.0F));
        for (int i = 1; i < TAIL; i++) {
            tail = tail.addOrReplaceChild("tail", CubeListBuilder.create()
                    .texOffs(200, 0).addBox(-4.0F, -4.0F, 0.0F, 8, 8, 8) // tex:scales
                    .texOffs(144, 0).addBox(-1.0F, -7.0F, 3.0F, 2, 3, 2) // tex:spike
                    , PartPose.offset(0.0F, 0.0F, 7.5F));
        }
        return LayerDefinition.create(mesh, 256, 256);
    }

    private static void addLeg(PartDefinition body, String name, float x, float z, boolean mirror, int u, int v, int thigh, int shin) {
        CubeListBuilder thighBox = CubeListBuilder.create().texOffs(u, v).mirror(mirror);
        PartDefinition leg = body.addOrReplaceChild(name + "_leg", thighBox
                .addBox(-thigh / 2.0F, 0.0F, -thigh / 2.0F, thigh, 12, thigh) // tex:scales
                , PartPose.offset(x, 8.0F, z));
        PartDefinition lower = leg.addOrReplaceChild("shin", CubeListBuilder.create().texOffs(u + thigh * 4, v).mirror(mirror)
                .addBox(-shin / 2.0F, 0.0F, -shin / 2.0F, shin, 12, shin) // tex:scales
                , PartPose.offset(0.0F, 11.0F, 0.0F));
        lower.addOrReplaceChild("foot", CubeListBuilder.create().texOffs(u, v + 20).mirror(mirror)
                .addBox(-4.0F, 0.0F, -8.0F, 8, 3, 10) // tex:bone
                , PartPose.offset(0.0F, 11.0F, 0.0F));
    }

    @Override
    public ModelPart root() {
        return this.root;
    }

    @Override
    public void setupAnim(MutantEnderDragon entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        this.root.getAllParts().forEach(ModelPart::resetPose);
        float partial = ageInTicks - entity.tickCount;
        boolean flying = entity.isFlying();
        float t = entity.animation.time(partial);
        int anim = entity.animation.id();

        this.body.xRot = flying ? Mth.sin(ageInTicks * 0.05F) * 0.05F : 0.0F;
        float flap = flying ? Mth.sin(ageInTicks * 0.3F) : 0.0F;
        this.leftWing.zRot = flying ? flap * 0.7F - 0.1F : 0.9F;
        this.rightWing.zRot = -this.leftWing.zRot;
        this.leftWing.yRot = flying ? 0.0F : -0.9F;
        this.rightWing.yRot = -this.leftWing.yRot;
        this.leftWingTip.zRot = flying ? flap * 0.5F + 0.2F : -2.2F;
        this.rightWingTip.zRot = -this.leftWingTip.zRot;

        for (int i = 0; i < 4; i++) {
            boolean front = i < 2;
            float swing = Mth.cos(limbSwing * 0.5F + (i == 0 || i == 3 ? 0.0F : Mth.PI)) * limbSwingAmount * 0.8F;
            if (flying) {
                this.thighs[i].xRot = front ? 1.3F : 1.1F;
                this.shins[i].xRot = -0.6F;
            } else {
                this.thighs[i].xRot = (front ? 0.9F : 0.6F) + swing;
                this.shins[i].xRot = (front ? -1.5F : -1.2F) - swing * 0.5F;
            }
        }
        for (int i = 0; i < TAIL; i++) {
            this.tail[i].yRot = Mth.sin(ageInTicks * 0.08F - i * 0.5F) * 0.12F;
            this.tail[i].xRot = flying ? 0.02F : 0.06F;
        }

        for (int i = 0; i < 3; i++) {
            boolean alive = entity.isHeadAlive(i);
            Vec3 off = entity.headOffset(i, partial);
            float hx = (float) off.x * PX;
            float hy = 24.0F - (float) off.y * PX;
            float hz = -(float) off.z * PX;
            float sx = (i - 1) * 7.0F;
            float sy = -6.0F;
            float sz = -18.0F;
            ModelPart head = this.heads[i];
            head.setPos(hx, hy, hz);
            head.visible = alive;
            head.yRot = netHeadYaw * Mth.DEG_TO_RAD * 0.6F + (i - 1) * 0.25F;
            head.xRot = headPitch * Mth.DEG_TO_RAD * 0.6F;
            float jaw = 0.1F + Mth.sin(ageInTicks * 0.1F + i) * 0.05F;
            if (entity.attackHead() == i) {
                if (anim == MutantEnderDragon.BREATH) {
                    jaw = 0.8F;
                } else if (anim == MutantEnderDragon.FIREBALLS) {
                    jaw = 0.2F + Math.max(0.0F, 1.0F - Math.abs((t % 6.0F) - 3.0F) / 3.0F) * 0.6F;
                } else if (anim == MutantEnderDragon.BITE) {
                    jaw = t < 8 ? t / 8.0F : Math.max(0.0F, 1.0F - (t - 8.0F) / 3.0F);
                }
            }
            if (anim == MutantEnderDragon.ROAR) {
                jaw = 0.9F;
            }
            this.jaws[i].xRot = jaw;
            float dx = hx - sx;
            float dy = hy - sy;
            float dz = (hz + 5.0F) - sz;
            float yaw = (float) Mth.atan2(-dx, -dz);
            float pitch = (float) Mth.atan2(dy, Math.sqrt(dx * dx + dz * dz));
            int shown = alive ? NECK : 2;
            for (int j = 0; j < NECK; j++) {
                ModelPart neck = this.necks[i][j];
                float f = (j + 0.5F) / NECK;
                float sag = Mth.sin(f * Mth.PI) * -3.0F;
                neck.setPos(sx + dx * f, sy + dy * f + sag, sz + dz * f);
                neck.yRot = yaw;
                neck.xRot = pitch;
                neck.visible = j < shown;
                float thin = 1.0F - f * 0.25F;
                neck.xScale = neck.yScale = thin;
            }
        }
    }
}
