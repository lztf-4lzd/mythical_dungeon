package source.application.flow;

import source.application.view.AnimationEvent;
import source.application.view.BattleView;
import source.application.combat.BattleSession;
import source.application.combat.TurnReport;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Bộ điều phối luồng chiến đấu kết nối {@link BattleSession} với các màn hình giao diện
 * qua từng bước rời rạc kèm luồng sự kiện hoạt ảnh.
 * Người phụ trách: Thành viên 3 (Luồng Game & Sinh Ngục tối)
 */
public class BattleFlow {

    /** Kết quả có cấu trúc trả về sau mỗi bước hoặc hành động chiến đấu. */
    public static final class BattleStepResult {
        private TurnReport report;
        private List<AnimationEvent> animationEvents;
        private BattleView battleView;

        /** Khởi tạo kết quả bước chiến đấu gồm báo cáo lượt, danh sách sự kiện hoạt ảnh và mô hình hiển thị. */
        private BattleStepResult(
                TurnReport report,
                List<AnimationEvent> animationEvents,
                BattleView battleView) {
        this.report = report;
        this.animationEvents = animationEvents == null ? List.of() : Collections.unmodifiableList(new ArrayList<>(animationEvents));
        this.battleView = battleView;
    }

        /** Trả về báo cáo lượt đấu chi tiết. */
        public TurnReport getReport() {
        return report;
    }

        /** Trả về danh sách các sự kiện hoạt ảnh phát sinh trong bước này. */
        public List<AnimationEvent> getAnimationEvents() {
        return animationEvents;
    }

        /** Trả về mô hình hiển thị trạng thái trận đánh sau bước này. */
        public BattleView getBattleView() {
        return battleView;
    }
    }

    /** Phiên chiến đấu cơ sở. */
    private BattleSession session;
    /** Danh sách toàn bộ các dòng nhật ký chiến đấu đã tích lũy từ đầu trận. */
    private List<String> accumulatedLogs;

    /** Khởi tạo luồng chiến đấu bọc quanh một {@link BattleSession} có sẵn. */
    BattleFlow(BattleSession session) {
        if (session == null)
        throw new IllegalArgumentException("BattleSession cannot be null.");
        this.session = session;
        this.accumulatedLogs = new ArrayList<>();
    }

    /**
     * Bắt đầu phiên chiến đấu, mở vòng 1 và trả về kết quả bước đầu tiên.
     */
    public BattleStepResult startBattle() {
        TurnReport report = session.start();
        recordReportLogs(report);
        List<AnimationEvent> events = EventMapper.toAnimationEvents(report);
        return new BattleStepResult(report, events, getView());
    }

    /**
     * Thực thi riêng hành động của người chơi ở chế độ rời rạc (không tự động chạy lượt phản công của quái vật).
     *
     * @param skillSlotIndex chỉ số ô kỹ năng được chọn (bắt đầu từ 0)
     * @return kết quả bước chiến đấu kèm danh sách sự kiện hoạt ảnh
     */
    public BattleStepResult executePlayerAction(int skillSlotIndex) {
        TurnReport report = session.executePlayerActionOnly(skillSlotIndex);
        recordReportLogs(report);
        List<AnimationEvent> events = EventMapper.toAnimationEvents(report);
        return new BattleStepResult(report, events, getView());
    }

    /**
     * Thực thi riêng hành động của quái vật ở chế độ rời rạc khi đang ở trạng thái {@code AWAITING_MONSTER_ACTION}.
     *
     * @return kết quả bước chiến đấu của quái vật kèm danh sách sự kiện hoạt ảnh
     */
    public BattleStepResult executeMonsterAction() {
        TurnReport report = session.executeMonsterActionOnly();
        recordReportLogs(report);
        List<AnimationEvent> events = EventMapper.toAnimationEvents(report);
        return new BattleStepResult(report, events, getView());
    }

    /**
     * Tạo ảnh chụp {@link BattleView} mới phản ánh trạng thái hiện tại và nhật ký tích lũy.
     */
    public BattleView getView() {
        return ViewMapper.toBattleView(session, accumulatedLogs);
    }

    /** Kiểm tra xem phiên có đang chờ hành động của người chơi hay không. */
    public boolean isAwaitingPlayerAction() {
        return session.isAwaitingPlayerAction();
    }

    /** Kiểm tra xem phiên có đang chờ hành động của quái vật hay không. */
    public boolean isAwaitingMonsterAction() {
        return session.isAwaitingMonsterAction();
    }

    /** Kiểm tra xem trận đánh đã kết thúc hay chưa. */
    public boolean isGameOver() {
        return session.isGameOver();
    }

    /** Kiểm tra xem người chơi đã chiến thắng hay chưa. */
    public boolean isVictory() {
        return session.isVictory();
    }

    /** Ghi nối các dòng thông điệp từ báo cáo lượt vào danh sách nhật ký tích lũy. */
    private void recordReportLogs(TurnReport report) {
        if (report != null && report.getMessages() != null)
        accumulatedLogs.addAll(report.getMessages());
    }
}
