package embinmc.mod.poosmp.networking.c2s;

import embinmc.mod.poosmp.PooSMPMod;
import embinmc.mod.poosmp.block.BoomboxBlockEntity;
import embinmc.mod.poosmp.item.BoomboxItem;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import org.jspecify.annotations.NonNull;

/** From the placed boombox screen: set its link and switch it on/off. */
public record ConfigureBoomboxPacket(BlockPos pos, String url, boolean playing) implements CustomPacketPayload {
    public static final StreamCodec<FriendlyByteBuf, ConfigureBoomboxPacket> CODEC = CustomPacketPayload.codec(ConfigureBoomboxPacket::write, ConfigureBoomboxPacket::new);
    public static final Type<ConfigureBoomboxPacket> TYPE = new Type<>(PooSMPMod.id("configure_boombox"));

    public ConfigureBoomboxPacket(FriendlyByteBuf buf) {
        this(buf.readBlockPos(), buf.readUtf(256), buf.readBoolean());
    }

    @Override
    public @NonNull Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    private void write(FriendlyByteBuf buf) {
        buf.writeBlockPos(this.pos);
        buf.writeUtf(this.url, 256);
        buf.writeBoolean(this.playing);
    }

    public static void receiver(ConfigureBoomboxPacket packet, ServerPlayNetworking.Context context) {
        String url = packet.url().trim();
        if (!context.player().isWithinBlockInteractionRange(packet.pos(), 1.0)) return; // must be in reach of it
        if (!url.isEmpty() && !BoomboxItem.isAllowedUrl(url)) return;
        if (context.player().level().getBlockEntity(packet.pos()) instanceof BoomboxBlockEntity boombox)
            boombox.configure(url, packet.playing());
    }
}
