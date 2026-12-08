package source.presentation.gui.animation;

import javax.swing.JComponent;
import javax.swing.Timer;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * Điều phối và vận hành các hoạt ảnh đang chạy bằng một {@link Timer} Swing dùng chung,
 * cập nhật tiến độ theo thời gian thực và yêu cầu vẽ lại thành phần giao diện đích.
 * An toàn đa luồng khi thêm/hủy, hỗ trợ gọi đệ quy trong nhịp tick và tự dừng timer khi rảnh.
 * Người phụ trách: Thành viên 5 (Hệ thống Hoạt ảnh Animation & Màn hình Game)
 */
public class AnimationManager {

    /** Chu kỳ khung hình mặc định (~60 FPS). */
    private static final int DEFAULT_FRAME_DELAY_MS = 16;

    /** Thành phần giao diện cần vẽ lại sau mỗi nhịp hoạt ảnh. */
    private JComponent targetComponent;
    /** Khóa đồng bộ hóa truy cập danh sách hoạt ảnh. */
    private final Object lock = new Object();

    /** Danh sách các hoạt ảnh đang chạy. */
    private final List<Animation> activeAnimations = new ArrayList<>();
    /** Hàng đợi hoạt ảnh chờ thêm vào khi đang ở giữa nhịp tick. */
    private final List<Animation> pendingAdd = new ArrayList<>();
    /** Hàng đợi hoạt ảnh chờ xóa khi đang ở giữa nhịp tick. */
    private final List<Animation> pendingRemove = new ArrayList<>();

    /** Bộ đếm nhịp Swing dùng chung. */
    private Timer timer;
    /** Cờ đánh dấu đang ở trong chu kỳ xử lý tick. */
    private boolean isTicking = false;
    /** Cờ đánh dấu bộ quản lý đã bị giải phóng. */
    private boolean disposed = false;

    /**
     * Khởi tạo bộ quản lý hoạt ảnh gắn với một thành phần giao diện.
     *
     * @param targetComponent thành phần sẽ được gọi {@code repaint()} khi hoạt ảnh cập nhật
     */
    public AnimationManager(JComponent targetComponent) {
        this.targetComponent = targetComponent;
    }

    /**
     * Đăng ký và kích hoạt một hoạt ảnh; tự động bật bộ đếm nhịp nếu chưa chạy.
     *
     * @param animation hoạt ảnh cần thêm
     */
    public void addAnimation(Animation animation) {
        if (animation == null) {
            return;
        }
        synchronized (lock) {
            if (disposed || animation.isFinished()) {
                return;
            }
            if (isTicking) {
                pendingAdd.add(animation);
            } else {
                activeAnimations.add(animation);
            }
            ensureTimerRunning();
        }
    }

    /**
     * Tạo nhanh, đăng ký và bắt đầu một hoạt ảnh nội suy giá trị kèm callback hoàn tất.
     *
     * @param durationMillis thời lượng hoạt ảnh (mili-giây)
     * @param onProgress hàm nhận tiến độ (0.0 đến 1.0) mỗi nhịp
     * @param onComplete hàm gọi lại khi hoạt ảnh kết thúc
     * @return đối tượng {@link ValueAnimation} vừa tạo
     */
    public ValueAnimation startAnimation(long durationMillis, Consumer<Float> onProgress, Runnable onComplete) {
        ValueAnimation anim = new ValueAnimation(durationMillis, onProgress, onComplete);
        addAnimation(anim);
        return anim;
    }

    /**
     * Hủy một hoạt ảnh cụ thể và loại bỏ khỏi danh sách đang chạy.
     *
     * @param animation hoạt ảnh cần hủy
     */
    public void cancelAnimation(Animation animation) {
        if (animation == null) {
            return;
        }
        animation.cancel();
        synchronized (lock) {
            if (isTicking) {
                pendingRemove.add(animation);
            } else {
                activeAnimations.remove(animation);
                pendingAdd.remove(animation);
                if (activeAnimations.isEmpty() && pendingAdd.isEmpty()) {
                    stopTimer();
                }
            }
        }
    }

    /**
     * Hủy toàn bộ các hoạt ảnh đang chạy và đang chờ, đồng thời dừng ngay bộ đếm nhịp.
     */
    public void cancelAll() {
        List<Animation> toCancel;
        synchronized (lock) {
            toCancel = new ArrayList<>(activeAnimations);
            toCancel.addAll(pendingAdd);
            activeAnimations.clear();
            pendingAdd.clear();
            pendingRemove.clear();
            stopTimer();
        }
        for (Animation anim : toCancel) {
            anim.cancel();
        }
    }

    /**
     * Cập nhật toàn bộ hoạt ảnh đang chạy tới mốc thời gian chỉ định, dọn dẹp các hoạt ảnh đã xong
     * và yêu cầu vẽ lại thành phần giao diện nếu có thay đổi trạng thái.
     *
     * @param currentTimeMillis mốc thời gian hiện tại (mili-giây)
     */
    private void tick(long currentTimeMillis) {
        List<Animation> toUpdate;
        synchronized (lock) {
            if (disposed) {
                return;
            }
            isTicking = true;

            // 1. Chuyển các hoạt ảnh đang chờ thêm vào danh sách chính
            if (!pendingAdd.isEmpty()) {
                activeAnimations.addAll(pendingAdd);
                pendingAdd.clear();
            }
            if (!pendingRemove.isEmpty()) {
                activeAnimations.removeAll(pendingRemove);
                pendingRemove.clear();
            }

            toUpdate = new ArrayList<>(activeAnimations);
        }

        // 2. Cập nhật tiến độ bên ngoài khối synchronized để tránh deadlock khi callback gọi lại manager
        boolean needsRepaint = false;
        List<Animation> finished = new ArrayList<>();
        for (Animation anim : toUpdate) {
            if (anim.isFinished()) {
                finished.add(anim);
                continue;
            }
        // Trong vòng lặp cập nhật hoạt ảnh của hàm tick(long currentTimeMillis):
if (!anim.isRunning()) {
    anim.start(currentTimeMillis);
}
anim.update(currentTimeMillis);
            needsRepaint = true;
            if (anim.isFinished()) {
                finished.add(anim);
            }
        }

        // 3. Dọn dẹp hoạt ảnh đã xong và hợp nhất các thay đổi phát sinh trong lúc tick
        synchronized (lock) {
            activeAnimations.removeAll(finished);
            if (!pendingAdd.isEmpty()) {
                activeAnimations.addAll(pendingAdd);
                pendingAdd.clear();
            }
            if (!pendingRemove.isEmpty()) {
                activeAnimations.removeAll(pendingRemove);
                pendingRemove.clear();
            }
            isTicking = false;

            if (activeAnimations.isEmpty()) {
                stopTimer();
            }
        }

        // 4. Vẽ lại giao diện nếu có hoạt ảnh vừa cập nhật
        if (needsRepaint && targetComponent != null) {
            targetComponent.repaint();
        }
    }

    /** Đảm bảo bộ đếm nhịp Swing đang chạy khi có hoạt ảnh hoạt động. */
    private void ensureTimerRunning() {
        if (disposed) {
            return;
        }
        if (timer == null) {
            timer = new Timer(DEFAULT_FRAME_DELAY_MS, e -> {
                long now = System.currentTimeMillis();
                tick(now);
            });
        }
        if (!timer.isRunning()) {
            timer.start();
        }
    }

    /** Dừng bộ đếm nhịp Swing khi danh sách hoạt ảnh trống. */
    private void stopTimer() {
        if (timer != null && timer.isRunning()) {
            timer.stop();
        }
    }
}