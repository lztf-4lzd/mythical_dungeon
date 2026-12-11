package source.presentation.gui.animation;

import source.application.view.AnimationEvent;
import source.application.combat.TurnReport;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class TurnSequencer {

    private enum SequencerState {
        IDLE,
        RUNNING,
        FINISHED,
        CANCELLED
    }

    private static final long DEFAULT_DOT_SETTLE_PAUSE_MS = 235L;

    private static final long DEFAULT_MOTION_SETTLE_PAUSE_MS = 120L;

    private static final long DEFAULT_DIRECT_IMPACT_SETTLE_MS = 235L;

    private AnimationStage stage;

    private AnimationManager animationManager;

    private SequencerState state = SequencerState.IDLE;

    private long currentGeneration = 0;

    private Consumer<Boolean> inputLockCallback;

    public TurnSequencer(AnimationStage stage) {
        this.stage = stage;
        this.animationManager = stage != null ? stage.getAnimationManager() : null;
    }

    public synchronized boolean isRunning() {
        return state == SequencerState.RUNNING;
    }

    public void setInputLockCallback(Consumer<Boolean> inputLockCallback) {
        this.inputLockCallback = inputLockCallback;
    }

    public void sequenceActionEvents(
            List<AnimationEvent> events,
            TurnReport report,
            Runnable onImpact,
            Runnable onComplete) {
        final long token;
        synchronized (this) {
            if (state == SequencerState.RUNNING) {

                return;
            }
            token = ++currentGeneration;
            state = SequencerState.RUNNING;
        }

        notifyInputLock(true);

        List<AnimationEvent> dotEvents = new ArrayList<>();
        List<AnimationEvent> impactEvents = new ArrayList<>();
        AnimationEvent actionEvent = null;

        if (events != null) {
            for (AnimationEvent event : events) {
                if (event == null) {
                    continue;
                }
                if (isDotEvent(event)) {
                    dotEvents.add(event);
                } else if (actionEvent == null && isActionEvent(event)) {
                    actionEvent = event;
                } else {
                    impactEvents.add(event);
                }
            }
        }

        final AnimationEvent primaryAction = actionEvent;
        executeDotPhase(token, dotEvents, () -> {
            if (!isTokenValid(token)) {
                return;
            }
            if (primaryAction != null) {
                executeActionPhase(token, primaryAction, impactEvents, report, onImpact, onComplete);
            } else {
                executeDirectImpactPhase(token, impactEvents, report, onImpact, onComplete);
            }
        });
    }

    private void executeDotPhase(
            long token,
            List<AnimationEvent> dotEvents,
            Runnable onPhaseComplete) {
        if (!isTokenValid(token)) {
            return;
        }
        if (dotEvents == null || dotEvents.isEmpty()) {
            if (onPhaseComplete != null) {
                onPhaseComplete.run();
            }
            return;
        }

        if (stage != null) {
            for (AnimationEvent dot : dotEvents) {
                stage.playDotTick(dot, null);
            }
        }

        schedulePause(token, DEFAULT_DOT_SETTLE_PAUSE_MS, onPhaseComplete);
    }

    private void executeActionPhase(
            long token,
            AnimationEvent actionEvent,
            List<AnimationEvent> impactEvents,
            TurnReport report,
            Runnable onImpact,
            Runnable onComplete) {
        if (!isTokenValid(token)) {
            return;
        }

        if (stage != null) {
            stage.playActionMotion(
                    actionEvent,
                    report,

                    () -> {
                        if (!isTokenValid(token)) {
                            return;
                        }
                        stage.playImpactEvents(impactEvents, report);
                        runSafely(onImpact);
                    },

                    () -> {
                        if (!isTokenValid(token)) {
                            return;
                        }
                        schedulePause(token, DEFAULT_MOTION_SETTLE_PAUSE_MS,
                                () -> finishSequence(token, onComplete));
                    }
            );
        } else {
            runSafely(onImpact);
            finishSequence(token, onComplete);
        }
    }

    private void executeDirectImpactPhase(
            long token,
            List<AnimationEvent> impactEvents,
            TurnReport report,
            Runnable onImpact,
            Runnable onComplete) {
        if (!isTokenValid(token)) {
            return;
        }
        if (stage != null) {
            stage.playImpactEvents(impactEvents, report);
        }
        runSafely(onImpact);
        schedulePause(token, DEFAULT_DIRECT_IMPACT_SETTLE_MS,
                () -> finishSequence(token, onComplete));
    }

    public synchronized void cancel() {
        if (state == SequencerState.CANCELLED) {
            return;
        }
        state = SequencerState.CANCELLED;
        currentGeneration++;
        if (stage != null) {
            stage.clearAnimations();
        }
        notifyInputLock(false);
    }

    private synchronized boolean isTokenValid(long token) {
        return token == currentGeneration && state == SequencerState.RUNNING;
    }

    private void finishSequence(long token, Runnable onComplete) {
        synchronized (this) {
            if (token != currentGeneration || state != SequencerState.RUNNING) {
                return;
            }
            state = SequencerState.FINISHED;
        }
        notifyInputLock(false);
        runSafely(onComplete);
    }

    private void notifyInputLock(boolean locked) {
        if (inputLockCallback != null) {
            try {
                inputLockCallback.accept(locked);
            } catch (Exception e) {

            }
        }
    }

    private void schedulePause(long token, long delayMillis, Runnable onDone) {
        if (animationManager != null && delayMillis > 0) {
            animationManager.startAnimation(delayMillis, p -> {}, () -> {
                if (isTokenValid(token)) {
                    runSafely(onDone);
                }
            });
        } else if (isTokenValid(token)) {
            runSafely(onDone);
        }
    }

    private void runSafely(Runnable task) {
        if (task != null) {
            try {
                task.run();
            } catch (Exception e) {

            }
        }
    }

    private boolean isDotEvent(AnimationEvent event) {
        return event.getType() == AnimationEvent.EventType.EFFECT_TICK;
    }

    private boolean isActionEvent(AnimationEvent event) {
        return event.getType() == AnimationEvent.EventType.ACTION_NAME;
    }
}
