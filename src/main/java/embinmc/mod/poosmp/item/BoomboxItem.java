package embinmc.mod.poosmp.item;

import embinmc.mod.poosmp.item.component.PooComponents;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import embinmc.mod.poosmp.networking.s2c.BoomboxStreamPacket;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import org.jspecify.annotations.Nullable;
import java.util.function.Consumer;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.Locale;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundStopSoundPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.JukeboxSong;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.Level;

import java.util.List;
import java.util.Optional;

/**
 * A portable jukebox: right-click a music disc onto it in the inventory (like a bundle) to load it,
 * right-click it with an empty cursor to take the disc out, use it in hand to play/stop.
 * The song is attached to the player, so it follows them and everyone nearby hears it.
 */
public class BoomboxItem extends BlockItem {
    private static final float VOLUME = 4.0F; // same reach as a jukebox (64 blocks)
    private static final double STOP_RADIUS = 80;

    public BoomboxItem(Block block, Properties properties) {
        super(block, properties); // right-click a block to place it, right-click the air to play it in hand
    }

    private static final int MAX_STREAM_TICKS = 20 * 60 * 20; // song length is unknown server-side: treat links as "playing" for up to 20 min

    /** Any https link whose path (not domain or query) ends in .mp3. Fits the 256-char packet limit. */
    public static boolean isAllowedUrl(String url) {
        if (url.length() > 256) return false;
        try {
            URI uri = new URI(url);
            return "https".equals(uri.getScheme()) && uri.getHost() != null
                && uri.getPath() != null && uri.getPath().toLowerCase(Locale.ROOT).endsWith(".mp3");
        } catch (URISyntaxException e) {
            return false;
        }
    }

    /** Stops the music when a playing boombox ends up on the ground (dropped, or its holder died). */
    public static void register() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> dispatcher.register(Commands.literal("boombox")
            .then(Commands.literal("clear").executes(context -> setUrl(context.getSource(), null)))
            .then(Commands.argument("mp3_link", StringArgumentType.greedyString())
                .executes(context -> setUrl(context.getSource(), StringArgumentType.getString(context, "mp3_link").trim())))));
        ServerEntityEvents.ENTITY_LOAD.register((entity, level) -> {
            if (entity instanceof ItemEntity item && item.getItem().getItem() instanceof BoomboxItem && isPlaying(item.getItem(), level))
                stop(item.getItem(), level, entity);
        });
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack boombox = player.getItemInHand(hand);
        if (!(level instanceof ServerLevel serverLevel)) return InteractionResult.SUCCESS;
        if (isPlaying(boombox, serverLevel)) {
            stop(boombox, serverLevel, player);
            return InteractionResult.SUCCESS;
        }
        String url = boombox.get(PooComponents.BOOMBOX_URL);
        if (url != null) { // an mp3 link wins over a disc
            sendStream(player, url);
            boombox.set(PooComponents.BOOMBOX_PLAYING_UNTIL, serverLevel.getGameTime() + MAX_STREAM_TICKS);
            player.displayClientMessage(Component.literal("Now playing: " + url.substring(url.lastIndexOf('/') + 1)).withStyle(ChatFormatting.LIGHT_PURPLE), true);
            return InteractionResult.SUCCESS;
        }
        Optional<Holder<JukeboxSong>> song = JukeboxSong.fromStack(serverLevel.registryAccess(), disc(boombox));
        if (song.isEmpty()) {
            player.displayClientMessage(Component.literal("Put a music disc in first").withStyle(ChatFormatting.GRAY), true);
            return InteractionResult.FAIL;
        }
        serverLevel.playSeededSound(null, player, song.get().value().soundEvent(), SoundSource.RECORDS, VOLUME, 1.0F, serverLevel.getRandom().nextLong());
        boombox.set(PooComponents.BOOMBOX_PLAYING_UNTIL, serverLevel.getGameTime() + song.get().value().lengthInTicks());
        player.displayClientMessage(Component.literal("Now playing: ").append(song.get().value().description()).withStyle(ChatFormatting.LIGHT_PURPLE), true);
        return InteractionResult.SUCCESS;
    }

    // right-click a disc onto the boombox to load it, right-click with an empty cursor to take it out
    @Override
    public boolean overrideOtherStackedOnMe(ItemStack boombox, ItemStack cursor, Slot slot, ClickAction action, Player player, SlotAccess cursorAccess) {
        if (action != ClickAction.SECONDARY) return false;
        ItemStack loaded = disc(boombox);
        if (cursor.isEmpty() && !loaded.isEmpty()) {
            if (player.level() instanceof ServerLevel level && isPlaying(boombox, level)) stop(boombox, level, player);
            boombox.set(DataComponents.CONTAINER, ItemContainerContents.EMPTY);
            cursorAccess.set(loaded);
            return true;
        }
        if (loaded.isEmpty() && cursor.has(DataComponents.JUKEBOX_PLAYABLE)) {
            boombox.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(List.of(cursor.split(1))));
            return true;
        }
        return false;
    }

    private static int setUrl(CommandSourceStack source, @Nullable String url) throws CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        ItemStack boombox = player.getMainHandItem();
        if (!(boombox.getItem() instanceof BoomboxItem)) {
            source.sendFailure(Component.literal("Hold a boombox in your main hand"));
            return 0;
        }
        if (url != null && !isAllowedUrl(url)) {
            source.sendFailure(Component.literal("Only https links to an .mp3 file work, like https://example.com/song.mp3"));
            return 0;
        }
        if (isPlaying(boombox, player.level())) stop(boombox, player.level(), player);
        if (url == null) boombox.remove(PooComponents.BOOMBOX_URL);
        else boombox.set(PooComponents.BOOMBOX_URL, url);
        source.sendSuccess(() -> Component.literal(url == null ? "Boombox link cleared" : "Boombox link set, right-click to play"), false);
        return 1;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flag) {
        String url = stack.get(PooComponents.BOOMBOX_URL);
        if (url != null) tooltip.accept(Component.literal("♪ " + url.substring(url.lastIndexOf('/') + 1)).withStyle(ChatFormatting.LIGHT_PURPLE));
    }

    // everyone who can see the holder, plus the holder
    private static void sendStream(Entity holder, String url) {
        BoomboxStreamPacket packet = new BoomboxStreamPacket(holder.getId(), url);
        for (ServerPlayer listener : PlayerLookup.tracking(holder)) ServerPlayNetworking.send(listener, packet);
        if (holder instanceof ServerPlayer self) ServerPlayNetworking.send(self, packet);
    }

    private static ItemStack disc(ItemStack boombox) {
        return boombox.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY).copyOne();
    }

    private static boolean isPlaying(ItemStack boombox, Level level) {
        return boombox.getOrDefault(PooComponents.BOOMBOX_PLAYING_UNTIL, 0L) > level.getGameTime();
    }

    // shortcut: stops that song for everyone nearby, so a jukebox close by playing the same disc stops too
    private static void stop(ItemStack boombox, ServerLevel level, Entity around) {
        boombox.remove(PooComponents.BOOMBOX_PLAYING_UNTIL);
        if (boombox.has(PooComponents.BOOMBOX_URL)) {
            // the stream is attached to whoever pressed play: the holder, or the player who threw it
            Entity holder = around instanceof ItemEntity item ? item.getOwner() : around;
            if (holder != null) sendStream(holder, "");
            return;
        }
        JukeboxSong.fromStack(level.registryAccess(), disc(boombox)).flatMap(song -> song.value().soundEvent().unwrapKey()).ifPresent(sound -> {
            ClientboundStopSoundPacket packet = new ClientboundStopSoundPacket(sound.identifier(), SoundSource.RECORDS);
            for (ServerPlayer listener : level.players())
                if (listener.distanceToSqr(around) < STOP_RADIUS * STOP_RADIUS) listener.connection.send(packet);
        });
    }
}
