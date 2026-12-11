package source.presentation.gui.animation;

interface Animation {

    void start(long startTimeMillis);

    void update(long currentTimeMillis);

    void cancel();

    boolean isRunning();

    boolean isFinished();
}
