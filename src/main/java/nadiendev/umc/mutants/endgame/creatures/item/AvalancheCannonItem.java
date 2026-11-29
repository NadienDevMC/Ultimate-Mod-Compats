package nadiendev.umc.mutants.endgame.creatures.item;

import nadiendev.umc.mutants.creatures.entity.IceChunk;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * Avalanche Cannon (Mutant Snow Golem): right click fires a chunk of ice like the snow golem's, which shatters on
 * impact, hurting and freezing everything close. Held in either hand it makes you immune to freezing.
 */
public class AvalancheCannonItem extends EndgameAbilityItem {

    public static final int COOLDOWN = 40;

    public AvalancheCannonItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide) {
            IceChunk chunk = new IceChunk(level, player);
            chunk.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0F, 1.7F, 0.5F);
            level.addFreshEntity(chunk);
            level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.SNOW_GOLEM_SHOOT, SoundSource.PLAYERS, 1.2F, 0.5F);
            level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.DISPENSER_LAUNCH, SoundSource.PLAYERS, 0.8F, 0.6F);
            EndgamePowers.spend(player, stack, hand, COOLDOWN, 1);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
        if (!level.isClientSide && entity instanceof Player player
                && (player.getMainHandItem() == stack || player.getOffhandItem() == stack) && player.getTicksFrozen() > 0) {
            player.setTicksFrozen(0);
        }
    }
}
