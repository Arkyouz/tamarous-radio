package fr.tamarou.radio.client;

import com.mojang.blaze3d.audio.OggAudioStream;
import fr.tamarou.radio.audio.PcmSource;

import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.ShortBuffer;

/** OGG Vorbis (musiques et disques de Minecraft, certaines radios) avec le décodeur du jeu. */
public final class OggSource implements PcmSource {
    private final OggAudioStream ogg;
    private final int channels;
    private final int rate;
    private long toSkip;
    private ShortBuffer pcm = ShortBuffer.allocate(0);

    public OggSource(InputStream in, long skipMs) throws IOException {
        ogg = new OggAudioStream(in);
        channels = Math.max(1, ogg.getFormat().getChannels());
        rate = (int) ogg.getFormat().getSampleRate();
        toSkip = skipMs * rate / 1000;
    }

    @Override
    public int sampleRate() {
        return rate;
    }

    @Override
    public int read(short[] out, int off, int len) throws IOException {
        while (pcm.remaining() < channels) {
            ByteBuffer b = ogg.read(8192); // son 16 bits, voies entrelacées ; vide à la fin du fichier
            if (b == null || b.remaining() < 2 * channels) return -1;
            pcm = b.asShortBuffer();
            int skip = (int) Math.min(toSkip, pcm.remaining() / channels);
            pcm.position(pcm.position() + skip * channels);
            toSkip -= skip;
        }
        int n = Math.min(len, pcm.remaining() / channels);
        for (int i = 0; i < n; i++) {
            int sum = 0;
            for (int c = 0; c < channels; c++) sum += pcm.get();
            out[off + i] = (short) (sum / channels);
        }
        return n;
    }

    @Override
    public void close() throws IOException {
        ogg.close();
    }
}
