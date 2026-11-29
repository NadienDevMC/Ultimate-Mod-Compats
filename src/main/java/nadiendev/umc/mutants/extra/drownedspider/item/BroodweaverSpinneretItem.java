package nadiendev.umc.mutants.extra.drownedspider.item;

import nadiendev.umc.mutants.endgame.creatures.item.EndgameAbilityItem;
import nadiendev.umc.mutants.endgame.creatures.item.EndgamePowers;
import nadiendev.umc.mutants.extra.drownedspider.entity.WebShot;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/**
 * Broodweaver Spinneret (Mutant Spider). Right click: shoots a ball of web (7 damage, Slowness IV for 3 s, Poison II for
 * 5 s) that spins a decaying cobweb on what it hits; it never hurts players, pets or allies. Cooldown 2 s. Held in
 * either hand you climb walls like a spider: walk into a wall to climb it, sneak to cling to it.
 */
public class BroodweaverSpinneretItem extends EndgameAbilityItem {

    private static final int COOLDOWN = 40;

    public BroodweaverSpinneretItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide) {
            WebShot web = new WebShot(level, player);
            web.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0F, 2.2F, 0.5F);
            level.addFreshEntity(web);
            level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.LLAMA_SPIT, SoundSource.PLAYERS, 1.0F, 0.7F);
            EndgamePowers.spend(player, stack, hand, COOLDOWN, 1);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    private static boolean holds(Player player) {
        return player.getMainHandItem().getItem() instanceof BroodweaverSpinneretItem
                || player.getOffhandItem().getItem() instanceof BroodweaverSpinneretItem;
    }

    /**
     * Wall climbing. Movement belongs to the client for its own player, so this runs on both sides: the client moves,
     * the server only clears the fall distance so the climb never ends in fall damage.
     */
    public static void onPlayerTick(PlayerTickEvent.Pre event) {
        Player player = event.getEntity();
        if (!player.horizontalCollision || player.isSpectator() || player.getAbilities().flying || player.isPassenger()
                || !holds(player)) {
            return;
        }
        Vec3 motion = player.getDeltaMovement();
        double climb = player.isShiftKeyDown() ? Math.max(motion.y, 0.0) : Math.max(motion.y, 0.2);
        player.setDeltaMovement(motion.x, climb, motion.z);
        player.resetFallDistance();
    }
}
