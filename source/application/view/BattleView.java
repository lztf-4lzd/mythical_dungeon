package source.application.view;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Mô hình hiển thị bất biến biểu diễn toàn bộ trạng thái màn hình chiến đấu tại một thời điểm.
 * Người phụ trách: Thành viên 1 (Data Architect & Project Coordinator)
 */
public final class BattleView {
    private final int roundNumber;
    private final CombatantView hero;
    private final CombatantView monster;
    private final List<SkillView> heroSkills;
    private final List<String> eventLogs;

    /** Khởi tạo mô hình hiển thị trận đánh từ số vòng, hai chiến binh, kỹ năng và nhật ký. */
    public BattleView(
            int roundNumber,
            CombatantView hero,
            CombatantView monster,
            List<SkillView> heroSkills,
            List<String> eventLogs) {
        this.roundNumber = roundNumber;
        this.hero = hero;
        this.monster = monster;
        this.heroSkills = heroSkills == null
                ? List.of()
                : Collections.unmodifiableList(new ArrayList<>(heroSkills));
        this.eventLogs = eventLogs == null
                ? List.of()
                : Collections.unmodifiableList(new ArrayList<>(eventLogs));
    }

    /** Trả về số thứ tự vòng đấu hiện tại. */
    public int getRoundNumber() {
        return roundNumber;
    }

    /** Trả về mô hình hiển thị của anh hùng. */
    public CombatantView getHero() {
        return hero;
    }

    /** Trả về mô hình hiển thị của quái vật. */
    public CombatantView getMonster() {
        return monster;
    }

    /** Trả về danh sách mô hình hiển thị các kỹ năng đang trang bị của anh hùng. */
    public List<SkillView> getHeroSkills() {
        return heroSkills;
    }

    /** Trả về danh sách nhật ký sự kiện chiến đấu. */
    public List<String> getEventLogs() {
        return eventLogs;
    }
}
