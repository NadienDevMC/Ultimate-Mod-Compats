package nadiendev.umc.mutants.bosses.twilight.client;

import nadiendev.umc.mutants.bosses.twilight.MutantNaga;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

/** The Titanic Serpent: an armored serpent head with a hinged jaw and crest, and the armored ring of its body. */
public final class NagaModels {

    private NagaModels() {
    }

    public static LayerDefinition createHead() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-11.0F, -16.0F, -12.0F, 22, 16, 24) // tex:scales
                .texOffs(92, 0).addBox(-6.0F, -1.0F, -11.0F, 2, 5, 2) // tex:fang
                .texOffs(92, 0).mirror().addBox(4.0F, -1.0F, -11.0F, 2, 5, 2) // tex:fang
                , PartPose.offset(0.0F, 22.0F, 0.0F));
        head.addOrReplaceChild("jaw", CubeListBuilder.create()
                .texOffs(0, 40).addBox(-10.0F, 0.0F, -21.0F, 20, 5, 22) // tex:belly
                , PartPose.offset(0.0F, -3.0F, 9.0F));
        for (int i = 0; i < 3; i++) {
            head.addOrReplaceChild("crest" + i, CubeListBuilder.create()
                    .texOffs(100, 0).addBox(-1.0F, -8.0F, -1.0F, 2, 8, 2) // tex:spike
                    , PartPose.offsetAndRotation(0.0F, -16.0F, -6.0F + i * 7.0F, -0.5F, 0.0F, 0.0F));
        }
        return LayerDefinition.create(mesh, 128, 128);
    }

    public static LayerDefinition createRing() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition ring = root.addOrReplaceChild("ring", CubeListBuilder.create()
                .texOffs(0, 70).addBox(-10.0F, -18.0F, -10.0F, 20, 18, 20) // tex:scales
                , PartPose.offset(0.0F, 24.0F, 0.0F));
        float[][] spikes = {{0, -18, 0, 0}, {-10, -9, 0, -1.57F}, {10, -9, 0, 1.57F}, {0, -18, 7, 0.0F}};
        for (int i = 0; i < spikes.length; i++) {
            ring.addOrReplaceChild("spike" + i, CubeListBuilder.create()
                    .texOffs(84, 70).addBox(-1.0F, -8.0F, -1.0F, 2, 8, 2) // tex:spike
                    , PartPose.offsetAndRotation(spikes[i][0], spikes[i][1], spikes[i][2], i == 3 ? 0.6F : 0.0F, 0.0F, spikes[i][3]));
        }
        return LayerDefinition.create(mesh, 128, 128);
    }

    /** The head, with the jaw opening to bite and to spit poison. */
    public static class Head extends HierarchicalModel<MutantNaga> {
        private final ModelPart root;
        private final ModelPart head;
        private final ModelPart jaw;

        public Head(ModelPart root) {
            this.root = root;
            this.head = root.getChild("head");
            this.jaw = this.head.getChild("jaw");
        }

        @Override
        public ModelPart root() {
            return this.root;
        }

        @Override
        public void setupAnim(MutantNaga entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
            this.root.getAllParts().forEach(ModelPart::resetPose);
            float t = entity.animation.time(ageInTicks - entity.tickCount);
            this.head.yRot = netHeadYaw * Mth.DEG_TO_RAD * 0.5F;
            this.head.xRot = headPitch * Mth.DEG_TO_RAD * 0.5F;
            this.jaw.xRot = 0.05F + Mth.sin(ageInTicks * 0.08F) * 0.04F;
            switch (entity.animation.id()) {
                case MutantNaga.CHARGE -> {
                    float rear = t < 14 ? t / 14.0F : 0.0F;
                    this.head.y -= rear * 10.0F;
                    this.head.xRot -= rear * 0.6F;
                    this.jaw.xRot += t < 14 ? 0.6F * rear : 0.3F;
                }
                case MutantNaga.COIL -> this.jaw.xRot += (entity.animation.tick() % 20) < 6 ? 0.7F : 0.15F;
                case MutantNaga.BITE -> {
                    this.jaw.xRot += t < 7 ? t / 7.0F * 0.9F : Math.max(0.0F, 0.9F - (t - 7.0F) / 3.0F);
                    this.head.z -= t < 7 ? t : Math.max(0.0F, 14.0F - t);
                }
                default -> {
                }
            }
        }
    }

    /** One armored ring; its spikes slide out when the serpent bristles. */
    public static class Ring extends HierarchicalModel<MutantNaga> {
        private final ModelPart root;
        private final ModelPart[] spikes = new ModelPart[4];

        public Ring(ModelPart root) {
            this.root = root;
            for (int i = 0; i < 4; i++) {
                this.spikes[i] = root.getChild("ring").getChild("spike" + i);
            }
        }

        @Override
        public ModelPart root() {
            return this.root;
        }

        @Override
        public void setupAnim(MutantNaga entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
            this.root.getAllParts().forEach(ModelPart::resetPose);
            float out = entity.spikesOut() ? 1.0F : 0.15F;
            for (ModelPart spike : this.spikes) {
                spike.xScale = spike.zScale = 1.0F;
                spike.yScale = out;
            }
        }
    }
}
