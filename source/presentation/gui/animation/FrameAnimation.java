package source.presentation.gui.animation;

import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class FrameAnimation implements Animation {

    private enum State {
        READY,
        RUNNING,
        FINISHED,
        CANCELLED
    }

    private List<BufferedImage> frames;

    private long frameDurationMillis;

    private boolean looping;

    private long totalDurationMillis;

    private State state = State.READY;

    private int currentFrameIndex = 0;

    private long startTimeMillis = -1;

    private final List<Runnable> completeCallbacks = new ArrayList<>();

    private final List<Runnable> cancelCallbacks = new ArrayList<>();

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
