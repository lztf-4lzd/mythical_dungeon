package source.presentation.gui.animation;

import java.util.function.Consumer;

public class FlashAnimation extends BaseAnimation {

    private Consumer<Float> alphaConsumer;

    private float flashAlpha = 0.0f;

    public FlashAnimation(long durationMillis, Consumer<Float> alphaConsumer) {
        super(durationMillis);
        this.alphaConsumer = alphaConsumer != null ? alphaConsumer : a -> {};
    }

    @Override
    protected void onUpdate(float progress) {

        flashAlpha = Math.max(0.0f, Math.min(1.0f, (float) Math.sin(progress * Math.PI)));
        alphaConsumer.accept(flashAlpha);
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
        flashAlpha = 0.0f;
        alphaConsumer.accept(0.0f);
    }
}
