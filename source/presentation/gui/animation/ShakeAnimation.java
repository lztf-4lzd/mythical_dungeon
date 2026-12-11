package source.presentation.gui.animation;

import java.util.function.BiConsumer;

public class ShakeAnimation extends BaseAnimation {

    private float amplitude;

    private BiConsumer<Integer, Integer> offsetConsumer;

    private int offsetX = 0;

    private int offsetY = 0;

    public ShakeAnimation(long durationMillis, float amplitude, BiConsumer<Integer, Integer> offsetConsumer) {
        super(durationMillis);
        this.amplitude = Math.max(1.0f, amplitude);
        this.offsetConsumer = offsetConsumer != null ? offsetConsumer : (x, y) -> {};
    }

    @Override
    protected void onUpdate(float progress) {
        float damping = 1.0f - progress;

        offsetX = (int) Math.round(damping * amplitude * Math.sin(progress * 8.0 * Math.PI));
        offsetY = (int) Math.round(damping * (amplitude * 0.5f) * Math.cos(progress * 6.0 * Math.PI));
        offsetConsumer.accept(offsetX, offsetY);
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
        offsetX = 0;
        offsetY = 0;
        offsetConsumer.accept(0, 0);
    }
}
