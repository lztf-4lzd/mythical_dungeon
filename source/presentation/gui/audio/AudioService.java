package source.presentation.gui.audio;

public class AudioService {

    private static AudioService instance;

    private final AudioSettings settings;

    private final AudioBackend backend;

    private AudioService(AudioSettings settings, AudioBackend backend) {
        this.settings = settings != null ? settings : new AudioSettings();
        this.backend = backend != null ? backend : new SynthBackend();
    }

    public static synchronized AudioService getInstance() {
        if (instance == null) {
            instance = new AudioService(new AudioSettings(), new SynthBackend());
        }
        return instance;
    }

    public synchronized AudioSettings getSettings() {
        return settings;
    }

    public synchronized void playSfx(SoundType sound) {
        if (sound == null || settings.isSfxMuted()) {
            return;
        }
        float volume = settings.getEffectiveSfxVolume();
        if (volume > 0.001f) {
            backend.playSfx(sound.getResourcePath(), volume);
        }
    }

    public void playButtonClick() {
        playSfx(SoundType.BUTTON_CLICK);
    }

    public synchronized void applySettings() {
        backend.setBgmVolume(settings.getEffectiveBgmVolume());
    }

    public synchronized void onScreenTransition(String cardName, boolean isVictory, boolean isInDungeon) {

    }
}
