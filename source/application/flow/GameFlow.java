package source.application.flow;

import source.application.view.CombatantView;
import source.domain.entity.character.Character;
import source.application.dungeon.FloorCatalog;
import source.application.setup.HeroFactory;

import java.util.List;

/**
 * Bộ điều phối cấp cao quản lý chuyển đổi trạng thái giữa menu chính, nhập tên
 * anh hùng,
 * chọn lớp nhân vật, chọn hầm ngục và chuyến thám hiểm đang diễn ra.
 * Người phụ trách: Thành viên 3 (Luồng Game & Sinh Ngục tối)
 */
public class GameFlow {

    /** Các trạng thái luồng nội bộ của trò chơi. */
    private enum FlowState {
        MAIN_MENU,
        NAME_ENTRY,
        CLASS_SELECTION,
        DUNGEON_SELECTION,
        EXPLORATION
    }

    /** Trạng thái luồng hiện tại. */
    private FlowState state;
    /** Tên anh hùng đã nhập. */
    private String heroName;
    /** Cá thể nhân vật anh hùng đã tạo. */
    private Character hero;
    /** Luồng hầm ngục đang hoạt động. */
    private DungeonFlow activeDungeonFlow;

    /** Khởi tạo luồng trò chơi ở trạng thái menu chính. */
    public GameFlow() {
        this.state = FlowState.MAIN_MENU;
        this.heroName = "";
        this.hero = null;
        this.activeDungeonFlow = null;
    }

    /** Bắt đầu trò chơi mới, chuyển từ menu chính sang màn hình nhập tên. */
    public void startNewGame() {
        this.state = FlowState.NAME_ENTRY;
    }

    /** Lưu tên anh hùng và chuyển sang màn hình chọn lớp nhân vật. */
    public void submitHeroName(String name) {
        if (state != FlowState.NAME_ENTRY)
            throw new IllegalStateException("Not currently entering hero name. Current state: " + state);
        if (name == null || name.trim().isEmpty())
            throw new IllegalArgumentException("Hero name cannot be null or blank.");
        this.heroName = name.trim();
        this.state = FlowState.CLASS_SELECTION;
    }

    /**
     * Trả về danh sách 4 cá thể anh hùng mẫu ứng với tên đã nhập để hiển thị xem
     * trước.
     */
    public List<Character> getHeroChoices() {
        if (heroName.isEmpty())
            throw new IllegalStateException("Hero name has not been set yet.");
        return HeroFactory.createHeroChoices(heroName);
    }

    /**
     * Chọn lớp anh hùng, khởi tạo nhân vật người chơi và chuyển sang màn hình chọn
     * hầm ngục.
     */
    public Character selectHeroClass(HeroFactory.HeroClass heroClass) {
        if (state != FlowState.CLASS_SELECTION)
            throw new IllegalStateException("Not currently selecting hero class. Current state: " + state);
        this.hero = HeroFactory.createHero(heroClass, heroName);
        this.state = FlowState.DUNGEON_SELECTION;
        return hero;
    }

    /** Bắt đầu chế độ thám hiểm hầm ngục với nhân vật anh hùng đã chọn. */
    public DungeonFlow enterDungeon(FloorCatalog.DungeonType dungeonType) {
        if (state != FlowState.DUNGEON_SELECTION && state != FlowState.EXPLORATION)
            throw new IllegalStateException("Cannot enter dungeon in state: " + state);
        if (hero == null)
            throw new IllegalStateException("Hero has not been created yet.");
        this.activeDungeonFlow = new DungeonFlow(hero, dungeonType);
        this.activeDungeonFlow.startRun();
        return activeDungeonFlow;
    }

    /** Quay lại màn hình chọn lớp nhân vật từ màn hình chọn hầm ngục. */
    public void returnToClassSelection() {
        this.activeDungeonFlow = null;
        this.hero = null;
        this.state = FlowState.CLASS_SELECTION;
    }

    /** Quay lại màn hình nhập tên từ màn hình chọn lớp nhân vật. */
    public void returnToNameEntry() {
        this.activeDungeonFlow = null;
        this.hero = null;
        this.state = FlowState.NAME_ENTRY;
    }

    /**
     * Quay lại màn hình chọn hầm ngục sau khi hoàn thành hoặc rời khỏi chuyến thám
     * hiểm.
     */
    public void returnToDungeonSelection() {
        this.activeDungeonFlow = null;
        this.state = FlowState.DUNGEON_SELECTION;
    }

    /** Quay về menu chính và xóa toàn bộ trạng thái lượt chơi hiện tại. */
    public void returnToMainMenu() {
        this.state = FlowState.MAIN_MENU;
        this.heroName = "";
        this.hero = null;
        this.activeDungeonFlow = null;
    }

    /** Trả về tên anh hùng đã nhập. */
    public String getHeroName() {
        return heroName;
    }

    /** Trả về đối tượng anh hùng hiện tại. */
    public Character getHero() {
        return hero;
    }

    /** Trả về mô hình hiển thị của anh hùng hiện tại. */
    public CombatantView getHeroView() {
        return ViewMapper.toCombatantView(hero);
    }

    /** Trả về luồng hầm ngục đang hoạt động (nếu có). */
    public DungeonFlow getActiveDungeonFlow() {
        return activeDungeonFlow;
    }
}
