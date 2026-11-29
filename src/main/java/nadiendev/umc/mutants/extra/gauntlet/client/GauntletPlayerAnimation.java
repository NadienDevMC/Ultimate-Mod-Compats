package nadiendev.umc.mutants.extra.gauntlet.client;

import dev.kosmx.playerAnim.api.layered.IAnimation;
import dev.kosmx.playerAnim.api.layered.KeyframeAnimationPlayer;
import dev.kosmx.playerAnim.api.layered.ModifierLayer;
import dev.kosmx.playerAnim.core.data.AnimationFormat;
import dev.kosmx.playerAnim.core.data.KeyframeAnimation;
import dev.kosmx.playerAnim.core.util.Ease;
import dev.kosmx.playerAnim.minecraftApi.PlayerAnimationAccess;
import java.util.Map;
import java.util.WeakHashMap;
import nadiendev.umc.mutants.extra.gauntlet.InfinityGauntletItem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.entity.HumanoidArm;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.common.NeoForge;

/**
 * Raised-arm snap pose of the arm wearing the gauntlet, played with Player Animator (KosmX), only loaded when that
 * optional mod is installed: the arm goes up while charging (1 s), jolts on the flick of the snap and comes back down.
 * Without Player Animator the arm is raised with the vanilla trident pose instead (GauntletClient#onRenderPlayer).
 */
final class GauntletPlayerAnimation {

    private static final int LAYER_PRIORITY = 1500;
    private static final Map<AbstractClientPlayer, ModifierLayer<IAnimation>> LAYERS = new WeakHashMap<>();
    private static KeyframeAnimation right;
    private static KeyframeAnimation left;

    private GauntletPlayerAnimation() {
    }

    static void init() {
        right = build(true);
        left = build(false);
        NeoForge.EVENT_BUS.addListener(GauntletPlayerAnimation::onClientTick);
    }

    /** Ticks: 0-6 raise, 6-20 charge, 27 the flick, 52 down again. */
    private static KeyframeAnimation build(boolean rightArm) {
        KeyframeAnimation.AnimationBuilder builder = new KeyframeAnimation.AnimationBuilder(AnimationFormat.JSON_EMOTECRAFT);
        KeyframeAnimation.StateCollection arm = rightArm ? builder.rightArm : builder.leftArm;
        float side = rightArm ? 1.0F : -1.0F;
        arm.pitch.setEnabled(true);
        arm.yaw.setEnabled(true);
        arm.roll.setEnabled(true);
        arm.pitch.addKeyFrame(0, 0.0F, Ease.LINEAR);
        arm.pitch.addKeyFrame(6, -2.8F, Ease.OUTQUAD);
        arm.pitch.addKeyFrame(20, -2.8F, Ease.LINEAR);
        arm.pitch.addKeyFrame(25, -2.9F, Ease.INOUTSINE);
        arm.pitch.addKeyFrame(27, -2.65F, Ease.OUTQUAD);
        arm.pitch.addKeyFrame(40, -2.75F, Ease.INOUTSINE);
        arm.pitch.addKeyFrame(52, 0.0F, Ease.INOUTSINE);
        arm.yaw.addKeyFrame(0, 0.0F, Ease.LINEAR);
        arm.yaw.addKeyFrame(6, 0.3F * side, Ease.OUTQUAD);
        arm.yaw.addKeyFrame(40, 0.3F * side, Ease.LINEAR);
        arm.yaw.addKeyFrame(52, 0.0F, Ease.INOUTSINE);
        arm.roll.addKeyFrame(0, 0.0F, Ease.LINEAR);
        arm.roll.addKeyFrame(6, -0.15F * side, Ease.OUTQUAD);
        arm.roll.addKeyFrame(40, -0.15F * side, Ease.LINEAR);
        arm.roll.addKeyFrame(52, 0.0F, Ease.INOUTSINE);
        builder.beginTick = 0;
        builder.endTick = 52;
        builder.stopTick = 54;
        builder.isLooped = false;
        builder.name = "umc_infinity_gauntlet_snap_" + (rightArm ? "right" : "left");
        return builder.build();
    }

    private static void onClientTick(ClientTickEvent.Post event) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null) {
            LAYERS.clear();
            return;
        }
        for (AbstractClientPlayer player : minecraft.level.players()) {
            net.minecraft.world.item.ItemStack worn = GauntletClient.worn(player);
            boolean charging = worn != null && GauntletClient.charging(worn);
            ModifierLayer<IAnimation> layer = LAYERS.get(player);
            if (charging) {
                if (layer == null) {
                    layer = new ModifierLayer<>();
                    PlayerAnimationAccess.getPlayerAnimLayer(player).addAnimLayer(LAYER_PRIORITY, layer);
                    LAYERS.put(player, layer);
                }
                if (layer.getAnimation() == null || !layer.getAnimation().isActive()) {
                    HumanoidArm arm = GauntletClient.wornArm(player);
                    layer.setAnimation(new KeyframeAnimationPlayer(arm == HumanoidArm.RIGHT ? right : left));
                }
            } else if (layer != null && layer.getAnimation() instanceof KeyframeAnimationPlayer playing && playing.isActive()
                    && playing.getTick() < InfinityGauntletItem.CHARGE_TICKS - 1) {
                // Cancelled before the snap (gauntlet taken off): the arm comes down at once.
                layer.setAnimation(null);
            }
        }
    }
}
