package source.presentation.gui.audio;

import java.util.prefs.Preferences;

public class AudioSettings {

    private static final String PREF_NODE = "epic_turn_based_rpg_audio";

    private static final String KEY_MASTER_VOLUME = "master_volume";

    private static final String KEY_BGM_VOLUME = "bgm_volume";

    private static final String KEY_SFX_VOLUME = "sfx_volume";

    private static final String KEY_BGM_MUTED = "bgm_muted";

    private static final String KEY_SFX_MUTED = "sfx_muted";

    private static final float DEFAULT_MASTER_VOLUME = 0.80f;

    private static final float DEFAULT_BGM_VOLUME = 0.70f;

    private static final float DEFAULT_SFX_VOLUME = 0.85f;

    private float masterVolume;

    private float bgmVolume;

    private float sfxVolume;

    private boolean bgmMuted;

    private boolean sfxMuted;

    AudioSettings() {
        load();
    }

    public synchronized void resetDefaults() {
        this.masterVolume = DEFAULT_MASTER_VOLUME;
        this.bgmVolume = DEFAULT_BGM_VOLUME;
        this.sfxVolume = DEFAULT_SFX_VOLUME;
        this.bgmMuted = false;
        this.sfxMuted = false;
        save();
    }

    private synchronized void load() {
        try {
            Preferences prefs = Preferences.userRoot().node(PREF_NODE);
            this.masterVolume = clamp(prefs.getFloat(KEY_MASTER_VOLUME, DEFAULT_MASTER_VOLUME));
            this.bgmVolume = clamp(prefs.getFloat(KEY_BGM_VOLUME, DEFAULT_BGM_VOLUME));
            this.sfxVolume = clamp(prefs.getFloat(KEY_SFX_VOLUME, DEFAULT_SFX_VOLUME));
            this.bgmMuted = prefs.getBoolean(KEY_BGM_MUTED, false);
            this.sfxMuted = prefs.getBoolean(KEY_SFX_MUTED, false);
        } catch (Exception e) {
            this.masterVolume = DEFAULT_MASTER_VOLUME;
            this.bgmVolume = DEFAULT_BGM_VOLUME;
            this.sfxVolume = DEFAULT_SFX_VOLUME;
            this.bgmMuted = false;
            this.sfxMuted = false;
        }
    }

    private synchronized void save() {
        try {
            Preferences prefs = Preferences.userRoot().node(PREF_NODE);
            prefs.putFloat(KEY_MASTER_VOLUME, masterVolume);
            prefs.putFloat(KEY_BGM_VOLUME, bgmVolume);
            prefs.putFloat(KEY_SFX_VOLUME, sfxVolume);
            prefs.putBoolean(KEY_BGM_MUTED, bgmMuted);
            prefs.putBoolean(KEY_SFX_MUTED, sfxMuted);
            prefs.flush();
        } catch (Exception ignored) {

        }
    }

    public synchronized float getMasterVolume() {
        return masterVolume;
    }

    public synchronized void setMasterVolume(float masterVolume) {
        this.masterVolume = clamp(masterVolume);
        save();
    }

    public synchronized float getBgmVolume() {
        return bgmVolume;
    }

    public synchronized void setBgmVolume(float bgmVolume) {
        this.bgmVolume = clamp(bgmVolume);
        save();
    }

    public synchronized float getSfxVolume() {
        return sfxVolume;
    }

    public synchronized void setSfxVolume(float sfxVolume) {
        this.sfxVolume = clamp(sfxVolume);
        save();
    }

    public synchronized boolean isBgmMuted() {
        return bgmMuted;
    }

    public synchronized void setBgmMuted(boolean bgmMuted) {
        this.bgmMuted = bgmMuted;
        save();
    }

    public synchronized boolean isSfxMuted() {
        return sfxMuted;
    }

    public synchronized void setSfxMuted(boolean sfxMuted) {
        this.sfxMuted = sfxMuted;
        save();
    }

    synchronized float getEffectiveBgmVolume() {
        if (bgmMuted) {
            return 0.0f;
        }
        return masterVolume * bgmVolume;
    }

    synchronized float getEffectiveSfxVolume() {
        if (sfxMuted) {
            return 0.0f;
        }
        return masterVolume * sfxVolume;
    }

    private static float clamp(float value) {
        if (Float.isNaN(value)) {
            return 0.0f;
        }
        return Math.max(0.0f, Math.min(1.0f, value));
    }
}
