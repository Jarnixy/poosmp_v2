package embinmc.mod.poosmp.client.sound;

import embinmc.mod.poosmp.PooSMPMod;
import embinmc.mod.poosmp.item.BoomboxItem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.sounds.AudioStream;
import net.minecraft.client.sounds.SoundBufferLibrary;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;
import java.util.function.Supplier;

import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;

/** Client side of boombox catbox links: download the mp3, play it attached to the entity holding the boombox. */
public final class BoomboxStreams {
    private static final int MAX_BYTES = 20 * 1024 * 1024;
    // our own sounds.json entry with "stream": true (Fabric's EMPTY_SOUND isn't registered in this version)
    private static final Identifier STREAM_SOUND = PooSMPMod.id("boombox_stream");
    private static final HttpClient HTTP = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).followRedirects(HttpClient.Redirect.NEVER).build();
    private static final Map<Object, Stream> PLAYING = new HashMap<>(); // key: entity id (held boombox) or BlockPos (placed one)
    private static final Map<String, byte[]> CACHE = new LinkedHashMap<>(4, 0.75f, true) { // last few songs, so replays don't re-download
        @Override
        protected boolean removeEldestEntry(Map.Entry<String, byte[]> eldest) {
            return this.size() > 4;
        }
    };

    private BoomboxStreams() {}

    /** Held boombox: the song follows the entity. */
    public static void play(int entityId, String url) {
        start(entityId, url, () -> {
            Entity entity = Minecraft.getInstance().level == null ? null : Minecraft.getInstance().level.getEntity(entityId);
            return entity == null ? null : () -> entity.isRemoved() ? null : entity.position();
        });
    }

    /** Placed boombox: the song plays from the block. */
    public static void playAt(BlockPos pos, String url) {
        BlockPos at = pos.immutable();
        start(at, url, () -> () -> Vec3.atCenterOf(at));
    }

    private static void start(Object key, String url, Supplier<@Nullable Supplier<@Nullable Vec3>> where) {
        stop(key);
        if (!BoomboxItem.isAllowedUrl(url)) return; // the server checks too; this guards against a hostile server
        byte[] cached = CACHE.get(url);
        CompletableFuture<byte[]> download = cached != null ? CompletableFuture.completedFuture(cached) : HTTP.sendAsync(
                HttpRequest.newBuilder(URI.create(url)).timeout(Duration.ofSeconds(30)).header("User-Agent", "PooSMP-Boombox").build(),
                HttpResponse.BodyHandlers.ofInputStream()
        ).thenApply(BoomboxStreams::readLimited);
        int token = System.identityHashCode(download);
        PLAYING.put(key, new Stream(token, null));
        download.whenComplete((bytes, error) -> Minecraft.getInstance().execute(() -> {
            Stream current = PLAYING.get(key);
            if (current == null || current.token() != token) return; // stopped or replaced while downloading
            if (error != null) {
                PooSMPMod.LOGGER.warn("Boombox: couldn't download {}: {}", url, error.getMessage());
                PLAYING.remove(key);
                return;
            }
            CACHE.put(url, bytes);
            Supplier<@Nullable Vec3> position = where.get();
            if (position == null) { PLAYING.remove(key); return; }
            Sound sound = new Sound(position, bytes);
            PLAYING.put(key, new Stream(token, sound));
            Minecraft.getInstance().getSoundManager().play(sound);
        }));
    }

    public static void stop(Object key) {
        Stream stream = PLAYING.remove(key);
        if (stream != null && stream.sound() != null) Minecraft.getInstance().getSoundManager().stop(stream.sound());
    }

    private static byte[] readLimited(HttpResponse<InputStream> response) {
        try (InputStream in = response.body()) {
            if (response.statusCode() != 200) throw new IOException("HTTP " + response.statusCode());
            byte[] data = in.readNBytes(MAX_BYTES + 1);
            if (data.length > MAX_BYTES) throw new IOException("file is over 20 MB");
            return data;
        } catch (IOException e) {
            throw new CompletionException(e);
        }
    }

    private record Stream(int token, Sound sound) {}

    /**
     * Plays at the listener in stereo and fades with distance to its position source (null = gone).
     * OpenAL can only place mono sounds in 3D, and mono made songs sound robotic, so the fade is done here instead.
     */
    private static final class Sound extends AbstractTickableSoundInstance {
        private static final double RANGE = 64; // same as a jukebox
        private final Supplier<@Nullable Vec3> position;
        private final byte[] mp3;

        Sound(Supplier<@Nullable Vec3> position, byte[] mp3) {
            super(SoundEvent.createVariableRangeEvent(STREAM_SOUND), SoundSource.RECORDS, RandomSource.create());
            this.position = position;
            this.mp3 = mp3;
            this.relative = true; // at the listener...
            this.attenuation = Attenuation.NONE; // ...and we do the distance fade ourselves
            this.tick();
        }

        @Override
        public void tick() {
            Vec3 at = this.position.get();
            if (at == null) { this.stop(); return; }
            Vec3 ear = Minecraft.getInstance().gameRenderer.getMainCamera().position();
            this.volume = (float) Math.max(0, 1 - ear.distanceTo(at) / RANGE);
        }

        @Override
        public boolean canStartSilent() {
            return true; // keep playing while out of range, so walking back in doesn't restart the song
        }

        @Override
        public CompletableFuture<AudioStream> getAudioStream(SoundBufferLibrary loader, Identifier id, boolean repeatInstantly) {
            return CompletableFuture.supplyAsync(() -> {
                try {
                    return new Mp3AudioStream(this.mp3);
                } catch (IOException e) {
                    throw new CompletionException(e);
                }
            });
        }
    }
}
