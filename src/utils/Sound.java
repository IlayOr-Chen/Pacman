package utils;

import javax.sound.sampled.*;
import java.io.File;

public class Sound {
    private static Clip clip;

    /**
     * Plays a WAV sound file in a continuous loop.
     *
     * @param path relative or absolute path to the sound file
     */
    public static void playLoop(String path) {
        stop();
        try (AudioInputStream audio = AudioSystem.getAudioInputStream(new File(path))) {
            clip = AudioSystem.getClip();
            clip.open(audio);
            clip.loop(Clip.LOOP_CONTINUOUSLY);
        } catch (Exception e) {
            System.err.println("Failed to play sound '" + path + "': " + e.getMessage());
        }
    }

    /**
     * Stops and releases the currently playing sound clip, if any.
     */
    public static void stop() {
        if (clip != null) {
            clip.stop();
            clip.close();
            clip = null;
        }
    }
}

