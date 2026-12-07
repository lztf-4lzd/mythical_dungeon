package source.presentation.gui.audio;

/**
 * Dịch vụ quản lý âm thanh trung tâm điều phối hiệu ứng âm thanh (SFX).
 * Quản lý cài đặt âm lượng, ủy quyền thao tác phần cứng cho AudioBackend.
 *
 * Người phụ trách: Thành viên 1 (Data Architect & Project Coordinator)
 */
public class AudioService {

    /** Thể hiện đơn nhất (Singleton) toàn cục của dịch vụ âm thanh. */
    private static AudioService instance;

    /** Cấu hình âm lượng và trạng thái tắt tiếng. */
    private final AudioSettings settings;

    /** Bộ thực thi phát âm thanh nền bên dưới. */
    private final AudioBackend backend;

    /**
     * Khởi tạo dịch vụ âm thanh với cấu hình và bộ phát chỉ định.
     *
     * @param settings cấu hình âm lượng
     * @param backend bộ thực thi phát âm thanh
     */
    private AudioService(AudioSettings settings, AudioBackend backend) {
        this.settings = settings != null ? settings : new AudioSettings();
        this.backend = backend != null ? backend : new SynthBackend();
    }

    /**
     * Lấy thể hiện toàn cục của AudioService, tự động khởi tạo nếu chưa có.
     *
     * @return thể hiện AudioService duy nhất
     */
    public static synchronized AudioService getInstance() {
        if (instance == null) {
            instance = new AudioService(new AudioSettings(), new SynthBackend());
        }
        return instance;
    }

    /**
     * Lấy đối tượng cấu hình âm lượng hiện tại.
     *
     * @return cấu hình âm lượng AudioSettings
     */
    public synchronized AudioSettings getSettings() {
        return settings;
    }

    /**
     * Phát một hiệu ứng âm thanh theo mức âm lượng và trạng thái tắt tiếng SFX hiện hành.
     *
     * @param sound loại hiệu ứng âm thanh cần phát
     */
    public synchronized void playSfx(SoundType sound) {
        if (sound == null || settings.isSfxMuted()) {
            return;
        }
        float volume = settings.getEffectiveSfxVolume();
        if (volume > 0.001f) {
            backend.playSfx(sound.getResourcePath(), volume);
        }
    }

    /**
     * Phát âm thanh nhấn nút giao diện chuẩn.
     */
    public void playButtonClick() {
        playSfx(SoundType.BUTTON_CLICK);
    }

    /**
     * Làm mới âm lượng SFX khi thanh trượt hoặc nút tắt tiếng thay đổi.
     */
    public synchronized void applySettings() {
        backend.setBgmVolume(settings.getEffectiveBgmVolume());
    }

    /**
     * Xử lý chuyển đổi màn hình (có thể dùng để phát âm thanh chuyển cảnh nếu muốn).
     *
     * @param cardName mã định danh màn hình đích
     * @param isVictory cờ báo kết quả thắng cuộc
     * @param isInDungeon true nếu đang trong hầm ngục
     */
    public synchronized void onScreenTransition(String cardName, boolean isVictory, boolean isInDungeon) {
        // Phiên bản này lược bỏ hoàn toàn BGM, giữ hook chuyển màn hình để đảm bảo tương thích API.
    }
}
