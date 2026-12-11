package source.presentation.gui.animation;

import javax.swing.JComponent;
import javax.swing.Timer;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class AnimationManager {

    private static final int DEFAULT_FRAME_DELAY_MS = 16;

    private JComponent targetComponent;

    private final Object lock = new Object();

    private final List<Animation> activeAnimations = new ArrayList<>();

    private final List<Animation> pendingAdd = new ArrayList<>();

    private final List<Animation> pendingRemove = new ArrayList<>();

    private Timer timer;

    private boolean isTicking = false;

    private boolean disposed = false;

    public AnimationManager(JComponent targetComponent) {
        this.targetComponent = targetComponent;
    }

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

    public ValueAnimation startAnimation(long durationMillis, Consumer<Float> onProgress, Runnable onComplete) {
        ValueAnimation anim = new ValueAnimation(durationMillis, onProgress, onComplete);
        addAnimation(anim);
        return anim;
    }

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

    private void tick(long currentTimeMillis) {
        List<Animation> toUpdate;
        synchronized (lock) {
            if (disposed) {
                return;
            }
            isTicking = true;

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

        boolean needsRepaint = false;
        List<Animation> finished = new ArrayList<>();
        for (Animation anim : toUpdate) {
            if (anim.isFinished()) {
                finished.add(anim);
                continue;
            }

if (!anim.isRunning()) {
    anim.start(currentTimeMillis);
}
anim.update(currentTimeMillis);
            needsRepaint = true;
            if (anim.isFinished()) {
                finished.add(anim);
            }
        }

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

        if (needsRepaint && targetComponent != null) {
            targetComponent.repaint();
        }
    }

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

    private void stopTimer() {
        if (timer != null && timer.isRunning()) {
            timer.stop();
        }
    }
}
