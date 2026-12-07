package source.presentation.gui.animation;

import java.util.function.Consumer;

/**
 * Hoạt ảnh chớp sáng trúng đòn điều biến cường độ alpha (0.0 -> 1.0 -> 0.0)
 * phủ lên hình vẽ nhân vật khi bị đánh trúng và trả về 0 khi kết thúc hoặc bị hủy.
 * Người phụ trách: Thành viên 5 (Hệ thống Hoạt ảnh Animation & Màn hình Game)
 */
public class FlashAnimation extends BaseAnimation {
    /** Hàm nhận giá trị alpha chớp sáng ở mỗi nhịp. */
    private Consumer<Float> alphaConsumer;
    /** Cường độ alpha chớp sáng hiện tại (0.0 đến 1.0). */
    private float flashAlpha = 0.0f;

    /**
     * Khởi tạo hoạt ảnh chớp sáng khi trúng đòn.
     *
     * @param durationMillis thời lượng chớp sáng (mili-giây)
     * @param alphaConsumer hàm nhận giá trị alpha mỗi nhịp
     */
    public FlashAnimation(long durationMillis, Consumer<Float> alphaConsumer) {
        super(durationMillis);
        this.alphaConsumer = alphaConsumer != null ? alphaConsumer : a -> {};
    }

    @Override
    protected void onUpdate(float progress) {
        // Đường cong hình chuông theo hàm sin(progress * PI)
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

    /** Đặt lại cường độ chớp sáng về 0. */
    private void reset() {
        flashAlpha = 0.0f;
        alphaConsumer.accept(0.0f);
    }
}