package source.presentation.gui.animation;

import java.util.function.Consumer;

class ValueAnimation extends BaseAnimation {

    private Consumer<Float> progressConsumer;

    @SuppressWarnings("this-escape")
    ValueAnimation(long durationMillis, Consumer<Float> progressConsumer, Runnable onComplete) {
        super(durationMillis);
        this.progressConsumer = progressConsumer != null ? progressConsumer : p -> {};
        if (onComplete != null) {
            onComplete(onComplete);
        }
    }

    @Override
    protected void onUpdate(float progress) {
        progressConsumer.accept(progress);
    }
}
