package nadiendev.umc.mutants.extra.gauntlet.client;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.annotation.Nullable;
import nadiendev.umc.UltimateModCompats;
import nadiendev.umc.mutants.bosses.client.StaticMesh;
import nadiendev.umc.mutants.extra.gauntlet.GauntletItems;
import nadiendev.umc.mutants.extra.gauntlet.GauntletNetwork;
import nadiendev.umc.mutants.extra.gauntlet.InfinityGauntletItem;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.RenderGuiEvent;
import net.neoforged.neoforge.client.event.RenderPlayerEvent;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.neoforged.neoforge.client.settings.KeyConflictContext;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

/**
 * Client side of the Infinity Gauntlet and the stones: the exact meshes (item renderers, outside the block atlas), the
 * gauntlet worn on the off-hand arm when it is in the chestplate slot ({@link GauntletWornRenderer}), the snap key, the
 * raised arm while charging and snapping, the finger animation and the white flash the user sees.
 */
public final class GauntletClient {

    public static final StaticMesh.Loader GAUNTLET = new StaticMesh.Loader(umc("models/entity/infinity_gauntlet.bin"),
            "textures/entity/infinity_gauntlet/");
    public static final Map<String, StaticMesh.Loader> STONES = new LinkedHashMap<>();
    public static final String KEY_CATEGORY = "key.categories.umc.gauntlet";
    public static final KeyMapping SNAP_KEY = new KeyMapping("key.umc.gauntlet_snap", KeyConflictContext.IN_GAME, InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_G, KEY_CATEGORY);

    static {
        for (String stone : GauntletItems.STONES) {
            STONES.put(stone, new StaticMesh.Loader(umc("models/entity/" + stone + "_stone.bin"), "textures/entity/infinity_stones/"));
        }
    }

    private GauntletClient() {
    }

    public static void init(IEventBus modBus) {
        modBus.addListener(GauntletClient::reloadListeners);
        modBus.addListener(GauntletClient::clientExtensions);
        modBus.addListener(GauntletClient::keyMappings);
        modBus.addListener((EntityRenderersEvent.AddLayers event) -> GauntletWornRenderer.addLayers(event));
        NeoForge.EVENT_BUS.addListener(GauntletClient::onRenderGui);
        NeoForge.EVENT_BUS.addListener(GauntletClient::onClientTick);
        NeoForge.EVENT_BUS.addListener(GauntletClient::onRightClickEmpty);
        NeoForge.EVENT_BUS.addListener(GauntletClient::onRenderPlayer);
        NeoForge.EVENT_BUS.addListener(GauntletWornRenderer::onRenderHand);
        if (ModList.get().isLoaded("playeranimator")) {
            GauntletPlayerAnimation.init();
        }
    }

    private static void reloadListeners(RegisterClientReloadListenersEvent event) {
        event.registerReloadListener(GAUNTLET);
        STONES.values().forEach(event::registerReloadListener);
    }

    private static void clientExtensions(RegisterClientExtensionsEvent event) {
        event.registerItem(InfinityGauntletRenderer.EXTENSION, GauntletItems.INFINITY_GAUNTLET.get());
        for (int i = 0; i < GauntletItems.STONES.length; i++) {
            event.registerItem(InfinityStoneRenderer.extension(STONES.get(GauntletItems.STONES[i])), GauntletItems.STONE_ITEMS.get(i).get());
        }
    }

    private static void keyMappings(RegisterKeyMappingsEvent event) {
        event.register(SNAP_KEY);
    }

    /** The gauntlet worn in the chestplate slot of {@code entity}, or null. */
    @Nullable
    public static ItemStack worn(LivingEntity entity) {
        ItemStack stack = entity.getItemBySlot(EquipmentSlot.CHEST);
        return stack.getItem() instanceof InfinityGauntletItem ? stack : null;
    }

    /** The arm the worn gauntlet is drawn on: the off-hand arm. */
    public static HumanoidArm wornArm(LivingEntity entity) {
        return entity.getMainArm().getOpposite();
    }

    private static void requestSnap() {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player != null && worn(player) != null) {
            PacketDistributor.sendToServer(GauntletNetwork.SnapPayload.INSTANCE);
        }
    }

    private static void onClientTick(ClientTickEvent.Post event) {
        while (SNAP_KEY.consumeClick()) {
            requestSnap();
        }
    }

    /** Right click on air with an empty main hand also snaps. */
    private static void onRightClickEmpty(PlayerInteractEvent.RightClickEmpty event) {
        if (event.getHand() == InteractionHand.MAIN_HAND && event.getEntity().getMainHandItem().isEmpty()) {
            requestSnap();
        }
    }

    /** Without Player Animator, the arm wearing the gauntlet points up (the trident throw pose) while charging and snapping. */
    private static void onRenderPlayer(RenderPlayerEvent.Pre event) {
        ItemStack stack = worn(event.getEntity());
        if (stack == null || raise(stack, event.getPartialTick()) <= 0.0F || ModList.get().isLoaded("playeranimator")) {
            return;
        }
        if (wornArm(event.getEntity()) == HumanoidArm.LEFT) {
            event.getRenderer().getModel().leftArmPose = HumanoidModel.ArmPose.THROW_SPEAR;
        } else {
            event.getRenderer().getModel().rightArmPose = HumanoidModel.ArmPose.THROW_SPEAR;
        }
    }

    /** Seconds since the last snap of {@code stack} (with the partial tick), or -1 if it never snapped or there is no level. */
    public static float snapSeconds(ItemStack stack) {
        return seconds(stack.get(GauntletItems.SNAP_TIME.get()), Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(true));
    }

    private static float seconds(@Nullable Long time, float partial) {
        Minecraft minecraft = Minecraft.getInstance();
        if (time == null || minecraft.level == null) {
            return -1.0F;
        }
        float seconds = (minecraft.level.getGameTime() - time + partial) / 20.0F;
        return seconds < 0 ? -1.0F : seconds;
    }

    /** Whether {@code stack} is charging a snap. */
    public static boolean charging(ItemStack stack) {
        float t = seconds(stack.get(GauntletItems.CHARGE_TIME.get()), 0.0F);
        return t >= 0.0F && t <= InfinityGauntletItem.CHARGE_TICKS / 20.0F;
    }

    /**
     * How far the arm wearing {@code stack} is raised, 0 to 1: up while charging, kept up during the snap, lowered over
     * the next 0.3 s.
     */
    public static float raise(ItemStack stack, float partialTick) {
        float charge = seconds(stack.get(GauntletItems.CHARGE_TIME.get()), partialTick);
        if (charge >= 0.0F && charge <= InfinityGauntletItem.CHARGE_TICKS / 20.0F + 0.1F) {
            return Math.min(1.0F, charge / 0.25F);
        }
        float t = snapSeconds(stack);
        if (t < 0 || t > 0.9F) {
            return 0.0F;
        }
        return t <= 0.6F ? 1.0F : 1.0F - (t - 0.6F) / 0.3F;
    }

    /** The flash of the snap, only on the user's screen: 0.33 s after the snap (the flick), fading over 0.8 s. */
    private static void onRenderGui(RenderGuiEvent.Post event) {
        LocalPlayer player = Minecraft.getInstance().player;
        ItemStack stack = player == null ? null : worn(player);
        if (stack == null) {
            return;
        }
        float t = snapSeconds(stack);
        float alpha = 0.0F;
        if (t >= 0.33F && t < 0.45F) {
            alpha = (t - 0.33F) / 0.12F;
        } else if (t >= 0.45F && t < 1.25F) {
            alpha = 1.0F - (t - 0.45F) / 0.8F;
        }
        if (alpha > 0.0F) {
            int a = (int) (alpha * 0.85F * 255.0F) & 255;
            event.getGuiGraphics().fill(0, 0, event.getGuiGraphics().guiWidth(), event.getGuiGraphics().guiHeight(), a << 24 | 0xFFFFFF);
        }
    }

    private static ResourceLocation umc(String path) {
        return ResourceLocation.fromNamespaceAndPath(UltimateModCompats.MODID, path);
    }
}
