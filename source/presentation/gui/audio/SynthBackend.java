package source.presentation.gui.audio;

import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.FloatControl;
import javax.sound.sampled.LineEvent;
import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Triển khai chuẩn của {@link AudioBackend} sử dụng Java Sound API ({@code javax.sound.sampled}).
 * Mọi thao tác âm thanh đều chạy bất đồng bộ trên luồng nền (daemon thread) để không làm trễ luồng giao diện EDT.
 * Người phụ trách: Thành viên 1 (Data Architect & Project Coordinator)
 */
class SynthBackend implements AudioBackend {

    /** Bộ thực thi đơn luồng chạy nền chuyên xử lý lệnh phát âm thanh. */
    private final ExecutorService audioExecutor;
    /** Đoạn âm thanh nhạc nền đang mở hiện tại. */
    private Clip currentBgmClip;
    /** Đường dẫn tài nguyên của bản nhạc nền đang phát. */
    private String currentBgmPath;

    /** Khởi tạo bộ phát âm thanh mặc định với luồng công nhân chạy nền. */
    SynthBackend() {
        this.audioExecutor = Executors.newSingleThreadExecutor(r -> {
            Thread t = new Thread(r, "Audio-Worker-Thread");
            t.setDaemon(true);
            return t;
        });
        this.currentBgmClip = null;
        this.currentBgmPath = null;
    }

    @Override
    public void playSfx(String resourcePath, float volume) {
        if (volume <= 0.001f || resourcePath == null) {
            return;
        }
        audioExecutor.execute(() -> {
            Clip clip = loadClip(resourcePath);
            if (clip != null) {
                applyVolume(clip, volume);
                clip.addLineListener(event -> {
                    if (event.getType() == LineEvent.Type.STOP) {
                        clip.close();
                    }
                });
                clip.start();
            }
        });
    }

    @Override
    public void playBgm(String resourcePath, float volume, boolean loop) {
        if (resourcePath == null) {
            return;
        }
        audioExecutor.execute(() -> {
            // Tránh khởi động lại bản nhạc nền giống hệt nếu nó đang phát
            if (currentBgmClip != null && resourcePath.equals(currentBgmPath) && currentBgmClip.isActive()) {
                applyVolume(currentBgmClip, volume);
                return;
            }
            stopBgmInternal();
            Clip clip = loadClip(resourcePath);
            if (clip != null) {
                currentBgmClip = clip;
                currentBgmPath = resourcePath;
                applyVolume(clip, volume);
                if (loop) {
                    clip.loop(Clip.LOOP_CONTINUOUSLY);
                } else {
                    clip.start();
                }
            }
        });
    }

    @Override
    public void stopBgm() {
        audioExecutor.execute(this::stopBgmInternal);
    }

    /** Dừng và đóng đoạn nhạc nền hiện tại từ bên trong luồng âm thanh. */
    private void stopBgmInternal() {
        if (currentBgmClip != null) {
            try {
                currentBgmClip.stop();
                currentBgmClip.close();
            } catch (Exception ignored) {
                // Bỏ qua an toàn khi thiết bị âm thanh đóng clip
            }
            currentBgmClip = null;
            currentBgmPath = null;
        }
    }

    @Override
    public void setBgmVolume(float volume) {
        audioExecutor.execute(() -> {
            if (currentBgmClip != null) {
                applyVolume(currentBgmClip, volume);
            }
        });
    }

    /**
     * Tải an toàn một đoạn âm thanh từ classpath (hoặc thư mục resources cục bộ dự phòng);
     * trả về {@code null} nếu thiếu tệp hoặc không có thiết bị âm thanh.
     */
    private Clip loadClip(String resourcePath) {
        try (InputStream raw = openResourceStream(resourcePath)) {
            if (raw == null) {
                return null;
            }
            try (BufferedInputStream buffered = new BufferedInputStream(raw);
                 AudioInputStream audioStream = AudioSystem.getAudioInputStream(buffered)) {
                Clip clip = AudioSystem.getClip();
                clip.open(audioStream);
                return clip;
            }
        } catch (Exception ignored) {
            return null;
        }
    }

    private InputStream openResourceStream(String resourcePath) {
        InputStream stream = getClass().getResourceAsStream(resourcePath);
        if (stream != null) {
            return stream;
        }
        String relative = resourcePath.startsWith("/") ? resourcePath.substring(1) : resourcePath;
        File resFile = new File("resources", relative);
        if (resFile.exists() && resFile.isFile()) {
            try {
                return new FileInputStream(resFile);
            } catch (Exception ignored) {
                return null;
            }
        }
        File directFile = new File(relative);
        if (directFile.exists() && directFile.isFile()) {
            try {
                return new FileInputStream(directFile);
            } catch (Exception ignored) {
                return null;
            }
        }
        return null;
    }

    /**
     * Áp dụng độ lợi âm lượng theo thang logarit decibel (dB) phù hợp với cảm nhận thính giác.
     */
    private void applyVolume(Clip clip, float volume) {
        try {
            if (clip.isControlSupported(FloatControl.Type.MASTER_GAIN)) {
                FloatControl gainControl = (FloatControl) clip.getControl(FloatControl.Type.MASTER_GAIN);
                float min = gainControl.getMinimum();
                float max = gainControl.getMaximum();
                if (volume <= 0.0001f) {
                    gainControl.setValue(min);
                } else {
                    float clamped = Math.min(1.0f, volume);
                    float dB = (float) (20.0 * Math.log10(clamped));
                    gainControl.setValue(Math.max(min, Math.min(max, dB)));
                }
            }
        } catch (Exception ignored) {
            // Thiết bị âm thanh không hỗ trợ điều khiển MASTER_GAIN
        }
    }
}
