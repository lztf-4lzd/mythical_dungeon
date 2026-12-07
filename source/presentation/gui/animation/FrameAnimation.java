package source.presentation.gui.animation;

import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Hoạt ảnh khung hình (sprite frames) chạy chuỗi ảnh {@link BufferedImage} theo chu kỳ cố định,
 * hỗ trợ lặp vô tận (ví dụ: tư thế nghỉ Idle) hoặc phát một lần (ví dụ: đòn tấn công, trúng đòn).
 * Người phụ trách: Thành viên 5 (Hệ thống Hoạt ảnh Animation & Màn hình Game)
 */
public class FrameAnimation implements Animation {

    /** Trạng thái vòng đời của hoạt ảnh khung hình. */
    private enum State {
        READY,
        RUNNING,
        FINISHED,
        CANCELLED
    }

    /** Danh sách bất biến các khung hình của hoạt ảnh. */
    private List<BufferedImage> frames;
    /** Thời lượng hiển thị mỗi khung hình (mili-giây). */
    private long frameDurationMillis;
    /** Cờ cho phép lặp lại vô tận. */
    private boolean looping;
    /** Tổng thời lượng của một chu kỳ đầy đủ (mili-giây). */
    private long totalDurationMillis;

    /** Trạng thái hiện tại của hoạt ảnh. */
    private State state = State.READY;
    /** Chỉ số khung hình đang hiển thị (tính từ 0). */
    private int currentFrameIndex = 0;
    /** Mốc thời gian bắt đầu hoạt ảnh (mili-giây). */
    private long startTimeMillis = -1;
    /** Danh sách callback khi hoàn tất. */
    private final List<Runnable> completeCallbacks = new ArrayList<>();
    /** Danh sách callback khi bị hủy. */
    private final List<Runnable> cancelCallbacks = new ArrayList<>();

    /**
     * Khởi tạo hoạt ảnh khung hình với danh sách ảnh, thời lượng mỗi khung và chế độ lặp.
     *
     * @param frames danh sách khung hình
     * @param frameDurationMillis thời lượng mỗi khung hình (mili-giây)
     * @param looping {@code true} nếu lặp liên tục, {@code false} nếu chỉ phát một lần
     */
    public FrameAnimation(List<BufferedImage> frames, long frameDurationMillis, boolean looping) {
        if (frames != null && !frames.isEmpty()) {
            this.frames = Collections.unmodifiableList(new ArrayList<>(frames));
        } else {
            this.frames = Collections.emptyList();
        }
        this.frameDurationMillis = Math.max(1, frameDurationMillis);
        this.looping = looping;
        this.totalDurationMillis = this.frames.size() * this.frameDurationMillis;
    }

    @Override
    public synchronized void start(long startTimeMillis) {
        if (state != State.READY) {
            return;
        }
        this.startTimeMillis = startTimeMillis;
        this.state = State.RUNNING;
        this.currentFrameIndex = 0;
        if (frames.isEmpty()) {
            complete();
        }
    }

    @Override
    public synchronized void update(long currentTimeMillis) {
        if (state != State.RUNNING) {
            return;
        }
        if (startTimeMillis < 0) {
            start(currentTimeMillis);
        }
        if (state != State.RUNNING) {
            return;
        }

        if (frames.isEmpty()) {
            complete();
            return;
        }

        long elapsed = Math.max(0L, currentTimeMillis - startTimeMillis);
        if (!looping && elapsed >= totalDurationMillis) {
            complete();
            return;
        }

        currentFrameIndex = (int) ((elapsed / frameDurationMillis) % frames.size());
    }

    private synchronized void complete() {
        if (state == State.FINISHED || state == State.CANCELLED) {
            return;
        }
        state = State.FINISHED;
        if (!frames.isEmpty()) {
            currentFrameIndex = frames.size() - 1;
        }
        List<Runnable> callbacks = new ArrayList<>(completeCallbacks);
        completeCallbacks.clear();
        cancelCallbacks.clear();
        for (Runnable cb : callbacks) {
            try {
                cb.run();
            } catch (RuntimeException ignored) {
                // Tránh gián đoạn các callback còn lại
            }
        }
    }

    @Override
    public synchronized void cancel() {
        if (state == State.FINISHED || state == State.CANCELLED) {
            return;
        }
        state = State.CANCELLED;
        List<Runnable> callbacks = new ArrayList<>(cancelCallbacks);
        cancelCallbacks.clear();
        completeCallbacks.clear();
        for (Runnable cb : callbacks) {
            try {
                cb.run();
            } catch (RuntimeException ignored) {
                // Tránh gián đoạn các callback còn lại
            }
        }
    }

    @Override
    public synchronized boolean isRunning() {
        return state == State.RUNNING;
    }

    @Override
    public synchronized boolean isFinished() {
        return state == State.FINISHED || state == State.CANCELLED;
    }

    public synchronized Animation onComplete(Runnable callback) {
        if (callback != null) {
            if (state == State.FINISHED) {
                callback.run();
            } else if (state != State.CANCELLED) {
                completeCallbacks.add(callback);
            }
        }
        return this;
    }

    public synchronized Animation onCancel(Runnable callback) {
        if (callback != null) {
            if (state == State.CANCELLED) {
                callback.run();
            } else if (state != State.FINISHED) {
                cancelCallbacks.add(callback);
            }
        }
        return this;
    }

    /**
     * Lấy ảnh của khung hình đang hoạt động hiện tại, hoặc {@code null} nếu danh sách khung trống.
     */
    public synchronized BufferedImage getCurrentFrame() {
        if (frames.isEmpty()) {
            return null;
        }
        if (currentFrameIndex < 0 || currentFrameIndex >= frames.size()) {
            return frames.get(0);
        }
        return frames.get(currentFrameIndex);
    }
}