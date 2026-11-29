package nadiendev.umc.mutants.bosses.common;

import javax.annotation.Nullable;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.entity.PartEntity;

/** A hitbox of a multi-part boss (a head, a ring, a tentacle), like the parts of the vanilla dragon. */
public class BossPart extends PartEntity<Mob> {

    public final String name;
    public final int index;
    private EntityDimensions size;

    public BossPart(Mob parent, String name, int index, float width, float height) {
        super(parent);
        this.name = name;
        this.index = index;
        this.size = EntityDimensions.scalable(width, height);
        this.refreshDimensions();
    }

    /** Moves the part, keeping the old position for interpolation. */
    public void place(Vec3 pos) {
        this.xo = this.getX();
        this.yo = this.getY();
        this.zo = this.getZ();
        this.xOld = this.getX();
        this.yOld = this.getY();
        this.zOld = this.getZ();
        this.setPos(pos);
    }

    /** Places the part without interpolation, for the first tick. */
    public void snap(Vec3 pos) {
        this.setPos(pos);
        this.xo = this.xOld = pos.x;
        this.yo = this.yOld = pos.y;
        this.zo = this.zOld = pos.z;
    }

    public void resize(float width, float height) {
        this.size = EntityDimensions.scalable(width, height);
        this.refreshDimensions();
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
    }

    @Override
    public boolean isPickable() {
        return !(this.getParent() instanceof MultipartBoss boss) || boss.isPartActive(this);
    }

    @Nullable
    @Override
    public ItemStack getPickResult() {
        return this.getParent().getPickResult();
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (this.isInvulnerableTo(source) || !(this.getParent() instanceof MultipartBoss boss)) {
            return false;
        }
        return boss.hurtPart(this, source, amount);
    }

    @Override
    public boolean is(Entity entity) {
        return this == entity || this.getParent() == entity;
    }

    @Override
    public EntityDimensions getDimensions(Pose pose) {
        return this.size;
    }

    @Override
    public boolean shouldBeSaved() {
        return false;
    }
}
