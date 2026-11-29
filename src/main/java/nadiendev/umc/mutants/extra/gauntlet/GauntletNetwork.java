package nadiendev.umc.mutants.extra.gauntlet;

import io.netty.buffer.ByteBuf;
import nadiendev.umc.UltimateModCompats;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** The snap request of the worn Infinity Gauntlet: the client sends it with the snap key or a right click with an empty hand. */
public final class GauntletNetwork {

    private static final String VERSION = "1";

    private GauntletNetwork() {
    }

    static void register(RegisterPayloadHandlersEvent event) {
        event.registrar(VERSION).optional().playToServer(SnapPayload.TYPE, SnapPayload.STREAM_CODEC, GauntletNetwork::handleSnap);
    }

    private static void handleSnap(SnapPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer player) {
                SnapManager.tryCharge(player);
            }
        });
    }

    /** Asks the server to charge the snap of the gauntlet worn in the chestplate slot. */
    public record SnapPayload() implements CustomPacketPayload {
        public static final SnapPayload INSTANCE = new SnapPayload();
        public static final Type<SnapPayload> TYPE =
                new Type<>(ResourceLocation.fromNamespaceAndPath(UltimateModCompats.MODID, "infinity_gauntlet_snap"));
        public static final StreamCodec<ByteBuf, SnapPayload> STREAM_CODEC = StreamCodec.unit(INSTANCE);

        @Override
        public Type<SnapPayload> type() {
            return TYPE;
        }
    }
}
