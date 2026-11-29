package nadiendev.umc.mutants.extra.catbat.item;

import java.util.List;
import nadiendev.umc.mutants.endgame.creatures.item.EndgamePowers;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * Prowler Claws (Mutant Cat): fast claws that hit like a netherite sword. Right click pounces forward like the Mutant
 * Cat; landing from a pounce slams the ground (see {@link nadiendev.umc.mutants.extra.catbat.CatBatEvents}). While held
 * you take no fall damage, creepers run from you and phantoms keep away.
 */
public class ProwlerClawsItem extends SwordItem {

    public static final int COOLDOWN = 100;
    /** Player data: the game time of the last pounce, while it has not landed yet. */
    public static final String POUNCE_TAG = "umc_prowler_pounce";

    public ProwlerClawsItem(Tier tier, Properties properties) {
        super(tier, properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        Vec3 look = player.getLookAngle();
        Vec3 flat = new Vec3(look.x, 0.0, look.z);
        if (flat.lengthSqr() < 1.0E-4) {
            flat = Vec3.directionFromRotation(0.0F, player.getYRot());
        }
        flat = flat.normalize();
        player.setDeltaMovement(flat.x * 1.7, 0.75, flat.z * 1.7);
        player.hasImpulse = true;
        if (!level.isClientSide) {
            player.hurtMarked = true;
            player.getPersistentData().putLong(POUNCE_TAG, level.getGameTime());
            level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.CAT_HISS, SoundSource.PLAYERS, 1.2F, 0.6F);
            EndgamePowers.spend(player, stack, hand, COOLDOWN, 1);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    /** Whether {@code player} holds the claws in either hand. */
    public static boolean holds(Player player) {
        return player.getMainHandItem().getItem() instanceof ProwlerClawsItem || player.getOffhandItem().getItem() instanceof ProwlerClawsItem;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        EndgamePowers.tooltip(this, tooltip);
    }
}
