package source.presentation.gui.audio;

import java.util.prefs.Preferences;

/**
 * Quản lý cấu hình âm lượng và lưu trữ bền vững qua Java Preferences.
 * An toàn đa luồng và xử lý an toàn khi tệp cấu hình chưa tồn tại hoặc bị hạn chế quyền ghi.
 * Người phụ trách: Thành viên 1 (Data Architect & Project Coordinator)
 */
public class AudioSettings {

    /** Tên nút lưu trữ cấu hình trong Java Preferences. */
    private static final String PREF_NODE = "epic_turn_based_rpg_audio";
    /** Khóa lưu âm lượng tổng. */
    private static final String KEY_MASTER_VOLUME = "master_volume";
    /** Khóa lưu âm lượng nhạc nền. */
    private static final String KEY_BGM_VOLUME = "bgm_volume";
    /** Khóa lưu âm lượng hiệu ứng. */
    private static final String KEY_SFX_VOLUME = "sfx_volume";
    /** Khóa lưu trạng thái tắt tiếng nhạc nền. */
    private static final String KEY_BGM_MUTED = "bgm_muted";
    /** Khóa lưu trạng thái tắt tiếng hiệu ứng. */
    private static final String KEY_SFX_MUTED = "sfx_muted";

    /** Mức âm lượng tổng mặc định. */
    private static final float DEFAULT_MASTER_VOLUME = 0.80f;
    /** Mức âm lượng nhạc nền mặc định. */
    private static final float DEFAULT_BGM_VOLUME = 0.70f;
    /** Mức âm lượng hiệu ứng mặc định. */
    private static final float DEFAULT_SFX_VOLUME = 0.85f;

    /** Hệ số âm lượng tổng (0.0 đến 1.0). */
    private float masterVolume;
    /** Hệ số âm lượng nhạc nền (0.0 đến 1.0). */
    private float bgmVolume;
    /** Hệ số âm lượng hiệu ứng (0.0 đến 1.0). */
    private float sfxVolume;
    /** Cờ tắt tiếng nhạc nền. */
    private boolean bgmMuted;
    /** Cờ tắt tiếng hiệu ứng âm thanh. */
    private boolean sfxMuted;

    /** Khởi tạo cấu hình âm lượng có bật lưu trữ bền vững. */
    AudioSettings() {
        load();
    }

    /** Khôi phục toàn bộ âm lượng và trạng thái tắt tiếng về mặc định. */
    public synchronized void resetDefaults() {
        this.masterVolume = DEFAULT_MASTER_VOLUME;
        this.bgmVolume = DEFAULT_BGM_VOLUME;
        this.sfxVolume = DEFAULT_SFX_VOLUME;
        this.bgmMuted = false;
        this.sfxMuted = false;
        save();
    }

    /** Nạp cấu hình âm lượng đã lưu từ Java Preferences, tự động dùng mặc định nếu lỗi. */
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

    /** Lưu cấu hình âm lượng hiện tại vào Java Preferences. */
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
            // Bỏ qua an toàn nếu môi trường bị hạn chế quyền ghi Preferences
        }
    }

    /** Lấy mức âm lượng tổng. */
    public synchronized float getMasterVolume() {
        return masterVolume;
    }

    /** Đặt mức âm lượng tổng và lưu lại. */
    public synchronized void setMasterVolume(float masterVolume) {
        this.masterVolume = clamp(masterVolume);
        save();
    }

    /** Lấy mức âm lượng nhạc nền. */
    public synchronized float getBgmVolume() {
        return bgmVolume;
    }

    /** Đặt mức âm lượng nhạc nền và lưu lại. */
    public synchronized void setBgmVolume(float bgmVolume) {
        this.bgmVolume = clamp(bgmVolume);
        save();
    }

    /** Lấy mức âm lượng hiệu ứng. */
    public synchronized float getSfxVolume() {
        return sfxVolume;
    }

    /** Đặt mức âm lượng hiệu ứng và lưu lại. */
    public synchronized void setSfxVolume(float sfxVolume) {
        this.sfxVolume = clamp(sfxVolume);
        save();
    }

    /** Kiểm tra nhạc nền có đang bị tắt tiếng hay không. */
    public synchronized boolean isBgmMuted() {
        return bgmMuted;
    }

    /** Bật/tắt tiếng nhạc nền và lưu lại. */
    public synchronized void setBgmMuted(boolean bgmMuted) {
        this.bgmMuted = bgmMuted;
        save();
    }

    /** Kiểm tra hiệu ứng âm thanh có đang bị tắt tiếng hay không. */
    public synchronized boolean isSfxMuted() {
        return sfxMuted;
    }

    /** Bật/tắt tiếng hiệu ứng âm thanh và lưu lại. */
    public synchronized void setSfxMuted(boolean sfxMuted) {
        this.sfxMuted = sfxMuted;
        save();
    }

    /**
     * Tính hệ số âm lượng nhạc nền thực tế sau khi nhân với âm lượng tổng (0.0 đến 1.0).
     */
    synchronized float getEffectiveBgmVolume() {
        if (bgmMuted) {
            return 0.0f;
        }
        return masterVolume * bgmVolume;
    }

    /**
     * Tính hệ số âm lượng hiệu ứng thực tế sau khi nhân với âm lượng tổng (0.0 đến 1.0).
     */
    synchronized float getEffectiveSfxVolume() {
        if (sfxMuted) {
            return 0.0f;
        }
        return masterVolume * sfxVolume;
    }

    /** Giới hạn giá trị âm lượng trong đoạn [0.0, 1.0]. */
    private static float clamp(float value) {
        if (Float.isNaN(value)) {
            return 0.0f;
        }
        return Math.max(0.0f, Math.min(1.0f, value));
    }
}
