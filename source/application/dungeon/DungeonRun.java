package source.application.dungeon;

import source.domain.entity.character.Character;
import source.domain.entity.skill.Skill;
import source.domain.util.GameConstants;
import source.domain.calculator.DamageCalculator;
import source.application.combat.BattleSession;
import source.application.progression.LevelService;
import source.application.setup.LoadoutService;

import java.util.Collections;
import java.util.List;

/**
 * Máy trạng thái quản lý tiến trình khám phá hầm ngục phe phái, điều phối các
 * cuộc chạm trán,
 * hồi phục giữa các trận, nghỉ ngơi tại lửa trại sau trận thứ 3, thưởng kinh
 * nghiệm và kết thúc.
 * Người phụ trách: Thành viên 3 (Luồng Game & Sinh Ngục tối)
 */
public class DungeonRun {

    /** Các trạng thái của chuyến khám phá hầm ngục. */
    public enum DungeonState {
        /** Chưa bắt đầu. */
        READY,
        /** Đang chờ người chơi chọn bộ kỹ năng đầu chuyến đi. */
        AWAITING_LOADOUT,
        /** Đã sẵn sàng bước vào trận đánh tiếp theo. */
        AWAITING_BATTLE,
        /** Đang diễn ra trận đánh. */
        IN_BATTLE,
        /** Đang ở khoảng nghỉ giữa hai cuộc chạm trán. */
        BETWEEN_ENCOUNTERS,
        /** Đang nghỉ ngơi tại lửa trại (sau trận thứ 3), cho phép đổi bộ kỹ năng. */
        CAMPFIRE,
        /** Đã hoàn thành toàn bộ hầm ngục. */
        VICTORY,
        /** Anh hùng bị đánh bại trong hầm ngục. */
        DEFEAT
    }

    /** Nhân vật anh hùng của người chơi. */
    private Character hero;
    /** Loại hầm ngục phe phái được chọn. */
    private FloorCatalog.DungeonType dungeonType;
    /** Trạng thái hiện tại của chuyến khám phá. */
    private DungeonState state;
    /** Số thứ tự tầng hiện tại. */
    private int currentFloor;
    /** Chỉ số cuộc chạm trán hiện tại trên tầng (bắt đầu từ 0). */
    private int currentEncounterIndex;
    /** Danh sách các quái vật trên tầng hiện tại. */
    private List<? extends Character> currentFloorMonsters;
    /** Phiên chiến đấu đang diễn ra (nếu có). */
    private BattleSession currentBattleSession;
    /** Kinh nghiệm nhận được qua mỗi ải */
    private static final List<Integer> ENCOUNTER_EXP_REWARDS = List.of(100, 150, 200, 300, 500);
    /** Tổng kinh nghiệm đã tích lũy trong chuyến đi. */
    private int totalExpEarned;
    /** Tổng số trận đã thắng trong chuyến đi. */
    private int totalBattlesWon;

    /**
     * Khởi tạo một chuyến đi hầm ngục mới (chưa bắt đầu) cho anh hùng và loại hầm
     * ngục chỉ định.
     *
     * @param hero        nhân vật người chơi
     * @param dungeonType loại hầm ngục phe phái được chọn
     */
    public DungeonRun(Character hero, FloorCatalog.DungeonType dungeonType) {
        if (hero == null)
            throw new IllegalArgumentException("Hero cannot be null.");
        if (dungeonType == null)
            throw new IllegalArgumentException("DungeonType cannot be null.");
        this.hero = hero;
        this.dungeonType = dungeonType;
        this.state = DungeonState.READY;
    }

    /**
     * Bắt đầu chuyến đi hầm ngục: hồi đầy máu/thể lực, xóa hiệu ứng tồn đọng,
     * khởi tạo danh sách quái vật của hầm ngục và chuyển sang
     * {@code AWAITING_LOADOUT}.
     */
    public void startRun() {
        if (state != DungeonState.READY)
            throw new IllegalStateException("Run has already been started.");
        restoreHeroForFloor();
        this.currentFloor = 1;
        this.currentFloorMonsters = FloorCatalog.createMonsters(dungeonType);
        this.currentEncounterIndex = 0;
        this.state = DungeonState.AWAITING_LOADOUT;
    }

    /**
     * Trang bị danh sách kỹ năng chiến thuật cho anh hùng và chuyển sang
     * {@code AWAITING_BATTLE}.
     * Chỉ cho phép khi đang chọn bộ kỹ năng ban đầu ({@code AWAITING_LOADOUT}) hoặc
     * tại lửa trại ({@code CAMPFIRE}).
     *
     * @param tacticalSkills danh sách kỹ năng chiến thuật từ bể kỹ năng của anh
     *                       hùng
     */
    public void setHeroLoadout(List<Skill> tacticalSkills) {
        if (state != DungeonState.AWAITING_LOADOUT && state != DungeonState.CAMPFIRE)
            throw new IllegalStateException("Cannot change loadout in state: " + state);
        LoadoutService.applyTacticalSkills(hero, tacticalSkills);
        this.state = DungeonState.AWAITING_BATTLE;
    }

    /**
     * Xác nhận giữ nguyên bộ kỹ năng hiện tại của anh hùng và chuyển sang
     * {@code AWAITING_BATTLE}.
     */
    public void confirmLoadout() {
        if (state != DungeonState.AWAITING_LOADOUT && state != DungeonState.CAMPFIRE)
            throw new IllegalStateException("Cannot confirm loadout in state: " + state);
        if (hero.getEquippedSkills().size() < GameConstants.HERO_BATTLE_SKILLS)
            LoadoutService.assignDefaultHeroLoadout(hero);
        this.state = DungeonState.AWAITING_BATTLE;
    }

    /**
     * Chuẩn bị và bước vào cuộc chạm trán tiếp theo trong chuỗi hầm ngục, chuyển
     * sang {@code IN_BATTLE}.
     *
     * @return đối tượng {@link BattleSession} đã khởi tạo cho cuộc chạm trán
     */
    public BattleSession startNextBattle() {
        if (state == DungeonState.VICTORY || state == DungeonState.DEFEAT)
            throw new IllegalStateException("Cannot start battle: dungeon run is over (" + state + ").");
        if (state == DungeonState.CAMPFIRE || state == DungeonState.AWAITING_LOADOUT)
            confirmLoadout();
        if (state != DungeonState.AWAITING_BATTLE && state != DungeonState.BETWEEN_ENCOUNTERS)
            throw new IllegalStateException("Not currently awaiting battle. Current state: " + state);
        Character monster = currentFloorMonsters.get(currentEncounterIndex);
        prepareEncounter(monster);
        currentBattleSession = new BattleSession(hero, monster);
        state = DungeonState.IN_BATTLE;
        return currentBattleSession;
    }

    /**
     * Khép lại trận đánh hiện tại sau khi có kết quả: trao thưởng EXP, áp dụng hồi
     * phục sau trận
     * hoặc nghỉ lửa trại sau trận thứ 3, và cập nhật tiến trình hầm ngục.
     */
    public void concludeBattle(boolean heroWon) {
        if (state != DungeonState.IN_BATTLE)
            throw new IllegalStateException(
                    "Cannot conclude battle: not currently in battle.");
        if (!heroWon) {
            state = DungeonState.DEFEAT;
            return;
        }

        int exp = ENCOUNTER_EXP_REWARDS.get(currentEncounterIndex);
        awardExperience(exp);

        totalBattlesWon++;
        if (totalBattlesWon == 3) {
            restAtCampfire();
            state = DungeonState.CAMPFIRE;
            currentEncounterIndex++;
            return;
        } else {
            recoverAfterBattle();
        }

        currentEncounterIndex++;

        if (currentEncounterIndex >= currentFloorMonsters.size()) {
            state = DungeonState.VICTORY;
        } else {
            state = DungeonState.AWAITING_BATTLE;
        }
    }

    public void concludeBattle() {
        if (currentBattleSession == null || !currentBattleSession.isGameOver()) {
            throw new IllegalStateException("Current battle has not ended yet");
        }
        concludeBattle(currentBattleSession.isVictory());
    }

    // =========================================================================
    // Các phương thức hỗ trợ nội bộ
    // =========================================================================

    /**
     * Hồi đầy máu và thể lực cho anh hùng, đồng thời xóa toàn bộ hiệu ứng đang kích
     * hoạt.
     */
    private void restoreHeroForFloor() {
        hero.getStats().setCurrentHp(hero.getStats().getMaxHp());
        hero.getStats().setCurrentStamina(hero.getStats().getMaxSta());
        hero.clearActiveEffects();
    }

    /**
     * Xóa hiệu ứng tồn đọng của anh hùng, đồng bộ cấp độ quái vật, tính lại chỉ số
     * và trang bị kỹ năng cho quái.
     */
    private void prepareEncounter(Character monster) {
        hero.clearActiveEffects();
        monster.setLevel(hero.getLevel());
        DamageCalculator.recalculateStats(monster);
        monster.getStats().restoreFullHealthAndStamina();
        LoadoutService.assignMonsterSkills(monster);
    }

    /** Hồi phục một phần máu và thể lực giữa hai cuộc chạm trán thường. */
    private void recoverAfterBattle() {
        int maxHp = (int) hero.getStats().getMaxHp();
        int maxSta = hero.getStats().getMaxSta();
        int recoveredHp = (int) (maxHp * FloorCatalog.AFTER_BATTLE_HP_RECOVERY_RATIO);
        int recoveredSta = (int) (maxSta * FloorCatalog.AFTER_BATTLE_STA_RECOVERY_RATIO);
        double currentHp = hero.getStats().getCurrentHp();
        int currentSta = hero.getStats().getCurrentSta();
        hero.getStats().setCurrentHp(Math.min(maxHp, currentHp + recoveredHp));
        hero.getStats().setCurrentStamina(Math.min(maxSta, currentSta + recoveredSta));
    }

    /** Áp dụng hồi phục tại lửa trại sau cuộc chạm trán thứ 3. */
    private void restAtCampfire() {
        int maxHp = (int) hero.getStats().getMaxHp();
        int maxSta = hero.getStats().getMaxSta();
        int recoveredHp = (int) (maxHp * FloorCatalog.CAMPFIRE_HP_RECOVERY_RATIO);
        int recoveredSta = (int) (maxSta * FloorCatalog.CAMPFIRE_STA_RECOVERY_RATIO);
        double currentHp = hero.getStats().getCurrentHp();
        int currentSta = hero.getStats().getCurrentSta();
        hero.getStats().setCurrentHp(Math.min(maxHp, currentHp + recoveredHp));
        hero.getStats().setCurrentStamina(Math.min(maxSta, currentSta + recoveredSta));
    }

    /** Trao thưởng kinh nghiệm và cộng dồn tổng EXP đạt được trong chuyến đi. */
    private void awardExperience(int expGained) {
        LevelService.processExpGain(hero, expGained);
        this.totalExpEarned += expGained;
    }

    // =========================================================================
    // Các phương thức truy vấn (Getters)
    // =========================================================================

    /** Trả về nhân vật anh hùng của chuyến đi. */
    public Character getHero() {
        return hero;
    }

    /** Trả về loại hầm ngục phe phái hiện tại. */
    public FloorCatalog.DungeonType getDungeonType() {
        return dungeonType;
    }

    /** Trả về trạng thái hiện tại của chuyến khám phá. */
    public DungeonState getState() {
        return state;
    }

    /** Trả về số thứ tự tầng hiện tại. */
    public int getCurrentFloor() {
        return currentFloor;
    }

    /** Trả về chỉ số cuộc chạm trán hiện tại (0..4). */
    public int getCurrentEncounterIndex() {
        return currentEncounterIndex;
    }

    /** Trả về quái hiện tại */
    public Character getCurrentMonster() {
        return currentFloorMonsters.get(currentEncounterIndex);
    }

    /** Trả về tổng số cuộc chạm trán trên tầng hiện tại. */
    public int getTotalEncounters() {
        return currentFloorMonsters != null ? currentFloorMonsters.size() : 0;
    }

    /** Trả về tổng điểm kinh nghiệm đã nhận trong chuyến đi. */
    public int getTotalExpEarned() {
        return totalExpEarned;
    }

    /** Trả về tổng số trận đã chiến thắng trong chuyến đi. */
    public int getTotalBattlesWon() {
        return totalBattlesWon;
    }

    /** Kiểm tra xem chuyến khám phá đã kết thúc (thắng hoặc thua) hay chưa. */
    public boolean isGameOver() {
        return state == DungeonState.VICTORY || state == DungeonState.DEFEAT;
    }

    /** Kiểm tra xem người chơi đã hoàn thành hầm ngục hay chưa. */
    public boolean isVictory() {
        return state == DungeonState.VICTORY;
    }

    /** Kiểm tra xem người chơi đã thất bại trong hầm ngục hay chưa. */
    public boolean isDefeat() {
        return state == DungeonState.DEFEAT;
    }
}
