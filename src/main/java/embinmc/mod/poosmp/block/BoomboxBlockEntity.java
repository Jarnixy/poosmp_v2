package embinmc.mod.poosmp.block;

import embinmc.mod.poosmp.client.sound.BoomboxStreams;
import embinmc.mod.poosmp.item.BoomboxItem;
import embinmc.mod.poosmp.item.component.PooComponents;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/**
 * Holds the link and the on/off switch. Both sync to clients, and each client streams on its own when it sees
 * "playing", so players who walk up later (or load the chunk later) hear it too.
 */
public class BoomboxBlockEntity extends BlockEntity {
    private static final double HEARING_RANGE = 72; // a bit past the 64-block audio range, so it doesn't flicker at the edge
    private String url = "";
    private boolean playing;
    private ItemContainerContents disc = ItemContainerContents.EMPTY; // kept so placing a loaded boombox doesn't eat its disc
    private String streaming = ""; // client only: the link this client is currently playing

    public BoomboxBlockEntity(BlockPos pos, BlockState state) {
        super(PooBlockEntities.BOOMBOX, pos, state);
    }

    public String url() {
        return this.url;
    }

    public boolean playing() {
        return this.playing;
    }

    public void configure(String url, boolean playing) {
        this.url = url;
        this.playing = playing && !url.isEmpty();
        this.setChanged();
        if (this.level != null) this.level.sendBlockUpdated(this.worldPosition, this.getBlockState(), this.getBlockState(), Block.UPDATE_CLIENTS);
    }

    public static void clientTick(Level level, BlockPos pos, BlockState state, BoomboxBlockEntity boombox) {
        Player listener = Minecraft.getInstance().player; // only download/play while close enough to hear it
        boolean inRange = listener != null && listener.distanceToSqr(pos.getCenter()) < HEARING_RANGE * HEARING_RANGE;
        String wanted = boombox.playing && inRange && BoomboxItem.isAllowedUrl(boombox.url) ? boombox.url : "";
        if (wanted.equals(boombox.streaming)) return;
        if (wanted.isEmpty()) BoomboxStreams.stop(pos);
        else BoomboxStreams.playAt(pos, wanted);
        boombox.streaming = wanted;
    }

    @Override
    public void setRemoved() {
        super.setRemoved();
        if (this.level != null && this.level.isClientSide() && !this.streaming.isEmpty()) BoomboxStreams.stop(this.worldPosition);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putString("url", this.url);
        output.putBoolean("playing", this.playing);
        output.store("disc", ItemContainerContents.CODEC, this.disc);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        this.url = input.getStringOr("url", "");
        this.playing = input.getBooleanOr("playing", false);
        this.disc = input.read("disc", ItemContainerContents.CODEC).orElse(ItemContainerContents.EMPTY);
    }

    // link and disc travel between item and block (placing, breaking, pick-block)
    @Override
    protected void applyImplicitComponents(DataComponentGetter components) {
        super.applyImplicitComponents(components);
        this.url = components.getOrDefault(PooComponents.BOOMBOX_URL, "");
        this.disc = components.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY);
    }

    @Override
    protected void collectImplicitComponents(DataComponentMap.Builder components) {
        super.collectImplicitComponents(components);
        if (!this.url.isEmpty()) components.set(PooComponents.BOOMBOX_URL, this.url);
        components.set(DataComponents.CONTAINER, this.disc);
    }

    @Override
    public void removeComponentsFromTag(ValueOutput output) {
        output.discard("url");
        output.discard("disc");
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return this.saveCustomOnly(registries);
    }
}
