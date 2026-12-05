package embinmc.mod.poosmp.client.sound;

import javazoom.jl.decoder.Bitstream;
import javazoom.jl.decoder.BitstreamException;
import javazoom.jl.decoder.Decoder;
import javazoom.jl.decoder.DecoderException;
import javazoom.jl.decoder.Header;
import javazoom.jl.decoder.SampleBuffer;
import net.minecraft.client.sounds.AudioStream;
import org.jspecify.annotations.Nullable;
import org.lwjgl.BufferUtils;

import javax.sound.sampled.AudioFormat;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;

/** Decodes an MP3 to 16-bit PCM, keeping stereo: mixing to mono made wide-stereo parts of songs sound hollow/robotic. */
public class Mp3AudioStream implements AudioStream {
    private final Bitstream bitstream;
    private final Decoder decoder = new Decoder();
    private final AudioFormat format;
    private final int channels;
    private short @Nullable [] pending; // a decoded frame that didn't fit in the last read
    private boolean finished;

    public Mp3AudioStream(byte[] mp3) throws IOException {
        this.bitstream = new Bitstream(new ByteArrayInputStream(mp3));
        this.pending = this.nextFrame();
        if (this.pending == null) throw new IOException("not an mp3");
        this.channels = this.decoder.getOutputChannels();
        this.format = new AudioFormat(this.decoder.getOutputFrequency(), 16, this.channels, true, false);
    }

    @Override
    public AudioFormat getFormat() {
        return this.format;
    }

    @Override
    public @Nullable ByteBuffer read(int size) throws IOException {
        if (this.finished) return null;
        ByteBuffer out = BufferUtils.createByteBuffer(size + 1152 * 2 * 2).order(ByteOrder.LITTLE_ENDIAN); // room for one extra stereo frame
        while (out.position() < size) {
            short[] frame = this.pending != null ? this.pending : this.nextFrame();
            this.pending = null;
            if (frame == null) { this.finished = true; break; }
            if (out.remaining() < frame.length * 2) { this.pending = frame; break; }
            for (short s : frame) out.putShort(s);
        }
        out.flip();
        return out.hasRemaining() ? out : null;
    }

    private short @Nullable [] nextFrame() throws IOException {
        try {
            Header header = this.bitstream.readFrame();
            if (header == null) return null;
            SampleBuffer frame = (SampleBuffer) this.decoder.decodeFrame(header, this.bitstream);
            this.bitstream.closeFrame();
            return java.util.Arrays.copyOf(frame.getBuffer(), frame.getBufferLength()); // interleaved, as OpenAL wants
        } catch (BitstreamException | DecoderException | ArrayIndexOutOfBoundsException e) {
            throw new IOException("bad mp3", e); // ArrayIndexOutOfBounds: JLayer's reaction to some corrupt files
        }
    }

    @Override
    public void close() throws IOException {
        try {
            this.bitstream.close();
        } catch (BitstreamException e) {
            throw new IOException(e);
        }
    }
}
