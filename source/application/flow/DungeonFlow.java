package source.application.flow;

import source.application.view.DungeonView;
import source.domain.entity.character.Character;
import source.domain.entity.skill.Skill;
import source.application.combat.BattleSession;
import source.application.dungeon.DungeonRun;
import source.application.dungeon.FloorCatalog;

import java.util.List;

/**
 * Bộ điều phối luồng hầm ngục kết nối tiến trình {@link DungeonRun} với các màn
 * hình giao diện, quản lý các cuộc chạm trán, nghỉ ngơi tại lửa trại và vòng đời của
 * {@link BattleFlow}.
 * Người phụ trách: Thành viên 3 (Luồng Game & Sinh Ngục tối)
 */
public class DungeonFlow {

    /** Tiến trình hầm ngục cơ sở. */
    private DungeonRun dungeonRun;
    /** Phiên chiến đấu hiện tại đang diễn ra. */
    private BattleSession currentSession;

    /** Khởi tạo luồng hầm ngục mới cho anh hùng và loại hầm ngục được chọn. */
    DungeonFlow(Character hero, FloorCatalog.DungeonType dungeonType) {
        this.dungeonRun = new DungeonRun(hero, dungeonType);
    }

    /** Bắt đầu chuyến thám hiểm hầm ngục. */
    void startRun() {
        dungeonRun.startRun();
    }

    /** Trang bị danh sách kỹ năng chiến thuật mới cho anh hùng. */
    public void setHeroLoadout(List<Skill> tacticalSkills) {
        dungeonRun.setHeroLoadout(tacticalSkills);
    }

    /** Xác nhận giữ nguyên bộ kỹ năng hiện tại của anh hùng. */
    public void confirmLoadout() {
        dungeonRun.confirmLoadout();
    }

    /**
     * Bước vào cuộc chạm trán tiếp theo trên tầng hiện tại, khởi tạo và trả về
     * {@link BattleFlow} mới.
     */
    public BattleFlow startNextBattle() {
        currentSession = dungeonRun.startNextBattle();
        return new BattleFlow(currentSession);
    }

    /**
     * Khép lại trận đánh hiện tại sau khi có kết quả, trao thưởng EXP, hồi phục và
     * đẩy tiến trình hầm ngục.
     */
    public void concludeCurrentBattle() {
        if (currentSession != null && currentSession.isGameOver()) {
            dungeonRun.concludeBattle(currentSession.isVictory());
            currentSession = null;
        }
    }

    /**
     * Trả về mô hình hiển thị bất biến của trạng thái thám hiểm hầm ngục hiện tại.
     */
    public DungeonView getDungeonView() {
        return ViewMapper.toDungeonView(dungeonRun);
    }

    /** Trả về đối tượng {@link DungeonRun} cơ sở. */
    public DungeonRun getDungeonRun() {
        return dungeonRun;
    }

    /** Trả về nhân vật anh hùng. */
    public Character getHero() {
        return dungeonRun.getHero();
    }

    /** Kiểm tra xem người chơi có đang ở trạm nghỉ lửa trại hay không. */
    public boolean isCampfire() {
        return dungeonRun.getState() == DungeonRun.DungeonState.CAMPFIRE;
    }

    /** Kiểm tra xem người chơi đã hoàn thành hầm ngục hay chưa. */
    public boolean isVictory() {
        return dungeonRun.isVictory();
    }

    /**
     * Kiểm tra xem hiện có đang ở khoảng nghỉ giữa hai cuộc chạm trán hay không.
     */
    public boolean isBetweenEncounters() {
        return dungeonRun.getState() == DungeonRun.DungeonState.BETWEEN_ENCOUNTERS;
    }
}