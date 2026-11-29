package nadiendev.umc.mutants.extra.drownedspider.item;

import java.util.List;
import nadiendev.umc.mutants.endgame.creatures.item.EndgamePowers;
import nadiendev.umc.mutants.endgame.creatures.item.EndgameTier;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/**
 * Riptide Glaive (Mutant Drowned): a 10 damage polearm. Melee hits on a target standing in water or rain deal 40% more.
 * Held in the main hand it gives Conduit Power while you are in water. Right click: a Riptide III dash in the direction
 * you look that works anywhere, spinning through and striking everything in your way; the cooldown is 5 s, only 2.5 s
 * when you are in water or rain.
 */
public class RiptideGlaiveItem extends SwordItem {

    public static final EndgameTier TIER = new EndgameTier(2500, 9.0F, 5.0F, 16);
    private static final int COOLDOWN = 100;
    private static final int WET_COOLDOWN = 50;

    public RiptideGlaiveItem(Properties properties) {
        super(TIER, properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        boolean wet = player.isInWaterOrRain();
        // The same push as a Riptide III trident (it runs on the client too, which moves the player).
        float yaw = player.getYRot();
        float pitch = player.getXRot();
        double x = -Mth.sin(yaw * Mth.DEG_TO_RAD) * Mth.cos(pitch * Mth.DEG_TO_RAD);
        double y = -Mth.sin(pitch * Mth.DEG_TO_RAD);
        double z = Mth.cos(yaw * Mth.DEG_TO_RAD) * Mth.cos(pitch * Mth.DEG_TO_RAD);
        Vec3 push = new Vec3(x, y, z).normalize().scale(wet ? 3.0 : 2.4);
        player.push(push.x, push.y, push.z);
        player.startAutoSpinAttack(20, 8.0F, stack);
        if (player.onGround()) {
            player.move(MoverType.SELF, new Vec3(0.0, 1.1999999F, 0.0));
        }
        if (!level.isClientSide) {
            level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.TRIDENT_RIPTIDE_3, SoundSource.PLAYERS, 1.0F, 0.8F);
            EndgamePowers.spend(player, stack, hand, wet ? WET_COOLDOWN : COOLDOWN, 1);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        EndgamePowers.tooltip(this, tooltip);
    }

    /** Melee hits with the glaive on a target in water or rain deal 40% more. */
    public static void onIncomingDamage(LivingIncomingDamageEvent event) {
        if (event.getSource().getDirectEntity() instanceof Player player && event.getSource().getEntity() == player
                && player.getMainHandItem().getItem() instanceof RiptideGlaiveItem) {
            LivingEntity target = event.getEntity();
            if (target.isInWaterOrRain()) {
                event.setAmount(event.getAmount() * 1.4F);
            }
        }
    }

    /** Conduit Power in water while the glaive is in the main hand. */
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        if (!player.level().isClientSide && player.tickCount % 20 == 0 && player.isInWater()
                && player.getMainHandItem().getItem() instanceof RiptideGlaiveItem) {
            player.addEffect(new MobEffectInstance(MobEffects.CONDUIT_POWER, 60, 0, true, true));
        }
    }
}
