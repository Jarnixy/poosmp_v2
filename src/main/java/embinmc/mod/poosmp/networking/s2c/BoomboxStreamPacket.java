package embinmc.mod.poosmp.networking.s2c;

import embinmc.mod.poosmp.PooSMPMod;
import embinmc.mod.poosmp.client.sound.BoomboxStreams;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import org.jspecify.annotations.NonNull;

/** Tells clients to start (url set) or stop (url empty) streaming a boombox song attached to an entity. */
public record BoomboxStreamPacket(int entityId, String url) implements CustomPacketPayload {
    public static final StreamCodec<FriendlyByteBuf, BoomboxStreamPacket> CODEC = CustomPacketPayload.codec(BoomboxStreamPacket::write, BoomboxStreamPacket::new);
    public static final Type<BoomboxStreamPacket> TYPE = new Type<>(PooSMPMod.id("boombox_stream"));

    public BoomboxStreamPacket(FriendlyByteBuf buf) {
        this(buf.readVarInt(), buf.readUtf(256));
    }

    @Override
    public @NonNull Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    private void write(FriendlyByteBuf buf) {
        buf.writeVarInt(this.entityId);
        buf.writeUtf(this.url, 256);
    }

    public static void receiver(BoomboxStreamPacket packet, ClientPlayNetworking.Context context) {
        if (packet.url().isEmpty()) BoomboxStreams.stop(packet.entityId());
        else BoomboxStreams.play(packet.entityId(), packet.url());
    }
}
