
package littlefin.audio;

import javafx.scene.media.AudioClip;
import java.net.URL;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/** Loads and controls sound effects and looping audio. */
public final class SoundManager {

    /** Sounds used by this sound manager. */
    private static final Map<String, AudioClip> sounds =
            new HashMap<>();

    /** Looping sounds used by this sound manager. */
    private static final Set<String> loopingSounds =
            new HashSet<>();

    /** Volume used by this sound manager. */
    private static double volume = 0.5;

    /** Creates a sound manager instance. */
    private SoundManager() {}

    /** Loads the configured game audio resources. */
    public static void loadAll() {
        load("diving", "/sounds/diving_sound.mp3");
        load("net", "/sounds/net_sound.mp3");
        load("openBox", "/sounds/openBox_sound.mp3");
        load("padding", "/sounds/padding_sound.mp3");
        load("pond", "/sounds/pond_sound.mp3");
        load("release", "/sounds/release_sound.mp3");
        load("river", "/sounds/river_sound.mp3");
        load("sea", "/sounds/sea_sound.mp3");
        load("tank", "/sounds/tank_sound.mp3");
        load("warning", "/sounds/warning_sound.mp3");
    }

    /**
     * Loads data from its configured source.
     *
     * @param name display name or resource name
     * @param path resource path
     */
    private static void load(String name, String path) {

        // Prevent loading the same sound more than once.
        if (sounds.containsKey(name)) {
            return;
        }

        URL resource = SoundManager.class.getResource(path);

        if (resource == null) {
            System.out.println("Missing sound: " + path);
            return;
        }

        AudioClip clip = new AudioClip(resource.toExternalForm());
        clip.setVolume(0);
        // Warm up the audio clip before gameplay.
        clip.play();
        clip.stop();
        clip.setVolume(volume);
        sounds.put(name, clip);
    }

    // Play a sound once.
    /**
     * Plays the specified sound effect.
     *
     * @param name display name or resource name
     */
    public static void play(String name) {

        AudioClip sound = sounds.get(name);

        if (sound == null) {
            System.out.println("Sound not loaded: " + name);
            return;
        }

        sound.stop();
        sound.setVolume(volume);
        sound.setCycleCount(1);
        sound.play();
    }

    // Stop a sound.
    /**
     * Stops the active operation and releases its associated resources.
     *
     * @param name display name or resource name
     */
    public static void stop(String name) {

        AudioClip sound = sounds.get(name);

        if (sound != null) {
            sound.stop();
        }

        loopingSounds.remove(name);
    }

    // Play a sound continuously without starting it again
    // if it is already looping.
    /**
     * Starts looping the specified sound.
     *
     * @param name display name or resource name
     */
    public static void loop(String name) {

        AudioClip sound = sounds.get(name);

        if (sound == null) {
            return;
        }

        if (loopingSounds.contains(name)) {
            return;
        }

        sound.setVolume(volume);
        sound.setCycleCount(AudioClip.INDEFINITE);
        sound.play();

        loopingSounds.add(name);
    }

    /**
     * Updates the volume.
     *
     * @param value value used by the operation
     */
    public static void setVolume(double value) {

        volume = Math.max(0, Math.min(1, value));

        // Update volume of currently loaded sounds.
        for (AudioClip sound : sounds.values()) {
            sound.setVolume(volume);
        }
    }

    /** Stops all. */
    public static void stopAll() {

        sounds.values().forEach(AudioClip::stop);
        loopingSounds.clear();
    }
}
