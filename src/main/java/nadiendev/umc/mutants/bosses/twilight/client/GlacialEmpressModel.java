package nadiendev.umc.mutants.bosses.twilight.client;

import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import nadiendev.umc.mutants.bosses.twilight.MutantSnowQueen;

/**
 * The Glacial Empress: the crowned Snow Queen standing on a compact cloud of spiked ice, with ice shards circling her.
 * The ice clones use the same model.
 */
public class GlacialEmpressModel<T extends LivingEntity> extends HierarchicalModel<T> {

    private final ModelPart root;
    private final ModelPart cloud;
    private final ModelPart body;
    private final ModelPart head;
    private final ModelPart leftArm;
    private final ModelPart rightArm;
    private final ModelPart[] shards = new ModelPart[4];

    public GlacialEmpressModel(ModelPart root) {
        this.root = root;
        this.cloud = root.getChild("cloud");
        this.body = root.getChild("body");
        this.head = this.body.getChild("head");
        this.leftArm = this.body.getChild("left_arm");
        this.rightArm = this.body.getChild("right_arm");
        for (int i = 0; i < this.shards.length; i++) {
            this.shards[i] = root.getChild("shard" + i);
        }
    }

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition cloud = root.addOrReplaceChild("cloud", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-10.0F, -4.0F, -8.0F, 20, 6, 16) // tex:cloud
                .texOffs(72, 0).addBox(-15.0F, -3.0F, -5.0F, 10, 5, 10) // tex:cloud
                .texOffs(72, 0).mirror().addBox(5.0F, -3.0F, -5.0F, 10, 5, 10) // tex:cloud
                , PartPose.offset(0.0F, 20.0F, 0.0F));
        float[][] spikes = {{-7, 2, -5, 0}, {6, 2, -4, 0}, {0, 2, 5, 0}, {-12, 1, 2, 0}, {12, 1, -1, 0}, {-3, -4, -7, 3.14F}, {4, -4, 6, 3.14F}};
        for (int i = 0; i < spikes.length; i++) {
            cloud.addOrReplaceChild("spike" + i, CubeListBuilder.create()
                    .texOffs(112, 0).addBox(-1.0F, 0.0F, -1.0F, 2, 7, 2) // tex:ice
                    , PartPose.offsetAndRotation(spikes[i][0], spikes[i][1], spikes[i][2], spikes[i][3], 0.0F, 0.0F));
        }
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 22).addBox(-4.0F, -12.0F, -2.0F, 8, 12, 4) // tex:dress
                .texOffs(24, 22).addBox(-5.0F, -2.0F, -3.0F, 10, 6, 6) // tex:dress
                , PartPose.offset(0.0F, 16.0F, 0.0F));
        PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(0, 40).addBox(-4.0F, -8.0F, -4.0F, 8, 8, 8) // tex:skin
                .texOffs(36, 40).addBox(-1.0F, -16.0F, -1.0F, 2, 8, 2) // tex:ice
                , PartPose.offset(0.0F, -12.0F, 0.0F));
        for (int i = 0; i < 4; i++) {
            float x = i < 2 ? -3.0F + i * 1.5F : 1.5F + (i - 2) * 1.5F;
            head.addOrReplaceChild("crown" + i, CubeListBuilder.create()
                    .texOffs(32, 40).addBox(-0.5F, -5.0F, -0.5F, 1, 5, 1) // tex:ice
                    , PartPose.offsetAndRotation(x, -8.0F, -3.0F, -0.15F, 0.0F, (x < 0 ? -0.25F : 0.25F)));
        }
        body.addOrReplaceChild("left_arm", CubeListBuilder.create()
                .texOffs(56, 22).addBox(-1.5F, 0.0F, -1.5F, 3, 12, 3) // tex:skin
                , PartPose.offset(5.5F, -11.0F, 0.0F));
        body.addOrReplaceChild("right_arm", CubeListBuilder.create()
                .texOffs(56, 22).mirror().addBox(-1.5F, 0.0F, -1.5F, 3, 12, 3) // tex:skin
                , PartPose.offset(-5.5F, -11.0F, 0.0F));
        for (int i = 0; i < 4; i++) {
            root.addOrReplaceChild("shard" + i, CubeListBuilder.create()
                    .texOffs(68, 22).addBox(-1.0F, -3.0F, -1.0F, 2, 6, 2) // tex:ice
                    , PartPose.ZERO);
        }
        return LayerDefinition.create(mesh, 128, 64);
    }

    @Override
    public ModelPart root() {
        return this.root;
    }

    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        this.root.getAllParts().forEach(ModelPart::resetPose);
        this.head.yRot = netHeadYaw * Mth.DEG_TO_RAD;
        this.head.xRot = headPitch * Mth.DEG_TO_RAD;
        this.cloud.yRot = Mth.sin(ageInTicks * 0.03F) * 0.15F;
        this.body.y += Mth.sin(ageInTicks * 0.07F) * 0.6F;
        this.leftArm.zRot = -0.25F - Mth.sin(ageInTicks * 0.08F) * 0.05F;
        this.rightArm.zRot = 0.25F + Mth.sin(ageInTicks * 0.08F) * 0.05F;
        if (entity instanceof MutantSnowQueen queen) {
            float t = queen.animation.time(ageInTicks - entity.tickCount);
            switch (queen.animation.id()) {
                case MutantSnowQueen.BLIZZARD -> {
                    this.leftArm.zRot = -1.4F - Mth.sin(t * 0.3F) * 0.2F;
                    this.rightArm.zRot = 1.4F + Mth.sin(t * 0.3F) * 0.2F;
                }
                case MutantSnowQueen.STALACTITES -> {
                    float raise = Mth.clamp(t / 10.0F, 0.0F, 1.0F);
                    this.leftArm.xRot = this.rightArm.xRot = -2.8F * raise;
                }
                case MutantSnowQueen.CLONES -> this.body.yRot = t * 0.4F;
                case MutantSnowQueen.FROST_BOLTS -> this.rightArm.xRot = -1.5F - Math.max(0.0F, Mth.sin((t % 8.0F) / 8.0F * Mth.PI)) * 0.4F;
                default -> {
                }
            }
        }
        for (int i = 0; i < this.shards.length; i++) {
            float angle = ageInTicks * 0.08F + i * Mth.HALF_PI;
            ModelPart shard = this.shards[i];
            shard.x = Mth.sin(angle) * 12.0F;
            shard.z = Mth.cos(angle) * 12.0F;
            shard.y = 4.0F + Mth.sin(ageInTicks * 0.1F + i) * 2.0F;
            shard.yRot = angle;
            shard.zRot = 0.3F;
        }
    }
}
