package nadiendev.umc.mutants.creatures.entity;

import fuzs.mutantmonsters.world.entity.MutantSkeletonBodyPart;
import java.lang.reflect.Field;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

/**
 * A charred bone of a Mutant Wither Skeleton: the Mutant Monsters skeleton body part (same flight, damage, pick-up and
 * loot), as its own entity type so the client draws it with the wither skeleton texture.
 */
public class MutantWitherSkeletonPart extends MutantSkeletonBodyPart {

    private static final Field OWNER = findOwner();

    public MutantWitherSkeletonPart(EntityType<? extends MutantWitherSkeletonPart> type, Level level) {
        super(type, level);
    }

    /** Takes the place of a freshly thrown Mutant Monsters bone: same piece, position, spin, speed, fire and owner. */
    void copyFrom(MutantSkeletonBodyPart part) {
        CompoundTag tag = new CompoundTag();
        tag.putByte(TAG_PART, (byte) part.getPart());
        this.readAdditionalSaveData(tag);
        this.moveTo(part.getX(), part.getY(), part.getZ(), part.getYRot(), part.getXRot());
        this.setDeltaMovement(part.getDeltaMovement());
        this.setRemainingFireTicks(part.getRemainingFireTicks());
        if (OWNER != null) {
            try {
                OWNER.set(this, OWNER.get(part));
            } catch (IllegalAccessException ignored) {
                // Without the owner the bone still flies and hurts; only the kill credit is lost.
            }
        }
    }

    private static Field findOwner() {
        try {
            Field field = MutantSkeletonBodyPart.class.getDeclaredField("owner");
            field.setAccessible(true);
            return field;
        } catch (ReflectiveOperationException | RuntimeException e) {
            return null;
        }
    }
}
