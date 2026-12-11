package source.presentation.gui.animation;

import java.util.function.Consumer;

public class LungeAnimation extends BaseAnimation {

    private boolean isAttackerHero;

    private int maxDistance;

    private Consumer<Integer> offsetConsumer;

    private int currentOffset = 0;

    public LungeAnimation(long durationMillis, boolean isAttackerHero, int maxDistance, Consumer<Integer> offsetConsumer) {
        super(durationMillis);
        this.isAttackerHero = isAttackerHero;
        this.maxDistance = Math.max(10, maxDistance);
        this.offsetConsumer = offsetConsumer != null ? offsetConsumer : o -> {};
    }

    @Override
    protected void onUpdate(float progress) {
        float pullback = maxDistance * 0.15f;
        float rawOffset;

        if (progress < 0.20f) {

            float t = progress / 0.20f;
            rawOffset = -pullback * t;
        } else if (progress < 0.50f) {

            float t = (progress - 0.20f) / 0.30f;
            float eased = 1.0f - (1.0f - t) * (1.0f - t);
            rawOffset = -pullback + (maxDistance + pullback) * eased;
        } else {

            float t = (progress - 0.50f) / 0.50f;
            float eased = 1.0f - t;
            rawOffset = maxDistance * eased * eased;
        }

        int direction = isAttackerHero ? 1 : -1;
        currentOffset = Math.round(rawOffset * direction);
        offsetConsumer.accept(currentOffset);
    }

    @Override
    protected void onComplete() {
        reset();
    }

    @Override
    protected void onCancel() {
        reset();
    }

    private void reset() {
        currentOffset = 0;
        offsetConsumer.accept(0);
    }
}
