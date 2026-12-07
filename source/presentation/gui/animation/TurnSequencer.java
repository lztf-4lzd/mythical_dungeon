package source.presentation.gui.animation;

import source.application.view.AnimationEvent;
import source.application.combat.TurnReport;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * Điều phối và sắp xếp chuỗi hoạt ảnh chiến đấu theo đúng trình tự từng giai đoạn:
 * (1) Nhịp sát thương DoT đầu lượt -> (2) Chuyển động tấn công/đạn bay -> (3) Điểm va chạm
 * (trúng đòn, chớp sáng, rung màn hình, chữ nổi) -> (4) Thu hồi về tư thế nghỉ -> (5) Khoảng nghỉ giữa hai lượt.
 * Sử dụng thẻ thế hệ (generation token) để vô hiệu hóa an toàn các callback cũ khi hủy hoặc chuyển màn hình.
 * Người phụ trách: Thành viên 5 (Hệ thống Hoạt ảnh Animation & Màn hình Game)
 */
public class TurnSequencer {

    /** Trạng thái máy trạng thái của bộ tuần tự hoạt ảnh lượt. */
    private enum SequencerState {
        IDLE,
        RUNNING,
        FINISHED,
        CANCELLED
    }

    /** Thời gian chờ ổn định sau nhịp sát thương DoT (mili-giây). */
    private static final long DEFAULT_DOT_SETTLE_PAUSE_MS = 235L;
    /** Thời gian chờ ổn định sau khi hoàn tất chuyển động tấn công (mili-giây). */
    private static final long DEFAULT_MOTION_SETTLE_PAUSE_MS = 120L;
    /** Thời gian chờ ổn định cho hiệu ứng tác động trực tiếp không có chuyển động (mili-giây). */
    private static final long DEFAULT_DIRECT_IMPACT_SETTLE_MS = 235L;

    /** Sân khấu hoạt ảnh nhận lệnh vẽ chuyển động và va chạm. */
    private AnimationStage stage;
    /** Bộ quản lý hoạt ảnh điều khiển bộ đếm thời gian. */
    private AnimationManager animationManager;

    /** Trạng thái hiện tại của bộ tuần tự. */
    private SequencerState state = SequencerState.IDLE;
    /** Bộ đếm thế hệ hiện tại dùng để chống callback cũ xâm nhập. */
    private long currentGeneration = 0;

    /** Hàm gọi lại để khóa/mở khóa nút bấm giao diện trong khi đang diễn hoạt. */
    private Consumer<Boolean> inputLockCallback;

    /**
     * Khởi tạo bộ tuần tự gắn với một {@link AnimationStage} và bộ quản lý hoạt ảnh của nó.
     *
     * @param stage sân khấu hoạt ảnh
     */
    public TurnSequencer(AnimationStage stage) {
        this.stage = stage;
        this.animationManager = stage != null ? stage.getAnimationManager() : null;
    }

    /** Kiểm tra bộ tuần tự có đang chạy chuỗi hoạt ảnh hay không. */
    public synchronized boolean isRunning() {
        return state == SequencerState.RUNNING;
    }

    /**
     * Đăng ký hàm gọi lại mỗi khi trạng thái khóa thao tác người chơi thay đổi ({@code true} = khóa, {@code false} = mở).
     *
     * @param inputLockCallback hàm nhận trạng thái khóa
     */
    public void setInputLockCallback(Consumer<Boolean> inputLockCallback) {
        this.inputLockCallback = inputLockCallback;
    }

    // =========================================================================
    // Thực thi chuỗi hoạt ảnh
    // =========================================================================

    /**
     * Tuần tự hóa các sự kiện hoạt ảnh của một hành động chiến đấu đơn lẻ (lượt người chơi hoặc quái vật).
     *
     * @param events danh sách sự kiện hoạt ảnh sinh ra từ kết quả lượt
     * @param report báo cáo lượt tương ứng
     * @param onImpact callback tùy chọn chạy ngay tại thời điểm đòn đánh chạm mục tiêu
     * @param onComplete callback tùy chọn chạy khi toàn bộ chuyển động và phản ứng kết thúc
     */
    public void sequenceActionEvents(
            List<AnimationEvent> events,
            TurnReport report,
            Runnable onImpact,
            Runnable onComplete) {
        final long token;
        synchronized (this) {
            if (state == SequencerState.RUNNING) {
                // Bỏ qua nếu đang có một chuỗi hoạt ảnh khác chạy
                return;
            }
            token = ++currentGeneration;
            state = SequencerState.RUNNING;
        }

        // Khóa nút kỹ năng ngay khi bắt đầu chuỗi hoạt ảnh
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
                executeDirectImpactPhase(token, impactEvents, onImpact, onComplete);
            }
        });
    }

    /** Thực thi giai đoạn hiển thị sát thương theo lượt (DoT). */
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
                stage.playImpactEvents(List.of(dot), null);
            }
        }

        schedulePause(token, DEFAULT_DOT_SETTLE_PAUSE_MS, onPhaseComplete);
    }

    /** Thực thi giai đoạn chuyển động tấn công và kích hoạt phản ứng tại điểm va chạm. */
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
                    // Callback tại điểm va chạm: hiện số dame/rung/âm thanh + trừ máu (onImpact)
                    () -> {
                        if (!isTokenValid(token)) {
                            return;
                        }
                        stage.playImpactEvents(impactEvents, null);
                        runSafely(onImpact);
                    },
                    // Callback khi chuyển động kết thúc: đợi nhịp ổn định rồi mở khóa nút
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

    /** Thực thi giai đoạn phản ứng va chạm trực tiếp khi không có chuyển động tấn công. */
    private void executeDirectImpactPhase(
            long token,
            List<AnimationEvent> impactEvents,
            Runnable onImpact,
            Runnable onComplete) {
        if (!isTokenValid(token)) {
            return;
        }
        if (stage != null) {
            stage.playImpactEvents(impactEvents, null);
        }
        runSafely(onImpact);
        schedulePause(token, DEFAULT_DIRECT_IMPACT_SETTLE_MS,
                () -> finishSequence(token, onComplete));
    }

    // =========================================================================
    // Vòng đời, Hủy & Dọn dẹp
    // =========================================================================

    /**
     * Hủy ngay lập tức chuỗi hoạt ảnh đang chạy, tăng mã thế hệ để loại bỏ các callback đang chờ
     * và thông báo mở khóa thao tác người chơi.
     */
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

    /** Kiểm tra mã thế hệ còn hợp lệ và chuỗi vẫn đang chạy hay không. */
    private synchronized boolean isTokenValid(long token) {
        return token == currentGeneration && state == SequencerState.RUNNING;
    }

    /** Đánh dấu kết thúc chuỗi hoạt ảnh hiện tại, mở khóa đầu vào và gọi callback hoàn tất. */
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

    /** Thông báo trạng thái khóa/mở khóa thao tác tới giao diện chiến đấu. */
    private void notifyInputLock(boolean locked) {
        if (inputLockCallback != null) {
            try {
                inputLockCallback.accept(locked);
            } catch (Exception e) {
                // Bảo vệ trước lỗi từ phía gọi
            }
        }
    }

    // =========================================================================
    // Hỗ trợ nội bộ
    // =========================================================================

    /** Tạo khoảng nghỉ có kiểm tra token bằng AnimationManager. */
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
                // Bảo vệ luồng hoạt ảnh trước ngoại lệ từ callback bên ngoài
            }
        }
    }

    /** Phân loại sự kiện DoT (chỉnh lại theo tên enum trong AnimationEvent nếu khác). */
    private boolean isDotEvent(AnimationEvent event) {
        String typeName = event.getType() != null ? event.getType().name() : "";
        return typeName.contains("DOT");
    }

    /** Phân loại sự kiện chuyển động tấn công/niệm phép (chỉnh lại theo enum trong AnimationEvent nếu khác). */
    private boolean isActionEvent(AnimationEvent event) {
        String typeName = event.getType() != null ? event.getType().name() : "";
        return typeName.contains("ATTACK")
                || typeName.contains("LUNGE")
                || typeName.contains("PROJECTILE")
                || typeName.contains("CAST")
                || typeName.contains("SKILL");
    }
}