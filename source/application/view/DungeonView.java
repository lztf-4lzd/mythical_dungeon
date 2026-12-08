package source.application.view;

import source.application.dungeon.FloorCatalog;

/**
 * Mô hình hiển thị bất biến biểu diễn tiến độ hiện tại trong chuyến thám hiểm hầm ngục.
 * Người phụ trách: Thành viên 1 (Data Architect & Project Coordinator)
 */
public final class DungeonView {
    private final FloorCatalog.DungeonType dungeonType;
    private final int currentEncounterIndex;
    private final CombatantView hero;
    private final int totalExpEarned;
    private final int totalBattlesWon;

    /** Khởi tạo mô hình hiển thị trạng thái thám hiểm hầm ngục. */
    public DungeonView(
            FloorCatalog.DungeonType dungeonType,
            int currentEncounterIndex,
            CombatantView hero,
            int totalExpEarned,
            int totalBattlesWon) {
        this.dungeonType = dungeonType;
        this.currentEncounterIndex = currentEncounterIndex;
        this.hero = hero;
        this.totalExpEarned = totalExpEarned;
        this.totalBattlesWon = totalBattlesWon;
    }

    /** Trả về loại hầm ngục phe phái. */
    public FloorCatalog.DungeonType getDungeonType() {
        return dungeonType;
    }

    /** Trả về chỉ số cuộc chạm trán hiện tại (bắt đầu từ 0). */
    public int getCurrentEncounterIndex() {
        return currentEncounterIndex;
    }

    /** Trả về mô hình hiển thị của anh hùng. */
    public CombatantView getHero() {
        return hero;
    }

    /** Trả về tổng điểm kinh nghiệm đã nhận. */
    public int getTotalExpEarned() {
        return totalExpEarned;
    }

    /** Trả về tổng số trận đã thắng. */
    public int getTotalBattlesWon() {
        return totalBattlesWon;
    }
}
