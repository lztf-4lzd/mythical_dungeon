package source.presentation.gui.animation;

import java.util.ArrayList;
import java.util.List;

/**
 * Lớp cơ sở trừu tượng quản lý vòng đời và tiến độ hoạt ảnh.
 */
abstract class BaseAnimation implements Animation {

    private enum State {
        READY,
        RUNNING,
        FINISHED,
        CANCELLED
    }

    private final long durationMillis;
    private State state = State.READY;
    private long startTimeMillis = -1;

    private final List<Runnable> completeCallbacks = new ArrayList<>();
    private final List<Runnable> cancelCallbacks = new ArrayList<>();

    protected BaseAnimation(long durationMillis) {
        this.durationMillis = Math.max(0, durationMillis);
    }

    @Override
    public synchronized void start(long startTimeMillis) {
        if (state != State.READY) {
            return;
        }

        this.startTimeMillis = startTimeMillis;
        state = State.RUNNING;

        if (durationMillis == 0) {
            complete();
        }
    }

    @Override
    public synchronized void update(long currentTimeMillis) {
        if (state != State.RUNNING) {
            return;
        }

        long elapsedMillis = Math.max(0, currentTimeMillis - startTimeMillis);

        if (durationMillis == 0 || elapsedMillis >= durationMillis) {
            complete();
            return;
        }

        float progress = (float) elapsedMillis / durationMillis;
        onUpdate(progress);
    }

    private void complete() {
        if (state == State.FINISHED || state == State.CANCELLED) {
            return;
        }

        state = State.FINISHED;
        onUpdate(1.0f);
        onComplete();

        List<Runnable> callbacks = new ArrayList<>(completeCallbacks);
        completeCallbacks.clear();

        for (Runnable callback : callbacks) {
            callback.run();
        }

        cancelCallbacks.clear();
    }

    @Override
    public synchronized void cancel() {
        if (state == State.FINISHED || state == State.CANCELLED) {
            return;
        }

        state = State.CANCELLED;
        onCancel();

        List<Runnable> callbacks = new ArrayList<>(cancelCallbacks);
        cancelCallbacks.clear();

        for (Runnable callback : callbacks) {
            callback.run();
        }

        completeCallbacks.clear();
    }

    @Override
    public synchronized boolean isRunning() {
        return state == State.RUNNING;
    }

    @Override
    public synchronized boolean isFinished() {
        return state == State.FINISHED || state == State.CANCELLED;
    }

    public synchronized boolean isCancelled() {
        return state == State.CANCELLED;
    }

    public synchronized Animation onComplete(Runnable callback) {
        if (callback == null) {
            return this;
        }

        if (state == State.FINISHED) {
            callback.run();
        } else if (state != State.CANCELLED) {
            completeCallbacks.add(callback);
        }

        return this;
    }

    public synchronized Animation onCancel(Runnable callback) {
        if (callback == null) {
            return this;
        }

        if (state == State.CANCELLED) {
            callback.run();
        } else if (state != State.FINISHED) {
            cancelCallbacks.add(callback);
        }

        return this;
    }

    /**
     * Được gọi ở mỗi nhịp cập nhật với tiến độ từ 0.0 đến 1.0.
     */
    protected abstract void onUpdate(float progress);

    /**
     * Hook tùy chọn chạy khi hoạt ảnh kết thúc bình thường.
     */
    protected void onComplete() {
        // Không cần xử lý mặc định.
    }

    /**
     * Hook tùy chọn chạy khi hoạt ảnh bị hủy.
     */
    protected void onCancel() {
        // Không cần xử lý mặc định.
    }
}