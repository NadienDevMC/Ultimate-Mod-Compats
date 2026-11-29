package nadiendev.umc.mutants.creatures.entity;

import nadiendev.umc.mutants.creatures.MutantCreatureItems;
import nadiendev.umc.mutants.creatures.MutantCreatureTypes;
import nadiendev.umc.mutants.creatures.mutation.Mutations;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;

/** A thrown flask of Formula Y: it shatters and tries to mutate every hostile mob it splashes. */
public class ThrownFormulaY extends ThrowableItemProjectile {

    /** The color of the splash, a sickly green like Chemical X. */
    public static final int COLOR = 0x6BCB2C;

    public ThrownFormulaY(EntityType<? extends ThrownFormulaY> type, Level level) {
        super(type, level);
    }

    public ThrownFormulaY(Level level, LivingEntity owner) {
        super(MutantCreatureTypes.FORMULA_Y.get(), owner, level);
    }

    @Override
    protected Item getDefaultItem() {
        return MutantCreatureItems.FORMULA_Y.get();
    }

    @Override
    protected double getDefaultGravity() {
        return 0.05;
    }

    @Override
    protected void onHit(HitResult result) {
        super.onHit(result);
        if (this.level().isClientSide) {
            return;
        }
        this.level().levelEvent(2007, this.blockPosition(), COLOR);
        Player player = this.getOwner() instanceof Player owner ? owner : null;
        for (Mob mob : this.level().getEntitiesOfClass(Mob.class, this.getBoundingBox().inflate(4.0, 2.0, 4.0))) {
            if (this.distanceToSqr(mob) > 16.0) {
                continue;
            }
            EntityType<?> mutant = Mutations.mutantOf(mob, Mutations.Kind.HOSTILE);
            if (mutant != null) {
                Mutations.start(mob, mutant, player, Mutations.Kind.HOSTILE, true);
            }
        }
        this.discard();
    }
}
