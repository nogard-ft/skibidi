package GUI;

import javax.sound.sampled.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class SoundManager {

    private static final ExecutorService executor = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r);
        t.setDaemon(true);
        return t;
    });

    public static void playBattleStart() {
        executor.submit(() -> playSequence(new int[]{440, 550, 660, 880}, 110));
    }

    public static void playSkillUse() {
        executor.submit(() -> playTone(660, 75, 0.22f));
    }

    public static void playDefeat() {
        executor.submit(() -> playSequence(new int[]{440, 330, 220}, 140));
    }

    public static void playVictory() {
        executor.submit(() -> playSequence(new int[]{523, 659, 784, 1047}, 120));
    }

    private static void playSequence(int[] freqs, int durationMs) {
        for (int freq : freqs) playTone(freq, durationMs, 0.28f);
    }

    private static void playTone(int frequency, int durationMs, float volume) {
        try {
            int sampleRate = 44100;
            int samples    = sampleRate * durationMs / 1000;
            byte[] buf     = new byte[samples * 2];
            int    fadeLen = Math.min(samples / 10, sampleRate / 100);

            for (int i = 0; i < samples; i++) {
                double angle    = 2.0 * Math.PI * i * frequency / sampleRate;
                double envelope = Math.min(
                    Math.min((double) i / fadeLen, (double)(samples - i) / fadeLen), 1.0);
                short val = (short)(Math.sin(angle) * envelope * volume * Short.MAX_VALUE);
                buf[2 * i]     = (byte)(val & 0xff);
                buf[2 * i + 1] = (byte)((val >> 8) & 0xff);
            }

            AudioFormat af = new AudioFormat(sampleRate, 16, 1, true, false);
            try (SourceDataLine line = AudioSystem.getSourceDataLine(af)) {
                line.open(af, buf.length);
                line.start();
                line.write(buf, 0, buf.length);
                line.drain();
            }

        } catch (Exception e) { e.printStackTrace(); }
    }
}