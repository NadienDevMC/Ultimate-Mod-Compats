package nadiendev.umc.mutants.creatures.item;

import nadiendev.umc.mutants.creatures.mutation.Mutations;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

/**
 * An item used directly on a mob to mutate it. It is handled before the mob reacts to the click, so a tamed wolf does
 * not just sit down when its owner uses Mythical A on it.
 */
public abstract class MutationItem extends Item {

    private final Mutations.Kind kind;
    private final boolean canFail;

    protected MutationItem(Mutations.Kind kind, boolean canFail, Properties properties) {
        super(properties);
        this.kind = kind;
        this.canFail = canFail;
    }

    /** Tries to mutate {@code target}; true when the mutation started and the item was used. */
    public boolean tryMutate(ItemStack stack, Player player, Entity target) {
        if (!(target instanceof Mob mob)) {
            return false;
        }
        EntityType<?> mutant = Mutations.mutantOf(mob, this.kind);
        if (mutant == null) {
            return false;
        }
        if (!Mutations.start(mob, mutant, player, this.kind, this.canFail)) {
            player.displayClientMessage(Component.translatable("item.umc.mutation.refused"), true);
            return true;
        }
        stack.consume(1, player);
        return true;
    }

    /** Runs the item on the clicked mob before the mob itself handles the click. */
    public static void onEntityInteract(PlayerInteractEvent.EntityInteract event) {
        ItemStack stack = event.getItemStack();
        if (!(stack.getItem() instanceof MutationItem item)) {
            return;
        }
        if (event.getLevel().isClientSide) {
            if (event.getTarget() instanceof Mob mob && Mutations.mutantOf(mob, item.kind) != null) {
                event.setCanceled(true);
                event.setCancellationResult(net.minecraft.world.InteractionResult.SUCCESS);
            }
            return;
        }
        if (item.tryMutate(stack, event.getEntity(), event.getTarget())) {
            event.setCanceled(true);
            event.setCancellationResult(net.minecraft.world.InteractionResult.SUCCESS);
        }
    }
}
